package playmatch.service;

import playmatch.dao.*;
import playmatch.model.*;
import playmatch.model.Vues.EquipeInfo;
import playmatch.model.Vues.MembreInfo;

import java.sql.SQLException;
import java.util.List;

/** Gestion des équipes : création, composition (5 à 8 joueurs) et suppression. */
public class EquipeService {
    private final EquipeDAO equipeDAO = new EquipeDAO();
    private final MembreEquipeDAO membreDAO = new MembreEquipeDAO();
    private final UtilisateurDAO utilisateurDAO = new UtilisateurDAO();
    private final ProfilJoueurDAO profilDAO = new ProfilJoueurDAO();
    private final ConsultationDAO conso = new ConsultationDAO();

    public List<EquipeInfo> mesEquipes(int idJoueur) throws SQLException { return conso.equipesDuJoueur(idJoueur); }
    public List<EquipeInfo> toutesLesEquipes() throws SQLException { return conso.toutesLesEquipes(); }
    public List<MembreInfo> membres(int idEquipe) throws SQLException { return conso.membresAvecProfil(idEquipe); }

    public Equipe creerEquipe(int idUtilisateur, String nom) throws SQLException, RegleMetierException {
        Utilisateur u = utilisateurDAO.trouverParId(idUtilisateur);
        if (u == null || u.getRole() != Role.JOUEUR) throw new RegleMetierException("Seuls les joueurs peuvent créer une équipe");
        if (!aUnProfil(idUtilisateur)) throw new RegleMetierException("Créez d'abord votre profil de joueur (poste, niveau, ville)");
        if (nom == null || nom.isBlank()) throw new RegleMetierException("Le nom de l'équipe est obligatoire");
        nom = nom.trim();
        if (nom.length() > 100) throw new RegleMetierException("Le nom de l'équipe est trop long");
        for (Equipe e : equipeDAO.listerTous())
            if (e.getNom().equalsIgnoreCase(nom)) throw new RegleMetierException("Ce nom d'équipe existe déjà");
        Equipe e = new Equipe();
        e.setNom(nom);
        e.setIdCapitaine(idUtilisateur);
        equipeDAO.creer(e);
        membreDAO.ajouter(e.getId(), idUtilisateur);       // le créateur devient capitaine et membre
        return e;
    }

    public void ajouterMembre(int idCapitaine, int idEquipe, String email) throws SQLException, RegleMetierException {
        Equipe e = chargerEquipeDuCapitaine(idCapitaine, idEquipe);
        verifierNonEngagee(idEquipe);
        Utilisateur u = (email == null || email.isBlank()) ? null : utilisateurDAO.trouverParEmail(email.trim());
        if (u == null) throw new RegleMetierException("Aucun utilisateur avec cet e-mail");
        if (u.getRole() != Role.JOUEUR) throw new RegleMetierException("Cet utilisateur n'est pas un joueur");
        if (!aUnProfil(u.getId())) throw new RegleMetierException(u.getNom() + " n'a pas encore de profil de joueur");
        for (Utilisateur m : membreDAO.listerJoueurs(idEquipe))
            if (m.getId() == u.getId()) throw new RegleMetierException(u.getNom() + " est déjà membre de l'équipe");
        if (membreDAO.compter(idEquipe) >= MatchService.TAILLE_MAX)
            throw new RegleMetierException("Une équipe ne peut pas dépasser " + MatchService.TAILLE_MAX + " joueurs");
        membreDAO.ajouter(e.getId(), u.getId());
    }

    public void retirerMembre(int idCapitaine, int idEquipe, int idJoueur) throws SQLException, RegleMetierException {
        chargerEquipeDuCapitaine(idCapitaine, idEquipe);
        if (idJoueur == idCapitaine) throw new RegleMetierException("Le capitaine ne peut pas être retiré de son équipe");
        verifierNonEngagee(idEquipe);
        membreDAO.retirer(idEquipe, idJoueur);
    }

    public void supprimerEquipe(int idCapitaine, int idEquipe) throws SQLException, RegleMetierException {
        chargerEquipeDuCapitaine(idCapitaine, idEquipe);
        if (conso.nombreDeDefis(idEquipe) > 0)
            throw new RegleMetierException("Impossible de supprimer cette équipe : elle a un historique de défis");
        for (Utilisateur m : membreDAO.listerJoueurs(idEquipe)) membreDAO.retirer(idEquipe, m.getId());
        equipeDAO.supprimer(idEquipe);
    }

    private Equipe chargerEquipeDuCapitaine(int idCapitaine, int idEquipe) throws SQLException, RegleMetierException {
        Equipe e = equipeDAO.trouverParId(idEquipe);
        if (e == null) throw new RegleMetierException("Équipe introuvable");
        if (e.getIdCapitaine() != idCapitaine) throw new RegleMetierException("Seul le capitaine peut modifier l'équipe");
        return e;
    }

    private void verifierNonEngagee(int idEquipe) throws SQLException, RegleMetierException {
        if (conso.equipeEngagee(idEquipe))
            throw new RegleMetierException("Cette équipe est engagée dans un défi ou un match à venir : sa composition ne peut pas changer");
    }

    private boolean aUnProfil(int idUtilisateur) throws SQLException {
        return profilDAO.listerTous().stream().anyMatch(p -> p.getIdUtilisateur() == idUtilisateur);
    }
}
