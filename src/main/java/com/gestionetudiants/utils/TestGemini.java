package com.gestionetudiants.utils;

/**
 * TestGemini - Classe de test pour le service Gemini
 * Permet de tester la connexion à l'API Gemini et la génération de conseils
 * Exécutez cette classe en tant qu'application Java pour tester
 */
public class TestGemini {

    /**
     * main() - Point d'entrée pour le test
     * Teste l'API Gemini avec des données d'étudiant fictives
     */
    public static void main(String[] args) {
        System.out.println("=== TEST DE L'API GEMINI ===");
        try {
            String studentName = "Mahmoud Houissa";
            String gradesSummary = "Mathématiques: 15.0/20, Algorithmique: 14.0/20, Bases de données: 12.5/20, Anglais: 11.0/20";

            System.out.println("Envoi des données à Gemini...");
            System.out.println("Étudiant : " + studentName);
            System.out.println("Notes : " + gradesSummary);
            System.out.println("----------------------------------------");

            String advice = GeminiService.getOrientationAdvice(studentName, gradesSummary);

            System.out.println("\nRéponse de l'IA (Conseils d'Orientation) :");
            System.out.println("----------------------------------------");
            System.out.println(advice);
            System.out.println("----------------------------------------");
            System.out.println("Test réussi !");
        } catch (Exception e) {
            System.err.println("Le test a échoué avec l'erreur suivante :");
            e.printStackTrace();
        }
    }
}
