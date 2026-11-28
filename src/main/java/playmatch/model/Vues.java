package playmatch.model;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;

/** Lignes de consultation (résultats de jointures) affichées par l'interface. */
public final class Vues {
    private Vues() { }

    public record EquipeInfo(int id, String nom, int idCapitaine, String nomCapitaine, int nbMembres, int nbGardiens) {
        @Override public String toString() { return nom + " (" + nbMembres + " joueurs)"; }
    }

    public record MembreInfo(int idJoueur, String nom, String email, String poste, String niveau) { }

    public record DefiInfo(int id, int idEquipeDefiante, String nomDefiante, int idCapitaineDefiante,
                           int idEquipeDefiee, String nomDefiee, int idCapitaineDefiee,
                           String statut, LocalDateTime date, boolean aUnMatch) {
        @Override public String toString() { return nomDefiante + " contre " + nomDefiee; }
    }

    public record MatchInfo(int id, int idDefi, String equipeA, String equipeB, int idTerrain, String terrain,
                            LocalDate date, LocalTime debut, LocalTime fin, int taille, String statut,
                            int nbPayes, String monPaiement, double prixMatch,
                            int idCapitaineA, int idCapitaineB, int idProprietaire) { }
}
