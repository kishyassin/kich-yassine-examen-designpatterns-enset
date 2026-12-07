package me.kichyassine.logistics.model;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Objects;

public class Expedition {
    private final String id;
    private final Colis colis;
    private final List<ITroncon> troncons = new ArrayList<>();

    public Expedition(String id, Colis colis) {
        if (id == null || id.isBlank()) {
            throw new IllegalArgumentException("Id expedition obligatoire");
        }
        this.id = id;
        this.colis = Objects.requireNonNull(colis, "Colis obligatoire");
    }

    public String getId() {
        return id;
    }

    public Colis getColis() {
        return colis;
    }

    public List<ITroncon> getTroncons() {
        return Collections.unmodifiableList(troncons);
    }

    public void ajouterTroncon(ITroncon troncon) {
        troncons.add(Objects.requireNonNull(troncon, "Troncon obligatoire"));
    }

    public void supprimerTroncon(int index) {
        troncons.remove(index);
    }

    public boolean estValideItineraire() {
        if (troncons.isEmpty()) {
            return false;
        }
        for (int i = 0; i < troncons.size() - 1; i++) {
            if (!troncons.get(i).getArrivee().equals(troncons.get(i + 1).getDepart())) {
                return false;
            }
        }
        return true;
    }

    public double estimerCout() {
        if (!estValideItineraire()) {
            throw new IllegalStateException("Itineraire invalide");
        }
        double total = 0;
        for (ITroncon troncon : troncons) {
            total += troncon.calculerCout(colis.getPoids());
        }
        return total;
    }
}
