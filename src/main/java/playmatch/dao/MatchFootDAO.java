package playmatch.dao;

import playmatch.model.*;
import playmatch.util.DBConnection;

import java.sql.*;
import java.time.*;
import java.util.ArrayList;
import java.util.List;

/** Accès à la table match_foot (CRUD). */
public class MatchFootDAO {

    private MatchFoot map(ResultSet rs) throws SQLException {
        MatchFoot o = new MatchFoot();
        o.setId(rs.getInt("id"));
        o.setIdDefi(rs.getInt("id_defi"));
        o.setIdTerrain(rs.getInt("id_terrain"));
        o.setDateMatch(rs.getDate("date_match").toLocalDate());
        o.setHeureDebut(rs.getTime("heure_debut").toLocalTime());
        o.setHeureFin(rs.getTime("heure_fin").toLocalTime());
        o.setTailleEquipe(rs.getInt("taille_equipe"));
        o.setStatut(StatutMatch.valueOf(rs.getString("statut")));
        return o;
    }

    public void creer(MatchFoot o) throws SQLException {
        String sql = "INSERT INTO match_foot (id_defi, id_terrain, date_match, heure_debut, heure_fin, taille_equipe, statut) VALUES (?, ?, ?, ?, ?, ?, ?)";
        try (Connection c = DBConnection.getConnection();
             PreparedStatement ps = c.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setInt(1, o.getIdDefi());
            ps.setInt(2, o.getIdTerrain());
            ps.setDate(3, Date.valueOf(o.getDateMatch()));
            ps.setTime(4, Time.valueOf(o.getHeureDebut()));
            ps.setTime(5, Time.valueOf(o.getHeureFin()));
            ps.setInt(6, o.getTailleEquipe());
            ps.setString(7, o.getStatut().name());
            ps.executeUpdate();
            try (ResultSet keys = ps.getGeneratedKeys()) { if (keys.next()) o.setId(keys.getInt(1)); }
        }
    }

    public MatchFoot trouverParId(int id) throws SQLException {
        try (Connection c = DBConnection.getConnection(); PreparedStatement ps = c.prepareStatement("SELECT * FROM match_foot WHERE id = ?")) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) { return rs.next() ? map(rs) : null; }
        }
    }

    public List<MatchFoot> listerTous() throws SQLException {
        List<MatchFoot> liste = new ArrayList<>();
        try (Connection c = DBConnection.getConnection(); Statement st = c.createStatement(); ResultSet rs = st.executeQuery("SELECT * FROM match_foot ORDER BY id")) {
            while (rs.next()) liste.add(map(rs));
        }
        return liste;
    }

    public void modifier(MatchFoot o) throws SQLException {
        String sql = "UPDATE match_foot SET id_defi = ?, id_terrain = ?, date_match = ?, heure_debut = ?, heure_fin = ?, taille_equipe = ?, statut = ? WHERE id = ?";
        try (Connection c = DBConnection.getConnection(); PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, o.getIdDefi());
            ps.setInt(2, o.getIdTerrain());
            ps.setDate(3, Date.valueOf(o.getDateMatch()));
            ps.setTime(4, Time.valueOf(o.getHeureDebut()));
            ps.setTime(5, Time.valueOf(o.getHeureFin()));
            ps.setInt(6, o.getTailleEquipe());
            ps.setString(7, o.getStatut().name());
            ps.setInt(8, o.getId());
            ps.executeUpdate();
        }
    }

    public void supprimer(int id) throws SQLException {
        try (Connection c = DBConnection.getConnection(); PreparedStatement ps = c.prepareStatement("DELETE FROM match_foot WHERE id = ?")) {
            ps.setInt(1, id);
            ps.executeUpdate();
        }
    }

    /** Matchs actifs d'un terrain à une date (sert à la règle de disponibilité). */
    public List<MatchFoot> listerParTerrainEtDate(int idTerrain, LocalDate date) throws SQLException {
        List<MatchFoot> liste = new ArrayList<>();
        String sql = "SELECT * FROM match_foot WHERE id_terrain = ? AND date_match = ? AND statut NOT IN ('REJETE','ANNULE')";
        try (Connection c = DBConnection.getConnection(); PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, idTerrain);
            ps.setDate(2, Date.valueOf(date));
            try (ResultSet rs = ps.executeQuery()) { while (rs.next()) liste.add(map(rs)); }
        }
        return liste;
    }

}
