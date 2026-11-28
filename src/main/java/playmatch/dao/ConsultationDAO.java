package playmatch.dao;

import playmatch.model.Vues.*;
import playmatch.util.DBConnection;

import java.sql.*;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/** Requêtes de consultation (jointures, règles et statistiques) utilisées par les services et l'interface. */
public class ConsultationDAO {

    // ---------- Équipes ----------
    static final String SQL_EQUIPES_JOUEUR =
            "SELECT e.id, e.nom, e.id_capitaine, u.nom AS capitaine, "
          + "(SELECT COUNT(*) FROM membre_equipe x WHERE x.id_equipe = e.id) AS nb_membres, "
          + "(SELECT COUNT(*) FROM membre_equipe x JOIN profil_joueur p ON p.id_utilisateur = x.id_joueur "
          + "WHERE x.id_equipe = e.id AND p.poste = 'GARDIEN') AS nb_gardiens "
          + "FROM equipe e JOIN utilisateur u ON u.id = e.id_capitaine "
          + "WHERE e.id IN (SELECT id_equipe FROM membre_equipe WHERE id_joueur = ?) ORDER BY e.nom";

    static final String SQL_EQUIPES_TOUTES =
            "SELECT e.id, e.nom, e.id_capitaine, u.nom AS capitaine, "
          + "(SELECT COUNT(*) FROM membre_equipe x WHERE x.id_equipe = e.id) AS nb_membres, "
          + "(SELECT COUNT(*) FROM membre_equipe x JOIN profil_joueur p ON p.id_utilisateur = x.id_joueur "
          + "WHERE x.id_equipe = e.id AND p.poste = 'GARDIEN') AS nb_gardiens "
          + "FROM equipe e JOIN utilisateur u ON u.id = e.id_capitaine ORDER BY e.nom";

    static final String SQL_MEMBRES =
            "SELECT u.id, u.nom, u.email, p.poste, p.niveau FROM membre_equipe me "
          + "JOIN utilisateur u ON u.id = me.id_joueur "
          + "LEFT JOIN profil_joueur p ON p.id_utilisateur = u.id "
          + "WHERE me.id_equipe = ? ORDER BY u.nom";

    // ---------- Défis ----------
    static final String SQL_DEFIS_JOUEUR =
            "SELECT d.id, d.id_equipe_defiante, a.nom AS nom_a, a.id_capitaine AS cap_a, "
          + "d.id_equipe_defiee, b.nom AS nom_b, b.id_capitaine AS cap_b, d.statut, d.date_creation, "
          + "EXISTS (SELECT 1 FROM match_foot m WHERE m.id_defi = d.id AND m.statut <> 'REJETE') AS a_match "
          + "FROM defi d JOIN equipe a ON a.id = d.id_equipe_defiante JOIN equipe b ON b.id = d.id_equipe_defiee "
          + "WHERE d.id_equipe_defiante IN (SELECT id_equipe FROM membre_equipe WHERE id_joueur = ?) "
          + "OR d.id_equipe_defiee IN (SELECT id_equipe FROM membre_equipe WHERE id_joueur = ?) "
          + "ORDER BY d.date_creation DESC, d.id DESC";

    // ---------- Matchs ----------
    static final String SQL_MATCHS_JOUEUR =
            "SELECT m.id, m.id_defi, a.nom AS equipe_a, b.nom AS equipe_b, t.id AS id_terrain, t.nom AS terrain, "
          + "m.date_match, m.heure_debut, m.heure_fin, m.taille_equipe, m.statut, "
          + "(SELECT COUNT(*) FROM paiement p WHERE p.id_match = m.id) AS nb_payes, "
          + "(SELECT p.statut FROM paiement p WHERE p.id_match = m.id AND p.id_joueur = ?) AS mon_paiement, "
          + "t.prix_match, a.id_capitaine AS cap_a, b.id_capitaine AS cap_b, t.id_proprietaire "
          + "FROM match_foot m JOIN defi d ON d.id = m.id_defi "
          + "JOIN equipe a ON a.id = d.id_equipe_defiante JOIN equipe b ON b.id = d.id_equipe_defiee "
          + "JOIN terrain t ON t.id = m.id_terrain "
          + "WHERE EXISTS (SELECT 1 FROM membre_equipe me WHERE me.id_joueur = ? AND me.id_equipe IN (a.id, b.id)) "
          + "ORDER BY m.date_match DESC, m.heure_debut DESC";

