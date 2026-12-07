package me.kichyassine.logistics.state;

import me.kichyassine.logistics.model.Expedition;
import me.kichyassine.logistics.model.ITroncon;

public interface EtatExpedition {
    String getNomEtat();

    default void ajouterTroncon(Expedition expedition, ITroncon troncon) {
        throw new IllegalStateException("Modification interdite dans l'etat : " + getNomEtat());
    }

    default void supprimerTroncon(Expedition expedition, int index) {
        throw new IllegalStateException("Modification interdite dans l'etat : " + getNomEtat());
    }

    default void expedier(Expedition expedition) {
        throw new IllegalStateException("Expedition interdite dans l'etat : " + getNomEtat());
    }

    default void confirmerLivraison(Expedition expedition) {
        throw new IllegalStateException("Confirmation interdite dans l'etat : " + getNomEtat());
    }
}
