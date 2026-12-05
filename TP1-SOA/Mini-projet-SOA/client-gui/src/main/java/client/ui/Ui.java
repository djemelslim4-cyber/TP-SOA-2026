package client.ui;

import client.ServiceException;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.concurrent.ExecutionException;
import java.util.function.Consumer;
import java.util.function.Supplier;

/** Outils communs à l'interface : appels réseau hors du thread graphique et affichage des erreurs. */
public final class Ui {

    public static final Color ROUGE = new Color(176, 28, 46);
    public static final Color VERT = new Color(32, 128, 72);
    public static final Color ORANGE = new Color(214, 120, 0);

    public static final String[] GROUPES = {"O-", "O+", "A-", "A+", "B-", "B+", "AB-", "AB+"};
    public static final String[] PRODUITS = {"globules_rouges", "sang_total", "plasma", "plaquettes"};
    public static final String[] STATUTS = {"disponible", "reservee", "utilisee", "perimee"};

    private Ui() {}

    /**
     * Exécute un appel de service dans un SwingWorker (l'interface ne se fige pas),
     * puis passe le résultat à l'interface ; en cas d'erreur, affiche le message du serveur.
     */
    public static <T> void tache(Component parent, Supplier<T> appel, Consumer<T> succes) {
        parent.setCursor(Cursor.getPredefinedCursor(Cursor.WAIT_CURSOR));
        new SwingWorker<T, Void>() {
            @Override
            protected T doInBackground() {
                return appel.get();
            }

            @Override
            protected void done() {
                parent.setCursor(Cursor.getDefaultCursor());
                try {
                    succes.accept(get());
                } catch (ExecutionException e) {
                    erreur(parent, e.getCause());
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                }
            }
        }.execute();
    }

    public static void erreur(Component parent, Throwable t) {
        String msg = (t instanceof ServiceException) ? t.getMessage()
                : t.getClass().getSimpleName() + " : " + t.getMessage();
        client.SangLinkApp.statut("Erreur : " + msg.replace('\n', ' '));
        JOptionPane.showMessageDialog(parent, msg, "Erreur", JOptionPane.ERROR_MESSAGE);
    }

    /** Modèle de tableau non éditable. */
    public static DefaultTableModel modele(String... colonnes) {
        return new DefaultTableModel(colonnes, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
    }

    public static JComboBox<String> combo(boolean avecTous, String... valeurs) {
        JComboBox<String> c = new JComboBox<>();
        if (avecTous) c.addItem("(tous)");
        for (String v : valeurs) c.addItem(v);
        return c;
    }

    /** Valeur d'un filtre : null si "(tous)". */
    public static String filtre(JComboBox<String> c) {
        Object v = c.getSelectedItem();
        return (v == null || "(tous)".equals(v)) ? null : v.toString();
    }

    public static JButton bouton(String texte, Runnable action) {
        JButton b = new JButton(texte);
        b.addActionListener(e -> action.run());
        return b;
    }

    public static JLabel titre(String texte) {
        JLabel l = new JLabel(texte);
        l.setFont(l.getFont().deriveFont(Font.BOLD, 15f));
        l.setForeground(ROUGE);
        return l;
    }
}
