package com.enset.expedition.model;

import com.enset.expedition.aspects.RoleRequis;
import com.enset.expedition.etats.EtatExpedition;
import com.enset.expedition.etats.EtatPreparation;
import com.enset.expedition.observateurs.ObservateurExpedition;
import com.enset.expedition.troncons.ComposantTroncon;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class Expedition {
    private final String id;
    private final Colis colis;
    private final List<ComposantTroncon> troncons = new ArrayList<>();
    private final List<ObservateurExpedition> observateurs = new ArrayList<>();
    private EtatExpedition etat;

    public Expedition(String id, Colis colis) {
        if (id == null || id.isBlank() || colis == null) {
            throw new IllegalArgumentException("L'identifiant et le colis sont obligatoires.");
        }
        this.id = id;
        this.colis = colis;
        this.etat = new EtatPreparation();
    }

    public void setItineraire(List<ComposantTroncon> nouveauxTroncons) {
        etat.modifierItineraire(this, nouveauxTroncons);
    }

    public void appliquerItineraire(List<ComposantTroncon> nouveauxTroncons) {
        if (!verifierContinuite(nouveauxTroncons)) {
            throw new IllegalArgumentException("Itinéraire invalide : les tronçons doivent être non vides et continus.");
        }
        this.troncons.clear();
        this.troncons.addAll(nouveauxTroncons);
    }

    public boolean estItineraireValide() {
        return verifierContinuite(this.troncons);
    }

    private boolean verifierContinuite(List<ComposantTroncon> liste) {
        if (liste == null || liste.isEmpty()) return false;
        for (int i = 0; i < liste.size() - 1; i++) {
            Site arriveeCourante = liste.get(i).getArrivee();
            Site departSuivant = liste.get(i + 1).getDepart();
            if (!arriveeCourante.equals(departSuivant)) {
                return false;
            }
        }
        return true;
    }

    public double estimerCout() {
        if (!estItineraireValide()) {
            throw new IllegalStateException("Estimation impossible : l'itinéraire n'est pas valide.");
        }
        return troncons.stream()
                .mapToDouble(t -> t.calculerCout(colis.getPoidsKg()))
                .sum();
    }

    @RoleRequis("AGENT")
    public void expedier() {
        etat.expedier(this);
    }

    @RoleRequis("AGENT")
    public void confirmerLivraison() {
        etat.confirmerLivraison(this);
    }

    public void changerEtat(EtatExpedition nouvelEtat) {
        String ancien = this.etat.getNomEtat();
        this.etat = nouvelEtat;
        notifierObservateurs(ancien, nouvelEtat.getNomEtat());
    }

    public void abonner(ObservateurExpedition observateur) {
        if (observateur != null && !observateurs.contains(observateur)) {
            observateurs.add(observateur);
        }
    }

    public void desabonner(ObservateurExpedition observateur) {
        observateurs.remove(observateur);
    }

    private void notifierObservateurs(String ancienEtat, String nouvelEtat) {
        for (ObservateurExpedition obs : new ArrayList<>(observateurs)) {
            obs.actualiser(this, ancienEtat, nouvelEtat);
        }
    }

    public String getId() { return id; }
    public Colis getColis() { return colis; }
    public String getNomEtat() { return etat.getNomEtat(); }
    public List<ComposantTroncon> getTroncons() { return Collections.unmodifiableList(troncons); }
}