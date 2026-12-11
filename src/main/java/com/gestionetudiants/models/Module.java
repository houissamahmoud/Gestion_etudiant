package com.gestionetudiants.models;

/**
 * Classe Module - Représente un module ou matière
 * Un module a un nom et un coefficient utilisé pour calculer les moyennes
 * pondérées
 */
public class Module {

    private int id; // Identifiant unique du module
    private String nomModule; // Nom du module (ex: Mathématiques, Algorithmique)
    private double coefficient; // Coefficient de pondération pour les moyennes

    /** Constructeur par défaut */
    public Module() {
    }

    /**
     * Constructeur avec tous les paramètres
     * 
     * @param id          Identifiant unique
     * @param nomModule   Nom du module
     * @param coefficient Coefficient de pondération
     */
    public Module(int id, String nomModule, double coefficient) {
        this.id = id;
        this.nomModule = nomModule;
        this.coefficient = coefficient;
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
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

    @Override
    public String toString() {
        return nomModule + " (coef " + coefficient + ")";
    }
}
