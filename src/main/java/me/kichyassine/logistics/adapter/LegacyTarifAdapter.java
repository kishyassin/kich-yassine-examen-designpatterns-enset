package me.kichyassine.logistics.adapter;

import java.util.Objects;
import me.kichyassine.logistics.strategy.PolitiqueTarifaire;

public class LegacyTarifAdapter implements PolitiqueTarifaire {
    private final AncienCalculateurTarif ancienCalculateur;

    public LegacyTarifAdapter() {
        this(new AncienCalculateurTarif());
    }

    public LegacyTarifAdapter(AncienCalculateurTarif ancienCalculateur) {
        this.ancienCalculateur = Objects.requireNonNull(ancienCalculateur, "Calculateur obligatoire");
    }

    @Override
    public double calculerCout(double poidsKg, double distanceKm) {
        int poidsGrammes = (int) Math.round(poidsKg * 1000.0);
        return ancienCalculateur.prixCentimes(poidsGrammes, distanceKm) / 100.0;
    }
}
