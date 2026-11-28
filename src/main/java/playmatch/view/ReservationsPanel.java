package playmatch.view;

import playmatch.model.Utilisateur;
import playmatch.model.Vues.MatchInfo;
import playmatch.service.MatchService;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.List;

/** Espace du propriétaire : demandes de réservation, tenue du match et annulation. */
public class ReservationsPanel extends JPanel implements Rafraichissable {
    private final Utilisateur user;
    private final MatchService service = new MatchService();
    private final DefaultTableModel modele = Ui.modele("Id", "Match", "Terrain", "Date", "Heure", "Format", "Statut", "Joueurs ayant payé");
    private final JTable table = Ui.table(modele);
    private List<MatchInfo> matchs = List.of();

    public ReservationsPanel(Utilisateur user) {
        this.user = user;
        setLayout(new BorderLayout(0, 8));
        setBorder(new EmptyBorder(10, 10, 10, 10));

        JPanel boutons = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 4));
        JButton accepter = new JButton("Accepter la réservation");
        JButton rejeter = new JButton("Rejeter la réservation");
        JButton terminer = new JButton("Confirmer la tenue du match");
        JButton annuler = new JButton("Annuler (remboursement total)");
        JButton actualiser = new JButton("Actualiser");
        for (JButton b : new JButton[]{accepter, rejeter, terminer, annuler, actualiser}) boutons.add(b);

        accepter.addActionListener(e -> Ui.agir(this, () -> service.repondreReservation(match().id(), user.getId(), true), this::rafraichir));
        rejeter.addActionListener(e -> Ui.agir(this, () -> service.repondreReservation(match().id(), user.getId(), false), this::rafraichir));
        terminer.addActionListener(e -> Ui.agir(this, () -> {
            MatchInfo m = match();
            if (Ui.confirmer(this, "Confirmer que le match a bien eu lieu ? Les paiements seront libérés.")) {
                service.terminerMatch(m.id(), user.getId());
                Ui.info(this, "Match terminé : les paiements sont libérés.");
            }
        }, this::rafraichir));
        annuler.addActionListener(e -> Ui.agir(this, () -> {
            MatchInfo m = match();
            if (Ui.confirmer(this, "Annuler ce match ? Tous les joueurs seront remboursés intégralement.")) {
                service.annulerParProprietaire(m.id(), user.getId());
                Ui.info(this, "Match annulé : les joueurs ont été remboursés.");
            }
        }, this::rafraichir));
        actualiser.addActionListener(e -> rafraichir());

        add(boutons, BorderLayout.NORTH);
        add(new JScrollPane(table), BorderLayout.CENTER);
        rafraichir();
    }

    private MatchInfo match() throws playmatch.service.RegleMetierException { return matchs.get(Ui.ligne(table)); }

    @Override public void rafraichir() {
        try {
            matchs = service.matchsDuProprietaire(user.getId());
            modele.setRowCount(0);
            for (MatchInfo m : matchs)
                modele.addRow(new Object[]{m.id(), m.equipeA() + " contre " + m.equipeB(), m.terrain(), m.date().format(Ui.DATE),
                        m.debut().format(Ui.HEURE) + " - " + m.fin().format(Ui.HEURE), m.taille() + " contre " + m.taille(),
                        Ui.joli(m.statut()), m.nbPayes() + " / " + (2 * m.taille())});
        } catch (Exception e) {
            Ui.erreur(this, e);
        }
    }
}
