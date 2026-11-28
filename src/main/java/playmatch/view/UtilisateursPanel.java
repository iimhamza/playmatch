package playmatch.view;

import playmatch.model.Utilisateur;
import playmatch.service.UtilisateurService;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.List;

/** Espace administrateur : liste et suppression des comptes. */
public class UtilisateursPanel extends JPanel {
    private final Utilisateur admin;
    private final UtilisateurService service = new UtilisateurService();
    private final DefaultTableModel modele = Ui.modele("Id", "Nom", "E-mail", "Rôle", "Solde (DT)");
    private final JTable table = Ui.table(modele);
    private List<Utilisateur> liste = List.of();

    public UtilisateursPanel(Utilisateur admin) {
        this.admin = admin;
        setLayout(new BorderLayout(0, 8));
        setBorder(new EmptyBorder(10, 10, 10, 10));
        JButton supprimer = new JButton("Supprimer le compte sélectionné");
        JButton actualiser = new JButton("Actualiser");
        JPanel haut = new JPanel(new FlowLayout(FlowLayout.LEFT));
        haut.add(supprimer); haut.add(actualiser);

        supprimer.addActionListener(e -> supprimer());
        actualiser.addActionListener(e -> charger());
        table.setAutoCreateRowSorter(true);
        add(haut, BorderLayout.NORTH);
        add(new JScrollPane(table), BorderLayout.CENTER);
        charger();
    }

    private void supprimer() {
        int vue = table.getSelectedRow();
        if (vue < 0) { Ui.erreur(this, "Sélectionnez d'abord un utilisateur"); return; }
        int id = (Integer) modele.getValueAt(table.convertRowIndexToModel(vue), 0);
        if (JOptionPane.showConfirmDialog(this, "Supprimer ce compte ?", "Confirmation", JOptionPane.YES_NO_OPTION) != JOptionPane.YES_OPTION) return;
        try { service.supprimer(admin.getId(), id); charger(); } catch (Exception e) { Ui.erreur(this, e); }
    }

    private void charger() {
        try {
            liste = service.lister();
            modele.setRowCount(0);
            for (Utilisateur u : liste)
                modele.addRow(new Object[]{u.getId(), u.getNom(), u.getEmail(), u.getRole(), String.format("%.2f", u.getSolde())});
        } catch (Exception e) { Ui.erreur(this, e); }
    }
}
