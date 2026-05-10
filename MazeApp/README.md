# Jeu de Labyrinthe Tactile (Maze Game)

Une application Android de jeu de labyrinthe tactile développée en Java avec Android Studio et Gradle.

## Caractéristiques

- **Labyrinthe 10x10** généré aléatoirement
- **Contrôles tactiles** intuitifs - touchez les cases adjacentes pour déplacer le joueur
- **Graphismes simples** : 
  - Joueur représenté par un cercle bleu
  - Objectif représenté par un carré vert
  - Murs en noir sur fond blanc
- **Message de victoire** quand vous atteignez l'objectif
- **Rejeu** - touchez l'écran après avoir gagné pour recommencer

## Structure du projet

```
MazeApp/
├── app/
│   ├── src/main/
│   │   ├── java/com/example/mazeapp/
│   │   │   ├── MainActivity.java      # Activité principale
│   │   │   └── MazeView.java          # Vue personnalisée du labyrinthe
│   │   ├── res/
│   │   │   ├── values/
│   │   │   │   ├── strings.xml        # Ressources texte
│   │   │   │   └── colors.xml         # Couleurs du thème
│   │   │   └── mipmap-*/              # Icônes de lancement
│   │   └── AndroidManifest.xml        # Configuration de l'application
│   └── build.gradle                   # Configuration du module app
├── gradle/wrapper/
│   └── gradle-wrapper.properties      # Configuration Gradle
├── build.gradle                       # Configuration du projet
├── settings.gradle                    # Paramètres du projet
├── gradle.properties                  # Propriétés Gradle
├── gradlew                            # Script Gradle Unix
└── gradlew.bat                        # Script Gradle Windows
```

## Configuration requise

- Android Studio Arctic Fox ou version ultérieure
- JDK 8 ou version ultérieure
- SDK Android API 21 minimum (Android 5.0)
- SDK Android API 34 cible (Android 14)

## Comment ouvrir dans Android Studio

1. Lancez Android Studio
2. Sélectionnez "Open an Existing Project"
3. Naviguez vers le dossier `MazeApp`
4. Cliquez sur "OK"
5. Laissez Gradle synchroniser le projet
6. Attendez la fin de l'indexation

## Comment construire et exécuter

### Via Android Studio
1. Connectez un appareil Android ou démarrez un émulateur
2. Cliquez sur le bouton "Run" (triangle vert)
3. Sélectionnez votre appareil
4. L'application s'installera et se lancera automatiquement

### Via ligne de commande
```bash
cd MazeApp
./gradlew assembleDebug
```

L'APK sera généré dans `app/build/outputs/apk/debug/`

## Comment jouer

1. Le jeu commence avec le joueur (cercle bleu) en haut à gauche
2. L'objectif (carré vert) est en bas à droite
3. Touchez une case adjacente (haut, bas, gauche, droite) pour déplacer le joueur
4. Évitez les murs noirs
5. Atteignez le carré vert pour gagner !
6. Après avoir gagné, touchez l'écran pour rejouer

## Personnalisation

Vous pouvez modifier le labyrinthe en éditant `MazeView.java` :

- Changez `MAZE_SIZE` pour modifier la taille du labyrinthe
- Modifiez les couleurs dans la méthode `init()`
- Ajustez la difficulté en modifiant l'algorithme de génération

## Licence

Ce projet est fourni à titre éducatif. N'hésitez pas à le modifier et l'améliorer !
