# Jeu de Labyrinthe Tactile - Android

Application Android de labyrinthe tactile développée en Java.

## Structure du projet

```
MazeApp/
├── app/
│   ├── src/main/
│   │   ├── java/com/example/mazeapp/
│   │   │   ├── MainActivity.java
│   │   │   └── MazeView.java
│   │   ├── res/
│   │   │   ├── layout/
│   │   │   ├── values/
│   │   │   ├── drawable/
│   │   │   └── mipmap-*/
│   │   ├── AndroidManifest.xml
│   ├── build.gradle
│   └── proguard-rules.pro
├── build.gradle
├── settings.gradle
├── gradle.properties
├── local.properties (à configurer)
└── gradle/wrapper/
```

## Configuration requise

- Android Studio Arctic Fox ou version ultérieure
- JDK 8 ou supérieur
- Android SDK (API 21 minimum, API 34 recommandé)
- Gradle 8.0+

## Compilation

### En ligne avec Android Studio
1. Ouvrez le dossier `MazeApp` dans Android Studio
2. Laissez Gradle synchroniser les dépendances
3. Cliquez sur "Run" ou appuyez sur Shift+F10

### En ligne de commande (nécessite une connexion internet pour la première fois)
```bash
./gradlew assembleDebug
```

### Compilation OFFLINE

Pour compiler sans connexion internet, vous devez :

1. **Avoir Android SDK installé localement**
   - Configurez `local.properties` avec le chemin de votre SDK :
     ```
     sdk.dir=/chemin/vers/votre/Android/sdk
     ```

2. **Avoir le cache Gradle pré-rempli**
   - Effectuez une première compilation en ligne pour télécharger :
     - Gradle wrapper
     - Plugin Android Gradle
     - Toutes les dépendances (androidx, material, etc.)

3. **Utiliser le mode offline**
   ```bash
   ./gradlew assembleDebug --offline
   ```

4. **Alternative : Utiliser Gradle installé localement**
   - Si vous avez Gradle installé globalement :
   ```bash
   gradle assembleDebug --offline
   ```

## Fonctionnalités

- Labyrinthe 10x10 généré procéduralement
- Contrôles tactiles intuitifs
- Joueur (cercle bleu) à déplacer vers l'objectif (carré vert)
- Détection automatique de victoire
- Option de rejeu après victoire
- Interface entièrement en français

## Compatibilité

- Android 5.0 (API 21) et versions ultérieures
- Testé jusqu'à Android 14 (API 34)
- Orientation portrait uniquement

## Personnalisation

Vous pouvez modifier :
- La taille du labyrinthe dans `MazeView.java` (variable `MAZE_SIZE`)
- Les couleurs dans `res/values/colors.xml`
- Le thème dans `res/values/themes.xml`

## Licence

Ce projet est fourni à titre éducatif.
