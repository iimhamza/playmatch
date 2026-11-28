package playmatch.model;

import java.time.*;

public class Defi {
    private int id;
    private int idEquipeDefiante;
    private int idEquipeDefiee;
    private StatutDefi statut;
    private LocalDateTime dateCreation;

    public Defi() { }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }
    public int getIdEquipeDefiante() { return idEquipeDefiante; }
    public void setIdEquipeDefiante(int idEquipeDefiante) { this.idEquipeDefiante = idEquipeDefiante; }
    public int getIdEquipeDefiee() { return idEquipeDefiee; }
    public void setIdEquipeDefiee(int idEquipeDefiee) { this.idEquipeDefiee = idEquipeDefiee; }
    public StatutDefi getStatut() { return statut; }
    public void setStatut(StatutDefi statut) { this.statut = statut; }
    public LocalDateTime getDateCreation() { return dateCreation; }
    public void setDateCreation(LocalDateTime dateCreation) { this.dateCreation = dateCreation; }

    @Override
    public String toString() {
        return "Defi{" + "id=" + id + ", " + "idEquipeDefiante=" + idEquipeDefiante + ", " + "idEquipeDefiee=" + idEquipeDefiee + ", " + "statut=" + statut + ", " + "dateCreation=" + dateCreation + "}";
    }
}
