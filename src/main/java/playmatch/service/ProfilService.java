package playmatch.service;

import playmatch.dao.ProfilJoueurDAO;
import playmatch.model.Niveau;
import playmatch.model.Poste;
import playmatch.model.ProfilJoueur;

import java.sql.SQLException;

public class ProfilService {
    private final ProfilJoueurDAO dao = new ProfilJoueurDAO();

    public ProfilJoueur creerProfil(int idUtilisateur, Poste poste, Niveau niveau, String ville)
            throws SQLException, RegleMetierException {
        if (ville == null || ville.isBlank()) throw new RegleMetierException("La ville est obligatoire");
        ProfilJoueur p = new ProfilJoueur();
        p.setIdUtilisateur(idUtilisateur);
        p.setPoste(poste);
        p.setNiveau(niveau);
        p.setVille(ville.trim());
        dao.creer(p);
        return p;
    }
}
