package com.gestionetudiants.dao;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;

/**
 * DatabaseConnection - Gère la connexion à la base de données SQLite
 * Singleton qui initialise la base et fournit les données de départ
 * Crée les tables et insère des données de test
 */
public class DatabaseConnection {

    private static DatabaseConnection instance; // Instance singleton
    private Connection connection; // Connexion à la base

    // URL de la base SQLite (fichier dans le répertoire home de l'utilisateur)
    private static final String DB_URL = "jdbc:sqlite:" + System.getProperty("user.home") + "/gestion_etudiants.db";

    /**
     * Constructeur privé - Singleton
     * Initialise la connexion, les tables et les données
     */
    private DatabaseConnection() throws SQLException {
        try {
            Class.forName("org.sqlite.JDBC");
            connection = DriverManager.getConnection(DB_URL);
            connection.createStatement().execute("PRAGMA foreign_keys = ON");
            initSchema();
            seedData();
        } catch (ClassNotFoundException e) {
            throw new SQLException("SQLite driver not found: " + e.getMessage());
        }
    }

    /**
     * getInstance() - Récupère l'instance singleton de DatabaseConnection
     * Crée la connexion à la première utilisation
     * 
     * @return l'instance unique de DatabaseConnection
     */
    public static DatabaseConnection getInstance() throws SQLException {
        if (instance == null || instance.connection.isClosed()) {
            instance = new DatabaseConnection();
        }
        return instance;
    }

    /**
     * getConnection() - Récupère la connexion à la base
     * 
     * @return la connexion SQLite
     */
    public Connection getConnection() {
        return connection;
    }

    /**
     * initSchema() - Crée les tables de la base de données
     * Crée les tables : utilisateurs, etudiants, modules, notes
     * Les clés étrangères sont activées pour la intégrité référentielle
     */
    private void initSchema() throws SQLException {
        Statement stmt = connection.createStatement();

        stmt.execute("""
                CREATE TABLE IF NOT EXISTS utilisateurs (
                    id INTEGER PRIMARY KEY AUTOINCREMENT,
                    nom TEXT NOT NULL,
                    prenom TEXT NOT NULL,
                    email TEXT UNIQUE NOT NULL,
                    mot_de_passe TEXT NOT NULL,
                    role TEXT NOT NULL
                )
                """);

        stmt.execute("""
                CREATE TABLE IF NOT EXISTS etudiants (
                    id INTEGER PRIMARY KEY,
                    matricule TEXT UNIQUE NOT NULL,
                    groupe TEXT NOT NULL,
                    FOREIGN KEY(id) REFERENCES utilisateurs(id) ON DELETE CASCADE
                )
                """);

        stmt.execute("""
                CREATE TABLE IF NOT EXISTS modules (
                    id INTEGER PRIMARY KEY AUTOINCREMENT,
                    nom_module TEXT NOT NULL,
                    coefficient REAL NOT NULL
                )
                """);

        stmt.execute("""
                CREATE TABLE IF NOT EXISTS notes (
                    id INTEGER PRIMARY KEY AUTOINCREMENT,
                    id_etudiant INTEGER NOT NULL,
                    id_module INTEGER NOT NULL,
                    valeur REAL NOT NULL,
                    FOREIGN KEY(id_etudiant) REFERENCES etudiants(id) ON DELETE CASCADE,
                    FOREIGN KEY(id_module) REFERENCES modules(id) ON DELETE CASCADE
                )
                """);

        stmt.close();
    }

