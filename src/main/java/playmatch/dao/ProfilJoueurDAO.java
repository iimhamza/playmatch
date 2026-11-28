package playmatch.dao;

import playmatch.model.*;
import playmatch.util.DBConnection;

import java.sql.*;
import java.time.*;
import java.util.ArrayList;
import java.util.List;

/** Accès à la table profil_joueur (CRUD). */
public class ProfilJoueurDAO {

    private ProfilJoueur map(ResultSet rs) throws SQLException {
        ProfilJoueur o = new ProfilJoueur();
        o.setId(rs.getInt("id"));
        o.setIdUtilisateur(rs.getInt("id_utilisateur"));
        o.setPoste(Poste.valueOf(rs.getString("poste")));
        o.setNiveau(Niveau.valueOf(rs.getString("niveau")));
        o.setVille(rs.getString("ville"));
        return o;
    }

    public void creer(ProfilJoueur o) throws SQLException {
        String sql = "INSERT INTO profil_joueur (id_utilisateur, poste, niveau, ville) VALUES (?, ?, ?, ?)";
        try (Connection c = DBConnection.getConnection();
             PreparedStatement ps = c.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setInt(1, o.getIdUtilisateur());
            ps.setString(2, o.getPoste().name());
            ps.setString(3, o.getNiveau().name());
            ps.setString(4, o.getVille());
            ps.executeUpdate();
            try (ResultSet keys = ps.getGeneratedKeys()) { if (keys.next()) o.setId(keys.getInt(1)); }
        }
    }

    public ProfilJoueur trouverParId(int id) throws SQLException {
        try (Connection c = DBConnection.getConnection(); PreparedStatement ps = c.prepareStatement("SELECT * FROM profil_joueur WHERE id = ?")) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) { return rs.next() ? map(rs) : null; }
        }
    }

    public List<ProfilJoueur> listerTous() throws SQLException {
        List<ProfilJoueur> liste = new ArrayList<>();
        try (Connection c = DBConnection.getConnection(); Statement st = c.createStatement(); ResultSet rs = st.executeQuery("SELECT * FROM profil_joueur ORDER BY id")) {
            while (rs.next()) liste.add(map(rs));
        }
        return liste;
    }

    public void modifier(ProfilJoueur o) throws SQLException {
        String sql = "UPDATE profil_joueur SET id_utilisateur = ?, poste = ?, niveau = ?, ville = ? WHERE id = ?";
        try (Connection c = DBConnection.getConnection(); PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, o.getIdUtilisateur());
            ps.setString(2, o.getPoste().name());
            ps.setString(3, o.getNiveau().name());
            ps.setString(4, o.getVille());
            ps.setInt(5, o.getId());
            ps.executeUpdate();
        }
    }

    public void supprimer(int id) throws SQLException {
        try (Connection c = DBConnection.getConnection(); PreparedStatement ps = c.prepareStatement("DELETE FROM profil_joueur WHERE id = ?")) {
            ps.setInt(1, id);
            ps.executeUpdate();
        }
    }

}
