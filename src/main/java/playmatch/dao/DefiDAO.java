package playmatch.dao;

import playmatch.model.*;
import playmatch.util.DBConnection;

import java.sql.*;
import java.time.*;
import java.util.ArrayList;
import java.util.List;

/** Accès à la table defi (CRUD). */
public class DefiDAO {

    private Defi map(ResultSet rs) throws SQLException {
        Defi o = new Defi();
        o.setId(rs.getInt("id"));
        o.setIdEquipeDefiante(rs.getInt("id_equipe_defiante"));
        o.setIdEquipeDefiee(rs.getInt("id_equipe_defiee"));
        o.setStatut(StatutDefi.valueOf(rs.getString("statut")));
        o.setDateCreation(rs.getTimestamp("date_creation").toLocalDateTime());
        return o;
    }

    public void creer(Defi o) throws SQLException {
        String sql = "INSERT INTO defi (id_equipe_defiante, id_equipe_defiee, statut) VALUES (?, ?, ?)";
        try (Connection c = DBConnection.getConnection();
             PreparedStatement ps = c.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setInt(1, o.getIdEquipeDefiante());
            ps.setInt(2, o.getIdEquipeDefiee());
            ps.setString(3, o.getStatut().name());
            ps.executeUpdate();
            try (ResultSet keys = ps.getGeneratedKeys()) { if (keys.next()) o.setId(keys.getInt(1)); }
        }
    }

    public Defi trouverParId(int id) throws SQLException {
        try (Connection c = DBConnection.getConnection(); PreparedStatement ps = c.prepareStatement("SELECT * FROM defi WHERE id = ?")) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) { return rs.next() ? map(rs) : null; }
        }
    }

    public List<Defi> listerTous() throws SQLException {
        List<Defi> liste = new ArrayList<>();
        try (Connection c = DBConnection.getConnection(); Statement st = c.createStatement(); ResultSet rs = st.executeQuery("SELECT * FROM defi ORDER BY id")) {
            while (rs.next()) liste.add(map(rs));
        }
        return liste;
    }

    public void modifier(Defi o) throws SQLException {
        String sql = "UPDATE defi SET id_equipe_defiante = ?, id_equipe_defiee = ?, statut = ? WHERE id = ?";
        try (Connection c = DBConnection.getConnection(); PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, o.getIdEquipeDefiante());
            ps.setInt(2, o.getIdEquipeDefiee());
            ps.setString(3, o.getStatut().name());
            ps.setInt(4, o.getId());
            ps.executeUpdate();
        }
    }

    public void supprimer(int id) throws SQLException {
        try (Connection c = DBConnection.getConnection(); PreparedStatement ps = c.prepareStatement("DELETE FROM defi WHERE id = ?")) {
            ps.setInt(1, id);
            ps.executeUpdate();
        }
    }

    /** Défis reçus par une équipe. */
    public List<Defi> listerRecus(int idEquipe) throws SQLException {
        List<Defi> liste = new ArrayList<>();
        try (Connection c = DBConnection.getConnection(); PreparedStatement ps = c.prepareStatement("SELECT * FROM defi WHERE id_equipe_defiee = ? ORDER BY date_creation DESC")) {
            ps.setInt(1, idEquipe);
            try (ResultSet rs = ps.executeQuery()) { while (rs.next()) liste.add(map(rs)); }
        }
        return liste;
    }

}
