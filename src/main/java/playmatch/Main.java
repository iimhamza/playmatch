package playmatch;

import playmatch.dao.UtilisateurDAO;
import playmatch.model.Role;
import playmatch.model.Utilisateur;

/** Test rapide de la connexion et du CRUD (sera remplacé par l'interface Swing). */
public class Main {
    public static void main(String[] args) {
        UtilisateurDAO dao = new UtilisateurDAO();
        try {
            System.out.println("=== Utilisateurs existants ===");
            for (Utilisateur u : dao.listerTous()) System.out.println(u);

            System.out.println("\n=== CREATE ===");
            Utilisateur nouveau = new Utilisateur(0, "Test User", "test@mail.tn", "1234", Role.JOUEUR, 20);
            dao.creer(nouveau);
            System.out.println("Créé : " + nouveau);

            System.out.println("\n=== UPDATE (crédit de 10 DT) ===");
            nouveau.crediter(10);
            dao.modifier(nouveau);
            System.out.println(dao.trouverParId(nouveau.getId()));

            System.out.println("\n=== DELETE ===");
            dao.supprimer(nouveau.getId());
            System.out.println("Après suppression : " + dao.trouverParId(nouveau.getId()));
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}
