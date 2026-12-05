package client.ui;

import client.RestClient;
import client.SoapClient;
import client.dto.Donneur;
import client.dto.Poche;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.ArrayList;
import java.util.List;

/** Onglet Donneurs : CRUD complet via le service REST + vérification d'éligibilité via SOAP. */
public class DonneursPanel extends JPanel {

    private final RestClient rest;
    private final SoapClient soap;
    private final DefaultTableModel modele = Ui.modele("Id", "CIN", "Nom", "Prénom", "Sexe", "Naissance",
            "Poids", "Groupe", "Téléphone", "E-mail", "Dernier don", "Actif");
    private final JTable table = new JTable(modele);
    private final JComboBox<String> filtreGroupe = Ui.combo(true, Ui.GROUPES);
    private List<Donneur> donneurs = new ArrayList<>();

    public DonneursPanel(RestClient rest, SoapClient soap) {
        this.rest = rest;
        this.soap = soap;
        setLayout(new BorderLayout(5, 5));
        setBorder(BorderFactory.createEmptyBorder(8, 8, 8, 8));

        JPanel haut = new JPanel(new FlowLayout(FlowLayout.LEFT));
        haut.add(Ui.titre("Donneurs  "));
        haut.add(new JLabel("Groupe :"));
        haut.add(filtreGroupe);
        haut.add(Ui.bouton("Actualiser", this::charger));
        filtreGroupe.addActionListener(e -> charger());

        JPanel bas = new JPanel(new FlowLayout(FlowLayout.LEFT));
        bas.add(Ui.bouton("Ajouter", this::ajouter));
        bas.add(Ui.bouton("Modifier", this::modifier));
        bas.add(Ui.bouton("Supprimer", this::supprimer));
        bas.add(Ui.bouton("Voir ses poches", this::voirPoches));
        bas.add(Ui.bouton("Éligible au don ? (SOAP)", this::eligibilite));

        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        table.setRowHeight(22);
        add(haut, BorderLayout.NORTH);
        add(new JScrollPane(table), BorderLayout.CENTER);
        add(bas, BorderLayout.SOUTH);
        charger();
    }

    private void charger() {
        Ui.tache(this, () -> rest.listerDonneurs(Ui.filtre(filtreGroupe)), liste -> {
            donneurs = liste;
            modele.setRowCount(0);
            for (Donneur d : liste) {
                modele.addRow(new Object[]{d.getId(), d.getCin(), d.getNom(), d.getPrenom(), d.getSexe(),
                        d.getDateNaissance(), d.getPoids(), d.getGroupeSanguin(), d.getTelephone(), d.getEmail(),
                        d.getDernierDon(), d.isActif() ? "oui" : "non"});
            }
        });
    }

    private Donneur selection() {
        int ligne = table.getSelectedRow();
        if (ligne < 0) {
            JOptionPane.showMessageDialog(this, "Sélectionnez d'abord un donneur dans le tableau.");
            return null;
        }
        return donneurs.get(table.convertRowIndexToModel(ligne));
    }

    private void ajouter() {
        Donneur d = DonneurDialog.saisir(this, null);
        if (d != null) {
            Ui.tache(this, () -> rest.creerDonneur(d), cree -> {
                JOptionPane.showMessageDialog(this, "Donneur créé avec l'identifiant " + cree.getId() + " (HTTP 201).");
                charger();
            });
        }
    }

    private void modifier() {
        Donneur sel = selection();
        if (sel == null) return;
        Donneur d = DonneurDialog.saisir(this, sel);
        if (d != null) {
            Ui.tache(this, () -> rest.modifierDonneur(sel.getId(), d), maj -> charger());
        }
    }

    private void supprimer() {
        Donneur sel = selection();
        if (sel == null) return;
        int ok = JOptionPane.showConfirmDialog(this, "Supprimer le donneur " + sel.getNom() + " " + sel.getPrenom() + " ?",
                "Confirmation", JOptionPane.YES_NO_OPTION);
        if (ok == JOptionPane.YES_OPTION) {
            Ui.tache(this, () -> { rest.supprimerDonneur(sel.getId()); return true; }, r -> charger());
        }
    }

    private void voirPoches() {
        Donneur sel = selection();
        if (sel == null) return;
        Ui.tache(this, () -> rest.pochesDuDonneur(sel.getId()), poches -> {
            StringBuilder sb = new StringBuilder("Poches de " + sel.getPrenom() + " " + sel.getNom() + " :\n\n");
            if (poches.isEmpty()) sb.append("(aucune poche)");
            for (Poche p : poches) {
                sb.append("#").append(p.getId()).append("  ").append(p.getTypeProduit()).append("  ")
                  .append(p.getVolume()).append(" ml  collectée le ").append(p.getDateCollecte())
                  .append("  [").append(p.getStatut()).append("]\n");
            }
            JOptionPane.showMessageDialog(this, sb.toString());
        });
    }

    /** Orchestration : les données viennent du service REST, la règle métier du service SOAP. */
    private void eligibilite() {
        Donneur sel = selection();
        if (sel == null) return;
        Ui.tache(this, () -> soap.verifierEligibilite(String.valueOf(sel.getDateNaissance()), sel.getSexe(),
                sel.getPoids(), sel.getDernierDon() == null ? "" : sel.getDernierDon().toString()), e -> {
            String msg = sel.getPrenom() + " " + sel.getNom() + " (" + e.getAge() + " ans)\n\n"
                    + (e.isEligible() ? "✔ ÉLIGIBLE au don\n" : "✘ NON éligible\n")
                    + e.getMotif()
                    + (e.getProchaineDateDon() != null ? "\nProchaine date possible : " + e.getProchaineDateDon() : "");
            JOptionPane.showMessageDialog(this, msg, "Éligibilité (service SOAP)",
                    e.isEligible() ? JOptionPane.INFORMATION_MESSAGE : JOptionPane.WARNING_MESSAGE);
        });
    }
}
