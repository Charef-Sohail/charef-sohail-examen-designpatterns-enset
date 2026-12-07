package com.enset.expedition.tarification;

public interface PolitiqueTarifaire {
    double calculerCout(double poidsKg, double distanceKm);
}