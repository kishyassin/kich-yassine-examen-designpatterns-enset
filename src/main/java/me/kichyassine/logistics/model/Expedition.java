package me.kichyassine.logistics.model;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Objects;
import me.kichyassine.logistics.state.EtatExpedition;
import me.kichyassine.logistics.state.EtatPreparation;

public class Expedition {
    private final String id;
    private final Colis colis;
    private final List<ITroncon> troncons = new ArrayList<>();
    private EtatExpedition etat = new EtatPreparation();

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

    public EtatExpedition getEtat() {
        return etat;
    }

    public void setEtat(EtatExpedition etat) {
        this.etat = Objects.requireNonNull(etat, "Etat obligatoire");
    }

    public List<ITroncon> getTroncons() {
        return Collections.unmodifiableList(troncons);
    }

    public void ajouterTroncon(ITroncon troncon) {
        etat.ajouterTroncon(this, troncon);
    }

    public void supprimerTroncon(int index) {
        etat.supprimerTroncon(this, index);
    }

    public void doAjouterTroncon(ITroncon troncon) {
        troncons.add(Objects.requireNonNull(troncon, "Troncon obligatoire"));
    }

    public void doSupprimerTroncon(int index) {
        troncons.remove(index);
    }

    public void expedier() {
        etat.expedier(this);
    }

    public void confirmerLivraison() {
        etat.confirmerLivraison(this);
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
