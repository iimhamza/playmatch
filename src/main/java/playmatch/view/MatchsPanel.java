package playmatch.view;

import playmatch.model.Terrain;
import playmatch.model.Utilisateur;
import playmatch.model.Vues.DefiInfo;
import playmatch.model.Vues.MatchInfo;
import playmatch.service.MatchService;
import playmatch.service.RegleMetierException;
import playmatch.service.TarifService;
import playmatch.service.TerrainService;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.time.LocalDate;
import java.time.LocalTime;
import java.time.format.DateTimeParseException;
import java.util.List;

/** Mes matchs : réserver un terrain, payer sa part, annuler. */
public class MatchsPanel extends JPanel implements Rafraichissable {
    private final Utilisateur user;
    private final Runnable surChangement;
    private final MatchService service = new MatchService();
    private final DefaultTableModel modele = Ui.modele("Id", "Match", "Terrain", "Date", "Heure", "Format", "Statut",
            "Joueurs ayant payé", "Mon paiement", "Ma part (DT)");
    private final JTable table = Ui.table(modele);
    private List<MatchInfo> matchs = List.of();

    public MatchsPanel(Utilisateur user, Runnable surChangement) {
        this.user = user;
        this.surChangement = surChangement;
        setLayout(new BorderLayout(0, 8));
        setBorder(new EmptyBorder(10, 10, 10, 10));

        JPanel boutons = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 4));
        JButton reserver = new JButton("Réserver un terrain (capitaine)");
        JButton payer = new JButton("Payer ma part");
        JButton annuler = new JButton("Annuler le match (capitaine)");
        JButton actualiser = new JButton("Actualiser");
        for (JButton b : new JButton[]{reserver, payer, annuler, actualiser}) boutons.add(b);

        reserver.addActionListener(e -> Ui.agir(this, this::reserver, this::rafraichir));
        payer.addActionListener(e -> Ui.agir(this, this::payer, this::rafraichir));
        annuler.addActionListener(e -> Ui.agir(this, this::annuler, this::rafraichir));
        actualiser.addActionListener(e -> rafraichir());

        add(boutons, BorderLayout.NORTH);
        add(new JScrollPane(table), BorderLayout.CENTER);
        add(new JLabel("<html>Remboursement si vous annulez : 100 % plus de 24 h avant, 50 % de la part du terrain entre 24 h et 2 h "
                + "(frais non remboursés), rien à moins de 2 h. Si le propriétaire annule, tout est remboursé.</html>"), BorderLayout.SOUTH);
        rafraichir();
    }

    private void reserver() throws Exception {
        List<DefiInfo> dispo = service.defisReservables(user.getId());
        if (dispo.isEmpty()) throw new RegleMetierException("Aucun défi accepté à réserver. Lancez un défi et attendez que l'adversaire l'accepte.");
        List<Terrain> terrains = new TerrainService().rechercher(null, null, null);

        JComboBox<DefiInfo> cDefi = new JComboBox<>(dispo.toArray(new DefiInfo[0]));
        JComboBox<Terrain> cTerrain = new JComboBox<>(terrains.toArray(new Terrain[0]));
        cTerrain.setRenderer(new DefaultListCellRenderer() {
            @Override public Component getListCellRendererComponent(JList<?> l, Object v, int i, boolean s, boolean f) {
                super.getListCellRendererComponent(l, v, i, s, f);
                if (v instanceof Terrain t) setText(t.getNom() + " – " + t.getVille() + " – format max " + t.getFormatMax()
                        + " – " + String.format("%.2f", t.getPrixMatch()) + " DT le match");
                return this;
            }
        });
        JTextField date = new JTextField(LocalDate.now().plusDays(7).toString(), 12);
        JTextField heure = new JTextField("18:00", 12);

        JPanel f = new JPanel(new GridBagLayout());
        String[] libs = {"Défi", "Terrain", "Date (AAAA-MM-JJ)", "Heure de début (HH:MM)"};
        Component[] champs = {cDefi, cTerrain, date, heure};
        for (int i = 0; i < libs.length; i++) { f.add(new JLabel(libs[i]), Ui.gbc(0, i)); f.add(champs[i], Ui.gbc(1, i)); }
        GridBagConstraints g = Ui.gbc(0, 4); g.gridwidth = 2;
        f.add(new JLabel("Durée fixe : 1h30. Le propriétaire doit ensuite confirmer la réservation."), g);

        if (JOptionPane.showConfirmDialog(this, f, "Demander une réservation", JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE)
                != JOptionPane.OK_OPTION) return;
        LocalDate d;
        LocalTime h;
        try {
            d = LocalDate.parse(date.getText().trim());
            h = LocalTime.parse(heure.getText().trim());
        } catch (DateTimeParseException ex) {
            throw new RegleMetierException("Date ou heure invalide (formats : 2026-12-20 et 18:00)");
        }
        service.demanderReservation(user.getId(), ((DefiInfo) cDefi.getSelectedItem()).id(),
                ((Terrain) cTerrain.getSelectedItem()).getId(), d, h);
        Ui.info(this, "Demande envoyée au propriétaire du terrain.");
    }

    private MatchInfo match() throws RegleMetierException { return matchs.get(Ui.ligne(table)); }

    private void payer() throws Exception {
        MatchInfo m = match();
        double total = TarifService.total(m.prixMatch(), m.taille());
        if (!Ui.confirmer(this, String.format("Payer %.2f DT (part du terrain + 5 %% de frais) pour %s contre %s ?\n"
                + "L'argent est bloqué jusqu'au match.", total, m.equipeA(), m.equipeB()))) return;
        service.payer(m.id(), user.getId());
        surChangement.run();
        Ui.info(this, "Paiement effectué.");
    }

    private void annuler() throws Exception {
        MatchInfo m = match();
        if (!Ui.confirmer(this, "Annuler le match " + m.equipeA() + " contre " + m.equipeB() + " ?\n"
                + "Tous les joueurs seront remboursés selon le délai d'annulation.")) return;
        service.annulerParCapitaine(m.id(), user.getId());
        surChangement.run();
        Ui.info(this, "Match annulé. Les paiements ont été remboursés.");
    }

    @Override public void rafraichir() {
        try {
            matchs = service.matchsDuJoueur(user.getId());
            modele.setRowCount(0);
            for (MatchInfo m : matchs)
                modele.addRow(new Object[]{m.id(), m.equipeA() + " contre " + m.equipeB(), m.terrain(), m.date().format(Ui.DATE),
                        m.debut().format(Ui.HEURE) + " - " + m.fin().format(Ui.HEURE), m.taille() + " contre " + m.taille(),
                        Ui.joli(m.statut()), m.nbPayes() + " / " + (2 * m.taille()),
                        m.monPaiement() == null ? "Non payé" : Ui.joli(m.monPaiement()),
                        String.format("%.2f", TarifService.total(m.prixMatch(), m.taille()))});
        } catch (Exception e) {
            Ui.erreur(this, e);
        }
    }
}
