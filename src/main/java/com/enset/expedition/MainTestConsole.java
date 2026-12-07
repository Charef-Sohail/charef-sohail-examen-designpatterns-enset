package com.enset.expedition;

import com.enset.expedition.aspects.SecurityContext;
import com.enset.expedition.model.*;
import com.enset.expedition.observateurs.*;
import com.enset.expedition.tarification.*;
import com.enset.expedition.troncons.*;

import java.util.List;

public class MainTestConsole {
    public static void main(String[] args) {
        // 1. Sites de la Figure 1 : Casablanca -> Rabat (90 km) -> Kénitra (45 km)
        Site casa = new Site("CASA-01", "Casablanca", TypeSite.DEPOT);
        Site rabat = new Site("RBT-01", "Rabat", TypeSite.CENTRE_TRI);
        Site kenitra = new Site("KEN-01", "Kénitra", TypeSite.POINT_RELAIS);

        Colis colis = new Colis("COL-2026-001", 4.0); // 4 kg
        Expedition expedition = new Expedition("EXP-100", colis);

        // 2. Abonnement des observateurs (Contrainte d)
        TableauDeBord dashboard = new TableauDeBord();
        ServiceInfoClient infoClient = new ServiceInfoClient();
        expedition.abonner(dashboard);
        expedition.abonner(infoClient);

        // 3. Tronçons avec Strategy (Standard / Express), Adapter et Decorator (Contraintes a, b, e)
        Troncon t1 = new Troncon(casa, rabat, 90.0, new TarifStandard());
        ComposantTroncon t1Decore = new OptionManutentionSpeciale(new OptionSuiviRenforce(t1)); // +3 + 7 DH

        Troncon t2 = new Troncon(rabat, kenitra, 45.0, new TarifExpress());
        expedition.setItineraire(List.of(t1Decore, t2));

        System.out.printf("Coût estimé (Standard + Options + Express) : %.2f DH%n", expedition.estimerCout());

        // Remplacement dynamique de la stratégie par l'Adapter (Contrainte a & b)
        t1.setPolitiqueTarifaire(new AdaptateurAncienCalculateur(new AncienCalculateurTarif()));
        System.out.printf("Coût estimé après passage à l'AncienCalculateur (Adapter) : %.2f DH%n", expedition.estimerCout());

        // 4. Test sécurité AOP : refus avec rôle CLIENT (Contrainte g)
        SecurityContext.setRole("CLIENT");
        try {
            expedition.expedier();
        } catch (SecurityException e) {
            System.out.println("Sécurité OK -> " + e.getMessage() + " | État conservé : " + expedition.getNomEtat());
        }

        // 5. Transitions d'état valides avec rôle AGENT (Contraintes c & d)
        SecurityContext.setRole("AGENT");
        expedition.expedier();            // Préparation -> En transit
        expedition.confirmerLivraison();  // En transit -> Livrée

        // 6. Test transition interdite depuis l'état Livrée (Contrainte c)
        try {
            expedition.setItineraire(List.of(t2));
        } catch (IllegalStateException e) {
            System.out.println("Machine à états OK -> " + e.getMessage());
        }
    }
}