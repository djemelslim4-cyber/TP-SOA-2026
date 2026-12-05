package client.ui;

import client.RestClient;
import client.SoapClient;
import client.dto.Poche;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

/**
 * Onglet "Demande hôpital" : composition de services (orchestration côté client).
 *   1. SOAP : quels groupes peuvent donner au receveur pour ce produit ?
 *   2. REST : quelles poches disponibles existent pour ces groupes ?   (GET /poches?groupe=..&statut=disponible&type=..)
 *   3. REST : réservation des poches choisies                          (PUT /poches/{id} avec statut "reservee")
 */
public class DemandePanel extends JPanel {

    private final RestClient rest;
    private final SoapClient soap;
    private final JComboBox<String> receveur = new JComboBox<>(Ui.GROUPES);
    private final JComboBox<String> produit = new JComboBox<>(Ui.PRODUITS);
    private final JSpinner quantite = new JSpinner(new SpinnerNumberModel(1, 1, 10, 1));
    private final JTextField hopital = new JTextField("CHU Habib Bourguiba", 16);
    private final JLabel info = new JLabel(" ");
    private final DefaultTableModel modele = Ui.modele("Poche", "Groupe", "Produit", "Volume (ml)", "Péremption", "Donneur");
    private List<Poche> proposees = new ArrayList<>();

    public DemandePanel(RestClient rest, SoapClient soap) {
        this.rest = rest;
        this.soap = soap;
        setLayout(new BorderLayout(6, 6));
        setBorder(BorderFactory.createEmptyBorder(8, 8, 8, 8));

        JPanel form = new JPanel(new FlowLayout(FlowLayout.LEFT));
        form.add(Ui.titre("Demande d'un hôpital  "));
        form.add(new JLabel("Hôpital :")); form.add(hopital);
        form.add(new JLabel("Receveur :")); form.add(receveur);
        form.add(new JLabel("Produit :")); form.add(produit);
        form.add(new JLabel("Quantité :")); form.add(quantite);
        form.add(Ui.bouton("Rechercher les poches compatibles", this::rechercher));

        JTable table = new JTable(modele);
        table.setRowHeight(22);
        JPanel bas = new JPanel(new BorderLayout());
        bas.add(info, BorderLayout.CENTER);
        bas.add(Ui.bouton("Réserver les poches proposées", this::reserver), BorderLayout.EAST);

        add(form, BorderLayout.NORTH);
        add(new JScrollPane(table), BorderLayout.CENTER);
        add(bas, BorderLayout.SOUTH);
    }

    private void rechercher() {
        String r = (String) receveur.getSelectedItem();
        String p = (String) produit.getSelectedItem();
        int q = (Integer) quantite.getValue();
        Ui.tache(this, () -> {
            List<String> groupes = soap.groupesDonneursCompatibles(r, p);           // 1. SOAP
            List<Poche> candidates = new ArrayList<>();
            for (String g : groupes) {
                candidates.addAll(rest.listerPoches(g, "disponible", p));           // 2. REST
            }
            // on sert d'abord les poches qui périment le plus tôt (limiter le gaspillage)
            candidates.sort(Comparator.comparing(Poche::getDatePeremption));
            return new Object[]{groupes, candidates};
        }, res -> {
            @SuppressWarnings("unchecked") List<String> groupes = (List<String>) res[0];
            @SuppressWarnings("unchecked") List<Poche> candidates = (List<Poche>) res[1];
            proposees = candidates.subList(0, Math.min(q, candidates.size()));
            modele.setRowCount(0);
            for (Poche x : proposees) {
                modele.addRow(new Object[]{"#" + x.getId(), x.getGroupeSanguin(), x.getTypeProduit(), x.getVolume(),
                        x.getDatePeremption(), x.getDonneurId()});
            }
            String txt = "Groupes compatibles (SOAP) : " + groupes + "  —  " + candidates.size()
                    + " poche(s) disponible(s) (REST), " + proposees.size() + "/" + q + " proposée(s).";
            info.setText(txt);
            info.setForeground(proposees.size() < q ? Ui.ROUGE : Ui.VERT);
            if (proposees.size() < q) {
                JOptionPane.showMessageDialog(this, "Stock insuffisant pour " + r + " (" + p + ") : "
                        + proposees.size() + " poche(s) sur " + q + ".\nLancer un appel aux donneurs "
                        + groupes + ".", "Alerte stock", JOptionPane.WARNING_MESSAGE);
            }
        });
    }

    private void reserver() {
        if (proposees.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Lancez d'abord une recherche.");
            return;
        }
        List<Poche> aReserver = new ArrayList<>(proposees);
        Ui.tache(this, () -> {
            for (Poche x : aReserver) {
                x.setStatut("reservee");
                rest.modifierPoche(x.getId(), x);                                  // 3. REST (PUT)
            }
            return aReserver.size();
        }, n -> {
            JOptionPane.showMessageDialog(this, n + " poche(s) réservée(s) pour " + hopital.getText() + ".");
            proposees = new ArrayList<>();
            modele.setRowCount(0);
            info.setText(" ");
        });
    }
}
