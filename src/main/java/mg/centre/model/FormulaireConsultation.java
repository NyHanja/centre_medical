package mg.centre.model;

import java.time.LocalDateTime;
import java.util.HashSet;
import java.util.Set;


public class FormulaireConsultation {

    public static final int NB_LIGNES_ORDONNANCE = 5;

    private String idPatient;
    private String idEtablissement;
    private String dateHeure;
    private String temperature;
    private String pouls;
    private String poids;
    private String tension;

    // Ordonnance : 5 lignes "medicament + posologie"
    private String medicament1, posologie1;
    private String medicament2, posologie2;
    private String medicament3, posologie3;
    private String medicament4, posologie4;
    private String medicament5, posologie5;

    // Resultat de la conversion (rempli par valider)
    private Consultation consultation;

    public FormulaireConsultation() {
    }

    /**
     * Verifie et convertit les valeurs.
     * @return un message d'erreur, ou null si tout est correct
     *         (dans ce cas getConsultation() donne la consultation prete a enregistrer)
     */
    public String valider() {
        Consultation c = new Consultation();
        try {
            c.setIdPatient(Integer.parseInt(idPatient));
        } catch (Exception e) {
            return "Patient invalide.";
        }
        try {
            c.setIdEtablissement(Integer.parseInt(idEtablissement));
        } catch (Exception e) {
            return "Veuillez choisir l'etablissement.";
        }
        try {
            c.setDateHeure(LocalDateTime.parse(dateHeure));
        } catch (Exception e) {
            return "Date et heure invalides.";
        }
        if (c.getDateHeure().isAfter(LocalDateTime.now().plusMinutes(5))) {
            return "La date de consultation ne peut pas etre dans le futur.";
        }

        // ----- Parametres (facultatifs, mais verifies s'ils sont remplis) -----
        try {
            c.setTemperature(nombre(temperature));
            c.setPoids(nombre(poids));
            Double p = nombre(pouls);
            c.setPouls(p == null ? null : p.intValue());
        } catch (NumberFormatException e) {
            return "Temperature, pouls et poids doivent etre des nombres.";
        }
        if (c.getTemperature() != null && (c.getTemperature() < 30 || c.getTemperature() > 45)) {
            return "Temperature invalide (entre 30 et 45 degres).";
        }
        if (c.getPouls() != null && (c.getPouls() < 20 || c.getPouls() > 250)) {
            return "Pouls invalide (entre 20 et 250).";
        }
        if (c.getPoids() != null && (c.getPoids() <= 0 || c.getPoids() > 400)) {
            return "Poids invalide.";
        }
        String t = vide(tension);
        if (t != null && !t.matches("[0-9]{1,3}/[0-9]{1,3}")) {
            return "Tension invalide (format attendu : 12/8).";
        }
        c.setTension(t);

        // ----- Ordonnance -----
        String[] medicaments = {medicament1, medicament2, medicament3, medicament4, medicament5};
        String[] posologies = {posologie1, posologie2, posologie3, posologie4, posologie5};
        Set<String> dejaVus = new HashSet<>();

        for (int i = 0; i < NB_LIGNES_ORDONNANCE; i++) {
            String med = vide(medicaments[i]);
            String poso = vide(posologies[i]);
            if (med == null && poso == null) {
                continue;                                   // ligne vide : ignoree
            }
            if (med == null || poso == null) {
                return "Ordonnance ligne " + (i + 1) + " : indiquez le medicament ET la posologie.";
            }
            if (!dejaVus.add(med.toLowerCase())) {
                return "Le medicament \"" + med + "\" apparait deux fois dans l'ordonnance.";
            }
            c.getPrescriptions().add(new Prescription(med, poso));
        }

        this.consultation = c;
        return null;
    }

    /** "37,5" ou "37.5" -> 37.5 ; vide -> null */
    private static Double nombre(String valeur) {
        String v = vide(valeur);
        return (v == null) ? null : Double.parseDouble(v.replace(',', '.'));
    }

    private static String vide(String valeur) {
        return (valeur == null || valeur.trim().isEmpty()) ? null : valeur.trim();
    }

    public Consultation getConsultation() { return consultation; }

    public String getIdPatient() { return idPatient; }
    public String getIdEtablissement() { return idEtablissement; }
    public String getDateHeure() { return dateHeure; }
    public String getTemperature() { return temperature; }
    public String getPouls() { return pouls; }
    public String getPoids() { return poids; }
    public String getTension() { return tension; }

    /** Pour reafficher l'ordonnance : medicament(1) ... medicament(5) */
    public String medicament(int ligne) {
        return new String[] {medicament1, medicament2, medicament3, medicament4, medicament5}[ligne - 1];
    }

    public String posologie(int ligne) {
        return new String[] {posologie1, posologie2, posologie3, posologie4, posologie5}[ligne - 1];
    }

    public void setIdPatient(String idPatient) { this.idPatient = idPatient; }
    public void setDateHeure(String dateHeure) { this.dateHeure = dateHeure; }
}