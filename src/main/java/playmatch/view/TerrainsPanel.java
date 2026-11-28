package playmatch.view;

import playmatch.model.Terrain;
import playmatch.service.RegleMetierException;
import playmatch.service.TarifService;
import playmatch.service.TerrainService;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;
import java.awt.*;

/** Liste des terrains avec recherche et filtres (ville, format minimal, prix maximal). */
public class TerrainsPanel extends JPanel {
    private final TerrainService service = new TerrainService();
    private final JTextField ville = new JTextField(10);
    private final JCheckBox filtreFormat = new JCheckBox("Format min. :");
    private final JSpinner formatMin = new JSpinner(new SpinnerNumberModel(5, 5, 8, 1));
    private final JTextField prixMax = new JTextField(6);
    private final DefaultTableModel modele = Ui.modele("Terrain", "Ville", "Format max", "Prix du match (DT)",
            "Par joueur 5 contre 5 (DT)", "Par joueur 7 contre 7 (DT)");

    public TerrainsPanel() {
        setLayout(new BorderLayout(0, 8));
        setBorder(new EmptyBorder(10, 10, 10, 10));

        JPanel filtres = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 4));
        filtres.add(new JLabel("Ville :")); filtres.add(ville);
        filtres.add(filtreFormat); filtres.add(formatMin);
        filtres.add(new JLabel("Prix max. du match :")); filtres.add(prixMax);
        JButton chercher = new JButton("Rechercher");
        JButton reset = new JButton("Réinitialiser");
        filtres.add(chercher); filtres.add(reset);

        JTable table = Ui.table(modele);
        table.setAutoCreateRowSorter(true);      // tri en cliquant sur les en-têtes

        chercher.addActionListener(e -> charger());
        reset.addActionListener(e -> { ville.setText(""); prixMax.setText(""); filtreFormat.setSelected(false); charger(); });
        ville.addActionListener(e -> charger());

        add(filtres, BorderLayout.NORTH);
        add(new JScrollPane(table), BorderLayout.CENTER);
        add(new JLabel("Prix par joueur = prix du match ÷ nombre de joueurs, plus 5 % de frais."), BorderLayout.SOUTH);
        charger();
    }

    private void charger() {
        try {
            Double pm = prixMax.getText().isBlank() ? null : Ui.lireDouble(prixMax.getText(), "Prix max.");
            Integer fm = filtreFormat.isSelected() ? (Integer) formatMin.getValue() : null;
            modele.setRowCount(0);
            for (Terrain t : service.rechercher(ville.getText().trim(), fm, pm)) {
                String p7 = t.getFormatMax() >= 7 ? String.format("%.2f", TarifService.total(t.getPrixMatch(), 7)) : "-";
                modele.addRow(new Object[]{t.getNom(), t.getVille(), t.getFormatMax(),
                        String.format("%.2f", t.getPrixMatch()),
                        String.format("%.2f", TarifService.total(t.getPrixMatch(), 5)), p7});
            }
        } catch (RegleMetierException e) {
            Ui.erreur(this, e);
        } catch (Exception e) {
            Ui.erreur(this, e);
        }
    }
}