    static final String SQL_MATCHS_PROPRIETAIRE =
            "SELECT m.id, m.id_defi, a.nom AS equipe_a, b.nom AS equipe_b, t.id AS id_terrain, t.nom AS terrain, "
          + "m.date_match, m.heure_debut, m.heure_fin, m.taille_equipe, m.statut, "
          + "(SELECT COUNT(*) FROM paiement p WHERE p.id_match = m.id) AS nb_payes, "
          + "(SELECT p.statut FROM paiement p WHERE p.id_match = m.id AND p.id_joueur = ?) AS mon_paiement, "
          + "t.prix_match, a.id_capitaine AS cap_a, b.id_capitaine AS cap_b, t.id_proprietaire "
          + "FROM match_foot m JOIN defi d ON d.id = m.id_defi "
          + "JOIN equipe a ON a.id = d.id_equipe_defiante JOIN equipe b ON b.id = d.id_equipe_defiee "
          + "JOIN terrain t ON t.id = m.id_terrain "
          + "WHERE t.id_proprietaire = ? ORDER BY m.date_match DESC, m.heure_debut DESC";

    // ---------- Règles ----------
    static final String SQL_JOUEUR_OCCUPE =
            "SELECT COUNT(*) FROM match_foot m JOIN defi d ON d.id = m.id_defi "
          + "WHERE m.date_match = ? AND m.statut NOT IN ('REJETE','ANNULE') "
          + "AND m.heure_debut < ? AND m.heure_fin > ? AND m.id <> ? "
          + "AND EXISTS (SELECT 1 FROM membre_equipe me WHERE me.id_joueur = ? "
          + "AND me.id_equipe IN (d.id_equipe_defiante, d.id_equipe_defiee))";

    static final String SQL_EQUIPE_ENGAGEE =
            "SELECT COUNT(*) FROM defi d LEFT JOIN match_foot m ON m.id_defi = d.id "
          + "WHERE (d.id_equipe_defiante = ? OR d.id_equipe_defiee = ?) "
          + "AND (d.statut = 'ENVOYE' OR (d.statut = 'ACCEPTE' "
          + "AND (m.id IS NULL OR m.statut NOT IN ('ANNULE','REJETE','JOUE'))))";

    static final String SQL_NB_DEFIS =
            "SELECT COUNT(*) FROM defi WHERE id_equipe_defiante = ? OR id_equipe_defiee = ?";

    // ---------- Statistiques ----------
    static final String SQL_STAT_UTILISATEURS = "SELECT COUNT(*) FROM utilisateur WHERE role = ?";
    static final String SQL_STAT_TERRAINS = "SELECT COUNT(*) FROM terrain";
    static final String SQL_STAT_EQUIPES = "SELECT COUNT(*) FROM equipe";
    static final String SQL_STAT_MATCHS = "SELECT statut, COUNT(*) AS nb FROM match_foot GROUP BY statut ORDER BY statut";
    static final String SQL_STAT_FRAIS = "SELECT COALESCE(SUM(frais_app), 0) FROM paiement WHERE statut = 'LIBERE'";
    static final String SQL_STAT_PROPRIETAIRES = "SELECT COALESCE(SUM(montant_terrain), 0) FROM paiement WHERE statut = 'LIBERE'";
    static final String SQL_STAT_BLOQUE =
            "SELECT COALESCE(SUM(montant_terrain + frais_app), 0) FROM paiement WHERE statut IN ('EN_ATTENTE','CONFIRME')";
    static final String SQL_STAT_REMBOURSE = "SELECT COALESCE(SUM(montant_rembourse), 0) FROM paiement";
    static final String SQL_STAT_TOP_TERRAIN =
            "SELECT t.nom, COUNT(*) AS nb FROM match_foot m JOIN terrain t ON t.id = m.id_terrain "
          + "WHERE m.statut IN ('CONFIRME','JOUE') GROUP BY t.id, t.nom ORDER BY nb DESC, t.nom LIMIT 1";

    private interface Mapper<T> { T map(ResultSet rs) throws SQLException; }

    private <T> List<T> requete(String sql, Mapper<T> mapper, Object... params) throws SQLException {
        List<T> liste = new ArrayList<>();
        try (Connection c = DBConnection.getConnection(); PreparedStatement ps = c.prepareStatement(sql)) {
            for (int i = 0; i < params.length; i++) ps.setObject(i + 1, params[i]);
            try (ResultSet rs = ps.executeQuery()) { while (rs.next()) liste.add(mapper.map(rs)); }
        }
        return liste;
    }

    private int compter(String sql, Object... params) throws SQLException {
        return requete(sql, rs -> rs.getInt(1), params).get(0);
    }

    private double somme(String sql) throws SQLException {
        return requete(sql, rs -> rs.getDouble(1)).get(0);
    }

    private static EquipeInfo mapEquipe(ResultSet rs) throws SQLException {
        return new EquipeInfo(rs.getInt("id"), rs.getString("nom"), rs.getInt("id_capitaine"),
                rs.getString("capitaine"), rs.getInt("nb_membres"), rs.getInt("nb_gardiens"));
    }