    /**
     * seedData() - Insère les données de départ dans la base
     * Crée 1 admin, 5 étudiants, 4 modules et des notes d'exemple
     * N'exécute l'insertion que si la base est vide
     */
    private void seedData() throws SQLException {
        // Check if already seeded
        Statement stmt = connection.createStatement();
        ResultSet rs = stmt.executeQuery("SELECT COUNT(*) FROM utilisateurs");
        int count = rs.getInt(1);
        rs.close();
        stmt.close();

        if (count > 0)
            return; // already seeded

        // --- Insert Admin ---
        PreparedStatement ps = connection.prepareStatement(
                "INSERT INTO utilisateurs(nom, prenom, email, mot_de_passe, role) VALUES (?,?,?,?,?)");
        ps.setString(1, "Admin");
        ps.setString(2, "System");
        ps.setString(3, "admin@school.tn");
        ps.setString(4, "admin123");
        ps.setString(5, "admin");
        ps.executeUpdate();
        ps.close();

        // --- Insert 5 Students ---
        String[][] students = {
                { "Houissa", "Mahmoud", "mahmoud@school.tn", "pass123", "ET001", "G1" },
                { "Ben Ali", "Sara", "sara@school.tn", "pass123", "ET002", "G1" },
                { "Trabelsi", "Ahmed", "ahmed@school.tn", "pass123", "ET003", "G1" },
                { "Khelifi", "Nour", "nour@school.tn", "pass123", "ET004", "G1" },
                { "Missaoui", "Rami", "rami@school.tn", "pass123", "ET005", "G1" }
        };

        PreparedStatement psUser = connection.prepareStatement(
                "INSERT INTO utilisateurs(nom, prenom, email, mot_de_passe, role) VALUES (?,?,?,?,?)",
                Statement.RETURN_GENERATED_KEYS);
        PreparedStatement psEtud = connection.prepareStatement(
                "INSERT INTO etudiants(id, matricule, groupe) VALUES (?,?,?)");

        for (String[] s : students) {
            psUser.setString(1, s[0]);
            psUser.setString(2, s[1]);
            psUser.setString(3, s[2]);
            psUser.setString(4, s[3]);
            psUser.setString(5, "etudiant");
            psUser.executeUpdate();
            ResultSet keys = psUser.getGeneratedKeys();
            int uid = keys.getInt(1);
            keys.close();

            psEtud.setInt(1, uid);
            psEtud.setString(2, s[4]);
            psEtud.setString(3, s[5]);
            psEtud.executeUpdate();
        }
        psUser.close();
        psEtud.close();

        // --- Insert 4 Modules ---
        String[][] modules = {
                { "Mathématiques", "3" },
                { "Algorithmique", "3" },
                { "Bases de données", "2" },
                { "Anglais", "2" }
        };
        PreparedStatement psMod = connection.prepareStatement(
                "INSERT INTO modules(nom_module, coefficient) VALUES (?,?)");
        for (String[] m : modules) {
            psMod.setString(1, m[0]);
            psMod.setDouble(2, Double.parseDouble(m[1]));
            psMod.executeUpdate();
        }
        psMod.close();

        // --- Get student IDs ---
        Statement stmtIds = connection.createStatement();
        ResultSet rsEt = stmtIds.executeQuery(
                "SELECT e.id FROM etudiants e JOIN utilisateurs u ON e.id=u.id ORDER BY e.matricule");
        int[] etIds = new int[5];
        int idx = 0;
        while (rsEt.next())
            etIds[idx++] = rsEt.getInt("id");
        rsEt.close();
        stmtIds.close();

        // --- Insert Notes: varied so some pass (>=10) and some fail (<10) ---
        double[][] noteValues = {
                { 15.0, 14.0, 12.5, 11.0 }, // Mahmoud — passes
                { 18.0, 17.0, 16.0, 15.0 }, // Sara — top student
                { 8.0, 9.0, 7.5, 10.0 }, // Ahmed — fails
                { 12.0, 11.0, 13.0, 9.5 }, // Nour — borderline
                { 5.0, 6.0, 7.0, 8.0 } // Rami — fails
        };

        PreparedStatement psNote = connection.prepareStatement(
                "INSERT INTO notes(id_etudiant, id_module, valeur) VALUES (?,?,?)");

        // Get module IDs
        Statement stmtMod = connection.createStatement();
        ResultSet rsMod = stmtMod.executeQuery("SELECT id FROM modules ORDER BY id");
        int[] modIds = new int[4];
        int mi = 0;
        while (rsMod.next())
            modIds[mi++] = rsMod.getInt("id");
        rsMod.close();
        stmtMod.close();

        for (int i = 0; i < etIds.length; i++) {
            for (int j = 0; j < modIds.length; j++) {
                psNote.setInt(1, etIds[i]);
                psNote.setInt(2, modIds[j]);
                psNote.setDouble(3, noteValues[i][j]);
                psNote.executeUpdate();
            }
        }
        psNote.close();
    }
}
