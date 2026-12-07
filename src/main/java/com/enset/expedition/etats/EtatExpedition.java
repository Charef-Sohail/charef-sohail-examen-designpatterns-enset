package com.enset.expedition.etats;

import com.enset.expedition.model.Expedition;
import com.enset.expedition.troncons.ComposantTroncon;
import java.util.List;

public interface EtatExpedition {
    String getNomEtat();
    void modifierItineraire(Expedition expedition, List<ComposantTroncon> nouveauxTroncons);
    void expedier(Expedition expedition);
    void confirmerLivraison(Expedition expedition);
}