    private static MatchInfo mapMatch(ResultSet rs) throws SQLException {
        return new MatchInfo(rs.getInt("id"), rs.getInt("id_defi"), rs.getString("equipe_a"), rs.getString("equipe_b"),
                rs.getInt("id_terrain"), rs.getString("terrain"), rs.getDate("date_match").toLocalDate(),
                rs.getTime("heure_debut").toLocalTime(), rs.getTime("heure_fin").toLocalTime(),
                rs.getInt("taille_equipe"), rs.getString("statut"), rs.getInt("nb_payes"), rs.getString("mon_paiement"),
                rs.getDouble("prix_match"), rs.getInt("cap_a"), rs.getInt("cap_b"), rs.getInt("id_proprietaire"));
    }

    public List<EquipeInfo> equipesDuJoueur(int idJoueur) throws SQLException {
        return requete(SQL_EQUIPES_JOUEUR, ConsultationDAO::mapEquipe, idJoueur);
    }

    public List<EquipeInfo> toutesLesEquipes() throws SQLException {
        return requete(SQL_EQUIPES_TOUTES, ConsultationDAO::mapEquipe);
    }

    public List<MembreInfo> membresAvecProfil(int idEquipe) throws SQLException {
        return requete(SQL_MEMBRES, rs -> new MembreInfo(rs.getInt("id"), rs.getString("nom"), rs.getString("email"),
                rs.getString("poste"), rs.getString("niveau")), idEquipe);
    }

    public List<DefiInfo> defisDuJoueur(int idJoueur) throws SQLException {
        return requete(SQL_DEFIS_JOUEUR, rs -> new DefiInfo(rs.getInt("id"), rs.getInt("id_equipe_defiante"),
                rs.getString("nom_a"), rs.getInt("cap_a"), rs.getInt("id_equipe_defiee"), rs.getString("nom_b"),
                rs.getInt("cap_b"), rs.getString("statut"), rs.getTimestamp("date_creation").toLocalDateTime(),
                rs.getBoolean("a_match")), idJoueur, idJoueur);
    }

    public List<MatchInfo> matchsDuJoueur(int idJoueur) throws SQLException {
        return requete(SQL_MATCHS_JOUEUR, ConsultationDAO::mapMatch, idJoueur, idJoueur);
    }

    public List<MatchInfo> matchsDuProprietaire(int idProprietaire) throws SQLException {
        return requete(SQL_MATCHS_PROPRIETAIRE, ConsultationDAO::mapMatch, 0, idProprietaire);
    }

    /** Vrai si le joueur a déjà un match actif qui chevauche ce créneau (idMatchExclu : match à ignorer, 0 sinon). */
    public boolean joueurOccupe(int idJoueur, LocalDate date, LocalTime debut, LocalTime fin, int idMatchExclu)
            throws SQLException {
        return compter(SQL_JOUEUR_OCCUPE, date, fin, debut, idMatchExclu, idJoueur) > 0;
    }

    /** Vrai si l'équipe a un défi en attente ou un match à venir : sa composition est alors verrouillée. */
    public boolean equipeEngagee(int idEquipe) throws SQLException {
        return compter(SQL_EQUIPE_ENGAGEE, idEquipe, idEquipe) > 0;
    }

    public int nombreDeDefis(int idEquipe) throws SQLException {
        return compter(SQL_NB_DEFIS, idEquipe, idEquipe);
    }

    public Map<String, String> statistiques() throws SQLException {
        Map<String, String> s = new LinkedHashMap<>();
        s.put("Joueurs inscrits", String.valueOf(compter(SQL_STAT_UTILISATEURS, "JOUEUR")));
        s.put("Propriétaires de stade", String.valueOf(compter(SQL_STAT_UTILISATEURS, "PROPRIETAIRE")));
        s.put("Terrains", String.valueOf(compter(SQL_STAT_TERRAINS)));
        s.put("Équipes", String.valueOf(compter(SQL_STAT_EQUIPES)));
        for (String[] ligne : requete(SQL_STAT_MATCHS, rs -> new String[]{rs.getString(1), rs.getString(2)}))
            s.put("Matchs (" + ligne[0] + ")", ligne[1]);
        s.put("Frais de l'application encaissés (5 %)", String.format("%.2f DT", somme(SQL_STAT_FRAIS)));
        s.put("Montants versés aux propriétaires", String.format("%.2f DT", somme(SQL_STAT_PROPRIETAIRES)));
        s.put("Argent bloqué en attente de match", String.format("%.2f DT", somme(SQL_STAT_BLOQUE)));
        s.put("Total remboursé aux joueurs", String.format("%.2f DT", somme(SQL_STAT_REMBOURSE)));
        List<String> top = requete(SQL_STAT_TOP_TERRAIN, rs -> rs.getString(1) + " (" + rs.getInt(2) + " matchs)");
        s.put("Terrain le plus réservé", top.isEmpty() ? "-" : top.get(0));
        return s;
    }
}
