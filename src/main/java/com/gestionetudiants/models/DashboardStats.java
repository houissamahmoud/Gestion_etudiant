package com.gestionetudiants.models;

import java.util.List;

/**
 * DashboardStats - DTO pour les statistiques du tableau de bord
 * Contient les statistiques de la classe et les listes d'étudiants
 * Contient une classe interne EtudiantMoyenne pour stocker les moyennes
 */
public class DashboardStats {

    // Statistiques globales
    private double moyenneClasse; // Moyenne générale de la classe
    private double tauxReussite; // Pourcentage de réussite (moyenne >= 10)
    private int nbEtudiants; // Nombre total d'étudiants
    private int nbModules; // Nombre total de modules
    private int nbReussite; // Nombre d'étudiants réussis
    private int nbEchec; // Nombre d'étudiants en échec

    // Listes d'étudiants spécifiques
    private List<EtudiantMoyenne> top5; // Top 5 meilleurs étudiants
    private List<EtudiantMoyenne> enDifficulte; // Étudiants en difficulté (moyenne < 10)
    private List<EtudiantMoyenne> toutesMoyennes; // Toutes les moyennes d'étudiants

    /** Constructeur par défaut */
    public DashboardStats() {
    }

    // --- Getters ---
    public double getMoyenneClasse() {
        return moyenneClasse;
    }

    public double getTauxReussite() {
        return tauxReussite;
    }

    public int getNbEtudiants() {
        return nbEtudiants;
    }

    public int getNbModules() {
        return nbModules;
    }

    public List<EtudiantMoyenne> getTop5() {
        return top5;
    }

    public List<EtudiantMoyenne> getEnDifficulte() {
        return enDifficulte;
    }

    public List<EtudiantMoyenne> getToutesMoyennes() {
        return toutesMoyennes;
    }

    public int getNbReussite() {
        return nbReussite;
    }

    public int getNbEchec() {
        return nbEchec;
    }

    // --- Setters ---
    public void setMoyenneClasse(double moyenneClasse) {
        this.moyenneClasse = moyenneClasse;
    }

    public void setTauxReussite(double tauxReussite) {
        this.tauxReussite = tauxReussite;
    }

    public void setNbEtudiants(int nbEtudiants) {
        this.nbEtudiants = nbEtudiants;
    }

    public void setNbModules(int nbModules) {
        this.nbModules = nbModules;
    }

    public void setTop5(List<EtudiantMoyenne> top5) {
        this.top5 = top5;
    }

    public void setEnDifficulte(List<EtudiantMoyenne> enDifficulte) {
        this.enDifficulte = enDifficulte;
    }

    public void setToutesMoyennes(List<EtudiantMoyenne> toutesMoyennes) {
        this.toutesMoyennes = toutesMoyennes;
    }

    public void setNbReussite(int nbReussite) {
        this.nbReussite = nbReussite;
    }

    public void setNbEchec(int nbEchec) {
        this.nbEchec = nbEchec;
    }

    /**
     * Classe interne EtudiantMoyenne - Représente un étudiant avec sa moyenne
     * Utilisée pour les listes du dashboard (top5, enDifficulte, toutesMoyennes)
     */
    public static class EtudiantMoyenne {
        private String nom; // Nom de l'étudiant
        private String prenom; // Prénom de l'étudiant
        private double moyenne; // Moyenne générale de l'étudiant

        /** Constructeur par défaut */
        public EtudiantMoyenne() {
        }

        /**
         * Constructeur avec paramètres
         * 
         * @param nom     Nom de l'étudiant
         * @param prenom  Prénom de l'étudiant
         * @param moyenne Moyenne générale
         */
        public EtudiantMoyenne(String nom, String prenom, double moyenne) {
            this.nom = nom;
            this.prenom = prenom;
            this.moyenne = moyenne;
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

        public double getMoyenne() {
            return moyenne;
        }

        public void setMoyenne(double moyenne) {
            this.moyenne = moyenne;
        }
    }
}
