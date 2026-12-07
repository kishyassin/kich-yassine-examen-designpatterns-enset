package me.kichyassine.logistics.strategy;

public class TarifExpress implements PolitiqueTarifaire {
    @Override
    public double calculerCout(double poidsKg, double distanceKm) {
        return 10.0 + 0.12 * distanceKm + 2.0 * poidsKg;
    }
}
