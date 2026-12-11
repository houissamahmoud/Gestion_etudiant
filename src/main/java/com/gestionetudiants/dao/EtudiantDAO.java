package com.gestionetudiants.dao;

import com.gestionetudiants.models.Etudiant;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

/**
 * EtudiantDAO - Data Access Object pour la gestion des étudiants
 * Fournit les opérations CRUD (Create, Read, Update, Delete)
 * pour les étudiants dans la base de données SQLite
 */
public class EtudiantDAO {

    /**
     * getConn() - Récupère la connexion à la base de données
     * 
     * @return la connexion SQLite
     */
    private Connection getConn() throws SQLException {
        return DatabaseConnection.getInstance().getConnection();
    }

    /**
     * getAllEtudiants() - Récupère tous les étudiants de la base
     * 
     * @return liste de tous les étudiants
     */
    public List<Etudiant> getAllEtudiants() throws SQLException {
        List<Etudiant> list = new ArrayList<>();
        String sql = """
                SELECT u.id, u.nom, u.prenom, u.email, u.mot_de_passe,
                       e.matricule, e.groupe
                FROM utilisateurs u
                JOIN etudiants e ON u.id = e.id
                ORDER BY e.matricule
                """;
        try (Statement st = getConn().createStatement();
                ResultSet rs = st.executeQuery(sql)) {
            while (rs.next()) {
                Etudiant et = mapRow(rs);
                list.add(et);
            }
        }
        return list;
    }

    /**
     * getById() - Récupère un étudiant par son ID
     * 
     * @param id l'identifiant de l'étudiant
     * @return l'étudiant trouvé ou null
     */
    public Etudiant getById(int id) throws SQLException {
        String sql = """
                SELECT u.id, u.nom, u.prenom, u.email, u.mot_de_passe,
                       e.matricule, e.groupe
                FROM utilisateurs u
                JOIN etudiants e ON u.id = e.id
                WHERE u.id = ?
                """;
        try (PreparedStatement ps = getConn().prepareStatement(sql)) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next())
                    return mapRow(rs);
            }
        }
        return null;
    }

    /**
     * getByEmail() - Récupère un étudiant par son email
     * 
     * @param email l'email de l'étudiant
     * @return l'étudiant trouvé ou null
     */
    public Etudiant getByEmail(String email) throws SQLException {
        String sql = """
                SELECT u.id, u.nom, u.prenom, u.email, u.mot_de_passe,
                       e.matricule, e.groupe
                FROM utilisateurs u
                JOIN etudiants e ON u.id = e.id
                WHERE u.email = ?
                """;
        try (PreparedStatement ps = getConn().prepareStatement(sql)) {
            ps.setString(1, email);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next())
                    return mapRow(rs);
            }
        }
        return null;
    }

    /**
     * addEtudiant() - Ajoute un nouvel étudiant dans la base
     * Insère dans les tables utilisateurs et etudiants avec une transaction
     * 
     * @param e        l'étudiant à ajouter
     * @param password le mot de passe de l'étudiant
     */
    public void addEtudiant(Etudiant e, String password) throws SQLException {
        Connection conn = getConn();
        conn.setAutoCommit(false);
        try {
            PreparedStatement psUser = conn.prepareStatement(
                    "INSERT INTO utilisateurs(nom, prenom, email, mot_de_passe, role) VALUES (?,?,?,?,?)",
                    Statement.RETURN_GENERATED_KEYS);
            psUser.setString(1, e.getNom());
            psUser.setString(2, e.getPrenom());
            psUser.setString(3, e.getEmail());
            psUser.setString(4, password);
            psUser.setString(5, "etudiant");
            psUser.executeUpdate();

            ResultSet keys = psUser.getGeneratedKeys();
            int uid = keys.getInt(1);
            keys.close();
            psUser.close();

            PreparedStatement psEt = conn.prepareStatement(
                    "INSERT INTO etudiants(id, matricule, groupe) VALUES (?,?,?)");
            psEt.setInt(1, uid);
            psEt.setString(2, e.getMatricule());
            psEt.setString(3, e.getGroupe());
            psEt.executeUpdate();
            psEt.close();

            conn.commit();
        } catch (SQLException ex) {
            conn.rollback();
            throw ex;
        } finally {
            conn.setAutoCommit(true);
        }
    }

    /**
     * updateEtudiant() - Met à jour les informations d'un étudiant
     * Modifie les données dans les tables utilisateurs et etudiants
     * 
     * @param e l'étudiant avec les nouvelles données
     */
    public void updateEtudiant(Etudiant e) throws SQLException {
        Connection conn = getConn();
        conn.setAutoCommit(false);
        try {
            PreparedStatement psUser = conn.prepareStatement(
                    "UPDATE utilisateurs SET nom=?, prenom=?, email=? WHERE id=?");
            psUser.setString(1, e.getNom());
            psUser.setString(2, e.getPrenom());
            psUser.setString(3, e.getEmail());
            psUser.setInt(4, e.getId());
            psUser.executeUpdate();
            psUser.close();

            PreparedStatement psEt = conn.prepareStatement(
                    "UPDATE etudiants SET matricule=?, groupe=? WHERE id=?");
            psEt.setString(1, e.getMatricule());
            psEt.setString(2, e.getGroupe());
            psEt.setInt(3, e.getId());
            psEt.executeUpdate();
            psEt.close();

            conn.commit();
        } catch (SQLException ex) {
            conn.rollback();
            throw ex;
        } finally {
            conn.setAutoCommit(true);
        }
    }

    /**
     * deleteEtudiant() - Supprime un étudiant de la base
     * Les notes et l'étudiant sont supprimés en cascade
     * 
     * @param id l'ID de l'étudiant à supprimer
     */
    public void deleteEtudiant(int id) throws SQLException {
        // Notes and etudiants row are removed by CASCADE; just delete utilisateurs
        try (PreparedStatement ps = getConn().prepareStatement(
                "DELETE FROM utilisateurs WHERE id=?")) {
            ps.setInt(1, id);
            ps.executeUpdate();
        }
    }

    /**
     * search() - Recherche des étudiants par critère
     * Recherche dans le nom, prénom et matricule
     * 
     * @param query le critère de recherche
     * @return liste des étudiants trouvés
     */
    public List<Etudiant> search(String query) throws SQLException {
        List<Etudiant> list = new ArrayList<>();
        String sql = """
                SELECT u.id, u.nom, u.prenom, u.email, u.mot_de_passe,
                       e.matricule, e.groupe
                FROM utilisateurs u
                JOIN etudiants e ON u.id = e.id
                WHERE u.nom LIKE ? OR u.prenom LIKE ? OR e.matricule LIKE ?
                ORDER BY e.matricule
                """;
        try (PreparedStatement ps = getConn().prepareStatement(sql)) {
            String pattern = "%" + query + "%";
            ps.setString(1, pattern);
            ps.setString(2, pattern);
            ps.setString(3, pattern);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next())
                    list.add(mapRow(rs));
            }
        }
        return list;
    }

    /**
     * mapRow() - Convertit une ligne du ResultSet en objet Etudiant
     * Méthode utilitaire interne
     * 
     * @param rs le ResultSet contenant les données
     * @return un objet Etudiant créé à partir du ResultSet
     */
    private Etudiant mapRow(ResultSet rs) throws SQLException {
        return new Etudiant(
                rs.getInt("id"),
                rs.getString("nom"),
                rs.getString("prenom"),
                rs.getString("email"),
                rs.getString("mot_de_passe"),
                rs.getString("matricule"),
                rs.getString("groupe"));
    }
}
