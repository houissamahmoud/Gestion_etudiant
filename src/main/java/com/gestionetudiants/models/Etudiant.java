package com.gestionetudiants.models;

/**
 * Classe Etudiant - Représente un étudiant du système
 * Étend la classe Utilisateur avec des attributs spécifiques
 * Contient le matricule et le groupe de cours
 */
public class Etudiant extends Utilisateur {

    private String matricule; // Numéro matricule unique de l'étudiant
    private String groupe; // Groupe de cours (ex: G1, G2, etc.)

    /** Constructeur par défaut - initialise le rôle à "etudiant" */
    public Etudiant() {
        super();
        setRole("etudiant");
    }

    public Etudiant(int id, String nom, String prenom, String email,
            String motDePasse, String matricule, String groupe) {
        super(id, nom, prenom, email, motDePasse, "etudiant");
        this.matricule = matricule;
        this.groupe = groupe;
    }

    public String getMatricule() {
        return matricule;
    }

    public void setMatricule(String matricule) {
        this.matricule = matricule;
    }

    public String getGroupe() {
        return groupe;
    }

    public void setGroupe(String groupe) {
        this.groupe = groupe;
    }
}
