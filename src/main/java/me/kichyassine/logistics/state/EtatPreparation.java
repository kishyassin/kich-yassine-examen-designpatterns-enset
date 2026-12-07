package me.kichyassine.logistics.state;

import me.kichyassine.logistics.model.Expedition;
import me.kichyassine.logistics.model.ITroncon;

public class EtatPreparation implements EtatExpedition {
    @Override
    public String getNomEtat() {
        return "Préparation";
    }

    @Override
    public void ajouterTroncon(Expedition expedition, ITroncon troncon) {
        expedition.doAjouterTroncon(troncon);
    }

    @Override
    public void supprimerTroncon(Expedition expedition, int index) {
        expedition.doSupprimerTroncon(index);
    }

    @Override
    public void expedier(Expedition expedition) {
        if (!expedition.estValideItineraire()) {
            throw new IllegalStateException("Itineraire invalide pour expedier");
        }
        expedition.setEtat(new EtatEnTransit());
    }
}
