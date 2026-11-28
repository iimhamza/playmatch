package playmatch.view;

import playmatch.service.StatsService;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.Map;

/** Espace administrateur : statistiques de l'application. */
public class StatsPanel extends JPanel implements Rafraichissable {
    private final DefaultTableModel modele = Ui.modele("Indicateur", "Valeur");

    public StatsPanel() {
        setLayout(new BorderLayout(0, 8));
        setBorder(new EmptyBorder(10, 10, 10, 10));
        JButton actualiser = new JButton("Actualiser");
        actualiser.addActionListener(e -> rafraichir());
        JPanel haut = new JPanel(new FlowLayout(FlowLayout.LEFT));
        haut.add(actualiser);
        add(haut, BorderLayout.NORTH);
        add(new JScrollPane(Ui.table(modele)), BorderLayout.CENTER);
        rafraichir();
    }

    @Override public void rafraichir() {
        try {
            modele.setRowCount(0);
            for (Map.Entry<String, String> e : new StatsService().statistiques().entrySet())
                modele.addRow(new Object[]{e.getKey(), e.getValue()});
        } catch (Exception e) {
            Ui.erreur(this, e);
        }
    }
}
