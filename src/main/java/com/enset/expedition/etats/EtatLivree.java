package com.enset.expedition.etats;

import com.enset.expedition.model.Expedition;
import com.enset.expedition.troncons.ComposantTroncon;
import java.util.List;

public class EtatLivree implements EtatExpedition {
    @Override
    public String getNomEtat() { return "Livrée"; }

    @Override
    public void modifierItineraire(Expedition expedition, List<ComposantTroncon> nouveauxTroncons) {
        throw new IllegalStateException("Action refusée : l'expédition est déjà livrée.");
    }

    @Override
    public void expedier(Expedition expedition) {
        throw new IllegalStateException("Action refusée : l'expédition est déjà livrée.");
    }

    @Override
    public void confirmerLivraison(Expedition expedition) {
        throw new IllegalStateException("Action refusée : la livraison est déjà confirmée.");
    }
}