package mg.centre.model;

/** Une ligne de l'ordonnance : un medicament et sa posologie. */
public class Prescription {

    private String medicament;   
    private String posologie;   

    public Prescription() {
    }

    public Prescription(String medicament, String posologie) {
        this.medicament = medicament;
        this.posologie = posologie;
    }

    public String getMedicament() { return medicament; }
    public void setMedicament(String medicament) { this.medicament = medicament; }

    public String getPosologie() { return posologie; }
    public void setPosologie(String posologie) { this.posologie = posologie; }
}