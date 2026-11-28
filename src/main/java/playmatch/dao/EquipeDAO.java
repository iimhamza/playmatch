package playmatch.dao;

import playmatch.model.*;
import playmatch.util.DBConnection;

import java.sql.*;
import java.time.*;
import java.util.ArrayList;
import java.util.List;

/** Accès à la table equipe (CRUD). */
public class EquipeDAO {

    private Equipe map(ResultSet rs) throws SQLException {
        Equipe o = new Equipe();
        o.setId(rs.getInt("id"));
        o.setNom(rs.getString("nom"));
        o.setIdCapitaine(rs.getInt("id_capitaine"));
        return o;
    }

    public void creer(Equipe o) throws SQLException {
        String sql = "INSERT INTO equipe (nom, id_capitaine) VALUES (?, ?)";
        try (Connection c = DBConnection.getConnection();
             PreparedStatement ps = c.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, o.getNom());
            ps.setInt(2, o.getIdCapitaine());
            ps.executeUpdate();
            try (ResultSet keys = ps.getGeneratedKeys()) { if (keys.next()) o.setId(keys.getInt(1)); }
        }
    }

    public Equipe trouverParId(int id) throws SQLException {
        try (Connection c = DBConnection.getConnection(); PreparedStatement ps = c.prepareStatement("SELECT * FROM equipe WHERE id = ?")) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) { return rs.next() ? map(rs) : null; }
        }
    }

    public List<Equipe> listerTous() throws SQLException {
        List<Equipe> liste = new ArrayList<>();
        try (Connection c = DBConnection.getConnection(); Statement st = c.createStatement(); ResultSet rs = st.executeQuery("SELECT * FROM equipe ORDER BY id")) {
            while (rs.next()) liste.add(map(rs));
        }
        return liste;
    }

    public void modifier(Equipe o) throws SQLException {
        String sql = "UPDATE equipe SET nom = ?, id_capitaine = ? WHERE id = ?";
        try (Connection c = DBConnection.getConnection(); PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, o.getNom());
            ps.setInt(2, o.getIdCapitaine());
            ps.setInt(3, o.getId());
            ps.executeUpdate();
        }
    }

    public void supprimer(int id) throws SQLException {
        try (Connection c = DBConnection.getConnection(); PreparedStatement ps = c.prepareStatement("DELETE FROM equipe WHERE id = ?")) {
            ps.setInt(1, id);
            ps.executeUpdate();
        }
    }

}
