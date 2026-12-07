package com.enset.expedition.troncons;

public class OptionManutentionSpeciale extends OptionTronconDecorator {
    private static final double SURCOUT = 7.0;

    public OptionManutentionSpeciale(ComposantTroncon composant) {
        super(composant);
    }

    @Override
    public double calculerCout(double poidsKg) {
        return composant.calculerCout(poidsKg) + SURCOUT;
    }

    @Override
    public String getDescription() {
        return composant.getDescription() + " + Manutention spéciale (+7 DH)";
    }
}