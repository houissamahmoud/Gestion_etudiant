package com.gestionetudiants.dao;

import com.gestionetudiants.models.DashboardStats;
import com.gestionetudiants.models.DashboardStats.EtudiantMoyenne;
import com.gestionetudiants.models.Note;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

/**
 * NoteDAO - Data Access Object pour la gestion des notes
 * Fournit les opérations pour gérer les notes et calculer les statistiques
 */
public class NoteDAO {

    /**
     * getConn() - Récupère la connexion à la base de données
     * 
     * @return la connexion SQLite
     */
    private Connection getConn() throws SQLException {
        return DatabaseConnection.getInstance().getConnection();
    }

    /**
     * getNotesByEtudiant() - Récupère toutes les notes d'un étudiant
     * Récupère aussi les informations des modules (nom, coefficient)
     * 
     * @param idEtudiant l'ID de l'étudiant
     * @return liste de toutes les notes de l'étudiant
     */
    public List<Note> getNotesByEtudiant(int idEtudiant) throws SQLException {
        List<Note> list = new ArrayList<>();
        String sql = """
                SELECT m.id AS id_module, m.nom_module, m.coefficient,
                       n.id AS id_note, n.id_etudiant, n.valeur
                FROM modules m
                LEFT JOIN notes n ON m.id = n.id_module AND n.id_etudiant = ?
                ORDER BY m.nom_module
                """;
        try (PreparedStatement ps = getConn().prepareStatement(sql)) {
            ps.setInt(1, idEtudiant);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    Note note = new Note();
                    note.setId(rs.getInt("id_note"));
                    note.setIdEtudiant(idEtudiant);
                    note.setIdModule(rs.getInt("id_module"));
                    note.setValeur(rs.getDouble("valeur"));
                    note.setNomModule(rs.getString("nom_module"));
                    note.setCoefficient(rs.getDouble("coefficient"));
                    list.add(note);
                }
            }
        }
        return list;
    }

    /**
     * saveOrUpdateNote() - Enregistre ou met à jour une note
     * Utilise INSERT si la note n'existe pas, UPDATE sinon
     * 
     * @param idEtudiant l'ID de l'étudiant
     * @param idModule   l'ID du module
     * @param valeur     la valeur de la note
     */
    public void saveOrUpdateNote(int idEtudiant, int idModule, double valeur) throws SQLException {
        String checkSql = "SELECT id FROM notes WHERE id_etudiant=? AND id_module=?";
        try (PreparedStatement ps = getConn().prepareStatement(checkSql)) {
            ps.setInt(1, idEtudiant);
            ps.setInt(2, idModule);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    // Update
                    int noteId = rs.getInt("id");
                    try (PreparedStatement upd = getConn().prepareStatement(
                            "UPDATE notes SET valeur=? WHERE id=?")) {
                        upd.setDouble(1, valeur);
                        upd.setInt(2, noteId);
                        upd.executeUpdate();
                    }
                } else {
                    // Insert
                    try (PreparedStatement ins = getConn().prepareStatement(
                            "INSERT INTO notes(id_etudiant, id_module, valeur) VALUES (?,?,?)")) {
                        ins.setInt(1, idEtudiant);
                        ins.setInt(2, idModule);
                        ins.setDouble(3, valeur);
                        ins.executeUpdate();
                    }
                }
            }
        }
    }

    /**
     * calculerMoyenne() - Calcule la moyenne pondérée d'un étudiant
     * Formule : SUM(note * coefficient) / SUM(coefficient)
     * 
     * @param idEtudiant l'ID de l'étudiant
     * @return la moyenne générale de l'étudiant
     */
    public double calculerMoyenne(int idEtudiant) throws SQLException {
        String sql = """
                SELECT SUM(n.valeur * m.coefficient) / SUM(m.coefficient) AS moyenne
                FROM notes n
                JOIN modules m ON n.id_module = m.id
                WHERE n.id_etudiant = ?
                """;
        try (PreparedStatement ps = getConn().prepareStatement(sql)) {
            ps.setInt(1, idEtudiant);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next())
                    return rs.getDouble("moyenne");
            }
        }
        return 0.0;
    }

    /**
     * getDashboardStats() - Calcule toutes les statistiques du dashboard
     * Récupère : moyenne classe, taux réussite, top5, étudiants en difficulté
     * 
     * @return un objet DashboardStats complet
     */
    public DashboardStats getDashboardStats() throws SQLException {
        DashboardStats stats = new DashboardStats();

        // Nombre d'étudiants
        try (Statement st = getConn().createStatement();
                ResultSet rs = st.executeQuery("SELECT COUNT(*) FROM etudiants")) {
            if (rs.next())
                stats.setNbEtudiants(rs.getInt(1));
        }

        // Nombre de modules
        try (Statement st = getConn().createStatement();
                ResultSet rs = st.executeQuery("SELECT COUNT(*) FROM modules")) {
            if (rs.next())
                stats.setNbModules(rs.getInt(1));
        }

        // Moyenne générale de la classe et taux de réussite
        String moyenneSql = """
                SELECT u.nom, u.prenom,
                       COALESCE(SUM(n.valeur * m.coefficient) / SUM(m.coefficient), 0) AS moy
                FROM utilisateurs u
                JOIN etudiants e ON u.id = e.id
                LEFT JOIN notes n ON e.id = n.id_etudiant
                LEFT JOIN modules m ON n.id_module = m.id
                GROUP BY e.id
                """;
        List<EtudiantMoyenne> toutesMoyennes = new ArrayList<>();
        double sumMoy = 0;
        int nbReussite = 0;
        int nbEchec = 0;
        try (Statement st = getConn().createStatement();
                ResultSet rs = st.executeQuery(moyenneSql)) {
            while (rs.next()) {
                double moy = rs.getDouble("moy");
                toutesMoyennes.add(new EtudiantMoyenne(
                        rs.getString("nom"),
                        rs.getString("prenom"),
                        Math.round(moy * 100.0) / 100.0));
                sumMoy += moy;
                if (moy >= 10.0) {
                    nbReussite++;
                } else {
                    nbEchec++;
                }
            }
        }

        stats.setToutesMoyennes(toutesMoyennes);
        stats.setNbReussite(nbReussite);
        stats.setNbEchec(nbEchec);

        double moyClasse = toutesMoyennes.isEmpty() ? 0 : sumMoy / toutesMoyennes.size();
        double taux = toutesMoyennes.isEmpty() ? 0 : (nbReussite * 100.0 / toutesMoyennes.size());
        stats.setMoyenneClasse(Math.round(moyClasse * 100.0) / 100.0);
        stats.setTauxReussite(Math.round(taux * 100.0) / 100.0);

        // Top 5 étudiants
        String top5Sql = """
                SELECT u.nom, u.prenom,
                       SUM(n.valeur * m.coefficient) / SUM(m.coefficient) AS moy
                FROM utilisateurs u
                JOIN etudiants e ON u.id = e.id
                JOIN notes n ON e.id = n.id_etudiant
                JOIN modules m ON n.id_module = m.id
                GROUP BY e.id
                ORDER BY moy DESC
                LIMIT 5
                """;
        List<EtudiantMoyenne> top5 = new ArrayList<>();
        try (Statement st = getConn().createStatement();
                ResultSet rs = st.executeQuery(top5Sql)) {
            while (rs.next()) {
                top5.add(new EtudiantMoyenne(
                        rs.getString("nom"),
                        rs.getString("prenom"),
                        Math.round(rs.getDouble("moy") * 100.0) / 100.0));
            }
        }
        stats.setTop5(top5);

        // Étudiants en difficulté (moyenne < 10)
        String diffSql = """
                SELECT u.nom, u.prenom,
                       SUM(n.valeur * m.coefficient) / SUM(m.coefficient) AS moy
                FROM utilisateurs u
                JOIN etudiants e ON u.id = e.id
                JOIN notes n ON e.id = n.id_etudiant
                JOIN modules m ON n.id_module = m.id
                GROUP BY e.id
                HAVING moy < 10
                ORDER BY moy ASC
                """;
        List<EtudiantMoyenne> enDiff = new ArrayList<>();
        try (Statement st = getConn().createStatement();
                ResultSet rs = st.executeQuery(diffSql)) {
            while (rs.next()) {
                enDiff.add(new EtudiantMoyenne(
                        rs.getString("nom"),
                        rs.getString("prenom"),
                        Math.round(rs.getDouble("moy") * 100.0) / 100.0));
            }
        }
        stats.setEnDifficulte(enDiff);

        return stats;
    }
}
