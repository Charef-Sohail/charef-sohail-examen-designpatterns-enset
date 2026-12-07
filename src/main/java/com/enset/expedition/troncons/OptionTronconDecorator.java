package com.enset.expedition.troncons;

import com.enset.expedition.model.Site;

public abstract class OptionTronconDecorator implements ComposantTroncon {
    protected final ComposantTroncon composant;

    protected OptionTronconDecorator(ComposantTroncon composant) {
        if (composant == null) {
            throw new IllegalArgumentException("Le composant tronçon décoré ne peut pas être nul.");
        }
        this.composant = composant;
    }

    @Override
    public Site getDepart() { return composant.getDepart(); }

    @Override
    public Site getArrivee() { return composant.getArrivee(); }

    @Override
    public double getDistanceKm() { return composant.getDistanceKm(); }
}