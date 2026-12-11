package com.gestionetudiants.models;

/**
 * Classe Utilisateur - Représente un utilisateur du système
 * Classe de base pour les administrateurs et étudiants
 * Contient les informations communes : nom, prénom, email, mot de passe et rôle
 */
public class Utilisateur {

    // Attributs
    private int id; // Identifiant unique de l'utilisateur
    private String nom; // Nom de famille
    private String prenom; // Prénom
    private String email; // Adresse email (identifiant de connexion)
    private String motDePasse; // Mot de passe (non chiffré dans cette version)
    private String role; // Rôle : "admin" ou "etudiant"

    /** Constructeur par défaut */
    public Utilisateur() {
    }

    /**
     * Constructeur avec tous les paramètres
     * 
     * @param id         Identifiant unique
     * @param nom        Nom de l'utilisateur
     * @param prenom     Prénom de l'utilisateur
     * @param email      Adresse email
     * @param motDePasse Mot de passe
     * @param role       Rôle (admin/etudiant)
     */
    public Utilisateur(int id, String nom, String prenom, String email, String motDePasse, String role) {
        this.id = id;
        this.nom = nom;
        this.prenom = prenom;
        this.email = email;
        this.motDePasse = motDePasse;
        this.role = role;
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getNom() {
        return nom;
    }

    public void setNom(String nom) {
        this.nom = nom;
    }

    public String getPrenom() {
        return prenom;
    }

    public void setPrenom(String prenom) {
        this.prenom = prenom;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getMotDePasse() {
        return motDePasse;
    }

    public void setMotDePasse(String motDePasse) {
        this.motDePasse = motDePasse;
    }

    public String getRole() {
        return role;
    }

    public void setRole(String role) {
        this.role = role;
    }

    @Override
    public String toString() {
        return prenom + " " + nom;
    }
}
