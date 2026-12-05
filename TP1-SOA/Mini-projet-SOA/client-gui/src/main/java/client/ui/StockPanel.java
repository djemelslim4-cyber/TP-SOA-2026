package client.ui;

import client.RestClient;
import client.dto.StockGroupe;

import javax.swing.*;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import java.awt.*;

/** Onglet Stock : stock disponible par groupe (GET /api/poches/stock) avec niveau d'alerte coloré. */
public class StockPanel extends JPanel {

    private final RestClient rest;
    private final DefaultTableModel modele = Ui.modele("Groupe", "Poches disponibles", "Volume total (ml)", "Niveau");
    private final JTable table = new JTable(modele);

    public StockPanel(RestClient rest) {
        this.rest = rest;
        setLayout(new BorderLayout(5, 5));
        setBorder(BorderFactory.createEmptyBorder(8, 8, 8, 8));

        JPanel haut = new JPanel(new FlowLayout(FlowLayout.LEFT));
        haut.add(Ui.titre("Stock disponible par groupe  "));
        haut.add(Ui.bouton("Actualiser", this::charger));

        table.setRowHeight(28);
        table.getColumnModel().getColumn(3).setCellRenderer(new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable t, Object v, boolean sel, boolean f, int r, int c) {
                Component comp = super.getTableCellRendererComponent(t, v, sel, f, r, c);
                String niveau = String.valueOf(v);
                comp.setForeground(Color.WHITE);
                comp.setBackground("critique".equals(niveau) ? Ui.ROUGE
                        : "faible".equals(niveau) ? Ui.ORANGE : Ui.VERT);
                return comp;
            }
        });

        add(haut, BorderLayout.NORTH);
        add(new JScrollPane(table), BorderLayout.CENTER);
        add(new JLabel(" critique = 0 poche · faible = moins de 3 poches · correct = 3 poches ou plus"), BorderLayout.SOUTH);
        charger();
    }

    private void charger() {
        Ui.tache(this, rest::stock, stock -> {
            modele.setRowCount(0);
            for (StockGroupe s : stock) {
                modele.addRow(new Object[]{s.getGroupeSanguin(), s.getNombrePoches(), s.getVolumeTotal(), s.getNiveau()});
            }
        });
    }
}
