package com.cameroun.chill;

import android.app.DatePickerDialog;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.cardview.widget.CardView;

import com.google.android.material.floatingactionbutton.FloatingActionButton;

import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.Month;
import java.time.format.DateTimeFormatter;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

public class MainActivity extends AppCompatActivity {

    private Button btnStartDate, btnEndDate;
    private TextView tvStartDate, tvEndDate, tvResult, tvHolidayDetails, tvMuslimNote;
    private FloatingActionButton fabCalculate;
    private CardView resultCard;

    private LocalDate startDate = null;
    private LocalDate endDate = null;

    private final DateTimeFormatter formatter = DateTimeFormatter.ofPattern("dd MMMM yyyy", Locale.FRENCH);

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        // Initialisation des vues
        btnStartDate = findViewById(R.id.btnStartDate);
        btnEndDate = findViewById(R.id.btnEndDate);
        tvStartDate = findViewById(R.id.tvStartDate);
        tvEndDate = findViewById(R.id.tvEndDate);
        tvResult = findViewById(R.id.tvResult);
        tvHolidayDetails = findViewById(R.id.tvHolidayDetails);
        tvMuslimNote = findViewById(R.id.tvMuslimNote);
        fabCalculate = findViewById(R.id.fabCalculate);
        resultCard = findViewById(R.id.resultCard);

        // Configuration du sélecteur de date de début
        btnStartDate.setOnClickListener(v -> showDatePicker(true));

        // Configuration du sélecteur de date de fin
        btnEndDate.setOnClickListener(v -> showDatePicker(false));

        // Configuration du bouton flottant pour calculer
        fabCalculate.setOnClickListener(v -> calculateWorkingDays());
    }

    /**
     * Affiche le DatePickerDialog
     * @param isStartDate true pour la date de début, false pour la date de fin
     */
    private void showDatePicker(boolean isStartDate) {
        LocalDate now = LocalDate.now();
        
        DatePickerDialog datePickerDialog = new DatePickerDialog(
            this,
            (view, year, month, dayOfMonth) -> {
                LocalDate selectedDate = LocalDate.of(year, month + 1, dayOfMonth);
                if (isStartDate) {
                    startDate = selectedDate;
                    tvStartDate.setText(startDate.format(formatter));
                } else {
                    endDate = selectedDate;
                    tvEndDate.setText(endDate.format(formatter));
                }
            },
            now.getYear(),
            now.getMonthValue() - 1,
            now.getDayOfMonth()
        );

        datePickerDialog.getDatePicker().setMaxDate(System.currentTimeMillis());
        datePickerDialog.show();
    }

    /**
     * Calcule le nombre de jours ouvrables entre deux dates
     * Exclut les samedis, dimanches et jours fériés camerounais
     */
    private void calculateWorkingDays() {
        if (startDate == null || endDate == null) {
            Toast.makeText(this, "Veuillez sélectionner les deux dates", Toast.LENGTH_SHORT).show();
            return;
        }

        if (startDate.isAfter(endDate)) {
            Toast.makeText(this, "La date de début doit être avant la date de fin", Toast.LENGTH_SHORT).show();
            return;
        }

        int workingDays = 0;
        List<String> holidaysInRange = new ArrayList<>();
        Map<LocalDate, String> holidayMap = getCameroonHolidaysMap(startDate.getYear(), endDate.getYear());

        LocalDate currentDate = startDate;
        while (!currentDate.isAfter(endDate)) {
            DayOfWeek dayOfWeek = currentDate.getDayOfWeek();
            
            // Vérifier si c'est un jour ouvrable (lundi à vendredi)
            if (dayOfWeek != DayOfWeek.SATURDAY && dayOfWeek != DayOfWeek.SUNDAY) {
                // Vérifier si ce n'est pas un jour férié
                if (!holidayMap.containsKey(currentDate)) {
                    workingDays++;
                } else {
                    // Ajouter le jour férié à la liste pour affichage
                    String holidayName = holidayMap.get(currentDate);
                    String holidayDisplay = holidayName + " (" + currentDate.format(DateTimeFormatter.ofPattern("dd/MM")) + ")";
                    if (!holidaysInRange.contains(holidayDisplay)) {
                        holidaysInRange.add(holidayDisplay);
                    }
                }
            }
            currentDate = currentDate.plusDays(1);
        }

        // Affichage du résultat
        long totalDays = ChronoUnit.DAYS.between(startDate, endDate) + 1;
        
        tvResult.setText(workingDays + " jours ouvrables");
        
        StringBuilder details = new StringBuilder();
        details.append("Période: ").append(startDate.format(formatter)).append(" au ").append(endDate.format(formatter)).append("\n");
        details.append("Total jours: ").append(totalDays).append("\n");
        
        if (!holidaysInRange.isEmpty()) {
            details.append("\nJours fériés inclus:\n");
            for (String holiday : holidaysInRange) {
                details.append("• ").append(holiday).append("\n");
            }
        }
        
        tvHolidayDetails.setText(details.toString());
        resultCard.setVisibility(View.VISIBLE);

        Toast.makeText(this, "Calcul effectué avec succès! 🇨🇲", Toast.LENGTH_SHORT).show();
    }

    /**
     * Génère la liste des jours fériés camerounais pour une année donnée
     * Inclut les fixes et les mobiles (calculés)
     * Retourne un Map avec les dates comme clé et les noms comme valeur
     */
    private Map<LocalDate, String> getCameroonHolidaysMap(int startYear, int endYear) {
        Map<LocalDate, String> holidays = new HashMap<>();

        for (int year = startYear; year <= endYear; year++) {
            // Jours fériés fixes
            holidays.put(LocalDate.of(year, Month.JANUARY, 1), "Jour de l'an");
            holidays.put(LocalDate.of(year, Month.FEBRUARY, 11), "Journée de la Jeunesse");
            holidays.put(LocalDate.of(year, Month.MAY, 1), "Fête du Travail");
            holidays.put(LocalDate.of(year, Month.MAY, 20), "Fête Nationale");
            holidays.put(LocalDate.of(year, Month.AUGUST, 15), "Assomption");
            holidays.put(LocalDate.of(year, Month.DECEMBER, 25), "Noël");

            // Jours fériés mobiles (calcul basés sur Pâques)
            LocalDate easterSunday = calculateEasterSunday(year);
            holidays.put(easterSunday.minusDays(2), "Vendredi Saint");
            holidays.put(easterSunday.plusDays(1), "Lundi de Pâques");
            holidays.put(easterSunday.plusDays(39), "Ascension");
        }

        return holidays;
    }

    /**
     * Calcule la date de Pâques pour une année donnée (Algorithme de Gauss)
     */
    private LocalDate calculateEasterSunday(int year) {
        int a = year % 19;
        int b = year / 100;
        int c = year % 100;
        int d = b / 4;
        int e = b % 4;
        int f = (b + 8) / 25;
        int g = (b - f + 1) / 3;
        int h = (19 * a + b - d - g + 15) % 30;
        int i = c / 4;
        int k = c % 4;
        int l = (32 + 2 * e + 2 * i - h - k) % 7;
        int m = (a + 11 * h + 22 * l) / 451;
        
        int month = (h + l - 7 * m + 114) / 31;
        int day = ((h + l - 7 * m + 114) % 31) + 1;

        return LocalDate.of(year, month, day);
    }
}
