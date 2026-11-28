package playmatch.model;

import java.time.*;

public class Paiement {
    private int id;
    private int idJoueur;
    private int idMatch;
    private double montantTerrain;
    private double fraisApp;
    private double montantRembourse;
    private StatutPaiement statut;
    private LocalDateTime datePaiement;

    public Paiement() { }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }
    public int getIdJoueur() { return idJoueur; }
    public void setIdJoueur(int idJoueur) { this.idJoueur = idJoueur; }
    public int getIdMatch() { return idMatch; }
    public void setIdMatch(int idMatch) { this.idMatch = idMatch; }
    public double getMontantTerrain() { return montantTerrain; }
    public void setMontantTerrain(double montantTerrain) { this.montantTerrain = montantTerrain; }
    public double getFraisApp() { return fraisApp; }
    public void setFraisApp(double fraisApp) { this.fraisApp = fraisApp; }
    public double getMontantRembourse() { return montantRembourse; }
    public void setMontantRembourse(double montantRembourse) { this.montantRembourse = montantRembourse; }
    public StatutPaiement getStatut() { return statut; }
    public void setStatut(StatutPaiement statut) { this.statut = statut; }
    public LocalDateTime getDatePaiement() { return datePaiement; }
    public void setDatePaiement(LocalDateTime datePaiement) { this.datePaiement = datePaiement; }

    @Override
    public String toString() {
        return "Paiement{" + "id=" + id + ", " + "idJoueur=" + idJoueur + ", " + "idMatch=" + idMatch + ", " + "montantTerrain=" + montantTerrain + ", " + "fraisApp=" + fraisApp + ", " + "montantRembourse=" + montantRembourse + ", " + "statut=" + statut + ", " + "datePaiement=" + datePaiement + "}";
    }
}
