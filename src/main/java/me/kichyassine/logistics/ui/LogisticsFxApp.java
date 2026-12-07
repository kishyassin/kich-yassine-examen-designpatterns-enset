package me.kichyassine.logistics.ui;

import javafx.application.Application;
import javafx.geometry.Insets;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.stage.Stage;
import me.kichyassine.logistics.adapter.LegacyTarifAdapter;
import me.kichyassine.logistics.aspect.LoggingAspect;
import me.kichyassine.logistics.decorator.OptionManutentionSpeciale;
import me.kichyassine.logistics.decorator.OptionSuiviRenforce;
import me.kichyassine.logistics.model.*;
import me.kichyassine.logistics.observer.ExpeditionObserver;
import me.kichyassine.logistics.observer.ServiceInfoClient;
import me.kichyassine.logistics.observer.TableauDeBord;
import me.kichyassine.logistics.security.Role;
import me.kichyassine.logistics.security.SecurityContext;
import me.kichyassine.logistics.strategy.PolitiqueTarifaire;
import me.kichyassine.logistics.strategy.TarifExpress;
import me.kichyassine.logistics.strategy.TarifStandard;

public class LogisticsFxApp extends Application {
    private final Site casa = new Site("CAS", "Casablanca", SiteType.DEPOT);
    private final Site rabat = new Site("RAB", "Rabat", SiteType.CENTRE_TRI);
    private final Site kenitra = new Site("KEN", "Kenitra", SiteType.POINT_RELAIS);

    private final TableauDeBord tableau = new TableauDeBord();
    private final ServiceInfoClient infoClient = new ServiceInfoClient();

    private Expedition expedition;
    private final Label etatLabel = new Label();
    private final Label coutLabel = new Label("-- DH");
    private final Label statusMessage = new Label("Pret.");
    private final ListView<String> tronconsList = new ListView<>();
    private final TextArea observersArea = new TextArea();
    private final TextArea logsArea = new TextArea();

    private int lastLoggedIndex = 0;

