package me.kichyassine.logistics.strategy;

public interface PolitiqueTarifaire {
    double calculerCout(double poidsKg, double distanceKm);
}
