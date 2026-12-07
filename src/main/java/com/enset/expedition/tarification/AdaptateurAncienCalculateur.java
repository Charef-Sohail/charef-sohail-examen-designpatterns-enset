package com.enset.expedition.tarification;

public class AdaptateurAncienCalculateur implements PolitiqueTarifaire {
    private final AncienCalculateurTarif ancienCalculateur;

    public AdaptateurAncienCalculateur(AncienCalculateurTarif ancienCalculateur) {
        this.ancienCalculateur = ancienCalculateur;
    }

    @Override
    public double calculerCout(double poidsKg, double distanceKm) {
        int poidsGrammes = (int) Math.round(poidsKg * 1000.0);
        long centimes = ancienCalculateur.prixCentimes(poidsGrammes, distanceKm);
        return centimes / 100.0;
    }
}