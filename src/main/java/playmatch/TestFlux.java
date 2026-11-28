package playmatch;

import playmatch.dao.*;
import playmatch.model.*;
import playmatch.service.*;

import java.time.LocalDate;
import java.time.LocalTime;

/** Scénario des nouvelles règles : équipes, défi, verrouillage, joueur occupé, rejet puis nouvelle demande. */
public class TestFlux {
    static final EquipeService eq = new EquipeService();
    static final MatchService ms = new MatchService();
    static final UtilisateurDAO users = new UtilisateurDAO();

    interface T { void run() throws Exception; }

    static void essayer(String titre, T t) {
        try { t.run(); System.out.println("OK    : " + titre); }
        catch (RegleMetierException e) { System.out.println("REFUSÉ: " + titre + " -> " + e.getMessage()); }
        catch (Exception e) { e.printStackTrace(); }
    }

    static String mail(int id) throws Exception { return users.trouverParId(id).getEmail(); }

    public static void main(String[] args) throws Exception {
        String sfx = String.valueOf(System.currentTimeMillis() % 100000);
        Equipe a = null, b = null;
        Defi d1 = null, d2 = null;
        try {
            System.out.println("--- Équipes ---");
            a = eq.creerEquipe(3, "Flux A" + sfx);
            final Equipe fa = a;
            essayer("nom d'équipe déjà utilisé", () -> eq.creerEquipe(4, fa.getNom()));
            essayer("création d'équipe par un propriétaire", () -> eq.creerEquipe(2, "X" + sfx));
            essayer("ajout par un joueur qui n'est pas capitaine", () -> eq.ajouterMembre(4, fa.getId(), mail(5)));
            essayer("ajout d'un e-mail inconnu", () -> eq.ajouterMembre(3, fa.getId(), "inconnu@mail.tn"));
            essayer("ajout du propriétaire (pas un joueur)", () -> eq.ajouterMembre(3, fa.getId(), "karim@stade.tn"));
            for (int id : new int[]{4, 5, 6, 7}) eq.ajouterMembre(3, a.getId(), mail(id));
            System.out.println("OK    : 4 joueurs ajoutés, l'équipe compte " + new MembreEquipeDAO().compter(a.getId()) + " membres");
            essayer("ajout d'un joueur déjà membre", () -> eq.ajouterMembre(3, fa.getId(), mail(4)));
            essayer("retrait du capitaine", () -> eq.retirerMembre(3, fa.getId(), 3));
            b = eq.creerEquipe(8, "Flux B" + sfx);
            for (int id : new int[]{9, 10, 11, 12}) eq.ajouterMembre(8, b.getId(), mail(id));

            System.out.println("\n--- Défi et verrouillage ---");
            d1 = ms.lancerDefi(3, a.getId(), b.getId());
            final Defi fd1 = d1;
            essayer("réponse au défi par le capitaine de l'équipe défiante", () -> ms.repondreDefi(fd1.getId(), 3, true));
            essayer("ajout d'un joueur à une équipe engagée dans un défi", () -> eq.ajouterMembre(3, fa.getId(), mail(9)));
            ms.repondreDefi(d1.getId(), 8, true);
            System.out.println("OK    : défi accepté par le capitaine adverse");

            System.out.println("\n--- Réservation ---");
            final LocalDate date = LocalDate.now().plusDays(20);
            essayer("réservation par un joueur qui n'est pas capitaine", () -> ms.demanderReservation(4, fd1.getId(), 1, date, LocalTime.of(18, 0)));
            final MatchFoot m = ms.demanderReservation(3, d1.getId(), 1, date, LocalTime.of(18, 0));
            System.out.println("OK    : réservation demandée, statut " + m.getStatut());

            System.out.println("\n--- Joueurs déjà occupés ---");
            d2 = ms.lancerDefi(8, b.getId(), a.getId());
            ms.repondreDefi(d2.getId(), 3, true);
            final Defi fd2 = d2;
            essayer("même créneau sur un autre terrain", () -> ms.demanderReservation(8, fd2.getId(), 2, date, LocalTime.of(18, 30)));

            System.out.println("\n--- Rejet puis nouvelle demande ---");
            essayer("réponse à la réservation par quelqu'un qui n'est pas le propriétaire", () -> ms.repondreReservation(m.getId(), 1, true));
            ms.repondreReservation(m.getId(), 2, false);
            System.out.println("OK    : réservation rejetée par le propriétaire");
            final MatchFoot m2 = ms.demanderReservation(3, d1.getId(), 1, date.plusDays(1), LocalTime.of(20, 0));
            System.out.println("OK    : nouvelle demande pour le même défi (match n° " + m2.getId() + ", statut " + m2.getStatut() + ")");
            ms.repondreReservation(m2.getId(), 2, true);
            essayer("annulation par un joueur qui n'est pas capitaine", () -> ms.annulerParCapitaine(m2.getId(), 4));
            ms.annulerParCapitaine(m2.getId(), 3);
            System.out.println("OK    : match annulé par le capitaine");
        } finally {
            MatchFootDAO md = new MatchFootDAO();
            for (MatchFoot x : md.listerTous())
                if ((d1 != null && x.getIdDefi() == d1.getId()) || (d2 != null && x.getIdDefi() == d2.getId())) md.supprimer(x.getId());
            if (d1 != null) new DefiDAO().supprimer(d1.getId());
            if (d2 != null) new DefiDAO().supprimer(d2.getId());
            MembreEquipeDAO mem = new MembreEquipeDAO();
            for (Equipe e : new Equipe[]{a, b}) {
                if (e == null) continue;
                for (Utilisateur u : mem.listerJoueurs(e.getId())) mem.retirer(e.getId(), u.getId());
                new EquipeDAO().supprimer(e.getId());
            }
            System.out.println("\nDonnées de test nettoyées.");
        }
    }
}
