package playmatch.view;

import playmatch.model.Utilisateur;
import playmatch.service.UtilisateurService;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;

/** Fenêtre principale : les onglets dépendent du rôle de l'utilisateur connecté. */
public class MainFrame extends JFrame {
    private final Utilisateur user;
    private final JLabel entete = new JLabel();
    private final UtilisateurService utilisateurs = new UtilisateurService();

    public MainFrame(Utilisateur user) {
        super("PlayMatch");
        this.user = user;
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setSize(1100, 680);
        setLocationRelativeTo(null);

        JPanel haut = new JPanel(new BorderLayout());
        haut.setBorder(new EmptyBorder(8, 14, 8, 14));
        entete.setFont(entete.getFont().deriveFont(Font.BOLD, 14f));
        JButton deconnexion = new JButton("Se déconnecter");
        deconnexion.addActionListener(e -> { new LoginFrame().setVisible(true); dispose(); });
        haut.add(entete, BorderLayout.WEST);
        haut.add(deconnexion, BorderLayout.EAST);

        JTabbedPane onglets = new JTabbedPane();
        switch (user.getRole()) {
            case JOUEUR -> {
                onglets.addTab("Terrains", new TerrainsPanel());
                onglets.addTab("Mes équipes", new EquipesPanel(user));
                onglets.addTab("Défis", new DefisPanel(user));
                onglets.addTab("Mes matchs", new MatchsPanel(user, this::rafraichirEntete));
                onglets.addTab("Portefeuille", new WalletPanel(user, this::rafraichirEntete));
            }
            case PROPRIETAIRE -> {
                onglets.addTab("Mes terrains", new MesTerrainsPanel(user));
                onglets.addTab("Réservations", new ReservationsPanel(user));
            }
            case ADMIN -> {
                onglets.addTab("Utilisateurs", new UtilisateursPanel(user));
                onglets.addTab("Terrains", new TerrainsPanel());
                onglets.addTab("Statistiques", new StatsPanel());
            }
        }
        // les données de l'onglet sont rechargées à chaque affichage
        onglets.addChangeListener(e -> {
            if (onglets.getSelectedComponent() instanceof Rafraichissable r) r.rafraichir();
            rafraichirEntete();
        });
        add(haut, BorderLayout.NORTH);
        add(onglets, BorderLayout.CENTER);
        rafraichirEntete();
    }

    private void rafraichirEntete() {
        try {
            user.setSolde(utilisateurs.trouver(user.getId()).getSolde());
        } catch (Exception ignored) { }
        String solde = user.getRole().name().equals("JOUEUR") ? "   |   Solde : " + String.format("%.2f", user.getSolde()) + " DT" : "";
        entete.setText(user.getNom() + "  (" + user.getRole() + ")" + solde);
    }
}
