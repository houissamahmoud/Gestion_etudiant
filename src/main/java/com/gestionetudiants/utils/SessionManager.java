package com.gestionetudiants.utils;

/**
 * SessionManager - Gère la session utilisateur actuelle
 * Singleton qui stocke les informations de l'utilisateur connecté
 * Permet à toute l'application d'accéder aux données de session
 */
public class SessionManager {

    private static SessionManager instance; // Instance singleton

    private int userId; // ID de l'utilisateur connecté
    private String role; // Rôle : "admin" ou "etudiant"
    private String nomComplet; // Nom complet de l'utilisateur
    private String matricule; // Matricule (pour les étudiants)
    private String groupe; // Groupe (pour les étudiants)

    /** Constructeur privé (singleton) */
    private SessionManager() {
    }

    /**
     * getInstance() - Récupère l'instance singleton de SessionManager
     * Crée l'instance à la première utilisation
     * 
     * @return l'instance unique de SessionManager
     */
    public static SessionManager getInstance() {
        if (instance == null) {
            instance = new SessionManager();
        }
        return instance;
    }

    /**
     * clearSession() - Efface les données de session
     * Utilisé lors de la déconnexion
     */
    public void clearSession() {
        userId = 0;
        role = null;
        nomComplet = null;
        matricule = null;
        groupe = null;
    }

    // --- Getters ---
    public int getUserId() {
        return userId;
    }

    public String getRole() {
        return role;
    }

    public String getNomComplet() {
        return nomComplet;
    }

    public String getMatricule() {
        return matricule;
    }

    public String getGroupe() {
        return groupe;
    }

    // --- Setters ---
    public void setUserId(int userId) {
        this.userId = userId;
    }

    public void setRole(String role) {
        this.role = role;
    }

    public void setNomComplet(String nomComplet) {
        this.nomComplet = nomComplet;
    }

    public void setMatricule(String matricule) {
        this.matricule = matricule;
    }

    public void setGroupe(String groupe) {
        this.groupe = groupe;
    }
}
