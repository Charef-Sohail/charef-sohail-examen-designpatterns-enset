package com.enset.expedition.observateurs;

import com.enset.expedition.model.Expedition;

public class ServiceInfoClient implements ObservateurExpedition {
    @Override
    public void actualiser(Expedition expedition, String ancienEtat, String nouvelEtat) {
        System.out.printf("[ServiceInfoClient] Notification client envoyée pour le colis %s : nouveau statut '%s'%n",
                expedition.getColis().getReference(), nouvelEtat);
    }
}