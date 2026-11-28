package playmatch.dao;

import playmatch.model.*;
import playmatch.util.DBConnection;

import java.sql.*;
import java.time.*;
import java.util.ArrayList;
import java.util.List;

/** Accès à la table paiement (CRUD). */
public class PaiementDAO {

    private Paiement map(ResultSet rs) throws SQLException {
        Paiement o = new Paiement();
        o.setId(rs.getInt("id"));
        o.setIdJoueur(rs.getInt("id_joueur"));
        o.setIdMatch(rs.getInt("id_match"));
        o.setMontantTerrain(rs.getDouble("montant_terrain"));
        o.setFraisApp(rs.getDouble("frais_app"));
        o.setMontantRembourse(rs.getDouble("montant_rembourse"));
        o.setStatut(StatutPaiement.valueOf(rs.getString("statut")));
        o.setDatePaiement(rs.getTimestamp("date_paiement").toLocalDateTime());
        return o;
    }

    public void creer(Paiement o) throws SQLException {
        String sql = "INSERT INTO paiement (id_joueur, id_match, montant_terrain, frais_app, montant_rembourse, statut) VALUES (?, ?, ?, ?, ?, ?)";
        try (Connection c = DBConnection.getConnection();
             PreparedStatement ps = c.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setInt(1, o.getIdJoueur());
            ps.setInt(2, o.getIdMatch());
            ps.setDouble(3, o.getMontantTerrain());
            ps.setDouble(4, o.getFraisApp());
            ps.setDouble(5, o.getMontantRembourse());
            ps.setString(6, o.getStatut().name());
            ps.executeUpdate();
            try (ResultSet keys = ps.getGeneratedKeys()) { if (keys.next()) o.setId(keys.getInt(1)); }
        }
    }

    public Paiement trouverParId(int id) throws SQLException {
        try (Connection c = DBConnection.getConnection(); PreparedStatement ps = c.prepareStatement("SELECT * FROM paiement WHERE id = ?")) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) { return rs.next() ? map(rs) : null; }
        }
    }

    public List<Paiement> listerTous() throws SQLException {
        List<Paiement> liste = new ArrayList<>();
        try (Connection c = DBConnection.getConnection(); Statement st = c.createStatement(); ResultSet rs = st.executeQuery("SELECT * FROM paiement ORDER BY id")) {
            while (rs.next()) liste.add(map(rs));
        }
        return liste;
    }

    public void modifier(Paiement o) throws SQLException {
        String sql = "UPDATE paiement SET id_joueur = ?, id_match = ?, montant_terrain = ?, frais_app = ?, montant_rembourse = ?, statut = ? WHERE id = ?";
        try (Connection c = DBConnection.getConnection(); PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, o.getIdJoueur());
            ps.setInt(2, o.getIdMatch());
            ps.setDouble(3, o.getMontantTerrain());
            ps.setDouble(4, o.getFraisApp());
            ps.setDouble(5, o.getMontantRembourse());
            ps.setString(6, o.getStatut().name());
            ps.setInt(7, o.getId());
            ps.executeUpdate();
        }
    }

    public void supprimer(int id) throws SQLException {
        try (Connection c = DBConnection.getConnection(); PreparedStatement ps = c.prepareStatement("DELETE FROM paiement WHERE id = ?")) {
            ps.setInt(1, id);
            ps.executeUpdate();
        }
    }

    public List<Paiement> listerParMatch(int idMatch) throws SQLException {
        List<Paiement> liste = new ArrayList<>();
        try (Connection c = DBConnection.getConnection(); PreparedStatement ps = c.prepareStatement("SELECT * FROM paiement WHERE id_match = ?")) {
            ps.setInt(1, idMatch);
            try (ResultSet rs = ps.executeQuery()) { while (rs.next()) liste.add(map(rs)); }
        }
        return liste;
    }

    public List<Paiement> listerParJoueur(int idJoueur) throws SQLException {
        List<Paiement> liste = new ArrayList<>();
        try (Connection c = DBConnection.getConnection(); PreparedStatement ps = c.prepareStatement("SELECT * FROM paiement WHERE id_joueur = ? ORDER BY date_paiement DESC")) {
            ps.setInt(1, idJoueur);
            try (ResultSet rs = ps.executeQuery()) { while (rs.next()) liste.add(map(rs)); }
        }
        return liste;
    }

}
