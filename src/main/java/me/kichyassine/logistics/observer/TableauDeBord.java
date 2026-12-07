package me.kichyassine.logistics.observer;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import me.kichyassine.logistics.model.Expedition;

public class TableauDeBord implements ExpeditionObserver {
    private final List<String> notifications = new ArrayList<>();

    @Override
    public void actualiser(Expedition expedition, String ancienEtat, String nouvelEtat) {
        String message = "[TableauDeBord] Expedition " + expedition.getId()
                + " (" + expedition.getColis().getReference() + ") : "
                + ancienEtat + " -> " + nouvelEtat;
        notifications.add(message);
        System.out.println(message);
    }

    public List<String> getNotifications() {
        return Collections.unmodifiableList(notifications);
    }
}
