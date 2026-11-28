package playmatch.service;

import playmatch.dao.TerrainDAO;
import playmatch.model.Terrain;

import java.sql.SQLException;
import java.util.List;

/** Gestion des terrains par leur propriétaire + recherche avec filtres. */
public class TerrainService {
    private final TerrainDAO dao = new TerrainDAO();

    public List<Terrain> rechercher(String ville, Integer formatMin, Double prixMax) throws SQLException {
        return dao.rechercher(ville, formatMin, prixMax);
    }

    public List<Terrain> listerParProprietaire(int idProprietaire) throws SQLException {
        return dao.listerParProprietaire(idProprietaire);
    }

    public Terrain ajouter(int idProprietaire, String nom, String ville, int formatMax, double prixMatch)
            throws SQLException, RegleMetierException {
        valider(nom, ville, formatMax, prixMatch);
        Terrain t = new Terrain();
        t.setIdProprietaire(idProprietaire);
        remplir(t, nom, ville, formatMax, prixMatch);
        dao.creer(t);
        return t;
    }

    public void modifier(int idProprietaire, int idTerrain, String nom, String ville, int formatMax, double prixMatch)
            throws SQLException, RegleMetierException {
        valider(nom, ville, formatMax, prixMatch);
        Terrain t = chargerDuProprietaire(idProprietaire, idTerrain);
        remplir(t, nom, ville, formatMax, prixMatch);
        dao.modifier(t);
    }

    public void supprimer(int idProprietaire, int idTerrain) throws SQLException, RegleMetierException {
        chargerDuProprietaire(idProprietaire, idTerrain);
        try {
            dao.supprimer(idTerrain);
        } catch (SQLException e) {
            if (e.getSQLState() != null && e.getSQLState().startsWith("23"))
                throw new RegleMetierException("Impossible de supprimer ce terrain : des matchs y sont rattachés");
            throw e;
        }
    }

    private Terrain chargerDuProprietaire(int idProprietaire, int idTerrain) throws SQLException, RegleMetierException {
        Terrain t = dao.trouverParId(idTerrain);
        if (t == null) throw new RegleMetierException("Terrain introuvable");
        if (t.getIdProprietaire() != idProprietaire) throw new RegleMetierException("Ce terrain ne vous appartient pas");
        return t;
    }

    private void remplir(Terrain t, String nom, String ville, int formatMax, double prixMatch) {
        t.setNom(nom.trim());
        t.setVille(ville.trim());
        t.setFormatMax(formatMax);
        t.setPrixMatch(prixMatch);
    }

    private void valider(String nom, String ville, int formatMax, double prixMatch) throws RegleMetierException {
        if (nom == null || nom.isBlank()) throw new RegleMetierException("Le nom du terrain est obligatoire");
        if (ville == null || ville.isBlank()) throw new RegleMetierException("La ville est obligatoire");
        if (formatMax < MatchService.TAILLE_MIN || formatMax > MatchService.TAILLE_MAX)
            throw new RegleMetierException("Le format maximal doit être entre 5 et 8 joueurs par équipe");
        if (prixMatch <= 0) throw new RegleMetierException("Le prix du match doit être positif");
    }
}
