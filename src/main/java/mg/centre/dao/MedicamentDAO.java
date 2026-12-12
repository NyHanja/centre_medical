package mg.centre.dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

import mg.centre.util.Connexion;

public class MedicamentDAO {

    /** Noms de tous les medicaments connus (pour les suggestions du formulaire). */
    public List<String> findAllNoms() throws SQLException {
        List<String> noms = new ArrayList<>();
        try (Connection c = Connexion.ouvrir();
             PreparedStatement ps = c.prepareStatement("SELECT nom FROM medicament ORDER BY nom");
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                noms.add(rs.getString("nom"));
            }
        }
        return noms;
    }


    public int trouverOuCreer(Connection c, String nom) throws SQLException {
        try (PreparedStatement ps = c.prepareStatement(
                "SELECT id FROM medicament WHERE LOWER(nom) = LOWER(?)")) {
            ps.setString(1, nom);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return rs.getInt("id");
                }
            }
        }
        try (PreparedStatement ps = c.prepareStatement(
                "INSERT INTO medicament (nom) VALUES (?) RETURNING id")) {
            ps.setString(1, nom);
            try (ResultSet rs = ps.executeQuery()) {
                rs.next();
                return rs.getInt(1);
            }
        }
    }
}