package me.kichyassine.logistics.observer;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import me.kichyassine.logistics.model.Expedition;

public class ServiceInfoClient implements ExpeditionObserver {
    private final List<String> alertes = new ArrayList<>();

    @Override
    public void actualiser(Expedition expedition, String ancienEtat, String nouvelEtat) {
        String message = "[ServiceInfoClient] Colis " + expedition.getColis().getReference()
                + " : " + ancienEtat + " -> " + nouvelEtat;
        alertes.add(message);
        System.out.println(message);
    }

    public List<String> getAlertes() {
        return Collections.unmodifiableList(alertes);
    }
}
