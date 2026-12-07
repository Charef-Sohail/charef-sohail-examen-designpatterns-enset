package com.enset.expedition.troncons;

import com.enset.expedition.model.Site;

public interface ComposantTroncon {
    Site getDepart();
    Site getArrivee();
    double getDistanceKm();
    double calculerCout(double poidsKg);
    String getDescription();
}