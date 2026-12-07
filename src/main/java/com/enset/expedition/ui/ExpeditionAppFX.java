package com.enset.expedition.ui;

import com.enset.expedition.aspects.SecurityContext;
import com.enset.expedition.model.*;
import com.enset.expedition.observateurs.ObservateurExpedition;
import com.enset.expedition.tarification.*;
import com.enset.expedition.troncons.*;
import javafx.application.Application;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.stage.Stage;

import java.util.ArrayList;
import java.util.List;

public class ExpeditionAppFX extends Application implements ObservateurExpedition {

    private Expedition expeditionCourante;
    private final List<ComposantTroncon> tronconsEnCours = new ArrayList<>();

    // Composants UI
    private TextField txtRefColis;
    private TextField txtPoidsKg;
    private ComboBox<Site> cbDepart;
    private ComboBox<Site> cbArrivee;
    private TextField txtDistance;
    private ComboBox<String> cbTarif;
    private CheckBox chkSuiviRenforce;
    private CheckBox chkManutention;
    private ComboBox<String> cbRole;

    private ListView<String> listItineraire;
    private ListView<String> listNotifications;
    private Label lblEtat;
    private Label lblCoutTotal;

    @Override
    public void start(Stage primaryStage) {
        // Sites prédéfinis (Figure 1 + réseau national)
        List<Site> sites = List.of(
                new Site("CASA-01", "Casablanca", TypeSite.DEPOT),
                new Site("RBT-01", "Rabat", TypeSite.CENTRE_TRI),
                new Site("KEN-01", "Kénitra", TypeSite.POINT_RELAIS),
                new Site("TNG-01", "Tanger Med", TypeSite.DEPOT),
                new Site("FES-01", "Fès", TypeSite.CENTRE_TRI)
        );

        // --- BANDEAU SUPÉRIEUR : Rôle actif & État ---
        cbRole = new ComboBox<>();
        cbRole.getItems().addAll("CLIENT", "AGENT");
        cbRole.setValue("AGENT");
        SecurityContext.setRole("AGENT");
        cbRole.setOnAction(e -> SecurityContext.setRole(cbRole.getValue()));

        lblEtat = new Label("État : Non initialisée");
        lblEtat.setStyle("-fx-font-weight: bold; -fx-font-size: 14px; -fx-text-fill: #1e40af;");

        lblCoutTotal = new Label("Coût estimé : 0.00 DH");
        lblCoutTotal.setStyle("-fx-font-weight: bold; -fx-font-size: 14px; -fx-text-fill: #047857;");

        HBox topBar = new HBox(20, new Label("Rôle actif (AOP) :"), cbRole, lblEtat, lblCoutTotal);
        topBar.setAlignment(Pos.CENTER_LEFT);
        topBar.setPadding(new Insets(12));
        topBar.setStyle("-fx-background-color: #f1f5f9; -fx-border-color: #cbd5e1;");

        // --- PANNEAU GAUCHE : Création Colis & Ajout de Tronçons ---
        txtRefColis = new TextField("COL-2026-FX");
        txtPoidsKg = new TextField("4.0");
        Button btnCreerExp = new Button("1. Initialiser l'Expédition");
        btnCreerExp.setMaxWidth(Double.MAX_VALUE);
        btnCreerExp.setOnAction(e -> initialiserExpedition());

        cbDepart = new ComboBox<>();
        cbDepart.getItems().addAll(sites);
        cbDepart.setValue(sites.get(0));

        cbArrivee = new ComboBox<>();
        cbArrivee.getItems().addAll(sites);
        cbArrivee.setValue(sites.get(1));

        txtDistance = new TextField("90");

        cbTarif = new ComboBox<>();
        cbTarif.getItems().addAll("Standard", "Express", "Ancien Calculateur (Adapter)");
        cbTarif.setValue("Standard");

        chkSuiviRenforce = new CheckBox("Suivi renforcé (+3 DH)");
        chkManutention = new CheckBox("Manutention spéciale (+7 DH)");

        Button btnAjouterTroncon = new Button("2. Ajouter le Tronçon à l'Itinéraire");
        btnAjouterTroncon.setMaxWidth(Double.MAX_VALUE);
        btnAjouterTroncon.setOnAction(e -> ajouterTroncon());

        VBox leftPane = new VBox(8,
                new Label("Colis"),
                new Label("Référence :"), txtRefColis,
                new Label("Poids (kg) :"), txtPoidsKg,
                btnCreerExp,
                new Separator(),
                new Label("Nouveau Tronçon"),
                new Label("Site départ :"), cbDepart,
                new Label("Site arrivée :"), cbArrivee,
                new Label("Distance (km) :"), txtDistance,
                new Label("Politique tarifaire :"), cbTarif,
                chkSuiviRenforce,
                chkManutention,
                btnAjouterTroncon
        );
        leftPane.setPadding(new Insets(12));
        leftPane.setPrefWidth(300);
        leftPane.setStyle("-fx-border-color: #e2e8f0;");

        // --- PANNEAU CENTRAL : Itinéraire, Actions d'état & Notifications Observer ---
        listItineraire = new ListView<>();
        listItineraire.setPrefHeight(180);

        Button btnExpedier = new Button("Expédier (Préparation -> En transit)");
        btnExpedier.setStyle("-fx-background-color: #2563eb; -fx-text-fill: white; -fx-font-weight: bold;");
        btnExpedier.setOnAction(e -> executerTransition(() -> expeditionCourante.expedier()));

        Button btnLivrer = new Button("Confirmer Livraison (En transit -> Livrée)");
        btnLivrer.setStyle("-fx-background-color: #059669; -fx-text-fill: white; -fx-font-weight: bold;");
        btnLivrer.setOnAction(e -> executerTransition(() -> expeditionCourante.confirmerLivraison()));

        HBox actionBar = new HBox(12, btnExpedier, btnLivrer);

        listNotifications = new ListView<>();
        listNotifications.setPrefHeight(180);

        VBox centerPane = new VBox(10,
                new Label("Itinéraire ordonné (Tronçons & Options Decorator) :"),
                listItineraire,
                actionBar,
                new Label("Journal des notifications en temps réel (Pattern Observer) :"),
                listNotifications
        );
        centerPane.setPadding(new Insets(12));
        HBox.setHgrow(centerPane, Priority.ALWAYS);

        // --- ASSEMBLAGE GLOBAL ---
        BorderPane root = new BorderPane();
        root.setTop(topBar);
        root.setLeft(leftPane);
        root.setCenter(centerPane);

        initialiserExpedition();

        primaryStage.setTitle("ENSET Logistique - Gestion des Expéditions (Design Patterns & AOP)");
        primaryStage.setScene(new Scene(root, 920, 560));
        primaryStage.show();
    }

