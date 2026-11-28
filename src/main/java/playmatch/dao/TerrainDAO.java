package playmatch.dao;

import playmatch.model.*;
import playmatch.util.DBConnection;

import java.sql.*;
import java.time.*;
import java.util.ArrayList;
import java.util.List;

/** Accès à la table terrain (CRUD). */
public class TerrainDAO {

    private Terrain map(ResultSet rs) throws SQLException {
        Terrain o = new Terrain();
        o.setId(rs.getInt("id"));
        o.setIdProprietaire(rs.getInt("id_proprietaire"));
        o.setNom(rs.getString("nom"));
        o.setVille(rs.getString("ville"));
        o.setFormatMax(rs.getInt("format_max"));
        o.setPrixMatch(rs.getDouble("prix_match"));
        return o;
    }

    public void creer(Terrain o) throws SQLException {
        String sql = "INSERT INTO terrain (id_proprietaire, nom, ville, format_max, prix_match) VALUES (?, ?, ?, ?, ?)";
        try (Connection c = DBConnection.getConnection();
             PreparedStatement ps = c.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setInt(1, o.getIdProprietaire());
            ps.setString(2, o.getNom());
            ps.setString(3, o.getVille());
            ps.setInt(4, o.getFormatMax());
            ps.setDouble(5, o.getPrixMatch());
            ps.executeUpdate();
            try (ResultSet keys = ps.getGeneratedKeys()) { if (keys.next()) o.setId(keys.getInt(1)); }
        }
    }

    public Terrain trouverParId(int id) throws SQLException {
        try (Connection c = DBConnection.getConnection(); PreparedStatement ps = c.prepareStatement("SELECT * FROM terrain WHERE id = ?")) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) { return rs.next() ? map(rs) : null; }
        }
    }

    public List<Terrain> listerTous() throws SQLException {
        List<Terrain> liste = new ArrayList<>();
        try (Connection c = DBConnection.getConnection(); Statement st = c.createStatement(); ResultSet rs = st.executeQuery("SELECT * FROM terrain ORDER BY id")) {
            while (rs.next()) liste.add(map(rs));
        }
        return liste;
    }

    public void modifier(Terrain o) throws SQLException {
        String sql = "UPDATE terrain SET id_proprietaire = ?, nom = ?, ville = ?, format_max = ?, prix_match = ? WHERE id = ?";
        try (Connection c = DBConnection.getConnection(); PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, o.getIdProprietaire());
            ps.setString(2, o.getNom());
            ps.setString(3, o.getVille());
            ps.setInt(4, o.getFormatMax());
            ps.setDouble(5, o.getPrixMatch());
            ps.setInt(6, o.getId());
            ps.executeUpdate();
        }
    }

    public void supprimer(int id) throws SQLException {
        try (Connection c = DBConnection.getConnection(); PreparedStatement ps = c.prepareStatement("DELETE FROM terrain WHERE id = ?")) {
            ps.setInt(1, id);
            ps.executeUpdate();
        }
    }

    /** Recherche avec filtres facultatifs (null = pas de filtre). */
    public List<Terrain> rechercher(String ville, Integer formatMin, Double prixMax) throws SQLException {
        StringBuilder sql = new StringBuilder("SELECT * FROM terrain WHERE 1=1");
        List<Object> params = new ArrayList<>();
        if (ville != null && !ville.isBlank()) { sql.append(" AND ville LIKE ?"); params.add("%" + ville + "%"); }
        if (formatMin != null) { sql.append(" AND format_max >= ?"); params.add(formatMin); }
        if (prixMax != null) { sql.append(" AND prix_match <= ?"); params.add(prixMax); }
        sql.append(" ORDER BY prix_match");
        List<Terrain> liste = new ArrayList<>();
        try (Connection c = DBConnection.getConnection(); PreparedStatement ps = c.prepareStatement(sql.toString())) {
            for (int i = 0; i < params.size(); i++) ps.setObject(i + 1, params.get(i));
            try (ResultSet rs = ps.executeQuery()) { while (rs.next()) liste.add(map(rs)); }
        }
        return liste;
    }

    public List<Terrain> listerParProprietaire(int idProprietaire) throws SQLException {
        List<Terrain> liste = new ArrayList<>();
        try (Connection c = DBConnection.getConnection(); PreparedStatement ps = c.prepareStatement("SELECT * FROM terrain WHERE id_proprietaire = ?")) {
            ps.setInt(1, idProprietaire);
            try (ResultSet rs = ps.executeQuery()) { while (rs.next()) liste.add(map(rs)); }
        }
        return liste;
    }

}
