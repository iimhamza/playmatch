package playmatch.view;

import playmatch.service.RegleMetierException;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;

/** Petits utilitaires d'interface. */
final class Ui {
    private Ui() { }

    static void erreur(Component parent, Exception e) {
        String msg = (e instanceof RegleMetierException) ? e.getMessage() : "Erreur technique : " + e.getMessage();
        JOptionPane.showMessageDialog(parent, msg, "Erreur", JOptionPane.ERROR_MESSAGE);
    }

    static void erreur(Component parent, String msg) {
        JOptionPane.showMessageDialog(parent, msg, "Erreur", JOptionPane.ERROR_MESSAGE);
    }

    static void info(Component parent, String msg) {
        JOptionPane.showMessageDialog(parent, msg, "Information", JOptionPane.INFORMATION_MESSAGE);
    }

    static DefaultTableModel modele(String... colonnes) {
        return new DefaultTableModel(colonnes, 0) {
            @Override public boolean isCellEditable(int r, int c) { return false; }
        };
    }

    static JTable table(DefaultTableModel m) {
        JTable t = new JTable(m);
        t.setRowHeight(26);
        t.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        t.getTableHeader().setReorderingAllowed(false);
        return t;
    }

    static double lireDouble(String texte, String champ) throws playmatch.service.RegleMetierException {
        try {
            return Double.parseDouble(texte.trim().replace(',', '.'));
        } catch (NumberFormatException e) {
            throw new playmatch.service.RegleMetierException(champ + " : nombre invalide");
        }
    }

    interface Action { void run() throws Exception; }

    /** Exécute une action, affiche l'erreur éventuelle, puis rafraîchit l'écran. */
    static void agir(Component parent, Action action, Runnable apres) {
        try { action.run(); } catch (Exception e) { erreur(parent, e); }
        if (apres != null) apres.run();
    }

    /** Index (dans le modèle) de la ligne sélectionnée, ou erreur si rien n'est sélectionné. */
    static int ligne(JTable table) throws RegleMetierException {
        int vue = table.getSelectedRow();
        if (vue < 0) throw new RegleMetierException("Sélectionnez d'abord une ligne dans la liste");
        return table.convertRowIndexToModel(vue);
    }

    static boolean confirmer(Component parent, String message) {
        return JOptionPane.showConfirmDialog(parent, message, "Confirmation", JOptionPane.YES_NO_OPTION) == JOptionPane.YES_OPTION;
    }

    static final java.time.format.DateTimeFormatter DATE = java.time.format.DateTimeFormatter.ofPattern("dd/MM/yyyy");
    static final java.time.format.DateTimeFormatter HEURE = java.time.format.DateTimeFormatter.ofPattern("HH:mm");

    /** Libellé lisible d'un statut stocké en base. */
    static String joli(String statut) {
        if (statut == null) return "-";
        return switch (statut) {
            case "ENVOYE" -> "Envoyé";
            case "ACCEPTE" -> "Accepté";
            case "REFUSE" -> "Refusé";
            case "EXPIRE" -> "Annulé";
            case "EN_ATTENTE_PROPRIETAIRE" -> "En attente du propriétaire";
            case "REJETE" -> "Rejeté";
            case "CONFIRME" -> "Confirmé";
            case "JOUE" -> "Joué";
            case "ANNULE" -> "Annulé";
            case "EN_ATTENTE" -> "Bloqué (en attente)";
            case "LIBERE" -> "Libéré";
            case "REMBOURSE" -> "Remboursé";
            case "GARDIEN" -> "Gardien";
            case "DEFENSEUR" -> "Défenseur";
            case "MILIEU" -> "Milieu";
            case "ATTAQUANT" -> "Attaquant";
            case "DEBUTANT" -> "Débutant";
            case "INTERMEDIAIRE" -> "Intermédiaire";
            case "AVANCE" -> "Avancé";
            default -> statut;
        };
    }

    static GridBagConstraints gbc(int x, int y) {
        GridBagConstraints g = new GridBagConstraints();
        g.gridx = x; g.gridy = y;
        g.insets = new Insets(5, 6, 5, 6);
        g.fill = GridBagConstraints.HORIZONTAL;
        return g;
    }
}
