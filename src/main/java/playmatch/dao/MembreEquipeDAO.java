package playmatch.dao;

import playmatch.model.Poste;
import playmatch.model.Role;
import playmatch.model.Utilisateur;
import playmatch.util.DBConnection;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

/** Table d'association membre_equipe (relation N:M entre équipes et joueurs). */
public class MembreEquipeDAO {

    public void ajouter(int idEquipe, int idJoueur) throws SQLException {
        try (Connection c = DBConnection.getConnection();
             PreparedStatement ps = c.prepareStatement("INSERT INTO membre_equipe (id_equipe, id_joueur) VALUES (?, ?)")) {
            ps.setInt(1, idEquipe);
            ps.setInt(2, idJoueur);
            ps.executeUpdate();
        }
    }

    public void retirer(int idEquipe, int idJoueur) throws SQLException {
        try (Connection c = DBConnection.getConnection();
             PreparedStatement ps = c.prepareStatement("DELETE FROM membre_equipe WHERE id_equipe = ? AND id_joueur = ?")) {
            ps.setInt(1, idEquipe);
            ps.setInt(2, idJoueur);
            ps.executeUpdate();
        }
    }

    /** Joueurs d'une équipe (jointure avec utilisateur). */
    public List<Utilisateur> listerJoueurs(int idEquipe) throws SQLException {
        List<Utilisateur> liste = new ArrayList<>();
        String sql = "SELECT u.* FROM membre_equipe me JOIN utilisateur u ON u.id = me.id_joueur WHERE me.id_equipe = ? ORDER BY u.nom";
        try (Connection c = DBConnection.getConnection(); PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, idEquipe);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    liste.add(new Utilisateur(rs.getInt("id"), rs.getString("nom"), rs.getString("email"),
                            rs.getString("mot_de_passe"), Role.valueOf(rs.getString("role")), rs.getDouble("solde")));
                }
            }
        }
        return liste;
    }

    public int compter(int idEquipe) throws SQLException {
        try (Connection c = DBConnection.getConnection();
             PreparedStatement ps = c.prepareStatement("SELECT COUNT(*) FROM membre_equipe WHERE id_equipe = ?")) {
            ps.setInt(1, idEquipe);
            try (ResultSet rs = ps.executeQuery()) { rs.next(); return rs.getInt(1); }
        }
    }

    /** Vrai si l'équipe a au moins un joueur au poste de gardien. */
    public boolean aUnGardien(int idEquipe) throws SQLException {
        String sql = "SELECT COUNT(*) FROM membre_equipe me JOIN profil_joueur p ON p.id_utilisateur = me.id_joueur "
                   + "WHERE me.id_equipe = ? AND p.poste = ?";
        try (Connection c = DBConnection.getConnection(); PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, idEquipe);
            ps.setString(2, Poste.GARDIEN.name());
            try (ResultSet rs = ps.executeQuery()) { rs.next(); return rs.getInt(1) > 0; }
        }
    }
}
