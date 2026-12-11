package com.gestionetudiants.controllers;

import com.gestionetudiants.dao.EtudiantDAO;
import com.gestionetudiants.models.Etudiant;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.geometry.Insets;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;
import javafx.stage.Modality;
import javafx.stage.Stage;

import java.util.List;
import java.util.Optional;

/**
 * EtudiantsController - Contrôle la gestion des étudiants
 * Permet l'affichage, la recherche, l'ajout, la modification et la suppression
 */
public class EtudiantsController {

    // Composants FXML
    @FXML
    private TextField searchField; // Champ de recherche
    @FXML
    private TableView<Etudiant> tableEtudiants; // Tableau des étudiants
    @FXML
    private TableColumn<Etudiant, String> colMatricule;
    @FXML
    private TableColumn<Etudiant, String> colNom;
    @FXML
    private TableColumn<Etudiant, String> colPrenom;
    @FXML
    private TableColumn<Etudiant, String> colEmail;
    @FXML
    private TableColumn<Etudiant, String> colGroupe;

    private final EtudiantDAO dao = new EtudiantDAO();
    private ObservableList<Etudiant> data = FXCollections.observableArrayList();

    @FXML
    public void initialize() {
        colMatricule.setCellValueFactory(new PropertyValueFactory<>("matricule"));
        colNom.setCellValueFactory(new PropertyValueFactory<>("nom"));
        colPrenom.setCellValueFactory(new PropertyValueFactory<>("prenom"));
        colEmail.setCellValueFactory(new PropertyValueFactory<>("email"));
        colGroupe.setCellValueFactory(new PropertyValueFactory<>("groupe"));
        tableEtudiants.setItems(data);
        loadAll();
    }

    private void loadAll() {
        try {
            data.setAll(dao.getAllEtudiants());
        } catch (Exception e) {
            showAlert(Alert.AlertType.ERROR, "Erreur", e.getMessage());
        }
    }

    @FXML
    public void handleSearch() {
        String query = searchField.getText().trim();
        try {
            if (query.isEmpty()) {
                data.setAll(dao.getAllEtudiants());
            } else {
                data.setAll(dao.search(query));
            }
        } catch (Exception e) {
            showAlert(Alert.AlertType.ERROR, "Erreur", e.getMessage());
        }
    }

    @FXML
    public void handleAjouter() {
        Etudiant nouveau = showEtudiantDialog(null);
        if (nouveau != null) {
            try {
                dao.addEtudiant(nouveau, nouveau.getMotDePasse());
                loadAll();
            } catch (Exception e) {
                showAlert(Alert.AlertType.ERROR, "Erreur", e.getMessage());
            }
        }
    }

    @FXML
    public void handleModifier() {
        Etudiant selected = tableEtudiants.getSelectionModel().getSelectedItem();
        if (selected == null) {
            showAlert(Alert.AlertType.WARNING, "Sélection requise", "Veuillez sélectionner un étudiant.");
            return;
        }
        Etudiant modifie = showEtudiantDialog(selected);
        if (modifie != null) {
            modifie.setId(selected.getId());
            try {
                dao.updateEtudiant(modifie);
                loadAll();
            } catch (Exception e) {
                showAlert(Alert.AlertType.ERROR, "Erreur", e.getMessage());
            }
        }
    }

    @FXML
    public void handleSupprimer() {
        Etudiant selected = tableEtudiants.getSelectionModel().getSelectedItem();
        if (selected == null) {
            showAlert(Alert.AlertType.WARNING, "Sélection requise", "Veuillez sélectionner un étudiant.");
            return;
        }
        Alert confirm = new Alert(Alert.AlertType.CONFIRMATION);
        confirm.setTitle("Confirmation");
        confirm.setHeaderText("Supprimer l'étudiant " + selected.getPrenom() + " " + selected.getNom() + " ?");
        confirm.setContentText("Cette action est irréversible.");
        Optional<ButtonType> result = confirm.showAndWait();
        if (result.isPresent() && result.get() == ButtonType.OK) {
            try {
                dao.deleteEtudiant(selected.getId());
                loadAll();
            } catch (Exception e) {
                showAlert(Alert.AlertType.ERROR, "Erreur", e.getMessage());
            }
        }
    }

