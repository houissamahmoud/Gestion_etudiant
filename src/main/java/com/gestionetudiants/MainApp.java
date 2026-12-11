package com.gestionetudiants;

import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.stage.Stage;

/**
 * MainApp - Point d'entrée principal de l'application JavaFX
 * Gère l'affichage des différentes scènes :
 * - Écran de connexion (Login)
 * - Espace administrateur (Admin)
 * - Espace étudiant (Student)
 */
public class MainApp extends Application {

    /** Stage principal de l'application */
    private static Stage primaryStage;

    @Override
    public void start(Stage stage) throws Exception {
        // Initialiser la stage principale
        primaryStage = stage;
        // Afficher l'écran de connexion au démarrage
        showLogin();
    }

    /**
     * showLogin() - Affiche l'écran de connexion
     * Charge le fichier FXML Login.fxml et applique le CSS
     */
    public static void showLogin() throws Exception {
        FXMLLoader loader = new FXMLLoader(
                MainApp.class.getResource("/com/gestionetudiants/fxml/Login.fxml"));
        Parent root = loader.load();
        Scene scene = new Scene(root, 600, 400);
        scene.getStylesheets().add(
                MainApp.class.getResource("/com/gestionetudiants/css/style.css").toExternalForm());
        primaryStage.setTitle("Gestion des Étudiants");
        primaryStage.setScene(scene);
        primaryStage.setResizable(false);
        primaryStage.show();
    }

    /**
     * showAdmin() - Affiche l'interface administrateur
     * Accessible seulement après connexion avec un compte admin
     * Permet la gestion des étudiants, modules et notes
     */
    public static void showAdmin() throws Exception {
        FXMLLoader loader = new FXMLLoader(
                MainApp.class.getResource("/com/gestionetudiants/fxml/Admin.fxml"));
        Parent root = loader.load();
        Scene scene = new Scene(root, 1100, 700);
        scene.getStylesheets().add(
                MainApp.class.getResource("/com/gestionetudiants/css/style.css").toExternalForm());
        primaryStage.setTitle("Gestion des Étudiants — Administration");
        primaryStage.setScene(scene);
        primaryStage.setResizable(true);
        primaryStage.show();
    }

    public static void showStudent() throws Exception {
        FXMLLoader loader = new FXMLLoader(
                MainApp.class.getResource("/com/gestionetudiants/fxml/Student.fxml"));
        Parent root = loader.load();
        Scene scene = new Scene(root, 800, 500);
        scene.getStylesheets().add(
                MainApp.class.getResource("/com/gestionetudiants/css/style.css").toExternalForm());
        primaryStage.setTitle("Gestion des Étudiants — Espace Étudiant");
        primaryStage.setScene(scene);
        primaryStage.setResizable(false);
        primaryStage.show();
    }

    public static Stage getPrimaryStage() {
        return primaryStage;
    }

    public static void main(String[] args) {
        launch(args);
    }
}
