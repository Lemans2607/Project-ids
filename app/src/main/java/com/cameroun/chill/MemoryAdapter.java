package com.cameroun.chill;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.BaseAdapter;
import android.widget.ImageView;

import androidx.annotation.NonNull;

import com.google.android.material.card.MaterialCardView;

import java.util.List;

/**
 * Adapter pour la grille du jeu Memory.
 * Gère l'affichage des cartes dans le GridView et les interactions de clic.
 * Optimisé pour Android Go : utilisation de ViewHolder pattern et VectorDrawables.
 */
public class MemoryAdapter extends BaseAdapter {

    // Liste des cartes à afficher
    private List<MemoryCard> cards;
    
    // Listener pour les clics sur les cartes
    private OnCardClickListener cardClickListener;
    
    // LayoutInflater pour gonfler les layouts
    private LayoutInflater layoutInflater;

    /**
     * Interface listener pour gérer les clics sur les cartes.
     */
    public interface OnCardClickListener {
        /**
         * Appelé lorsqu'une carte est cliquée.
         *
         * @param card     La carte cliquée
         * @param position La position dans la grille
         */
        void onCardClicked(MemoryCard card, int position);
    }

    /**
     * Constructeur de l'adapter.
     *
     * @param cards              Liste des cartes Memory
     * @param listener           Listener pour les clics
     * @param layoutInflater     LayoutInflater pour créer les vues
     */
    public MemoryAdapter(List<MemoryCard> cards, OnCardClickListener listener, LayoutInflater layoutInflater) {
        this.cards = cards;
        this.cardClickListener = listener;
        this.layoutInflater = layoutInflater;
    }

    /**
     * Définit une nouvelle liste de cartes (pour redémarrer le jeu).
     *
     * @param cards Nouvelle liste de cartes
     */
    public void setCards(List<MemoryCard> cards) {
        this.cards = cards;
        notifyDataSetChanged();
    }

    @Override
    public int getCount() {
        return cards != null ? cards.size() : 0;
    }

    @Override
    public Object getItem(int position) {
        return cards.get(position);
    }

    @Override
    public long getItemId(int position) {
        return cards.get(position).getId();
    }

    /**
     * ViewHolder pattern pour optimiser les performances.
     * Évite de rechercher les vues à chaque fois.
     */
    static class ViewHolder {
        MaterialCardView cardContainer;
        ImageView imgCardBack;
        ImageView imgCardFront;
    }

    @Override
    public View getView(int position, View convertView, ViewGroup parent) {
        ViewHolder holder;

        // Réutiliser la vue si elle existe déjà (optimisation mémoire)
        if (convertView == null) {
            // Gonfler le layout de la carte
            convertView = layoutInflater.inflate(R.layout.card_item, parent, false);
            
            // Créer et initialiser le ViewHolder
            holder = new ViewHolder();
            holder.cardContainer = convertView.findViewById(R.id.cardContainer);
            holder.imgCardBack = convertView.findViewById(R.id.imgCardBack);
            holder.imgCardFront = convertView.findViewById(R.id.imgCardFront);
            
            // Attacher le ViewHolder à la vue
            convertView.setTag(holder);
        } else {
            // Récupérer le ViewHolder existant
            holder = (ViewHolder) convertView.getTag();
        }

        // Récupérer la carte à cette position
        MemoryCard card = cards.get(position);

        // Configurer l'affichage selon l'état de la carte
        if (card.isFlipped() || card.isMatched()) {
            // Carte retournée : montrer l'icône
            holder.imgCardBack.setVisibility(View.GONE);
            holder.imgCardFront.setVisibility(View.VISIBLE);
            holder.imgCardFront.setImageResource(card.getIconResId());
        } else {
            // Carte cachée : montrer le dos
            holder.imgCardBack.setVisibility(View.VISIBLE);
            holder.imgCardFront.setVisibility(View.GONE);
        }

        // Si la carte est matchée, ajouter un indicateur visuel (légère transparence)
        if (card.isMatched()) {
            holder.cardContainer.setAlpha(0.6f);
        } else {
            holder.cardContainer.setAlpha(1.0f);
        }

        // Gestion du clic sur la carte
        final int adapterPosition = position;
        convertView.setOnClickListener(v -> {
            // Ne pas permettre de cliquer sur une carte déjà retournée ou matchée
            if (!card.isFlipped() && !card.isMatched() && cardClickListener != null) {
                cardClickListener.onCardClicked(card, adapterPosition);
            }
        });

        return convertView;
    }

    /**
     * Met à jour l'affichage d'une carte spécifique.
     * À appeler après avoir modifié l'état d'une carte.
     *
     * @param position Position de la carte à mettre à jour
     */
    public void updateCard(int position) {
        if (position >= 0 && position < cards.size()) {
            notifyDataSetChanged();
        }
    }
}
