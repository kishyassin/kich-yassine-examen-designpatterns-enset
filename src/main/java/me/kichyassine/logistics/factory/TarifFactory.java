package me.kichyassine.logistics.factory;

import me.kichyassine.logistics.adapter.LegacyTarifAdapter;
import me.kichyassine.logistics.strategy.PolitiqueTarifaire;
import me.kichyassine.logistics.strategy.TarifExpress;
import me.kichyassine.logistics.strategy.TarifStandard;

public final class TarifFactory {
    private TarifFactory() {
    }

    public static PolitiqueTarifaire creer(TypeTarif type) {
        if (type == null) {
            throw new IllegalArgumentException("Type tarif obligatoire");
        }
        return switch (type) {
            case STANDARD -> new TarifStandard();
            case EXPRESS -> new TarifExpress();
            case ANCIEN_ADAPTER -> new LegacyTarifAdapter();
        };
    }

    public static PolitiqueTarifaire creer(String libelle) {
        if (libelle == null || libelle.isBlank()) {
            throw new IllegalArgumentException("Libelle tarif obligatoire");
        }
        return switch (libelle.trim()) {
            case "Standard", "STANDARD" -> creer(TypeTarif.STANDARD);
            case "Express", "EXPRESS" -> creer(TypeTarif.EXPRESS);
            case "Ancien (Adapter)", "ANCIEN_ADAPTER" -> creer(TypeTarif.ANCIEN_ADAPTER);
            default -> throw new IllegalArgumentException("Type tarif inconnu : " + libelle);
        };
    }
}
