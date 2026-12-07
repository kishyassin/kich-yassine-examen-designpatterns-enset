package me.kichyassine.logistics.builder;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import me.kichyassine.logistics.decorator.OptionManutentionSpeciale;
import me.kichyassine.logistics.decorator.OptionSuiviRenforce;
import me.kichyassine.logistics.factory.TarifFactory;
import me.kichyassine.logistics.factory.TypeTarif;
import me.kichyassine.logistics.model.Colis;
import me.kichyassine.logistics.model.Expedition;
import me.kichyassine.logistics.model.ITroncon;
import me.kichyassine.logistics.model.Site;
import me.kichyassine.logistics.model.Troncon;
import me.kichyassine.logistics.observer.ExpeditionObserver;
import me.kichyassine.logistics.strategy.PolitiqueTarifaire;

public class ExpeditionBuilder {
    private final String id;
    private Colis colis;
    private final List<ITroncon> troncons = new ArrayList<>();
    private final List<ExpeditionObserver> observers = new ArrayList<>();

    public ExpeditionBuilder(String id) {
        if (id == null || id.isBlank()) {
            throw new IllegalArgumentException("Id expedition obligatoire");
        }
        this.id = id;
    }

    public ExpeditionBuilder pourColis(String reference, double poidsKg) {
        this.colis = new Colis(reference, poidsKg);
        return this;
    }

    public ExpeditionBuilder pourColis(Colis colis) {
        this.colis = Objects.requireNonNull(colis, "Colis obligatoire");
        return this;
    }

    public ExpeditionBuilder ajouterEtape(Site depart, Site arrivee, double distanceKm, TypeTarif typeTarif) {
        return ajouterEtape(depart, arrivee, distanceKm, TarifFactory.creer(typeTarif));
    }

    public ExpeditionBuilder ajouterEtape(Site depart, Site arrivee, double distanceKm, PolitiqueTarifaire politique) {
        troncons.add(new Troncon(depart, arrivee, distanceKm, politique));
        return this;
    }

    public ExpeditionBuilder avecSuiviRenforce() {
        if (troncons.isEmpty()) {
            throw new IllegalStateException("Aucun troncon a decorer");
        }
        int lastIdx = troncons.size() - 1;
        troncons.set(lastIdx, new OptionSuiviRenforce(troncons.get(lastIdx)));
        return this;
    }

    public ExpeditionBuilder avecManutentionSpeciale() {
        if (troncons.isEmpty()) {
            throw new IllegalStateException("Aucun troncon a decorer");
        }
        int lastIdx = troncons.size() - 1;
        troncons.set(lastIdx, new OptionManutentionSpeciale(troncons.get(lastIdx)));
        return this;
    }

    public ExpeditionBuilder abonner(ExpeditionObserver observer) {
        observers.add(Objects.requireNonNull(observer, "Observateur obligatoire"));
        return this;
    }

    public Expedition build() {
        if (colis == null) {
            throw new IllegalStateException("Colis obligatoire pour construire l'expedition");
        }
        Expedition expedition = new Expedition(id, colis);
        for (ExpeditionObserver observer : observers) {
            expedition.abonner(observer);
        }
        for (ITroncon troncon : troncons) {
            expedition.ajouterTroncon(troncon);
        }
        if (!expedition.estValideItineraire()) {
            throw new IllegalStateException("Itineraire invalide");
        }
        return expedition;
    }
}
