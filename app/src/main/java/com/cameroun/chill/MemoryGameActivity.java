package com.cameroun.chill;

import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.GridView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.google.android.material.button.MaterialButton;
import com.google.android.material.card.MaterialCardView;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Activité principale pour le jeu de Memory.
 * Gère la logique du jeu : retournement des cartes, comparaison, compteur de coups.
 * Optimisé pour Android Go et écrans 6.6 pouces.
 * 
 * Architecture : Séparation claire entre la logique (MemoryCard) et l'affichage (MemoryAdapter).
 * Compatibilité : Android SDK 21 à 34.
 */
public class MemoryGameActivity extends AppCompatActivity implements MemoryAdapter.OnCardClickListener {

    // Composants UI
    private GridView gridViewMemory;
    private TextView tvMoveCounter;
    private TextView tvVictoryMessage;
    private MaterialButton btnReset;
    private MaterialButton btnPlayAgain;
    private MaterialCardView victoryCard;

    // Adapter pour la grille
    private MemoryAdapter adapter;

    // Liste des cartes du jeu
    private List<MemoryCard> cards;

    // Compteur de coups
    private int moveCount = 0;

    // Carte actuellement retournée (première carte sélectionnée)
    private MemoryCard firstSelectedCard = null;
    private int firstSelectedPosition = -1;

    // Deuxième carte retournée
    private MemoryCard secondSelectedCard = null;
    private int secondSelectedPosition = -1;

    // Handler pour le délai de retournement
    private Handler mainHandler;

    // Booléen pour bloquer les clics pendant l'animation
    private boolean isProcessing = false;

