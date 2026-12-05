package client.ui;

import client.RestClient;
import client.dto.Poche;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.List;

/** Onglet Poches : CRUD complet via le service REST, avec filtres (paramètres de requête). */
public class PochesPanel extends JPanel {

    private final RestClient rest;
    private final DefaultTableModel modele = Ui.modele("Id", "Donneur", "Groupe", "Produit", "Volume (ml)",
            "Collecte", "Péremption", "Statut");
    private final JTable table = new JTable(modele);
    private final JComboBox<String> fGroupe = Ui.combo(true, Ui.GROUPES);
    private final JComboBox<String> fStatut = Ui.combo(true, Ui.STATUTS);
    private final JComboBox<String> fType = Ui.combo(true, Ui.PRODUITS);
    private List<Poche> poches = new ArrayList<>();

    public PochesPanel(RestClient rest) {
        this.rest = rest;
        setLayout(new BorderLayout(5, 5));
        setBorder(BorderFactory.createEmptyBorder(8, 8, 8, 8));

        JPanel haut = new JPanel(new FlowLayout(FlowLayout.LEFT));
        haut.add(Ui.titre("Poches  "));
        haut.add(new JLabel("Groupe :")); haut.add(fGroupe);
        haut.add(new JLabel("Statut :")); haut.add(fStatut);
        haut.add(new JLabel("Produit :")); haut.add(fType);
        haut.add(Ui.bouton("Actualiser", this::charger));
        fGroupe.addActionListener(e -> charger());
        fStatut.addActionListener(e -> charger());
        fType.addActionListener(e -> charger());

        JPanel bas = new JPanel(new FlowLayout(FlowLayout.LEFT));
        bas.add(Ui.bouton("Enregistrer une collecte", this::ajouter));
        bas.add(Ui.bouton("Changer le statut", this::changerStatut));
        bas.add(Ui.bouton("Supprimer", this::supprimer));

        table.setRowHeight(22);
        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        add(haut, BorderLayout.NORTH);
        add(new JScrollPane(table), BorderLayout.CENTER);
        add(bas, BorderLayout.SOUTH);
        charger();
    }

    private void charger() {
        Ui.tache(this, () -> rest.listerPoches(Ui.filtre(fGroupe), Ui.filtre(fStatut), Ui.filtre(fType)), liste -> {
            poches = liste;
            modele.setRowCount(0);
            for (Poche p : liste) {
                modele.addRow(new Object[]{p.getId(), p.getDonneurId(), p.getGroupeSanguin(), p.getTypeProduit(),
                        p.getVolume(), p.getDateCollecte(), p.getDatePeremption(), p.getStatut()});
            }
        });
    }

    private Poche selection() {
        int l = table.getSelectedRow();
        if (l < 0) {
            JOptionPane.showMessageDialog(this, "Sélectionnez d'abord une poche.");
            return null;
        }
        return poches.get(table.convertRowIndexToModel(l));
    }

    private void ajouter() {
        JTextField donneurId = new JTextField(6);
        JComboBox<String> type = new JComboBox<>(Ui.PRODUITS);
        JTextField volume = new JTextField("450", 6);
        JTextField collecte = new JTextField(LocalDate.now().toString(), 10);
        JTextField peremption = new JTextField(10);

        JPanel p = new JPanel(new GridLayout(0, 2, 6, 6));
        p.add(new JLabel("Id du donneur")); p.add(donneurId);
        p.add(new JLabel("Type de produit")); p.add(type);
        p.add(new JLabel("Volume (ml, 200 à 500)")); p.add(volume);
        p.add(new JLabel("Date de collecte")); p.add(collecte);
        p.add(new JLabel("Péremption (vide = calculée)")); p.add(peremption);

        if (JOptionPane.showConfirmDialog(this, p, "Nouvelle collecte", JOptionPane.OK_CANCEL_OPTION,
                JOptionPane.PLAIN_MESSAGE) != JOptionPane.OK_OPTION) return;
        Poche poche = new Poche();
        try {
            poche.setDonneurId(Long.parseLong(donneurId.getText().trim()));
            poche.setTypeProduit((String) type.getSelectedItem());
            poche.setVolume(Integer.parseInt(volume.getText().trim()));
            poche.setDateCollecte(LocalDate.parse(collecte.getText().trim()));
            String per = peremption.getText().trim();
            poche.setDatePeremption(per.isEmpty() ? null : LocalDate.parse(per));
        } catch (NumberFormatException | DateTimeParseException e) {
            JOptionPane.showMessageDialog(this, "Saisie invalide : id et volume numériques, dates au format yyyy-MM-dd.");
            return;
        }
        // le groupe sanguin n'est pas saisi : le service REST le déduit du donneur (cohérence des données)
        Ui.tache(this, () -> rest.creerPoche(poche), creee -> {
            JOptionPane.showMessageDialog(this, "Poche #" + creee.getId() + " enregistrée (" + creee.getGroupeSanguin()
                    + ", péremption " + creee.getDatePeremption() + ").");
            charger();
        });
    }

    private void changerStatut() {
        Poche sel = selection();
        if (sel == null) return;
        Object statut = JOptionPane.showInputDialog(this, "Nouveau statut de la poche #" + sel.getId(), "Statut",
                JOptionPane.QUESTION_MESSAGE, null, Ui.STATUTS, sel.getStatut());
        if (statut == null) return;
        sel.setStatut(statut.toString());
        Ui.tache(this, () -> rest.modifierPoche(sel.getId(), sel), maj -> charger());
    }

    private void supprimer() {
        Poche sel = selection();
        if (sel == null) return;
        if (JOptionPane.showConfirmDialog(this, "Supprimer la poche #" + sel.getId() + " ?", "Confirmation",
                JOptionPane.YES_NO_OPTION) == JOptionPane.YES_OPTION) {
            Ui.tache(this, () -> { rest.supprimerPoche(sel.getId()); return true; }, r -> charger());
        }
    }
}
