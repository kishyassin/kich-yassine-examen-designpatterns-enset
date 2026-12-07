package me.kichyassine.logistics.model;

import java.util.Objects;

public class Troncon implements ITroncon {
    private final Site depart;
    private final Site arrivee;
    private final double distance;

    public Troncon(Site depart, Site arrivee, double distance) {
        this.depart = Objects.requireNonNull(depart, "Site de depart obligatoire");
        this.arrivee = Objects.requireNonNull(arrivee, "Site d'arrivee obligatoire");
        if (distance <= 0) {
            throw new IllegalArgumentException("Distance doit etre strictement positive");
        }
        this.distance = distance;
    }

    @Override
    public Site getDepart() {
        return depart;
    }

    @Override
    public Site getArrivee() {
        return arrivee;
    }

    @Override
    public double getDistance() {
        return distance;
    }

    @Override
    public double calculerCout(double poidsKg) {
        return 0;
    }

    @Override
    public String getDescription() {
        return depart.getNom() + " -> " + arrivee.getNom() + " (" + distance + " km)";
    }
}
