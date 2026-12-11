package com.gestionetudiants.controllers;

import com.gestionetudiants.MainApp;
import com.gestionetudiants.utils.SessionManager;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Node;
import javafx.scene.layout.AnchorPane;
import javafx.scene.control.Label;

/**
 * AdminController - Contrôleur principal de l'interface administrateur
 * Gère la navigation entre les différentes fonctionnalités :
 * - Tableau de bord (Dashboard)
 * - Gestion des étudiants
 * - Gestion des modules
 * - Gestion des notes
 */
public class AdminController {

    @FXML
    private Label welcomeLabel; // Affiche le message de bienvenue
    @FXML
    private AnchorPane contentArea; // Zone de contenu dynamique

    @FXML
    public void initialize() {
        // Afficher le bienvenue avec le nom de l'admin
        welcomeLabel.setText("Bienvenue, " + SessionManager.getInstance().getNomComplet());
        // Charger par défaut le tableau de bord
        showDashboard();
    }

    /** showDashboard() - Affiche le tableau de bord statistique */
    @FXML
    public void showDashboard() {
        loadView("/com/gestionetudiants/fxml/Dashboard.fxml");
    }

    @FXML
    public void showEtudiants() {
        loadView("/com/gestionetudiants/fxml/Etudiants.fxml");
    }

    @FXML
    public void showModules() {
        loadView("/com/gestionetudiants/fxml/Modules.fxml");
    }

    @FXML
    public void showNotes() {
        loadView("/com/gestionetudiants/fxml/Notes.fxml");
    }

    @FXML
    public void handleLogout() {
        SessionManager.getInstance().clearSession();
        try {
            MainApp.showLogin();
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private void loadView(String fxmlPath) {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource(fxmlPath));
            Node view = loader.load();
            AnchorPane.setTopAnchor(view, 0.0);
            AnchorPane.setBottomAnchor(view, 0.0);
            AnchorPane.setLeftAnchor(view, 0.0);
            AnchorPane.setRightAnchor(view, 0.0);
            contentArea.getChildren().setAll(view);
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}
