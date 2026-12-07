package me.kichyassine.logistics.decorator;

import me.kichyassine.logistics.model.ITroncon;

public class OptionSuiviRenforce extends TronconDecorator {
    private static final double SUPPLEMENT = 3.0;

    public OptionSuiviRenforce(ITroncon troncon) {
        super(troncon);
    }

    @Override
    public double calculerCout(double poidsKg) {
        return troncon.calculerCout(poidsKg) + SUPPLEMENT;
    }

    @Override
    public String getDescription() {
        return troncon.getDescription() + " + Suivi renforce (3.0 DH)";
    }
}
