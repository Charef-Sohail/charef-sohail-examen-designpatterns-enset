package com.enset.expedition.troncons;

import com.enset.expedition.model.Site;
import com.enset.expedition.tarification.PolitiqueTarifaire;

public class Troncon implements ComposantTroncon {
    private final Site depart;
    private final Site arrivee;
    private final double distanceKm;
    private PolitiqueTarifaire politiqueTarifaire;

    public Troncon(Site depart, Site arrivee, double distanceKm, PolitiqueTarifaire politiqueTarifaire) {
        if (depart == null || arrivee == null) {
            throw new IllegalArgumentException("Les sites de départ et d'arrivée sont obligatoires.");
        }
        if (distanceKm <= 0) {
            throw new IllegalArgumentException("La distance d'un tronçon doit être strictement positive.");
        }
        if (politiqueTarifaire == null) {
            throw new IllegalArgumentException("Une politique tarifaire est obligatoire.");
        }
        this.depart = depart;
        this.arrivee = arrivee;
        this.distanceKm = distanceKm;
        this.politiqueTarifaire = politiqueTarifaire;
    }

    public void setPolitiqueTarifaire(PolitiqueTarifaire politiqueTarifaire) {
        if (politiqueTarifaire == null) {
            throw new IllegalArgumentException("La politique tarifaire ne peut pas être nulle.");
        }
        this.politiqueTarifaire = politiqueTarifaire;
    }

    @Override
    public Site getDepart() { return depart; }

    @Override
    public Site getArrivee() { return arrivee; }

    @Override
    public double getDistanceKm() { return distanceKm; }

    @Override
    public double calculerCout(double poidsKg) {
        return politiqueTarifaire.calculerCout(poidsKg, distanceKm);
    }

    @Override
    public String getDescription() {
        return depart.getNom() + " -> " + arrivee.getNom() + " (" + distanceKm + " km)";
    }
}