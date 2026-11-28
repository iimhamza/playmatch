package playmatch;

import playmatch.dao.*;
import playmatch.model.Terrain;
import playmatch.model.Utilisateur;

import java.time.LocalDate;

/** Test des autres DAO (lecture, recherche et filtres). */
public class TestDAO {
    public static void main(String[] args) {
        try {
            System.out.println("=== Terrains à Sousse, format >= 5, prix <= 70 ===");
            for (Terrain t : new TerrainDAO().rechercher("Sousse", 5, 70.0)) System.out.println(t);

            MembreEquipeDAO membres = new MembreEquipeDAO();
            System.out.println("\n=== Joueurs de l'équipe 1 (Lions) ===");
            for (Utilisateur u : membres.listerJoueurs(1)) System.out.println(u.getNom());
            System.out.println("Nombre de membres : " + membres.compter(1));
            System.out.println("A un gardien : " + membres.aUnGardien(1));

            System.out.println("\n=== Matchs du terrain 1 le 2026-12-05 ===");
            System.out.println(new MatchFootDAO().listerParTerrainEtDate(1, LocalDate.of(2026, 12, 5)));

            System.out.println("\nPaiements du match 1 : " + new PaiementDAO().listerParMatch(1).size());
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}
