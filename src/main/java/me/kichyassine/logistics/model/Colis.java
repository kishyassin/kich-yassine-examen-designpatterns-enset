package me.kichyassine.logistics.model;

public class Colis {
    private final String reference;
    private final double poids;

    public Colis(String reference, double poids) {
        if (reference == null || reference.isBlank()) {
            throw new IllegalArgumentException("Reference colis obligatoire");
        }
        if (poids <= 0) {
            throw new IllegalArgumentException("Poids doit etre strictement positif");
        }
        this.reference = reference;
        this.poids = poids;
    }

    public String getReference() {
        return reference;
    }

    public double getPoids() {
        return poids;
    }
}
