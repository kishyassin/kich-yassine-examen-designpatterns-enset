package me.kichyassine.logistics.validation;

import me.kichyassine.logistics.model.Expedition;

public abstract class ValidateurItineraire {
    private ValidateurItineraire suivant;

    public ValidateurItineraire setSuivant(ValidateurItineraire suivant) {
        this.suivant = suivant;
        return suivant;
    }

    public boolean valider(Expedition expedition) {
        if (!verifier(expedition)) {
            return false;
        }
        return suivant == null || suivant.valider(expedition);
    }

    protected abstract boolean verifier(Expedition expedition);

    public static ValidateurItineraire chaineStandard() {
        ValidateurItineraire nonVide = new ValidateurNonVide();
        nonVide.setSuivant(new ValidateurContinuite());
        return nonVide;
    }
}
