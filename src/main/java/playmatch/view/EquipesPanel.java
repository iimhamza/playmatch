package playmatch.view;

import playmatch.model.Utilisateur;
import playmatch.model.Vues.EquipeInfo;
import playmatch.model.Vues.MembreInfo;
import playmatch.service.EquipeService;
import playmatch.service.RegleMetierException;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.List;

/** Mes équipes : création, composition et suppression (capitaine). */
public class EquipesPanel extends JPanel implements Rafraichissable {
    private final Utilisateur user;
    private final EquipeService service = new EquipeService();
    private final DefaultTableModel modeleEquipes = Ui.modele("Équipe", "Capitaine", "Joueurs", "Gardien");
    private final DefaultTableModel modeleMembres = Ui.modele("Joueur", "E-mail", "Poste", "Niveau");
    private final JTable tEquipes = Ui.table(modeleEquipes);
    private final JTable tMembres = Ui.table(modeleMembres);
    private List<EquipeInfo> equipes = List.of();
    private List<MembreInfo> membres = List.of();
    private boolean chargement = false;

    public EquipesPanel(Utilisateur user) {
        this.user = user;
        setLayout(new BorderLayout(0, 8));
        setBorder(new EmptyBorder(10, 10, 10, 10));

        JPanel boutons = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 4));
        JButton creer = new JButton("Créer une équipe");
        JButton ajouter = new JButton("Ajouter un joueur");
        JButton retirer = new JButton("Retirer le joueur sélectionné");
        JButton supprimer = new JButton("Supprimer l'équipe");
        JButton actualiser = new JButton("Actualiser");
        for (JButton b : new JButton[]{creer, ajouter, retirer, supprimer, actualiser}) boutons.add(b);

        JScrollPane s1 = new JScrollPane(tEquipes), s2 = new JScrollPane(tMembres);
        s1.setBorder(BorderFactory.createTitledBorder("Mes équipes (le capitaine est le créateur)"));
        s2.setBorder(BorderFactory.createTitledBorder("Joueurs de l'équipe sélectionnée"));
        JSplitPane split = new JSplitPane(JSplitPane.VERTICAL_SPLIT, s1, s2);
        split.setResizeWeight(0.45);

        creer.addActionListener(e -> Ui.agir(this, () -> {
            String nom = JOptionPane.showInputDialog(this, "Nom de la nouvelle équipe :");
            if (nom != null) service.creerEquipe(user.getId(), nom);
        }, this::rafraichir));
        ajouter.addActionListener(e -> Ui.agir(this, () -> {
            EquipeInfo eq = equipe();
            String email = JOptionPane.showInputDialog(this, "E-mail du joueur à ajouter à " + eq.nom() + " :");
            if (email != null) service.ajouterMembre(user.getId(), eq.id(), email);
        }, this::rafraichir));
        retirer.addActionListener(e -> Ui.agir(this, () -> {
            EquipeInfo eq = equipe();
            MembreInfo m = membres.get(Ui.ligne(tMembres));
            if (Ui.confirmer(this, "Retirer " + m.nom() + " de l'équipe " + eq.nom() + " ?"))
                service.retirerMembre(user.getId(), eq.id(), m.idJoueur());
        }, this::rafraichir));
        supprimer.addActionListener(e -> Ui.agir(this, () -> {
            EquipeInfo eq = equipe();
            if (Ui.confirmer(this, "Supprimer l'équipe " + eq.nom() + " ?")) service.supprimerEquipe(user.getId(), eq.id());
        }, this::rafraichir));
        actualiser.addActionListener(e -> rafraichir());
        tEquipes.getSelectionModel().addListSelectionListener(e -> { if (!e.getValueIsAdjusting() && !chargement) chargerMembres(); });

        add(boutons, BorderLayout.NORTH);
        add(split, BorderLayout.CENTER);
        rafraichir();
    }

    private EquipeInfo equipe() throws RegleMetierException {
        int i = tEquipes.getSelectedRow();
        if (i < 0) throw new RegleMetierException("Sélectionnez d'abord une équipe dans la liste du haut");
        return equipes.get(i);
    }

    @Override public void rafraichir() {
        try {
            chargement = true;
            int ancienne = tEquipes.getSelectedRow();
            equipes = service.mesEquipes(user.getId());
            modeleEquipes.setRowCount(0);
            for (EquipeInfo e : equipes)
                modeleEquipes.addRow(new Object[]{e.nom(), e.nomCapitaine(), e.nbMembres() + " / 8", e.nbGardiens() > 0 ? "Oui" : "Non"});
            chargement = false;
            if (!equipes.isEmpty()) {
                int i = (ancienne >= 0 && ancienne < equipes.size()) ? ancienne : 0;
                tEquipes.setRowSelectionInterval(i, i);
            }
            chargerMembres();
        } catch (Exception e) {
            chargement = false;
            Ui.erreur(this, e);
        }
    }

    private void chargerMembres() {
        try {
            modeleMembres.setRowCount(0);
            int i = tEquipes.getSelectedRow();
            if (i < 0 || i >= equipes.size()) { membres = List.of(); return; }
            membres = service.membres(equipes.get(i).id());
            for (MembreInfo m : membres)
                modeleMembres.addRow(new Object[]{m.nom(), m.email(), Ui.joli(m.poste()), Ui.joli(m.niveau())});
        } catch (Exception e) {
            Ui.erreur(this, e);
        }
    }
}
