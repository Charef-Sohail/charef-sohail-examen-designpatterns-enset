package com.enset.expedition.etats;

import com.enset.expedition.model.Expedition;
import com.enset.expedition.troncons.ComposantTroncon;
import java.util.List;

public class EtatEnTransit implements EtatExpedition {
    @Override
    public String getNomEtat() { return "En transit"; }

    @Override
    public void modifierItineraire(Expedition expedition, List<ComposantTroncon> nouveauxTroncons) {
        throw new IllegalStateException("Action refusée : l'itinéraire ne peut plus être modifié en transit.");
    }

    @Override
    public void expedier(Expedition expedition) {
        throw new IllegalStateException("Action refusée : l'expédition est déjà en transit.");
    }

    @Override
    public void confirmerLivraison(Expedition expedition) {
        expedition.changerEtat(new EtatLivree());
    }
}