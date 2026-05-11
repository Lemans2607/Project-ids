package com.cameroun.chill;

/**
 * Modèle de données pour une carte du jeu Memory.
 * Cette classe représente une carte avec son icône, son état (retournée ou non) et son statut de correspondance.
 * Optimisé pour Android Go : utilisation minimale de mémoire.
 */
public class MemoryCard {
    
    // Identifiant unique de la carte
    private final int id;
    
    // Identifiant de la paire (utilisé pour comparer les cartes)
    private final int pairId;
    
    // Ressource drawable pour l'icône de la carte
    private final int iconResId;
    
    // État : la carte est-elle retournée (visible) ?
    private boolean isFlipped;
    
    // Statut : la carte fait-elle partie d'une paire trouvée ?
    private boolean isMatched;

    /**
     * Constructeur de la carte Memory.
     *
     * @param id        Identifiant unique de la carte
     * @param pairId    Identifiant de la paire (les cartes d'une même paire ont le même pairId)
     * @param iconResId Ressource drawable pour l'icône
     */
    public MemoryCard(int id, int pairId, int iconResId) {
        this.id = id;
        this.pairId = pairId;
        this.iconResId = iconResId;
        this.isFlipped = false;
        this.isMatched = false;
    }

    /**
     * Retourne l'identifiant unique de la carte.
     *
     * @return L'ID unique
     */
    public int getId() {
        return id;
    }

    /**
     * Retourne l'identifiant de la paire.
     * Utilisé pour vérifier si deux cartes correspondent.
     *
     * @return L'ID de la paire
     */
    public int getPairId() {
        return pairId;
    }

    /**
     * Retourne la ressource drawable de l'icône.
     *
     * @return L'ID de la ressource drawable
     */
    public int getIconResId() {
        return iconResId;
    }

    /**
     * Vérifie si la carte est retournée (face visible).
     *
     * @return true si la carte est retournée, false sinon
     */
    public boolean isFlipped() {
        return isFlipped;
    }

    /**
     * Définit l'état "retourné" de la carte.
     *
     * @param flipped true pour retourner la carte, false pour la cacher
     */
    public void setFlipped(boolean flipped) {
        isFlipped = flipped;
    }

    /**
     * Vérifie si la carte fait partie d'une paire trouvée.
     *
     * @return true si la carte est matchée, false sinon
     */
    public boolean isMatched() {
        return isMatched;
    }

    /**
     * Définit le statut "matché" de la carte.
     *
     * @param matched true si la carte fait partie d'une paire trouvée
     */
    public void setMatched(boolean matched) {
        isMatched = matched;
    }

    /**
     * Réinitialise l'état de la carte (pour une nouvelle partie).
     */
    public void reset() {
        isFlipped = false;
        isMatched = false;
    }

    /**
     * Vérifie si cette carte correspond à une autre carte.
     * Deux cartes correspondent si elles ont le même pairId.
     *
     * @param other L'autre carte à comparer
     * @return true si les cartes correspondent, false sinon
     */
    public boolean matches(MemoryCard other) {
        if (other == null) {
            return false;
        }
        return this.pairId == other.pairId;
    }

    @Override
    public String toString() {
        return "MemoryCard{" +
                "id=" + id +
                ", pairId=" + pairId +
                ", isFlipped=" + isFlipped +
                ", isMatched=" + isMatched +
                '}';
    }
}
