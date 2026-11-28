package playmatch.view;

import playmatch.model.Utilisateur;
import playmatch.model.Vues.DefiInfo;
import playmatch.model.Vues.EquipeInfo;
import playmatch.service.EquipeService;
import playmatch.service.MatchService;
import playmatch.service.RegleMetierException;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

/** Défis : le capitaine lance un défi, le capitaine adverse accepte ou refuse. */
public class DefisPanel extends JPanel implements Rafraichissable {
    private final Utilisateur user;
    private final MatchService matchService = new MatchService();
    private final EquipeService equipeService = new EquipeService();
    private final JComboBox<EquipeInfo> mesEquipes = new JComboBox<>();
    private final JComboBox<EquipeInfo> adversaires = new JComboBox<>();
    private final DefaultTableModel modele = Ui.modele("Id", "Équipe défiante", "Équipe défiée", "Statut", "Date");
    private final JTable table = Ui.table(modele);
    private List<DefiInfo> defis = List.of();

    public DefisPanel(Utilisateur user) {
        this.user = user;
        setLayout(new BorderLayout(0, 8));
        setBorder(new EmptyBorder(10, 10, 10, 10));

        JPanel lancer = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 4));
        lancer.setBorder(BorderFactory.createTitledBorder("Lancer un défi (réservé aux capitaines)"));
        JButton envoyer = new JButton("Lancer le défi");
        lancer.add(new JLabel("Mon équipe :")); lancer.add(mesEquipes);
        lancer.add(new JLabel("contre :")); lancer.add(adversaires); lancer.add(envoyer);

        JPanel reponse = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 4));
        JButton accepter = new JButton("Accepter"), refuser = new JButton("Refuser");
        JButton annuler = new JButton("Annuler mon défi"), actualiser = new JButton("Actualiser");
        for (JButton b : new JButton[]{accepter, refuser, annuler, actualiser}) reponse.add(b);

        JPanel haut = new JPanel(new BorderLayout());
        haut.add(lancer, BorderLayout.NORTH);
        haut.add(reponse, BorderLayout.SOUTH);

        envoyer.addActionListener(e -> Ui.agir(this, () -> {
            EquipeInfo a = (EquipeInfo) mesEquipes.getSelectedItem(), b = (EquipeInfo) adversaires.getSelectedItem();
            if (a == null) throw new RegleMetierException("Vous n'êtes capitaine d'aucune équipe : créez d'abord une équipe");
            if (b == null) throw new RegleMetierException("Aucune équipe adverse disponible");
            matchService.lancerDefi(user.getId(), a.id(), b.id());
            Ui.info(this, "Défi envoyé. Le capitaine de " + b.nom() + " doit maintenant l'accepter.");
        }, this::rafraichir));
        accepter.addActionListener(e -> Ui.agir(this, () -> matchService.repondreDefi(defis.get(Ui.ligne(table)).id(), user.getId(), true), this::rafraichir));
        refuser.addActionListener(e -> Ui.agir(this, () -> matchService.repondreDefi(defis.get(Ui.ligne(table)).id(), user.getId(), false), this::rafraichir));
        annuler.addActionListener(e -> Ui.agir(this, () -> matchService.annulerDefi(defis.get(Ui.ligne(table)).id(), user.getId()), this::rafraichir));
        actualiser.addActionListener(e -> rafraichir());

        add(haut, BorderLayout.NORTH);
        add(new JScrollPane(table), BorderLayout.CENTER);
        add(new JLabel("Règles : équipes de 5 à 8 joueurs, même nombre de joueurs de chaque côté, un gardien dans chaque équipe."), BorderLayout.SOUTH);
        rafraichir();
    }

    @Override public void rafraichir() {
        try {
            List<EquipeInfo> miennes = equipeService.mesEquipes(user.getId());
            Set<Integer> idsMiennes = new HashSet<>();
            for (EquipeInfo e : miennes) idsMiennes.add(e.id());
            mesEquipes.removeAllItems();
            for (EquipeInfo e : miennes) if (e.idCapitaine() == user.getId()) mesEquipes.addItem(e);
            adversaires.removeAllItems();
            for (EquipeInfo e : equipeService.toutesLesEquipes()) if (!idsMiennes.contains(e.id())) adversaires.addItem(e);

            defis = new ArrayList<>(matchService.defisDuJoueur(user.getId()));
            modele.setRowCount(0);
            for (DefiInfo d : defis)
                modele.addRow(new Object[]{d.id(), d.nomDefiante(), d.nomDefiee(), Ui.joli(d.statut()), d.date().format(Ui.DATE)});
        } catch (Exception e) {
            Ui.erreur(this, e);
        }
    }
}
