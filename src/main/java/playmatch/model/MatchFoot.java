package playmatch.model;

import java.time.*;

public class MatchFoot {
    private int id;
    private int idDefi;
    private int idTerrain;
    private LocalDate dateMatch;
    private LocalTime heureDebut;
    private LocalTime heureFin;
    private int tailleEquipe;
    private StatutMatch statut;

    public MatchFoot() { }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }
    public int getIdDefi() { return idDefi; }
    public void setIdDefi(int idDefi) { this.idDefi = idDefi; }
    public int getIdTerrain() { return idTerrain; }
    public void setIdTerrain(int idTerrain) { this.idTerrain = idTerrain; }
    public LocalDate getDateMatch() { return dateMatch; }
    public void setDateMatch(LocalDate dateMatch) { this.dateMatch = dateMatch; }
    public LocalTime getHeureDebut() { return heureDebut; }
    public void setHeureDebut(LocalTime heureDebut) { this.heureDebut = heureDebut; }
    public LocalTime getHeureFin() { return heureFin; }
    public void setHeureFin(LocalTime heureFin) { this.heureFin = heureFin; }
    public int getTailleEquipe() { return tailleEquipe; }
    public void setTailleEquipe(int tailleEquipe) { this.tailleEquipe = tailleEquipe; }
    public StatutMatch getStatut() { return statut; }
    public void setStatut(StatutMatch statut) { this.statut = statut; }

    @Override
    public String toString() {
        return "MatchFoot{" + "id=" + id + ", " + "idDefi=" + idDefi + ", " + "idTerrain=" + idTerrain + ", " + "dateMatch=" + dateMatch + ", " + "heureDebut=" + heureDebut + ", " + "heureFin=" + heureFin + ", " + "tailleEquipe=" + tailleEquipe + ", " + "statut=" + statut + "}";
    }
}
