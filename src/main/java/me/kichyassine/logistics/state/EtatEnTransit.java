package me.kichyassine.logistics.state;

import me.kichyassine.logistics.model.Expedition;

public class EtatEnTransit implements EtatExpedition {
    @Override
    public String getNomEtat() {
        return "En transit";
    }

    @Override
    public void confirmerLivraison(Expedition expedition) {
        expedition.setEtat(new EtatLivree());
    }
}
