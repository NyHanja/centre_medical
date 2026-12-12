package mg.centre.dao;

import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Types;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

import mg.centre.model.Consultation;
import mg.centre.model.Prescription;
import mg.centre.util.Connexion;

public class ConsultationDAO {

    private final MedicamentDAO medicamentDAO = new MedicamentDAO();

    /**
     * @return l'id de la consultation
     */
    public int insert(Consultation cons) throws SQLException {
        String sqlConsultation =
                "INSERT INTO consultation (id_patient, id_medecin, id_etablissement, date_heure, "
              + "temperature, pouls, poids, tension) VALUES (?, ?, ?, ?, ?, ?, ?, ?) RETURNING id";
        String sqlPrescription =
                "INSERT INTO prescription (id_consultation, id_medicament, posologie) VALUES (?, ?, ?)";

        try (Connection c = Connexion.ouvrir()) {
            c.setAutoCommit(false);              // debut de la transaction
            try {
                int idConsultation;
                try (PreparedStatement ps = c.prepareStatement(sqlConsultation)) {
                    ps.setInt(1, cons.getIdPatient());
                    ps.setInt(2, cons.getIdMedecin());
                    ps.setInt(3, cons.getIdEtablissement());
                    ps.setObject(4, cons.getDateHeure());
                    setDouble(ps, 5, cons.getTemperature());
                    if (cons.getPouls() == null) {
                        ps.setNull(6, Types.INTEGER);
                    } else {
                        ps.setInt(6, cons.getPouls());
                    }
                    setDouble(ps, 7, cons.getPoids());
                    ps.setString(8, cons.getTension());
                    try (ResultSet rs = ps.executeQuery()) {
                        rs.next();
                        idConsultation = rs.getInt(1);
                    }
                }

                try (PreparedStatement ps = c.prepareStatement(sqlPrescription)) {
                    for (Prescription p : cons.getPrescriptions()) {
                        ps.setInt(1, idConsultation);
                        ps.setInt(2, medicamentDAO.trouverOuCreer(c, p.getMedicament()));
                        ps.setString(3, p.getPosologie());
                        ps.executeUpdate();
                    }
                }

                c.commit();                      // tout s'est bien passe : on valide
                return idConsultation;

            } catch (SQLException e) {
                c.rollback();                    // une erreur : on annule TOUT
                throw e;
            }
        }
    }

    /** Toutes les consultations d'un patient (la plus recente d'abord), avec leur ordonnance. */
    public List<Consultation> findByPatient(int idPatient) throws SQLException {
        String sql =
                "SELECT c.id, c.id_patient, c.id_medecin, c.id_etablissement, c.date_heure, "
              + "       c.temperature, c.pouls, c.poids, c.tension, "
              + "       u.login AS medecin, e.nom AS etablissement "
              + "FROM consultation c "
              + "JOIN utilisateur u   ON u.id = c.id_medecin "
              + "JOIN etablissement e ON e.id = c.id_etablissement "
              + "WHERE c.id_patient = ? "
              + "ORDER BY c.date_heure DESC";

        List<Consultation> liste = new ArrayList<>();
        try (Connection c = Connexion.ouvrir()) {
            try (PreparedStatement ps = c.prepareStatement(sql)) {
                ps.setInt(1, idPatient);
                try (ResultSet rs = ps.executeQuery()) {
                    while (rs.next()) {
                        liste.add(lire(rs));
                    }
                }
            }
            for (Consultation cons : liste) {
                cons.setPrescriptions(findPrescriptions(c, cons.getId()));
            }
        }
        return liste;
    }

    private List<Prescription> findPrescriptions(Connection c, int idConsultation) throws SQLException {
        String sql = "SELECT m.nom, p.posologie FROM prescription p "
                   + "JOIN medicament m ON m.id = p.id_medicament "
                   + "WHERE p.id_consultation = ? ORDER BY m.nom";
        List<Prescription> liste = new ArrayList<>();
        try (PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, idConsultation);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    liste.add(new Prescription(rs.getString("nom"), rs.getString("posologie")));
                }
            }
        }
        return liste;
    }

    private Consultation lire(ResultSet rs) throws SQLException {
        Consultation cons = new Consultation();
        cons.setId(rs.getInt("id"));
        cons.setIdPatient(rs.getInt("id_patient"));
        cons.setIdMedecin(rs.getInt("id_medecin"));
        cons.setIdEtablissement(rs.getInt("id_etablissement"));
        cons.setDateHeure(rs.getObject("date_heure", LocalDateTime.class));
        BigDecimal temperature = rs.getBigDecimal("temperature");
        cons.setTemperature(temperature == null ? null : temperature.doubleValue());
        int pouls = rs.getInt("pouls");
        cons.setPouls(rs.wasNull() ? null : pouls);
        BigDecimal poids = rs.getBigDecimal("poids");
        cons.setPoids(poids == null ? null : poids.doubleValue());
        cons.setTension(rs.getString("tension"));
        cons.setMedecin(rs.getString("medecin"));
        cons.setEtablissement(rs.getString("etablissement"));
        return cons;
    }

    private void setDouble(PreparedStatement ps, int position, Double valeur) throws SQLException {
        if (valeur == null) {
            ps.setNull(position, Types.NUMERIC);
        } else {
            ps.setDouble(position, valeur);
        }
    }
}