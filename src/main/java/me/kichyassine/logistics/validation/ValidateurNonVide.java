package me.kichyassine.logistics.validation;

import me.kichyassine.logistics.model.Expedition;

public class ValidateurNonVide extends ValidateurItineraire {
    @Override
    protected boolean verifier(Expedition expedition) {
        return expedition != null && !expedition.getTroncons().isEmpty();
    }
}
