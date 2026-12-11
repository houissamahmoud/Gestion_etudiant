package com.gestionetudiants.models;

/**
 * Classe Administrateur - Représente un administrateur du système
 * Étend la classe Utilisateur avec le rôle fixé à "admin"
 * Permet la gestion complète des étudiants, modules et notes
 */
public class Administrateur extends Utilisateur {

    /** Constructeur par défaut - initialise le rôle à "admin" */
    public Administrateur() {
        super();
        setRole("admin");
    }

    public Administrateur(int id, String nom, String prenom, String email, String motDePasse) {
        super(id, nom, prenom, email, motDePasse, "admin");
    }
}
