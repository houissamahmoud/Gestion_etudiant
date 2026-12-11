package com.gestionetudiants.dao;

import com.gestionetudiants.models.Module;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

/**
 * ModuleDAO - Data Access Object pour la gestion des modules
 * Gère les opérations CRUD sur les modules/matières
 */
public class ModuleDAO {

    /**
     * getConn() - Récupère la connexion à la base de données
     * 
     * @return la connexion SQLite
     */
    private Connection getConn() throws SQLException {
        return DatabaseConnection.getInstance().getConnection();
    }

    /**
     * getAllModules() - Récupère tous les modules de la base
     * 
     * @return liste de tous les modules
     */
    public List<Module> getAllModules() throws SQLException {
        List<Module> list = new ArrayList<>();
        String sql = "SELECT * FROM modules ORDER BY id";
        try (Statement st = getConn().createStatement();
                ResultSet rs = st.executeQuery(sql)) {
            while (rs.next()) {
                Module m = new Module();
                m.setId(rs.getInt("id"));
                m.setNomModule(rs.getString("nom_module"));
                m.setCoefficient(rs.getDouble("coefficient"));
                list.add(m);
            }
        }
        return list;
    }

    /**
     * addModule() - Ajoute un nouveau module dans la base
     * 
     * @param m le module à ajouter
     */
    public void addModule(Module m) throws SQLException {
        String sql = "INSERT INTO modules(nom_module, coefficient) VALUES (?,?)";
        try (PreparedStatement ps = getConn().prepareStatement(sql)) {
            ps.setString(1, m.getNomModule());
            ps.setDouble(2, m.getCoefficient());
            ps.executeUpdate();
        }
    }

    /**
     * updateModule() - Met à jour un module existant
     * 
     * @param m le module avec les nouvelles données
     */
    public void updateModule(Module m) throws SQLException {
        String sql = "UPDATE modules SET nom_module=?, coefficient=? WHERE id=?";
        try (PreparedStatement ps = getConn().prepareStatement(sql)) {
            ps.setString(1, m.getNomModule());
            ps.setDouble(2, m.getCoefficient());
            ps.setInt(3, m.getId());
            ps.executeUpdate();
        }
    }

    /**
     * deleteModule() - Supprime un module de la base
     * Les notes associées sont supprimées en cascade
     * 
     * @param id l'ID du module à supprimer
     */
    public void deleteModule(int id) throws SQLException {
        try (PreparedStatement ps = getConn().prepareStatement("DELETE FROM modules WHERE id=?")) {
            ps.setInt(1, id);
            ps.executeUpdate();
        }
    }
}
