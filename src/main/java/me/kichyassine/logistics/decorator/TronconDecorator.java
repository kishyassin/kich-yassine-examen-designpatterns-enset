package me.kichyassine.logistics.decorator;

import java.util.Objects;
import me.kichyassine.logistics.model.ITroncon;
import me.kichyassine.logistics.model.Site;

public abstract class TronconDecorator implements ITroncon {
    protected final ITroncon troncon;

    protected TronconDecorator(ITroncon troncon) {
        this.troncon = Objects.requireNonNull(troncon, "Troncon obligatoire");
    }

    @Override
    public Site getDepart() {
        return troncon.getDepart();
    }

    @Override
    public Site getArrivee() {
        return troncon.getArrivee();
    }

    @Override
    public double getDistance() {
        return troncon.getDistance();
    }

    @Override
    public double calculerCout(double poidsKg) {
        return troncon.calculerCout(poidsKg);
    }

    @Override
    public String getDescription() {
        return troncon.getDescription();
    }
}
