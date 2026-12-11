package com.gestionetudiants.controllers;

import com.gestionetudiants.MainApp;
import com.gestionetudiants.dao.NoteDAO;
import com.gestionetudiants.models.Note;
import com.gestionetudiants.utils.SessionManager;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.application.Platform;
import javafx.scene.layout.Region;

import java.util.List;

/**
 * StudentController - Contrôle l'espace personnel de l'étudiant
 * Affiche les notes et la moyenne de l'étudiant connecté
 * Permet de consulter des conseils d'orientation via l'IA Gemini
 */
public class StudentController {

    // Composants FXML
    @FXML
    private Label labelBienvenue; // Message de bienvenue
    @FXML
    private Label labelInfos; // Informations de l'étudiant (matricule, groupe)
    @FXML
    private TableView<Note> tableNotes; // Tableau des notes
    @FXML
    private TableColumn<Note, String> colModule; // Colonne Module
    @FXML
    private TableColumn<Note, Double> colCoefficient; // Colonne Coefficient
    @FXML
    private TableColumn<Note, Double> colNote; // Colonne Note
    @FXML
    private Label labelMoyenne; // Affichage de la moyenne

    private final NoteDAO noteDAO = new NoteDAO();

    /**
     * initialize() - Initialise l'interface de l'étudiant
     * Charge et affiche les notes et la moyenne de l'étudiant connecté
     */
    @FXML
    public void initialize() {
        SessionManager session = SessionManager.getInstance();
        labelBienvenue.setText("Bonjour, " + session.getNomComplet());
        labelInfos.setText("Matricule : " + session.getMatricule()
                + "   |   Groupe : " + session.getGroupe());

        colModule.setCellValueFactory(new PropertyValueFactory<>("nomModule"));
        colCoefficient.setCellValueFactory(new PropertyValueFactory<>("coefficient"));
        colNote.setCellValueFactory(new PropertyValueFactory<>("valeur"));

        try {
            List<Note> notes = noteDAO.getNotesByEtudiant(session.getUserId());
            tableNotes.setItems(FXCollections.observableArrayList(notes));

            double moy = noteDAO.calculerMoyenne(session.getUserId());
            labelMoyenne.setText(String.format("%.2f / 20", moy));

            if (moy >= 10.0) {
                labelMoyenne.setStyle("-fx-text-fill: #2E7D32; -fx-font-size: 22px; -fx-font-weight: bold;");
            } else {
                labelMoyenne.setStyle("-fx-text-fill: #C62828; -fx-font-size: 22px; -fx-font-weight: bold;");
            }
        } catch (Exception e) {
            labelMoyenne.setText("Erreur");
            e.printStackTrace();
        }
    }

    /**
     * handleLogout() - Gère la déconnexion de l'étudiant
     * Efface la session et retourne à l'écran de connexion
     */
    @FXML
    public void handleLogout() {
        SessionManager.getInstance().clearSession();
        try {
            MainApp.showLogin();
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    /**
     * handleConseillerOrientation() - Génère et affiche des conseils d'orientation
     * Utilise l'IA Gemini pour analyser les notes et proposer des filières
     * Effectue l'appel API en arrière-plan pour ne pas bloquer l'interface
     */
    @FXML
    public void handleConseillerOrientation() {
        SessionManager session = SessionManager.getInstance();
        List<Note> notes = tableNotes.getItems();

        if (notes.isEmpty()) {
            Alert alert = new Alert(Alert.AlertType.WARNING);
            alert.setTitle("Aucune Note");
            alert.setHeaderText(null);
            alert.setContentText("Vous n'avez aucune note pour générer des conseils.");
            alert.showAndWait();
            return;
        }

        StringBuilder gradesSummary = new StringBuilder();
        for (Note n : notes) {
            gradesSummary.append(n.getNomModule()).append(": ").append(n.getValeur()).append("/20, ");
        }

        // Afficher une alerte de chargement
        Alert loadingAlert = new Alert(Alert.AlertType.INFORMATION);
        loadingAlert.setTitle("Conseiller d'Orientation");
        loadingAlert.setHeaderText("Analyse en cours...");
        loadingAlert.setContentText("Veuillez patienter pendant que l'IA analyse vos résultats...");
        loadingAlert.show();

        // Appel API en arrière-plan pour ne pas bloquer l'interface
        new Thread(() -> {
            try {
                String advice = com.gestionetudiants.utils.GeminiService.getOrientationAdvice(
                        session.getNomComplet(),
                        gradesSummary.toString());

                Platform.runLater(() -> {
                    loadingAlert.close();
                    Alert resultAlert = new Alert(Alert.AlertType.INFORMATION);
                    resultAlert.setTitle("Conseils d'Orientation (IA)");
                    resultAlert.setHeaderText("Recommandations pour " + session.getNomComplet());
                    // Permettre un texte plus long en ajustant la fenêtre
                    resultAlert.getDialogPane().setMinWidth(500);
                    resultAlert.getDialogPane().setMinHeight(Region.USE_PREF_SIZE);

                    // Utiliser un TextArea pour rendre le texte sélectionnable et scrollable
                    TextArea area = new TextArea(advice);
                    area.setWrapText(true);
                    area.setEditable(false);
                    resultAlert.getDialogPane().setContent(area);

                    resultAlert.showAndWait();
                });
            } catch (Exception e) {
                Platform.runLater(() -> {
                    loadingAlert.close();
                    Alert errorAlert = new Alert(Alert.AlertType.ERROR);
                    errorAlert.setTitle("Erreur");
                    errorAlert.setHeaderText("Erreur lors de la génération");
                    errorAlert.setContentText(e.getMessage());
                    errorAlert.showAndWait();
                });
            }
        }).start();
    }
}
