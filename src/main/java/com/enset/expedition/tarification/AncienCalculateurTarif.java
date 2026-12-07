package com.enset.expedition.tarification;

public class AncienCalculateurTarif {
    public long prixCentimes(int poidsGrammes, double distanceKm) {
        // Exemple de calcul hérité en centimes de DH
        return Math.round(450 + distanceKm * 7.5 + poidsGrammes * 0.14);
    }
}