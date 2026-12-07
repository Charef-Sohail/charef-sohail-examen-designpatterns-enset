package com.enset.expedition.observateurs;

import com.enset.expedition.model.Expedition;

public class TableauDeBord implements ObservateurExpedition {
    @Override
    public void actualiser(Expedition expedition, String ancienEtat, String nouvelEtat) {
        System.out.printf("[TableauDeBord] Expédition %s (colis %s) : %s -> %s%n",
                expedition.getId(), expedition.getColis().getReference(), ancienEtat, nouvelEtat);
    }
}