    private void initialiserExpedition() {
        try {
            double poids = Double.parseDouble(txtPoidsKg.getText().trim());
            Colis colis = new Colis(txtRefColis.getText().trim(), poids);
            expeditionCourante = new Expedition("EXP-" + System.currentTimeMillis() % 10000, colis);
            expeditionCourante.abonner(this); // Abonnement de l'interface graphique comme Observateur
            tronconsEnCours.clear();
            listItineraire.getItems().clear();
            listNotifications.getItems().add("Expédition " + expeditionCourante.getId() + " créée en état : " + expeditionCourante.getNomEtat());
            rafraichirAffichage();
        } catch (Exception ex) {
            afficherErreur("Erreur de création", ex.getMessage());
        }
    }

    private void ajouterTroncon() {
        try {
            double distance = Double.parseDouble(txtDistance.getText().trim());
            PolitiqueTarifaire politique = switch (cbTarif.getValue()) {
                case "Express" -> new TarifExpress();
                case "Ancien Calculateur (Adapter)" -> new AdaptateurAncienCalculateur(new AncienCalculateurTarif());
                default -> new TarifStandard();
            };

            ComposantTroncon troncon = new Troncon(cbDepart.getValue(), cbArrivee.getValue(), distance, politique);
            if (chkSuiviRenforce.isSelected()) {
                troncon = new OptionSuiviRenforce(troncon);
            }
            if (chkManutention.isSelected()) {
                troncon = new OptionManutentionSpeciale(troncon);
            }

            List<ComposantTroncon> candidat = new ArrayList<>(tronconsEnCours);
            candidat.add(troncon);
            expeditionCourante.setItineraire(candidat); // Valide l'état Préparation + continuité des sites

            tronconsEnCours.add(troncon);
            listItineraire.getItems().add(String.format("%s [%s] -> %.2f DH",
                    troncon.getDescription(), cbTarif.getValue(),
                    troncon.calculerCout(expeditionCourante.getColis().getPoidsKg())));

            // Pré-remplir le départ suivant avec l'arrivée actuelle
            cbDepart.setValue(cbArrivee.getValue());
            rafraichirAffichage();
        } catch (Exception ex) {
            afficherErreur("Ajout de tronçon refusé", ex.getMessage());
        }
    }

    private void executerTransition(Runnable action) {
        try {
            action.run();
            rafraichirAffichage();
        } catch (Exception ex) {
            afficherErreur("Opération refusée", ex.getMessage());
            rafraichirAffichage();
        }
    }

    private void rafraichirAffichage() {
        lblEtat.setText("État : " + expeditionCourante.getNomEtat());
        if (expeditionCourante.estItineraireValide()) {
            lblCoutTotal.setText(String.format("Coût estimé : %.2f DH", expeditionCourante.estimerCout()));
        } else {
            lblCoutTotal.setText("Coût estimé : Itinéraire incomplet");
        }
    }

    @Override
    public void actualiser(Expedition expedition, String ancienEtat, String nouvelEtat) {
        listNotifications.getItems().add(String.format("[Observer] Expédition %s : %s -> %s",
                expedition.getId(), ancienEtat, nouvelEtat));
    }

    private void afficherErreur(String titre, String message) {
        Alert alert = new Alert(Alert.AlertType.ERROR);
        alert.setTitle(titre);
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }

    public static void main(String[] args) {
        launch(args);
    }
}