    @Override
    public void start(Stage stage) {
        SecurityContext.login("agent-ahmed", Role.AGENT);
        initExpedition("COL-2026", 4.0);

        ComboBox<Role> roleBox = new ComboBox<>();
        roleBox.getItems().addAll(Role.AGENT, Role.CLIENT);
        roleBox.setValue(Role.AGENT);
        TextField userField = new TextField("agent-ahmed");
        Button loginBtn = new Button("Appliquer role");
        Label sessionLabel = new Label("Session : agent-ahmed [AGENT]");
        loginBtn.setOnAction(e -> {
            Role role = roleBox.getValue();
            String user = userField.getText().isBlank() ? "user" : userField.getText().trim();
            SecurityContext.login(user, role);
            sessionLabel.setText("Session : " + user + " [" + role + "]");
            statusMessage.setText("Connecte en tant que " + role);
        });
        HBox topBar = new HBox(10, new Label("Utilisateur:"), userField, new Label("Role:"), roleBox, loginBtn, sessionLabel);
        topBar.setPadding(new Insets(10));

        TextField refField = new TextField("COL-2026");
        TextField poidsField = new TextField("4.0");
        Button newExpBtn = new Button("Nouvelle expedition");
        newExpBtn.setOnAction(e -> {
            try {
                double poids = Double.parseDouble(poidsField.getText().trim());
                initExpedition(refField.getText().trim(), poids);
                statusMessage.setText("Nouvelle expedition creee.");
            } catch (Exception ex) {
                statusMessage.setText("Erreur : " + ex.getMessage());
            }
            refreshAll();
        });
        HBox colisBar = new HBox(10, new Label("Ref colis:"), refField, new Label("Poids (kg):"), poidsField, newExpBtn);
        colisBar.setPadding(new Insets(0, 10, 10, 10));

        ComboBox<Site> departBox = new ComboBox<>();
        ComboBox<Site> arriveeBox = new ComboBox<>();
        departBox.getItems().addAll(casa, rabat, kenitra);
        arriveeBox.getItems().addAll(casa, rabat, kenitra);
        departBox.setValue(casa);
        arriveeBox.setValue(rabat);

        TextField distField = new TextField("90");
        distField.setPrefWidth(70);
        ComboBox<String> tarifBox = new ComboBox<>();
        tarifBox.getItems().addAll("Standard", "Express", "Ancien (Adapter)");
        tarifBox.setValue("Standard");

        CheckBox suiviCb = new CheckBox("Suivi (+3 DH)");
        CheckBox manutCb = new CheckBox("Manutention (+7 DH)");
        Button addTronconBtn = new Button("Ajouter troncon");
        addTronconBtn.setOnAction(e -> {
            try {
                double dist = Double.parseDouble(distField.getText().trim());
                PolitiqueTarifaire politique = switch (tarifBox.getValue()) {
                    case "Express" -> new TarifExpress();
                    case "Ancien (Adapter)" -> new LegacyTarifAdapter();
                    default -> new TarifStandard();
                };
                ITroncon troncon = new Troncon(departBox.getValue(), arriveeBox.getValue(), dist, politique);
                if (suiviCb.isSelected()) {
                    troncon = new OptionSuiviRenforce(troncon);
                }
                if (manutCb.isSelected()) {
                    troncon = new OptionManutentionSpeciale(troncon);
                }
                expedition.ajouterTroncon(troncon);
                statusMessage.setText("Troncon ajoute.");
            } catch (Exception ex) {
                statusMessage.setText("Erreur : " + ex.getMessage());
            }
            refreshAll();
        });

        HBox segmentRow = new HBox(8, departBox, new Label("->"), arriveeBox, new Label("km:"), distField, tarifBox, suiviCb, manutCb, addTronconBtn);
        segmentRow.setPadding(new Insets(0, 10, 10, 10));

        Button removeBtn = new Button("Supprimer troncon");
        removeBtn.setOnAction(e -> {
            int idx = tronconsList.getSelectionModel().getSelectedIndex();
            if (idx >= 0) {
                try {
                    expedition.supprimerTroncon(idx);
                    statusMessage.setText("Troncon supprime.");
                } catch (Exception ex) {
                    statusMessage.setText("Erreur : " + ex.getMessage());
                }
                refreshAll();
            }
        });

        Button estimerBtn = new Button("Estimer cout");
        estimerBtn.setOnAction(e -> {
            try {
                double cout = expedition.estimerCout();
                coutLabel.setText(String.format("%.2f DH", cout));
                statusMessage.setText("Cout estime.");
            } catch (Exception ex) {
                statusMessage.setText("Erreur : " + ex.getMessage());
            }
            refreshAll();
        });

        Button expedierBtn = new Button("Expedier");
        expedierBtn.setOnAction(e -> {
            try {
                expedition.expedier();
                statusMessage.setText("Expedition passee en transit.");
            } catch (Exception ex) {
                statusMessage.setText("Refus : " + ex.getMessage());
            }
            refreshAll();
        });

        Button livrerBtn = new Button("Confirmer livraison");
        livrerBtn.setOnAction(e -> {
            try {
                expedition.confirmerLivraison();
                statusMessage.setText("Livraison confirmee.");
            } catch (Exception ex) {
                statusMessage.setText("Refus : " + ex.getMessage());
            }
            refreshAll();
        });

        HBox actionsBar = new HBox(10, removeBtn, estimerBtn, expedierBtn, livrerBtn, etatLabel, coutLabel);
        actionsBar.setPadding(new Insets(8, 10, 8, 10));

        CheckBox subTableauCb = new CheckBox("Abonner TableauDeBord");
        subTableauCb.setSelected(true);
        subTableauCb.setOnAction(e -> toggleObserver(subTableauCb.isSelected(), tableau));
        CheckBox subClientCb = new CheckBox("Abonner ServiceInfoClient");
        subClientCb.setSelected(true);
        subClientCb.setOnAction(e -> toggleObserver(subClientCb.isSelected(), infoClient));
        HBox observerToggles = new HBox(12, subTableauCb, subClientCb);

        observersArea.setEditable(false);
        observersArea.setPrefHeight(130);
        logsArea.setEditable(false);
        logsArea.setPrefHeight(150);
        tronconsList.setPrefHeight(130);

        VBox root = new VBox(8,
                topBar,
                colisBar,
                segmentRow,
                tronconsList,
                actionsBar,
                statusMessage,
                observerToggles,
                new Label("Notifications Observateurs :"),
                observersArea,
                new Label("Journalisation AspectJ (LoggingAspect) :"),
                logsArea
        );
        root.setPadding(new Insets(10));

        refreshAll();
        stage.setTitle("Gestion des Expeditions de Colis - JavaFX");
        stage.setScene(new Scene(root, 980, 680));
        stage.show();
    }

    private void initExpedition(String ref, double poids) {
        expedition = new Expedition("EXP-UI", new Colis(ref, poids));
        expedition.abonner(tableau);
        expedition.abonner(infoClient);
        coutLabel.setText("-- DH");
    }

    private void toggleObserver(boolean subscribe, ExpeditionObserver observer) {
        if (subscribe) {
            expedition.abonner(observer);
        } else {
            expedition.desabonner(observer);
        }
        refreshLogs();
    }

    private void refreshAll() {
        etatLabel.setText("Etat : " + expedition.getEtat().getNomEtat());
        tronconsList.getItems().clear();
        for (ITroncon t : expedition.getTroncons()) {
            tronconsList.getItems().add(t.getDescription());
        }
        StringBuilder obs = new StringBuilder();
        for (String n : tableau.getNotifications()) {
            obs.append(n).append("\n");
        }
        for (String a : infoClient.getAlertes()) {
            obs.append(a).append("\n");
        }
        observersArea.setText(obs.toString());
        refreshLogs();
    }

    private void refreshLogs() {
        var logs = LoggingAspect.getLogs();
        while (lastLoggedIndex < logs.size()) {
            logsArea.appendText(logs.get(lastLoggedIndex++) + "\n");
        }
    }
}
