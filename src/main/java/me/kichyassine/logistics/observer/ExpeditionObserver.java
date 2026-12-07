package me.kichyassine.logistics.observer;

import me.kichyassine.logistics.model.Expedition;

public interface ExpeditionObserver {
    void actualiser(Expedition expedition, String ancienEtat, String nouvelEtat);
}
