package com.gestionetudiants.controllers;

import com.gestionetudiants.dao.EtudiantDAO;
import com.gestionetudiants.dao.NoteDAO;
import com.gestionetudiants.models.Etudiant;
import com.gestionetudiants.models.Note;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.control.cell.TextFieldTableCell;
import javafx.util.converter.DoubleStringConverter;

import java.util.List;

/**
 * NotesController - Contrôle la gestion des notes
 * Permet d'afficher, charger et sauvegarder les notes des étudiants
 * Les notes sont éditables directement dans le tableau
 */
public class NotesController {

    // Composants FXML
    @FXML
    private ComboBox<Etudiant> comboEtudiants; // Sélection d'un étudiant
    @FXML
    private Label labelMoyenne; // Affichage de la moyenne
    @FXML
    private TableView<Note> tableNotes; // Tableau des notes
    @FXML
    private TableColumn<Note, String> colModule; // Colonne Module
    @FXML
    private TableColumn<Note, Double> colCoefficient; // Colonne Coefficient
    @FXML
    private TableColumn<Note, Double> colNote; // Colonne Note (éditable)

    private final EtudiantDAO etudiantDAO = new EtudiantDAO();
    private final NoteDAO noteDAO = new NoteDAO();
    private ObservableList<Note> data = FXCollections.observableArrayList();

    @FXML
    public void initialize() {
        colModule.setCellValueFactory(new PropertyValueFactory<>("nomModule"));
        colCoefficient.setCellValueFactory(new PropertyValueFactory<>("coefficient"));
        colNote.setCellValueFactory(new PropertyValueFactory<>("valeur"));

        // Make note column editable
        tableNotes.setEditable(true);
        colNote.setCellFactory(TextFieldTableCell.forTableColumn(new DoubleStringConverter()));
        colNote.setOnEditCommit(event -> {
            Note note = event.getRowValue();
            note.setValeur(event.getNewValue());
        });

        tableNotes.setItems(data);
        labelMoyenne.setText("Moyenne : —");

        try {
            List<Etudiant> etudiants = etudiantDAO.getAllEtudiants();
            comboEtudiants.setItems(FXCollections.observableArrayList(etudiants));
        } catch (Exception e) {
            showAlert(Alert.AlertType.ERROR, "Erreur", e.getMessage());
        }
    }

    @FXML
    public void handleCharger() {
        Etudiant selected = comboEtudiants.getSelectionModel().getSelectedItem();
        if (selected == null) {
            showAlert(Alert.AlertType.WARNING, "Sélection requise", "Veuillez sélectionner un étudiant.");
            return;
        }
        try {
            List<Note> notes = noteDAO.getNotesByEtudiant(selected.getId());
            data.setAll(notes);
            double moy = noteDAO.calculerMoyenne(selected.getId());
            labelMoyenne.setText(String.format("Moyenne : %.2f / 20", moy));
        } catch (Exception e) {
            showAlert(Alert.AlertType.ERROR, "Erreur", e.getMessage());
        }
    }

    @FXML
    public void handleSauvegarder() {
        Etudiant selected = comboEtudiants.getSelectionModel().getSelectedItem();
        if (selected == null) {
            showAlert(Alert.AlertType.WARNING, "Sélection requise", "Veuillez charger un étudiant d'abord.");
            return;
        }
        try {
            for (Note note : data) {
                noteDAO.saveOrUpdateNote(selected.getId(), note.getIdModule(), note.getValeur());
            }
            double moy = noteDAO.calculerMoyenne(selected.getId());
            labelMoyenne.setText(String.format("Moyenne : %.2f / 20", moy));
            showAlert(Alert.AlertType.INFORMATION, "Succès", "Notes enregistrées avec succès.");
        } catch (Exception e) {
            showAlert(Alert.AlertType.ERROR, "Erreur", e.getMessage());
        }
    }

    private void showAlert(Alert.AlertType type, String title, String message) {
        Alert alert = new Alert(type);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }
}
