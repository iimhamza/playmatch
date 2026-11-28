package playmatch.view;

import playmatch.model.Terrain;
import playmatch.model.Utilisateur;
import playmatch.service.TerrainService;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.List;

/** Espace du propriétaire : CRUD de ses terrains. */
public class MesTerrainsPanel extends JPanel {
    private final Utilisateur user;
    private final TerrainService service = new TerrainService();
    private final DefaultTableModel modele = Ui.modele("Id", "Terrain", "Ville", "Format max", "Prix du match (DT)");
    private final JTable table = Ui.table(modele);
    private final JTextField nom = new JTextField(14), ville = new JTextField(10), prix = new JTextField(7);
    private final JSpinner format = new JSpinner(new SpinnerNumberModel(5, 5, 8, 1));
    private List<Terrain> terrains = List.of();

    public MesTerrainsPanel(Utilisateur user) {
        this.user = user;
        setLayout(new BorderLayout(0, 8));
        setBorder(new EmptyBorder(10, 10, 10, 10));

        JPanel form = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 4));
        form.add(new JLabel("Nom")); form.add(nom);
        form.add(new JLabel("Ville")); form.add(ville);
        form.add(new JLabel("Format max")); form.add(format);
        form.add(new JLabel("Prix du match (DT)")); form.add(prix);
        JButton ajouter = new JButton("Ajouter"), modifier = new JButton("Modifier"), supprimer = new JButton("Supprimer");
        form.add(ajouter); form.add(modifier); form.add(supprimer);

        table.getSelectionModel().addListSelectionListener(e -> remplirFormulaire());
        ajouter.addActionListener(e -> executer(() ->
                service.ajouter(user.getId(), nom.getText(), ville.getText(), (Integer) format.getValue(), Ui.lireDouble(prix.getText(), "Prix"))));
        modifier.addActionListener(e -> executer(() -> {
            service.modifier(user.getId(), selection().getId(), nom.getText(), ville.getText(),
                    (Integer) format.getValue(), Ui.lireDouble(prix.getText(), "Prix"));
            return null;
        }));
        supprimer.addActionListener(e -> executer(() -> { service.supprimer(user.getId(), selection().getId()); return null; }));

        add(form, BorderLayout.NORTH);
        add(new JScrollPane(table), BorderLayout.CENTER);
        charger();
    }

    private interface Action { Object run() throws Exception; }

    private void executer(Action a) {
        try { a.run(); charger(); viderFormulaire(); } catch (Exception e) { Ui.erreur(this, e); }
    }

    private Terrain selection() throws playmatch.service.RegleMetierException {
        int i = table.getSelectedRow();
        if (i < 0) throw new playmatch.service.RegleMetierException("Sélectionnez d'abord un terrain dans la liste");
        return terrains.get(i);
    }

    private void charger() {
        try {
            terrains = service.listerParProprietaire(user.getId());
            modele.setRowCount(0);
            for (Terrain t : terrains)
                modele.addRow(new Object[]{t.getId(), t.getNom(), t.getVille(), t.getFormatMax(), String.format("%.2f", t.getPrixMatch())});
        } catch (Exception e) { Ui.erreur(this, e); }
    }

    private void remplirFormulaire() {
        int i = table.getSelectedRow();
        if (i < 0 || i >= terrains.size()) return;
        Terrain t = terrains.get(i);
        nom.setText(t.getNom()); ville.setText(t.getVille());
        format.setValue(t.getFormatMax()); prix.setText(String.valueOf(t.getPrixMatch()));
    }

    private void viderFormulaire() { nom.setText(""); ville.setText(""); prix.setText(""); table.clearSelection(); }
}
