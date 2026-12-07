package com.enset.expedition;

import com.enset.expedition.aspects.SecurityContext;
import com.enset.expedition.model.*;
import com.enset.expedition.observateurs.*;
import com.enset.expedition.patterns.ExpeditionBuilder;
import com.enset.expedition.tarification.*;

public class MainTestAvance {
    public static void main(String[] args) {
        Site tanger = new Site("TNG-01", "Tanger Med", TypeSite.DEPOT);
        Site fes = new Site("FES-01", "Fès", TypeSite.CENTRE_TRI);
        Site marrakech = new Site("RAK-01", "Marrakech", TypeSite.POINT_RELAIS);

        TableauDeBord dashboard = new TableauDeBord();
        ServiceInfoClient infoClient = new ServiceInfoClient();

        // 1. Test d'un itinéraire discontinu via ExpeditionBuilder (Tanger -> Fès, puis Marrakech -> Tanger)
        try {
            new ExpeditionBuilder()
                    .id("EXP-ERR")
                    .colis("COL-999", 2.5)
                    .ajouterEtape(tanger, fes, 300.0, new TarifStandard(), false, false)
                    .ajouterEtape(marrakech, tanger, 580.0, new TarifExpress(), false, false)
                    .build();
        } catch (IllegalArgumentException e) {
            System.out.println("Validation continuité OK -> " + e.getMessage());
        }

        // 2. Construction fluide valide avec ExpeditionBuilder (Tanger -> Fès -> Marrakech)
        Expedition expedition = new ExpeditionBuilder()
                .id("EXP-2026-B")
                .colis("COL-777", 6.2)
                .ajouterEtape(tanger, fes, 300.0, new TarifStandard(), true, false) // +3 DH
                .ajouterEtape(fes, marrakech, 530.0, new AdaptateurAncienCalculateur(new AncienCalculateurTarif()), true, true) // +10 DH
                .abonner(dashboard)
                .abonner(infoClient)
                .build();

        System.out.printf("Coût total estimé (EXP-2026-B) : %.2f DH%n", expedition.estimerCout());

        // 3. Test de transition interdite : confirmer la livraison alors que l'état est 'Préparation'
        SecurityContext.setRole("AGENT");
        try {
            expedition.confirmerLivraison();
        } catch (IllegalStateException e) {
            System.out.println("Transition interdite OK -> " + e.getMessage());
        }

        // 4. Expédition valide (notifie dashboard + infoClient)
        expedition.expedier();

        // 5. Désabonnement de ServiceInfoClient avant la confirmation de livraison (Contrainte d)
        expedition.desabonner(infoClient);
        System.out.println("ServiceInfoClient désabonné. Confirmation de livraison :");
        expedition.confirmerLivraison(); // Seul TableauDeBord reçoit la notification
    }
}