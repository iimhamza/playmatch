package playmatch;

import playmatch.dao.*;
import playmatch.model.*;
import playmatch.service.*;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;

/** Scénario complet : défi, réservation, paiement, confirmation, annulation et remboursement. */
public class TestService {
    static final MatchService service = new MatchService();
    static final EquipeDAO equipeDAO = new EquipeDAO();
    static final MembreEquipeDAO membreDAO = new MembreEquipeDAO();
    static final UtilisateurDAO userDAO = new UtilisateurDAO();

    static Equipe creerEquipe(String nom, int capitaine, int... joueurs) throws Exception {
        Equipe e = new Equipe();
        e.setNom(nom);
        e.setIdCapitaine(capitaine);
        equipeDAO.creer(e);
        for (int j : joueurs) membreDAO.ajouter(e.getId(), j);
        return e;
    }

    static void essayer(String titre, ThrowingRunnable r) {
        try { r.run(); System.out.println("OK    : " + titre); }
        catch (RegleMetierException e) { System.out.println("REFUSÉ: " + titre + " -> " + e.getMessage()); }
        catch (Exception e) { e.printStackTrace(); }
    }
    interface ThrowingRunnable { void run() throws Exception; }

    public static void main(String[] args) throws Exception {
        String sfx = String.valueOf(System.currentTimeMillis() % 100000);
        Equipe tigers = creerEquipe("Tigers" + sfx, 3, 3, 4, 5, 6, 7);
        Equipe wolves = creerEquipe("Wolves" + sfx, 8, 8, 9, 10, 11, 12);
        Equipe grande = creerEquipe("Grande" + sfx, 3, 3, 4, 5, 6, 7, 8);   // 6 joueurs

        System.out.println("--- Défis ---");
        essayer("défi lancé par un joueur qui n'est pas capitaine", () -> service.lancerDefi(4, tigers.getId(), wolves.getId()));
        essayer("défi entre équipes de tailles différentes (5 contre 6)", () -> service.lancerDefi(3, tigers.getId(), grande.getId()));
        Defi defi = service.lancerDefi(3, tigers.getId(), wolves.getId());
        System.out.println("OK    : défi valide créé, statut " + defi.getStatut());
        service.repondreDefi(defi.getId(), 8, true);
        System.out.println("OK    : défi accepté par le capitaine adverse");

        System.out.println("\n--- Réservation ---");
        essayer("réservation sur un créneau déjà pris (terrain 1, 2026-12-05 18:30)",
                () -> service.demanderReservation(defi.getId(), 1, LocalDate.of(2026, 12, 5), LocalTime.of(18, 30)));
        LocalDate date = LocalDate.now().plusDays(10);
        MatchFoot match = service.demanderReservation(defi.getId(), 1, date, LocalTime.of(18, 0));
        System.out.println("OK    : réservation demandée le " + date + " 18:00-19:30, statut " + match.getStatut());
        System.out.println("Montant à payer par joueur : " + service.montantAPayer(match.getId()) + " DT");

        essayer("paiement avant l'acceptation du propriétaire", () -> service.payer(match.getId(), 3));
        service.repondreReservation(match.getId(), 2, true);
        System.out.println("OK    : réservation acceptée par le propriétaire");

        System.out.println("\n--- Paiement ---");
        Utilisateur pauvre = userDAO.trouverParId(12);
        double ancienSolde = pauvre.getSolde();
        pauvre.setSolde(1);
        userDAO.modifier(pauvre);
        essayer("paiement avec un solde insuffisant", () -> service.payer(match.getId(), 12));
        pauvre.setSolde(ancienSolde);
        userDAO.modifier(pauvre);

        int[] joueurs = {3, 4, 5, 6, 7, 8, 9, 10, 11, 12};
        for (int i = 0; i < joueurs.length; i++) {
            service.payer(match.getId(), joueurs[i]);
            MatchFoot m = new MatchFootDAO().trouverParId(match.getId());
            System.out.println("Joueur " + joueurs[i] + " a payé -> match " + m.getStatut());
        }
        essayer("double paiement du même joueur", () -> service.payer(match.getId(), 3));
        System.out.println("Solde du joueur 3 après paiement : " + userDAO.trouverParId(3).getSolde());

        System.out.println("\n--- Annulation (plus de 24 h avant : remboursement à 100 %) ---");
        service.annuler(match.getId(), true);
        System.out.println("Match : " + new MatchFootDAO().trouverParId(match.getId()).getStatut());
        System.out.println("Solde du joueur 3 après remboursement : " + userDAO.trouverParId(3).getSolde());
        for (Paiement p : new PaiementDAO().listerParMatch(match.getId()))
            if (p.getIdJoueur() == 3) System.out.println(p);

        // Nettoyage des données de test
        PaiementDAO pd = new PaiementDAO();
        for (Paiement p : pd.listerParMatch(match.getId())) pd.supprimer(p.getId());
        new MatchFootDAO().supprimer(match.getId());
        new DefiDAO().supprimer(defi.getId());
        for (Equipe e : List.of(tigers, wolves, grande)) {
            for (Utilisateur u : membreDAO.listerJoueurs(e.getId())) membreDAO.retirer(e.getId(), u.getId());
            equipeDAO.supprimer(e.getId());
        }
        System.out.println("\nDonnées de test nettoyées.");
    }
}
