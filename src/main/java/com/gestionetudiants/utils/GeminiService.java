package com.gestionetudiants.utils;

import org.json.JSONArray;
import org.json.JSONObject;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;

/**
 * GeminiService - Service pour l'intégration avec l'API Google Gemini
 * Utilise l'IA Gemini pour générer des conseils d'orientation scolaire
 * Basé sur les notes des étudiants
 */
public class GeminiService {

    // IMPORTANT: Remplacez cette valeur par votre clé API Gemini personnelle
    // Obtenue depuis https://makersuite.google.com/app/apikey
    private static final String API_KEY = "AIzaSyD6lEX8m5Nl-5nnzfiG-LUIPpbMjtEbb8k";
    // URL de l'API Gemini
    private static final String API_URL = "https://generativelanguage.googleapis.com/v1beta/models/gemini-2.5-flash:generateContent?key="
            + API_KEY;

    // Client HTTP pour les requêtes
    private static final HttpClient client = HttpClient.newHttpClient();

    /**
     * getOrientationAdvice() - Génère des conseils d'orientation via l'IA Gemini
     * Utilise les notes de l'étudiant pour faire des recommandations
     * 
     * @param studentName   Nom de l'étudiant
     * @param gradesSummary Résumé des notes (format: "Module: note/20, ...")
     * @return Les conseils d'orientation générés par l'IA
     * @throws Exception si l'appel API échoue
     */
    public static String getOrientationAdvice(String studentName, String gradesSummary) throws Exception {
        if (API_KEY == null || API_KEY.trim().isEmpty() || API_KEY.equals("VOTRE_CLE_API_GEMINI_ICI")) {
            return "Erreur : Veuillez configurer votre clé API Gemini dans GeminiService.java.";
        }

        String prompt = "Tu es un conseiller d'orientation expert. " +
                "Voici les notes de l'étudiant " + studentName + " : " + gradesSummary + ". " +
                "Analyse ces notes brièvement et propose-lui des filières ou des carrières adaptées à son profil. " +
                "Sois encourageant, concis et réponds en français.";

        // Construction du corps JSON
        JSONObject part = new JSONObject();
        part.put("text", prompt);

        JSONObject content = new JSONObject();
        content.put("parts", new JSONArray().put(part));

        JSONObject body = new JSONObject();
        body.put("contents", new JSONArray().put(content));

        // Création de la requête HTTP
        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create(API_URL))
                .header("Content-Type", "application/json")
                .POST(HttpRequest.BodyPublishers.ofString(body.toString()))
                .build();

        // Envoi et réception
        HttpResponse<String> response = client.send(request, HttpResponse.BodyHandlers.ofString());

        if (response.statusCode() != 200) {
            throw new Exception("Erreur de l'API Gemini : " + response.statusCode() + " - " + response.body());
        }

        // Parsing de la réponse JSON
        JSONObject jsonResponse = new JSONObject(response.body());
        JSONArray candidates = jsonResponse.getJSONArray("candidates");
        if (candidates.length() > 0) {
            JSONObject firstCandidate = candidates.getJSONObject(0);
            JSONObject contentObj = firstCandidate.getJSONObject("content");
            JSONArray parts = contentObj.getJSONArray("parts");
            if (parts.length() > 0) {
                return parts.getJSONObject(0).getString("text");
            }
        }

        return "Aucun conseil généré.";
    }
}