    // Tableau des ressources drawable pour les paires (8 paires = 16 cartes)
    private static final int[] CARD_ICONS = {
            R.drawable.ic_star,    // Paire 1
            R.drawable.ic_heart,   // Paire 2
            R.drawable.ic_flower,  // Paire 3
            R.drawable.ic_sun,     // Paire 4
            R.drawable.ic_moon,    // Paire 5
            R.drawable.ic_cloud,   // Paire 6
            R.drawable.ic_leaf,    // Paire 7
            R.drawable.ic_drop     // Paire 8
    };

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_memory_game);

        // Initialisation du Handler pour les opérations sur le thread principal
        mainHandler = new Handler(Looper.getMainLooper());

        // Initialisation des vues
        initializeViews();

        // Initialiser et démarrer le jeu
        initGame();

        // Configuration des listeners
        setupListeners();
    }

    /**
     * Initialise toutes les vues du layout.
     */
    private void initializeViews() {
        gridViewMemory = findViewById(R.id.gridViewMemory);
        tvMoveCounter = findViewById(R.id.tvMoveCounter);
        tvVictoryMessage = findViewById(R.id.tvVictoryMessage);
        btnReset = findViewById(R.id.btnReset);
        btnPlayAgain = findViewById(R.id.btnPlayAgain);
        victoryCard = findViewById(R.id.victoryCard);
    }

    /**
     * Configure les listeners pour les boutons.
     */
    private void setupListeners() {
        // Bouton Reset/Nouveau jeu
        btnReset.setOnClickListener(v -> {
            resetGame();
            Toast.makeText(this, "Nouvelle partie !", Toast.LENGTH_SHORT).show();
        });

        // Bouton Rejouer (après victoire)
        btnPlayAgain.setOnClickListener(v -> {
            victoryCard.setVisibility(View.GONE);
            resetGame();
        });
    }

    /**
     * Initialise une nouvelle partie de Memory.
     * Crée les 16 cartes (8 paires), les mélange et configure l'adapter.
     */
    private void initGame() {
        // Réinitialiser le compteur de coups
        moveCount = 0;
        updateMoveCounter();

        // Réinitialiser les sélections
        firstSelectedCard = null;
        secondSelectedCard = null;
        firstSelectedPosition = -1;
        secondSelectedPosition = -1;
        isProcessing = false;

        // Créer les cartes (8 paires = 16 cartes)
        cards = new ArrayList<>();
        int cardId = 0;
        
        // Pour chaque icône, créer deux cartes (une paire)
        for (int i = 0; i < CARD_ICONS.length; i++) {
            // Première carte de la paire
            cards.add(new MemoryCard(cardId++, i, CARD_ICONS[i]));
            // Deuxième carte de la paire
            cards.add(new MemoryCard(cardId++, i, CARD_ICONS[i]));
        }

        // Mélanger les cartes de manière aléatoire
        Collections.shuffle(cards);

        // Créer et configurer l'adapter
        adapter = new MemoryAdapter(cards, this, LayoutInflater.from(this));
        gridViewMemory.setAdapter(adapter);
    }

    /**
     * Réinitialise le jeu en gardant la même activité.
     */
    private void resetGame() {
        initGame();
    }

    /**
     * Met à jour l'affichage du compteur de coups.
     */
    private void updateMoveCounter() {
        tvMoveCounter.setText(String.valueOf(moveCount));
    }

    /**
     * Incrémente le compteur de coups.
     */
    private void incrementMoveCount() {
        moveCount++;
        updateMoveCounter();
    }

    /**
     * Gère le clic sur une carte.
     * Implémente la logique de retournement et de comparaison.
     *
     * @param card     La carte cliquée
     * @param position Sa position dans la grille
     */
    @Override
    public void onCardClicked(MemoryCard card, int position) {
        // Bloquer si on est en train de traiter une comparaison
        if (isProcessing) {
            return;
        }

        // Ignorer si c'est la même carte
        if (firstSelectedCard != null && firstSelectedPosition == position) {
            return;
        }

        // Retourner la carte
        card.setFlipped(true);
        adapter.updateCard(position);

        // Première carte sélectionnée
        if (firstSelectedCard == null) {
            firstSelectedCard = card;
            firstSelectedPosition = position;
        } 
        // Deuxième carte sélectionnée
        else if (secondSelectedCard == null) {
            secondSelectedCard = card;
            secondSelectedPosition = position;
            
            // Incrémenter le compteur de coups
            incrementMoveCount();

            // Vérifier la correspondance après un court délai
            checkMatch();
        }
    }

    /**
     * Vérifie si les deux cartes sélectionnées correspondent.
     * Si oui, elles restent visibles. Sinon, elles se retournent après 1 seconde.
     */
    private void checkMatch() {
        isProcessing = true; // Bloquer les clics pendant la vérification

        if (firstSelectedCard != null && secondSelectedCard != null) {
            // Vérifier si les cartes ont le même pairId
            if (firstSelectedCard.matches(secondSelectedCard)) {
                // Correspondance trouvée !
                handleMatch();
            } else {
                // Pas de correspondance - retourner les cartes après 1 seconde
                handleNoMatch();
            }
        }
    }

    /**
     * Gère le cas où les cartes correspondent.
     * Les cartes restent visibles et on vérifie si le jeu est terminé.
     */
    private void handleMatch() {
        // Marquer les cartes comme matchées
        firstSelectedCard.setMatched(true);
        secondSelectedCard.setMatched(true);

        // Mettre à jour l'affichage
        adapter.updateCard(firstSelectedPosition);
        adapter.updateCard(secondSelectedPosition);

        // Message de feedback
        Toast.makeText(this, "✓ Trouvé !", Toast.LENGTH_SHORT).show();

        // Réinitialiser les sélections
        resetSelection();

        // Vérifier si toutes les paires sont trouvées
        checkVictory();
    }

    /**
     * Gère le cas où les cartes ne correspondent pas.
     * Les cartes se retournent après 1 seconde.
     */
    private void handleNoMatch() {
        // Délai de 1 seconde avant de retourner les cartes
        mainHandler.postDelayed(() -> {
            // Retourner les cartes
            firstSelectedCard.setFlipped(false);
            secondSelectedCard.setFlipped(false);

            // Mettre à jour l'affichage
            adapter.updateCard(firstSelectedPosition);
            adapter.updateCard(secondSelectedPosition);

            // Réinitialiser les sélections
            resetSelection();
        }, 1000); // 1000ms = 1 seconde
    }

    /**
     * Réinitialise les variables de sélection pour le prochain tour.
     */
    private void resetSelection() {
        firstSelectedCard = null;
        secondSelectedCard = null;
        firstSelectedPosition = -1;
        secondSelectedPosition = -1;
        isProcessing = false;
    }

    /**
     * Vérifie si toutes les paires ont été trouvées (victoire).
     */
    private void checkVictory() {
        boolean allMatched = true;
        
        for (MemoryCard card : cards) {
            if (!card.isMatched()) {
                allMatched = false;
                break;
            }
        }

        if (allMatched) {
            // Victoire ! Afficher le message de fin
            showVictory();
        }
    }

    /**
     * Affiche l'écran de victoire avec le nombre de coups.
     */
    private void showVictory() {
        String message = String.format("🎉 Bravo ! Vous avez trouvé toutes les paires en %d coups !", moveCount);
        tvVictoryMessage.setText(message);
        
        // Afficher la carte de victoire avec animation
        victoryCard.setVisibility(View.VISIBLE);
        
        // Feedback haptique (vibration) si disponible
        Toast.makeText(this, "Félicitations ! 🎉", Toast.LENGTH_LONG).show();
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        // Nettoyer le handler pour éviter les fuites de mémoire
        if (mainHandler != null) {
            mainHandler.removeCallbacksAndMessages(null);
        }
    }

    @Override
    protected void onPause() {
        super.onPause();
        // Sauvegarder l'état du jeu si nécessaire
        // (pour une version plus avancée avec sauvegarde)
    }

    @Override
    protected void onResume() {
        super.onResume();
        // Reprendre le jeu
    }
}
