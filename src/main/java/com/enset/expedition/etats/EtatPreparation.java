package com.enset.expedition.etats;

import com.enset.expedition.model.Expedition;
import com.enset.expedition.troncons.ComposantTroncon;
import java.util.List;

public class EtatPreparation implements EtatExpedition {
    @Override
    public String getNomEtat() { return "Préparation"; }

    @Override
    public void modifierItineraire(Expedition expedition, List<ComposantTroncon> nouveauxTroncons) {
        expedition.appliquerItineraire(nouveauxTroncons);
    }

    @Override
    public void expedier(Expedition expedition) {
        if (!expedition.estItineraireValide()) {
            throw new IllegalStateException("Impossible d'expédier : l'itinéraire est vide ou discontinu.");
        }
        expedition.changerEtat(new EtatEnTransit());
    }

    @Override
    public void confirmerLivraison(Expedition expedition) {
        throw new IllegalStateException("Action refusée : impossible de confirmer la livraison depuis l'état Préparation.");
    }
}