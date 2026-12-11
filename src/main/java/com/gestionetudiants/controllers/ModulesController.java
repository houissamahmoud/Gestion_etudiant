package com.gestionetudiants.controllers;

import com.gestionetudiants.dao.ModuleDAO;
import com.gestionetudiants.models.Module;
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

import java.util.Optional;

/**
 * ModulesController - Contrôle la gestion des modules/matières
 * Permet l'affichage, l'ajout, la modification et la suppression des modules
 */
public class ModulesController {

    // Composants FXML
    @FXML
    private TableView<Module> tableModules; // Tableau des modules
    @FXML
    private TableColumn<Module, Integer> colId; // Colonne ID
    @FXML
    private TableColumn<Module, String> colNomModule; // Colonne Nom
    @FXML
    private TableColumn<Module, Double> colCoefficient; // Colonne Coefficient

    private final ModuleDAO dao = new ModuleDAO();
    private ObservableList<Module> data = FXCollections.observableArrayList();

    @FXML
    public void initialize() {
        colId.setCellValueFactory(new PropertyValueFactory<>("id"));
        colNomModule.setCellValueFactory(new PropertyValueFactory<>("nomModule"));
        colCoefficient.setCellValueFactory(new PropertyValueFactory<>("coefficient"));
        tableModules.setItems(data);
        loadAll();
    }

    private void loadAll() {
        try {
            data.setAll(dao.getAllModules());
        } catch (Exception e) {
            showAlert(Alert.AlertType.ERROR, "Erreur", e.getMessage());
        }
    }

    @FXML
    public void handleAjouter() {
        Module m = showModuleDialog(null);
        if (m != null) {
            try {
                dao.addModule(m);
                loadAll();
            } catch (Exception e) {
                showAlert(Alert.AlertType.ERROR, "Erreur", e.getMessage());
            }
        }
    }

    @FXML
    public void handleModifier() {
        Module selected = tableModules.getSelectionModel().getSelectedItem();
        if (selected == null) {
            showAlert(Alert.AlertType.WARNING, "Sélection requise", "Veuillez sélectionner un module.");
            return;
        }
        Module m = showModuleDialog(selected);
        if (m != null) {
            m.setId(selected.getId());
            try {
                dao.updateModule(m);
                loadAll();
            } catch (Exception e) {
                showAlert(Alert.AlertType.ERROR, "Erreur", e.getMessage());
            }
        }
    }

    @FXML
    public void handleSupprimer() {
        Module selected = tableModules.getSelectionModel().getSelectedItem();
        if (selected == null) {
            showAlert(Alert.AlertType.WARNING, "Sélection requise", "Veuillez sélectionner un module.");
            return;
        }
        Alert confirm = new Alert(Alert.AlertType.CONFIRMATION);
        confirm.setTitle("Confirmation");
        confirm.setHeaderText("Supprimer le module « " + selected.getNomModule() + " » ?");
        confirm.setContentText("Toutes les notes associées seront supprimées.");
        Optional<ButtonType> result = confirm.showAndWait();
        if (result.isPresent() && result.get() == ButtonType.OK) {
            try {
                dao.deleteModule(selected.getId());
                loadAll();
            } catch (Exception e) {
                showAlert(Alert.AlertType.ERROR, "Erreur", e.getMessage());
            }
        }
    }

    private Module showModuleDialog(Module module) {
        Stage dialog = new Stage();
        dialog.initModality(Modality.APPLICATION_MODAL);
        dialog.setTitle(module == null ? "Ajouter un module" : "Modifier le module");
        dialog.setResizable(false);

        GridPane grid = new GridPane();
        grid.setHgap(10);
        grid.setVgap(10);
        grid.setPadding(new Insets(20));

        TextField tfNom = new TextField();
        TextField tfCoef = new TextField();

        if (module != null) {
            tfNom.setText(module.getNomModule());
            tfCoef.setText(String.valueOf(module.getCoefficient()));
        }

        grid.add(new Label("Nom du module :"), 0, 0);
        grid.add(tfNom, 1, 0);
        grid.add(new Label("Coefficient :"), 0, 1);
        grid.add(tfCoef, 1, 1);

        Button btnSave = new Button("Enregistrer");
        Button btnCancel = new Button("Annuler");
        btnSave.setStyle("-fx-background-color:#1565C0;-fx-text-fill:white;");
        HBox buttons = new HBox(10, btnSave, btnCancel);
        buttons.setPadding(new Insets(10, 0, 0, 0));
        grid.add(buttons, 0, 2, 2, 1);

        final Module[] result = { null };

        btnSave.setOnAction(e -> {
            if (tfNom.getText().trim().isEmpty() || tfCoef.getText().trim().isEmpty()) {
                showAlert(Alert.AlertType.WARNING, "Champs requis", "Veuillez remplir tous les champs.");
                return;
            }
            try {
                double coef = Double.parseDouble(tfCoef.getText().trim());
                Module m2 = new Module();
                m2.setNomModule(tfNom.getText().trim());
                m2.setCoefficient(coef);
                result[0] = m2;
                dialog.close();
            } catch (NumberFormatException ex) {
                showAlert(Alert.AlertType.WARNING, "Valeur invalide", "Le coefficient doit être un nombre.");
            }
        });
        btnCancel.setOnAction(e -> dialog.close());

        dialog.setScene(new Scene(grid));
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
