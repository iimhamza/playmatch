package playmatch.service;

import playmatch.dao.UtilisateurDAO;
import playmatch.model.Role;
import playmatch.model.Utilisateur;
import playmatch.util.PasswordUtil;

import java.sql.SQLException;

/** Inscription et connexion. */
public class AuthService {
    private final UtilisateurDAO dao = new UtilisateurDAO();

    public Utilisateur inscrire(String nom, String email, String motDePasse, Role role)
            throws SQLException, RegleMetierException {
        if (nom == null || nom.isBlank()) throw new RegleMetierException("Le nom est obligatoire");
        if (email == null || !email.matches("^[\\w.+-]+@[\\w-]+(\\.[\\w-]+)+$"))
            throw new RegleMetierException("Adresse e-mail invalide");
        if (motDePasse == null || motDePasse.length() < 4)
            throw new RegleMetierException("Le mot de passe doit contenir au moins 4 caractères");
        if (dao.trouverParEmail(email) != null)
            throw new RegleMetierException("Cet e-mail est déjà utilisé");
        Utilisateur u = new Utilisateur(0, nom, email, PasswordUtil.sha256(motDePasse), role, 0);
        dao.creer(u);
        return u;
    }

    /** Retourne l'utilisateur connecté ou lève une exception. */
    public Utilisateur connecter(String email, String motDePasse) throws SQLException, RegleMetierException {
        Utilisateur u = dao.trouverParEmail(email);
        // Les comptes du jeu de test ont un mot de passe en clair : on l'accepte aussi (à retirer en production).
        boolean ok = u != null && (u.getMotDePasse().equals(PasswordUtil.sha256(motDePasse))
                                   || u.getMotDePasse().equals(motDePasse));
        if (!ok) throw new RegleMetierException("E-mail ou mot de passe incorrect");
        return u;
    }

    public void recharger(int idUtilisateur, double montant) throws SQLException, RegleMetierException {
        if (montant <= 0) throw new RegleMetierException("Le montant de recharge doit être positif");
        Utilisateur u = dao.trouverParId(idUtilisateur);
        u.crediter(montant);
        dao.modifier(u);
    }
}
