package me.kichyassine.logistics.model;

import java.util.Objects;
import me.kichyassine.logistics.strategy.PolitiqueTarifaire;
import me.kichyassine.logistics.strategy.TarifStandard;

public class Troncon implements ITroncon {
    private final Site depart;
    private final Site arrivee;
    private final double distance;
    private PolitiqueTarifaire politique;

    public Troncon(Site depart, Site arrivee, double distance) {
        this(depart, arrivee, distance, new TarifStandard());
    }

    public Troncon(Site depart, Site arrivee, double distance, PolitiqueTarifaire politique) {
        this.depart = Objects.requireNonNull(depart, "Site de depart obligatoire");
        this.arrivee = Objects.requireNonNull(arrivee, "Site d'arrivee obligatoire");
        if (distance <= 0) {
            throw new IllegalArgumentException("Distance doit etre strictement positive");
        }
        this.distance = distance;
        this.politique = Objects.requireNonNull(politique, "Politique tarifaire obligatoire");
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

    public PolitiqueTarifaire getPolitique() {
        return politique;
    }

    public void setPolitique(PolitiqueTarifaire politique) {
        this.politique = Objects.requireNonNull(politique, "Politique tarifaire obligatoire");
    }

    @Override
    public double calculerCout(double poidsKg) {
        return politique.calculerCout(poidsKg, distance);
    }

    @Override
    public String getDescription() {
        return depart.getNom() + " -> " + arrivee.getNom() + " (" + distance + " km)";
    }
}
