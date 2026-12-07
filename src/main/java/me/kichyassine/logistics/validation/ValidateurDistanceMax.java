package me.kichyassine.logistics.validation;

import me.kichyassine.logistics.model.Expedition;
import me.kichyassine.logistics.model.ITroncon;

public class ValidateurDistanceMax extends ValidateurItineraire {
    private final double maxDistanceKm;

    public ValidateurDistanceMax(double maxDistanceKm) {
        if (maxDistanceKm <= 0) {
            throw new IllegalArgumentException("Distance maximale doit etre strictement positive");
        }
        this.maxDistanceKm = maxDistanceKm;
    }

    @Override
    protected boolean verifier(Expedition expedition) {
        for (ITroncon troncon : expedition.getTroncons()) {
            if (troncon.getDistance() > maxDistanceKm) {
                return false;
            }
        }
        return true;
    }
}
