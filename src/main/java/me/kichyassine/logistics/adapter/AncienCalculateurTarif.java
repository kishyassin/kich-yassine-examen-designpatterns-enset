package me.kichyassine.logistics.adapter;

public class AncienCalculateurTarif {
    public int prixCentimes(int poidsGrammes, double distanceKm) {
        return (int) Math.round(450.0 + 7.5 * distanceKm + 0.14 * poidsGrammes);
    }
}
