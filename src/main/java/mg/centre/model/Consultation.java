package mg.centre.model;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;

/**
 * Une consultation : relie un patient, un medecin, un etablissement et une date/heure.
 * Contient les parametres mesures et l'ordonnance.
 */
public class Consultation {

    private static final DateTimeFormatter FORMAT = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");

    private Integer id;
    private int idPatient;
    private int idMedecin;
    private int idEtablissement;
    private LocalDateTime dateHeure;

    private Double temperature;  
    private Integer pouls;        
    private Double poids;         
    private String tension;       

    // Remplis par le DAO a la lecture (jointures)
    private String medecin;     
    private String etablissement; 

    // Ordonnance
    private List<Prescription> prescriptions = new ArrayList<>();

    public Consultation() {
    }

    /** Date au format jj/mm/aaaa hh:mm pour l'affichage. */
    public String getDateHeureTexte() {
        return (dateHeure == null) ? "" : dateHeure.format(FORMAT);
    }

    public Integer getId() { return id; }
    public void setId(Integer id) { this.id = id; }

    public int getIdPatient() { return idPatient; }
    public void setIdPatient(int idPatient) { this.idPatient = idPatient; }

    public int getIdMedecin() { return idMedecin; }
    public void setIdMedecin(int idMedecin) { this.idMedecin = idMedecin; }

    public int getIdEtablissement() { return idEtablissement; }
    public void setIdEtablissement(int idEtablissement) { this.idEtablissement = idEtablissement; }

    public LocalDateTime getDateHeure() { return dateHeure; }
    public void setDateHeure(LocalDateTime dateHeure) { this.dateHeure = dateHeure; }

    public Double getTemperature() { return temperature; }
    public void setTemperature(Double temperature) { this.temperature = temperature; }

    public Integer getPouls() { return pouls; }
    public void setPouls(Integer pouls) { this.pouls = pouls; }

    public Double getPoids() { return poids; }
    public void setPoids(Double poids) { this.poids = poids; }

    public String getTension() { return tension; }
    public void setTension(String tension) { this.tension = tension; }

    public String getMedecin() { return medecin; }
    public void setMedecin(String medecin) { this.medecin = medecin; }

    public String getEtablissement() { return etablissement; }
    public void setEtablissement(String etablissement) { this.etablissement = etablissement; }

    public List<Prescription> getPrescriptions() { return prescriptions; }
    public void setPrescriptions(List<Prescription> prescriptions) { this.prescriptions = prescriptions; }
}