package me.kichyassine.logistics.decorator;

import me.kichyassine.logistics.model.ITroncon;

public class OptionManutentionSpeciale extends TronconDecorator {
    private static final double SUPPLEMENT = 7.0;

    public OptionManutentionSpeciale(ITroncon troncon) {
        super(troncon);
    }

    @Override
    public double calculerCout(double poidsKg) {
        return troncon.calculerCout(poidsKg) + SUPPLEMENT;
    }

    @Override
    public String getDescription() {
        return troncon.getDescription() + " + Manutention speciale (7.0 DH)";
    }
}
