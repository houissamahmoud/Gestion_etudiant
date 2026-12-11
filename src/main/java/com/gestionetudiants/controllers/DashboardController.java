package com.gestionetudiants.controllers;

import com.gestionetudiants.dao.NoteDAO;
import com.gestionetudiants.models.DashboardStats;
import com.gestionetudiants.models.DashboardStats.EtudiantMoyenne;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.scene.chart.BarChart;
import javafx.scene.chart.PieChart;
import javafx.scene.chart.XYChart;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.layout.VBox;

public class DashboardController {

    @FXML private Label cardMoyenne;
    @FXML private Label cardTauxReussite;
    @FXML private Label cardNbEtudiants;
    @FXML private Label cardNbModules;

    @FXML private BarChart<String, Number> barChartMoyennes;
    @FXML private PieChart pieChartRepartition;

    @FXML private TableView<EtudiantMoyenne> tableTop5;
    @FXML private TableColumn<EtudiantMoyenne, String> colTop5Nom;
    @FXML private TableColumn<EtudiantMoyenne, String> colTop5Prenom;
    @FXML private TableColumn<EtudiantMoyenne, Double> colTop5Moy;

    @FXML private TableView<EtudiantMoyenne> tableEnDifficulte;
    @FXML private TableColumn<EtudiantMoyenne, String> colDiffNom;
    @FXML private TableColumn<EtudiantMoyenne, String> colDiffPrenom;
    @FXML private TableColumn<EtudiantMoyenne, Double> colDiffMoy;

    private final NoteDAO noteDAO = new NoteDAO();

    @FXML
    public void initialize() {
        try {
            DashboardStats stats = noteDAO.getDashboardStats();
            populateStats(stats);
            populateBarChart(stats);
            populatePieChart(stats);
            populateTop5(stats);
            populateEnDifficulte(stats);
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private void populateStats(DashboardStats stats) {
        cardMoyenne.setText(String.format("%.2f / 20", stats.getMoyenneClasse()));
        cardTauxReussite.setText(String.format("%.1f %%", stats.getTauxReussite()));
        cardNbEtudiants.setText(String.valueOf(stats.getNbEtudiants()));
        cardNbModules.setText(String.valueOf(stats.getNbModules()));
    }

    private void populateBarChart(DashboardStats stats) {
        barChartMoyennes.getData().clear();
        XYChart.Series<String, Number> series = new XYChart.Series<>();
        series.setName("Moyenne générale");
        if (stats.getTop5() != null) {
            for (EtudiantMoyenne em : stats.getTop5()) {
                series.getData().add(
                    new XYChart.Data<>(em.getPrenom() + " " + em.getNom(), em.getMoyenne())
                );
            }
        }
        barChartMoyennes.getData().add(series);
    }

    private void populatePieChart(DashboardStats stats) {
        pieChartRepartition.getData().clear();
        int reussite = stats.getNbReussite();
        int echec = stats.getNbEchec();

        pieChartRepartition.getData().addAll(
            new PieChart.Data("Réussite (" + reussite + ")", reussite),
            new PieChart.Data("Échec (" + echec + ")", echec)
        );
    }

    private void populateTop5(DashboardStats stats) {
        colTop5Nom.setCellValueFactory(new PropertyValueFactory<>("nom"));
        colTop5Prenom.setCellValueFactory(new PropertyValueFactory<>("prenom"));
        colTop5Moy.setCellValueFactory(new PropertyValueFactory<>("moyenne"));
        tableTop5.setItems(FXCollections.observableArrayList(stats.getTop5()));
    }

    private void populateEnDifficulte(DashboardStats stats) {
        colDiffNom.setCellValueFactory(new PropertyValueFactory<>("nom"));
        colDiffPrenom.setCellValueFactory(new PropertyValueFactory<>("prenom"));
        colDiffMoy.setCellValueFactory(new PropertyValueFactory<>("moyenne"));
        tableEnDifficulte.setItems(FXCollections.observableArrayList(stats.getEnDifficulte()));

        // Color rows red for students in difficulty
        tableEnDifficulte.setRowFactory(tv -> new TableRow<>() {
            @Override
            protected void updateItem(EtudiantMoyenne item, boolean empty) {
                super.updateItem(item, empty);
                if (item == null || empty) {
                    setStyle("");
                } else if (item.getMoyenne() < 8) {
                    setStyle("-fx-background-color: #FFCDD2;");
                } else {
                    setStyle("-fx-background-color: #FFE0B2;");
                }
            }
        });
    }
}
