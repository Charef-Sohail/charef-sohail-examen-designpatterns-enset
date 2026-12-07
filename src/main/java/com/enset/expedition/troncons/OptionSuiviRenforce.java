package com.enset.expedition.troncons;

public class OptionSuiviRenforce extends OptionTronconDecorator {
    private static final double SURCOUT = 3.0;

    public OptionSuiviRenforce(ComposantTroncon composant) {
        super(composant);
    }

    @Override
    public double calculerCout(double poidsKg) {
        return composant.calculerCout(poidsKg) + SURCOUT;
    }

    @Override
    public String getDescription() {
        return composant.getDescription() + " + Suivi renforcé (+3 DH)";
    }
}