package playmatch.view;

import playmatch.model.*;
import playmatch.service.AuthService;
import playmatch.service.ProfilService;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;

public class LoginFrame extends JFrame {
    private final JTextField email = new JTextField(20);
    private final JPasswordField mdp = new JPasswordField(20);
    private final AuthService auth = new AuthService();

    public LoginFrame() {
        super("PlayMatch – Connexion");
        setDefaultCloseOperation(EXIT_ON_CLOSE);

        JPanel p = new JPanel(new GridBagLayout());
        p.setBorder(new EmptyBorder(24, 36, 24, 36));
        JLabel titre = new JLabel("PlayMatch", SwingConstants.CENTER);
        titre.setFont(titre.getFont().deriveFont(Font.BOLD, 28f));
        JLabel sous = new JLabel("Réservation de matchs de football", SwingConstants.CENTER);

        GridBagConstraints g = Ui.gbc(0, 0); g.gridwidth = 2; p.add(titre, g);
        g = Ui.gbc(0, 1); g.gridwidth = 2; g.insets = new Insets(0, 6, 18, 6); p.add(sous, g);
        p.add(new JLabel("E-mail"), Ui.gbc(0, 2));  p.add(email, Ui.gbc(1, 2));
        p.add(new JLabel("Mot de passe"), Ui.gbc(0, 3)); p.add(mdp, Ui.gbc(1, 3));

        JButton connexion = new JButton("Se connecter");
        JButton inscription = new JButton("Créer un compte");
        g = Ui.gbc(0, 4); g.gridwidth = 2; p.add(connexion, g);
        g = Ui.gbc(0, 5); g.gridwidth = 2; p.add(inscription, g);

        connexion.addActionListener(e -> seConnecter());
        mdp.addActionListener(e -> seConnecter());
        inscription.addActionListener(e -> ouvrirInscription());

        setContentPane(p);
        getRootPane().setDefaultButton(connexion);
        pack();
        setLocationRelativeTo(null);
    }

    private void seConnecter() {
        try {
            Utilisateur u = auth.connecter(email.getText().trim(), new String(mdp.getPassword()));
            new MainFrame(u).setVisible(true);
            dispose();
        } catch (Exception ex) {
            Ui.erreur(this, ex);
        }
    }

    private void ouvrirInscription() {
        JTextField nom = new JTextField(16), mail = new JTextField(16), ville = new JTextField(16);
        JPasswordField pass = new JPasswordField(16);
        JComboBox<String> role = new JComboBox<>(new String[]{"Joueur", "Propriétaire de stade"});
        JComboBox<Poste> poste = new JComboBox<>(Poste.values());
        JComboBox<Niveau> niveau = new JComboBox<>(Niveau.values());

        JPanel f = new JPanel(new GridBagLayout());
        String[] libs = {"Nom", "E-mail", "Mot de passe", "Je suis", "Poste (joueur)", "Niveau (joueur)", "Ville (joueur)"};
        Component[] champs = {nom, mail, pass, role, poste, niveau, ville};
        for (int i = 0; i < libs.length; i++) { f.add(new JLabel(libs[i]), Ui.gbc(0, i)); f.add(champs[i], Ui.gbc(1, i)); }

        if (JOptionPane.showConfirmDialog(this, f, "Créer un compte", JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE)
                != JOptionPane.OK_OPTION) return;
        try {
            boolean joueur = role.getSelectedIndex() == 0;
            Utilisateur u = auth.inscrire(nom.getText(), mail.getText().trim(), new String(pass.getPassword()),
                    joueur ? Role.JOUEUR : Role.PROPRIETAIRE);
            if (joueur) new ProfilService().creerProfil(u.getId(), (Poste) poste.getSelectedItem(),
                    (Niveau) niveau.getSelectedItem(), ville.getText());
            Ui.info(this, "Compte créé. Vous pouvez vous connecter.");
            email.setText(mail.getText().trim());
        } catch (Exception ex) {
            Ui.erreur(this, ex);
        }
    }
}
