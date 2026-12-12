package mg.centre.controller;

import java.sql.SQLException;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import mg.centre.dao.ConsultationDAO;
import mg.centre.dao.PatientDAO;
import mg.centre.model.Consultation;
import mg.centre.model.Patient;
import mg.centre.util.Config;
import mg.itu.annotation.Api;
import mg.itu.annotation.Controller;
import mg.itu.annotation.Param;
import mg.itu.annotation.UrlMapping;

/**
 * API de la fiche publique (ouverte en scannant le QR code).
 *   GET /api/patient?id=7 -> fiche du patient en JSON.
 * L'affichage est fait par l'application Vue.js (projet fiche-vue), qui appelle cette API.
 */
@Controller
public class FichePubliqueController {

    private final PatientDAO patientDAO = new PatientDAO();
    private final ConsultationDAO consultationDAO = new ConsultationDAO();

    /** L'API : renvoie la fiche du patient en JSON. */
    @Api
    @UrlMapping(value = "/api/patient", method = "GET")
    public Map<String, Object> api(@Param("id") String id) {
        Map<String, Object> json = new LinkedHashMap<>();
        try {
            Patient p = patientDAO.findById(Integer.parseInt(id));
            if (p == null) {
                json.put("erreur", "Patient introuvable.");
                return json;
            }

            json.put("id", p.getId());
            json.put("nom", p.getNom());
            json.put("prenom", p.getPrenom());
            json.put("dateNaissance", p.getDateNaissance().toString());
            json.put("age", p.getAge());
            json.put("sexe", p.getSexe());
            json.put("telephone", p.getTelephone());
            json.put("adresse", p.getAdresse());
            json.put("groupeSanguin", p.getGroupeSanguin());
            json.put("allergies", p.getAllergies());

            // Adresse du QR code sur le CDN (une URL http, pas un chemin local)
            json.put("qrcode", (p.getQrcode() == null) ? null : Config.get("cdn.urlBase") + p.getQrcode());

            List<Map<String, Object>> consultations = new ArrayList<>();
            for (Consultation c : consultationDAO.findByPatient(p.getId())) {
                Map<String, Object> cj = new LinkedHashMap<>();
                cj.put("dateHeure", c.getDateHeureTexte());
                cj.put("etablissement", c.getEtablissement());
                cj.put("medecin", c.getMedecin());
                cj.put("temperature", c.getTemperature());
                cj.put("pouls", c.getPouls());
                cj.put("poids", c.getPoids());
                cj.put("tension", c.getTension());
                cj.put("ordonnance", c.getPrescriptions());
                consultations.add(cj);
            }
            json.put("consultations", consultations);

        } catch (NumberFormatException e) {
            json.clear();
            json.put("erreur", "Patient introuvable.");
        } catch (SQLException e) {
            e.printStackTrace();
            json.clear();
            json.put("erreur", "Erreur technique, reessayez plus tard.");
        }
        return json;
    }
}