package me.kichyassine.logistics.model;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Objects;
import me.kichyassine.logistics.memento.ExpeditionMemento;
import me.kichyassine.logistics.observer.ExpeditionObserver;
import me.kichyassine.logistics.security.Role;
import me.kichyassine.logistics.security.SecuredBy;
import me.kichyassine.logistics.state.EtatExpedition;
import me.kichyassine.logistics.state.EtatPreparation;
import me.kichyassine.logistics.validation.ValidateurItineraire;

public class Expedition {
    private final String id;
    private final Colis colis;
    private final List<ITroncon> troncons = new ArrayList<>();
    private final List<ExpeditionObserver> observers = new ArrayList<>();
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

    public void setEtat(EtatExpedition nouvelEtat) {
        String ancienEtat = this.etat.getNomEtat();
        this.etat = Objects.requireNonNull(nouvelEtat, "Etat obligatoire");
        notifierObservateurs(ancienEtat, this.etat.getNomEtat());
    }

    public void abonner(ExpeditionObserver observer) {
        Objects.requireNonNull(observer, "Observateur obligatoire");
        if (!observers.contains(observer)) {
            observers.add(observer);
        }
    }

    public void desabonner(ExpeditionObserver observer) {
        observers.remove(observer);
    }

    public void notifierObservateurs(String ancienEtat, String nouvelEtat) {
        for (ExpeditionObserver observer : new ArrayList<>(observers)) {
            observer.actualiser(this, ancienEtat, nouvelEtat);
        }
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

    @SecuredBy(roles = {Role.AGENT})
    public void expedier() {
        etat.expedier(this);
    }

    @SecuredBy(roles = {Role.AGENT})
    public void confirmerLivraison() {
        etat.confirmerLivraison(this);
    }

    public boolean estValideItineraire() {
        return ValidateurItineraire.chaineStandard().valider(this);
    }

    public boolean estValideSelon(ValidateurItineraire validateur) {
        Objects.requireNonNull(validateur, "Validateur obligatoire");
        return validateur.valider(this);
    }

    public ExpeditionMemento sauvegarderItineraire() {
        if (!(etat instanceof EtatPreparation)) {
            throw new IllegalStateException("Sauvegarde interdite dans l'etat : " + etat.getNomEtat());
        }
        return new ExpeditionMemento(troncons);
    }

    public void restaurerItineraire(ExpeditionMemento memento) {
        Objects.requireNonNull(memento, "Memento obligatoire");
        if (!(etat instanceof EtatPreparation)) {
            throw new IllegalStateException("Restauration interdite dans l'etat : " + etat.getNomEtat());
        }
        troncons.clear();
        troncons.addAll(memento.getTroncons());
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
