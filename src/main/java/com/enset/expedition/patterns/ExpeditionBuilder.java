package com.enset.expedition.patterns;

import com.enset.expedition.model.Colis;
import com.enset.expedition.model.Expedition;
import com.enset.expedition.model.Site;
import com.enset.expedition.observateurs.ObservateurExpedition;
import com.enset.expedition.tarification.PolitiqueTarifaire;
import com.enset.expedition.troncons.ComposantTroncon;
import com.enset.expedition.troncons.OptionManutentionSpeciale;
import com.enset.expedition.troncons.OptionSuiviRenforce;
import com.enset.expedition.troncons.Troncon;

import java.util.ArrayList;
import java.util.List;

public class ExpeditionBuilder {
    private String id;
    private Colis colis;
    private final List<ComposantTroncon> troncons = new ArrayList<>();
    private final List<ObservateurExpedition> observateurs = new ArrayList<>();

    public ExpeditionBuilder id(String id) {
        this.id = id;
        return this;
    }

    public ExpeditionBuilder colis(String reference, double poidsKg) {
        this.colis = new Colis(reference, poidsKg);
        return this;
    }

    public ExpeditionBuilder ajouterEtape(Site depart, Site arrivee, double distanceKm,
                                          PolitiqueTarifaire politique,
                                          boolean suiviRenforce, boolean manutentionSpeciale) {
        ComposantTroncon troncon = new Troncon(depart, arrivee, distanceKm, politique);
        if (suiviRenforce) {
            troncon = new OptionSuiviRenforce(troncon);
        }
        if (manutentionSpeciale) {
            troncon = new OptionManutentionSpeciale(troncon);
        }
        this.troncons.add(troncon);
        return this;
    }

    public ExpeditionBuilder abonner(ObservateurExpedition observateur) {
        this.observateurs.add(observateur);
        return this;
    }

    public Expedition build() {
        Expedition expedition = new Expedition(id, colis);
        observateurs.forEach(expedition::abonner);
        expedition.setItineraire(troncons);
        return expedition;
    }
}