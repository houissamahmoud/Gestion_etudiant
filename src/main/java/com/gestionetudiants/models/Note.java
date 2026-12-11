package com.gestionetudiants.models;

/**
 * Classe Note - Représente une note d'étudiant pour un module
 * Stocke la valeur de la note et les informations d'affichage
 */
public class Note {

    private int id; // Identifiant unique de la note
    private int idEtudiant; // Référence à l'étudiant
    private int idModule; // Référence au module
    private double valeur; // Valeur de la note (0-20)

    // Champs supplémentaires pour l'affichage dans l'interface
    private String nomModule; // Nom du module (pour l'affichage)
    private double coefficient; // Coefficient du module (pour l'affichage)

    /** Constructeur par défaut */
    public Note() {
    }

    /**
     * Constructeur avec paramètres principaux
     * 
     * @param id         Identifiant unique
     * @param idEtudiant ID de l'étudiant
     * @param idModule   ID du module
     * @param valeur     Valeur de la note
     */
    public Note(int id, int idEtudiant, int idModule, double valeur) {
        this.id = id;
        this.idEtudiant = idEtudiant;
        this.idModule = idModule;
        this.valeur = valeur;
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public int getIdEtudiant() {
        return idEtudiant;
    }

    public void setIdEtudiant(int idEtudiant) {
        this.idEtudiant = idEtudiant;
    }

    public int getIdModule() {
        return idModule;
    }

    public void setIdModule(int idModule) {
        this.idModule = idModule;
    }

    public double getValeur() {
        return valeur;
    }

    public void setValeur(double valeur) {
        this.valeur = valeur;
    }

    public String getNomModule() {
        return nomModule;
    }

    public void setNomModule(String nomModule) {
        this.nomModule = nomModule;
    }

    public double getCoefficient() {
        return coefficient;
    }

    public void setCoefficient(double coefficient) {
        this.coefficient = coefficient;
    }
}