    /**
     * Opens a modal dialog for add (etudiant == null) or edit (etudiant != null).
     * Returns the filled Etudiant object or null if cancelled.
     */
    private Etudiant showEtudiantDialog(Etudiant etudiant) {
        Stage dialog = new Stage();
        dialog.initModality(Modality.APPLICATION_MODAL);
        dialog.setTitle(etudiant == null ? "Ajouter un étudiant" : "Modifier l'étudiant");
        dialog.setResizable(false);

        GridPane grid = new GridPane();
        grid.setHgap(10);
        grid.setVgap(10);
        grid.setPadding(new Insets(20));

        TextField tfNom = new TextField();
        TextField tfPrenom = new TextField();
        TextField tfEmail = new TextField();
        TextField tfMat = new TextField();
        TextField tfGroupe = new TextField();
        PasswordField pfPass = new PasswordField();

        if (etudiant != null) {
            tfNom.setText(etudiant.getNom());
            tfPrenom.setText(etudiant.getPrenom());
            tfEmail.setText(etudiant.getEmail());
            tfMat.setText(etudiant.getMatricule());
            tfGroupe.setText(etudiant.getGroupe());
            pfPass.setPromptText("(laisser vide = inchangé)");
        }

        grid.add(new Label("Nom :"), 0, 0);
        grid.add(tfNom, 1, 0);
        grid.add(new Label("Prénom :"), 0, 1);
        grid.add(tfPrenom, 1, 1);
        grid.add(new Label("Email :"), 0, 2);
        grid.add(tfEmail, 1, 2);
        grid.add(new Label("Matricule :"), 0, 3);
        grid.add(tfMat, 1, 3);
        grid.add(new Label("Groupe :"), 0, 4);
        grid.add(tfGroupe, 1, 4);
        grid.add(new Label("Mot de passe :"), 0, 5);
        grid.add(pfPass, 1, 5);

        Button btnSave = new Button("Enregistrer");
        Button btnCancel = new Button("Annuler");
        btnSave.setStyle("-fx-background-color:#1565C0;-fx-text-fill:white;");
        HBox buttons = new HBox(10, btnSave, btnCancel);
        buttons.setPadding(new Insets(10, 0, 0, 0));
        grid.add(buttons, 0, 6, 2, 1);

        final Etudiant[] result = { null };

        btnSave.setOnAction(e -> {
            if (tfNom.getText().trim().isEmpty() || tfPrenom.getText().trim().isEmpty()
                    || tfEmail.getText().trim().isEmpty() || tfMat.getText().trim().isEmpty()) {
                showAlert(Alert.AlertType.WARNING, "Champs requis", "Veuillez remplir tous les champs obligatoires.");
                return;
            }
            Etudiant et = new Etudiant();
            et.setNom(tfNom.getText().trim());
            et.setPrenom(tfPrenom.getText().trim());
            et.setEmail(tfEmail.getText().trim());
            et.setMatricule(tfMat.getText().trim());
            et.setGroupe(tfGroupe.getText().trim().isEmpty() ? "G1" : tfGroupe.getText().trim());
            String mdp = pfPass.getText().trim();
            et.setMotDePasse(mdp.isEmpty() ? (etudiant != null ? etudiant.getMotDePasse() : "pass123") : mdp);
            result[0] = et;
            dialog.close();
        });

        btnCancel.setOnAction(e -> dialog.close());

        Scene scene = new Scene(grid);
        dialog.setScene(scene);
        dialog.showAndWait();
        return result[0];
    }

    private void showAlert(Alert.AlertType type, String title, String message) {
        Alert alert = new Alert(type);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }
}
