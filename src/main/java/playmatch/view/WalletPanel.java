package playmatch.view;

import playmatch.model.Utilisateur;
import playmatch.service.AuthService;
import playmatch.service.UtilisateurService;

import javax.swing.*;
import java.awt.*;

/** Portefeuille du joueur : consultation du solde et recharge simulée. */
public class WalletPanel extends JPanel implements Rafraichissable {
    private final Utilisateur user;
    private final Runnable surChangement;
    private final JLabel solde = new JLabel();
    private final JTextField montant = new JTextField(8);

    public WalletPanel(Utilisateur user, Runnable surChangement) {
        this.user = user;
        this.surChangement = surChangement;
        setLayout(new GridBagLayout());

        solde.setFont(solde.getFont().deriveFont(Font.BOLD, 24f));
        JButton recharger = new JButton("Recharger");
        GridBagConstraints g = Ui.gbc(0, 0); g.gridwidth = 3; g.anchor = GridBagConstraints.CENTER; add(solde, g);
        add(new JLabel("Montant à ajouter (DT) :"), Ui.gbc(0, 1));
        add(montant, Ui.gbc(1, 1));
        add(recharger, Ui.gbc(2, 1));
        g = Ui.gbc(0, 2); g.gridwidth = 3; add(new JLabel("Recharge simulée : aucun paiement réel n'est effectué."), g);

        recharger.addActionListener(e -> recharger());
        afficher();
    }

    private void recharger() {
        try {
            new AuthService().recharger(user.getId(), Ui.lireDouble(montant.getText(), "Montant"));
            montant.setText("");
            surChangement.run();
            afficher();
        } catch (Exception e) {
            Ui.erreur(this, e);
        }
    }

    @Override public void rafraichir() { afficher(); }

    private void afficher() {
        try {
            solde.setText("Solde : " + String.format("%.2f", new UtilisateurService().trouver(user.getId()).getSolde()) + " DT");
        } catch (Exception e) {
            Ui.erreur(this, e);
        }
    }
}
