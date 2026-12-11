package mg.centre.dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

import mg.centre.model.Etablissement;
import mg.centre.util.Connexion;

public class EtablissementDAO {

    public List<Etablissement> findAll() throws SQLException {
        List<Etablissement> liste = new ArrayList<>();
        try (Connection c = Connexion.ouvrir();
             PreparedStatement ps = c.prepareStatement("SELECT id, nom FROM etablissement ORDER BY nom");
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                liste.add(new Etablissement(rs.getInt("id"), rs.getString("nom")));
            }
        }
        return liste;
    }
}