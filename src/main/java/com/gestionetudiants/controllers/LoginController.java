package com.gestionetudiants.controllers;

import com.gestionetudiants.MainApp;
import com.gestionetudiants.dao.DatabaseConnection;
import com.gestionetudiants.dao.EtudiantDAO;
import com.gestionetudiants.models.Etudiant;
import com.gestionetudiants.utils.SessionManager;
import javafx.fxml.FXML;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;

/**
 * LoginController - Contrôle l'écran de connexion
 * Gère l'authentification des utilisateurs (admin ou étudiant)
 * Valide les identifiants et redige vers le bon espace
 */
public class LoginController {

    // Champs de saisie pour l'email et le mot de passe
    @FXML
    private TextField emailField;
    @FXML
    private PasswordField passwordField;
    @FXML
    private Label errorLabel;

    /**
     * initialize() - Méthode d'initialisation du contrôleur
     * Initialise la base de données et cache le message d'erreur
     */
    @FXML
    public void initialize() {
        errorLabel.setVisible(false);
        // Pre-initialize DB connection so first login is fast
        try {
            DatabaseConnection.getInstance();
        } catch (Exception e) {
            showError("Erreur de connexion à la base de données : " + e.getMessage());
        }
    }

    /**
     * handleLogin() - Gère l'authentification de l'utilisateur
     * Valide l'email et le mot de passe dans la base de données
     * Redirige vers l'interface admin ou étudiant selon le rôle
     */
    @FXML
    public void handleLogin() {
        String email = emailField.getText().trim();
        String password = passwordField.getText().trim();

        if (email.isEmpty() || password.isEmpty()) {
            showError("Veuillez remplir tous les champs.");
            return;
        }

        try {
            Connection conn = DatabaseConnection.getInstance().getConnection();
            PreparedStatement ps = conn.prepareStatement(
                    "SELECT id, nom, prenom, role FROM utilisateurs " +
                            "WHERE email = ? AND mot_de_passe = ?");
            ps.setString(1, email);
            ps.setString(2, password);
            ResultSet rs = ps.executeQuery();

            if (rs.next()) {
                int userId = rs.getInt("id");
                String nom = rs.getString("nom");
                String prenom = rs.getString("prenom");
                String role = rs.getString("role");
                rs.close();
                ps.close();

                SessionManager session = SessionManager.getInstance();
                session.setUserId(userId);
                session.setRole(role);
                session.setNomComplet(prenom + " " + nom);

                if ("admin".equals(role)) {
                    MainApp.showAdmin();
                } else {
                    // Load etudiant extra info
                    EtudiantDAO dao = new EtudiantDAO();
                    Etudiant et = dao.getById(userId);
                    if (et != null) {
                        session.setMatricule(et.getMatricule());
                        session.setGroupe(et.getGroupe());
                    }
                    MainApp.showStudent();
                }
            } else {
                rs.close();
                ps.close();
                showError("Email ou mot de passe incorrect.");
            }

        } catch (Exception e) {
            showError("Erreur : " + e.getMessage());
        }
    }

    /**
     * showError() - Affiche un message d'erreur
     * 
     * @param message Le message d'erreur à afficher
     */
    private void showError(String message) {
        errorLabel.setText(message);
        errorLabel.setVisible(true);
    }
}
