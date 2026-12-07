package me.kichyassine.logistics.memento;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import me.kichyassine.logistics.model.ITroncon;

public final class ExpeditionMemento {
    private final List<ITroncon> troncons;

    public ExpeditionMemento(List<ITroncon> troncons) {
        this.troncons = Collections.unmodifiableList(new ArrayList<>(troncons));
    }

    public List<ITroncon> getTroncons() {
        return troncons;
    }
}
