package mg.centre.controller;

import java.sql.SQLException;
import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;

import mg.centre.dao.ConsultationDAO;
import mg.centre.dao.EtablissementDAO;
import mg.centre.dao.MedicamentDAO;
import mg.centre.dao.PatientDAO;
import mg.centre.model.FormulaireConsultation;
import mg.centre.model.Patient;
import mg.centre.util.Csrf;
import mg.centre.util.Vue;
import mg.itu.annotation.Auth;
import mg.itu.annotation.Controller;
import mg.itu.annotation.Param;
import mg.itu.annotation.UrlMapping;
import mg.itu.session.Session;
import mg.itu.view.ModelAndView;

/**
 * Saisie des consultations par le medecin.
 */
@Controller
public class ConsultationController {

    private final PatientDAO patientDAO = new PatientDAO();
    private final ConsultationDAO consultationDAO = new ConsultationDAO();
    private final EtablissementDAO etablissementDAO = new EtablissementDAO();
    private final MedicamentDAO medicamentDAO = new MedicamentDAO();

    @Auth(role = "MEDECIN")
    @UrlMapping(value = "/consultations/nouvelle", method = "GET")
    public ModelAndView nouvelle(@Param("idPatient") String idPatient, Session session) {
        FormulaireConsultation form = new FormulaireConsultation();
        form.setIdPatient(idPatient);
        form.setDateHeure(LocalDateTime.now().truncatedTo(ChronoUnit.MINUTES).toString());
        return formulaire(session, form, null);
    }

    /** Enregistrement : le framework remplit "form" avec les champs du formulaire. */
    @Auth(role = "MEDECIN")
    @UrlMapping(value = "/consultations/creer", method = "POST")
    public ModelAndView creer(FormulaireConsultation form, Session session) {
        String erreur = form.valider();
        if (erreur != null) {
            return formulaire(session, form, erreur);
        }
        try {
            var consultation = form.getConsultation();
            consultation.setIdMedecin((Integer) session.get("idUtilisateur"));
            consultationDAO.insert(consultation);
            return Vue.redirection("/patients/fiche?id=" + consultation.getIdPatient());
        } catch (SQLException e) {
            return Vue.erreurTechnique(e);
        }
    }

    private ModelAndView formulaire(Session session, FormulaireConsultation form, String erreur) {
        try {
            Patient patient = patientDAO.findById(Integer.parseInt(form.getIdPatient()));
            if (patient == null) {
                return Vue.erreur("Patient introuvable.");
            }
            ModelAndView mv = new ModelAndView("consultation-form");
            mv.addAttribut("login", session.get("utilisateur"));
            mv.addAttribut("role", session.get("role"));
            mv.addAttribut("csrf", Csrf.jeton(session));
            mv.addAttribut("patient", patient);
            mv.addAttribut("form", form);
            mv.addAttribut("erreur", erreur);
            mv.addAttribut("etablissements", etablissementDAO.findAll());
            mv.addAttribut("medicaments", medicamentDAO.findAllNoms());
            return mv;
        } catch (NumberFormatException e) {
            return Vue.erreur("Patient introuvable.");
        } catch (SQLException e) {
            return Vue.erreurTechnique(e);
        }
    }
}