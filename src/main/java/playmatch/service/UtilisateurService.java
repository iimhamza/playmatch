package playmatch.service;

import playmatch.dao.UtilisateurDAO;
import playmatch.model.Utilisateur;

import java.sql.SQLException;
import java.util.List;

/** Consultation des comptes et gestion par l'administrateur. */
public class UtilisateurService {
    private final UtilisateurDAO dao = new UtilisateurDAO();

    public Utilisateur trouver(int id) throws SQLException { return dao.trouverParId(id); }

    public List<Utilisateur> lister() throws SQLException { return dao.listerTous(); }

    public void supprimer(int idAdmin, int idCible) throws SQLException, RegleMetierException {
        if (idAdmin == idCible) throw new RegleMetierException("Vous ne pouvez pas supprimer votre propre compte");
        try {
            dao.supprimer(idCible);
        } catch (SQLException e) {
            if (e.getSQLState() != null && e.getSQLState().startsWith("23"))
                throw new RegleMetierException("Impossible de supprimer : cet utilisateur a des équipes, terrains ou paiements");
            throw e;
        }
    }
}
