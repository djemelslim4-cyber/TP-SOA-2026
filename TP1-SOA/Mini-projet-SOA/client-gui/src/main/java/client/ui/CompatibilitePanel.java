package client.ui;

import client.SoapClient;
import client.generated.ResultatCompatibilite;

import javax.swing.*;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/** Onglet Compatibilité : appels au service SOAP via le proxy généré (wsimport). */
public class CompatibilitePanel extends JPanel {

    private final SoapClient soap;
    private final JComboBox<String> donneur = new JComboBox<>(Ui.GROUPES);
    private final JComboBox<String> receveur = new JComboBox<>(Ui.GROUPES);
    private final JComboBox<String> produit = new JComboBox<>(Ui.PRODUITS);
    private final JLabel verdict = new JLabel(" ", SwingConstants.CENTER);
    private final JTextArea explication = new JTextArea(3, 40);
    private final DefaultTableModel matrice;

    public CompatibilitePanel(SoapClient soap) {
        this.soap = soap;
        setLayout(new BorderLayout(8, 8));
        setBorder(BorderFactory.createEmptyBorder(8, 8, 8, 8));

        JPanel form = new JPanel(new FlowLayout(FlowLayout.LEFT));
        form.add(Ui.titre("Compatibilité transfusionnelle  "));
        form.add(new JLabel("Donneur :")); form.add(donneur);
        form.add(new JLabel("Receveur :")); form.add(receveur);
        form.add(new JLabel("Produit :")); form.add(produit);
        form.add(Ui.bouton("Vérifier (SOAP)", this::verifier));
        form.add(Ui.bouton("Tester un SOAP Fault", this::testerFault));

        verdict.setFont(verdict.getFont().deriveFont(Font.BOLD, 22f));
        explication.setLineWrap(true);
        explication.setWrapStyleWord(true);
        explication.setEditable(false);
        JPanel resultat = new JPanel(new BorderLayout(4, 4));
        resultat.setBorder(BorderFactory.createTitledBorder("Résultat (objet ResultatCompatibilite reçu en XML et converti par JAXB)"));
        resultat.add(verdict, BorderLayout.NORTH);
        resultat.add(new JScrollPane(explication), BorderLayout.CENTER);

        String[] colonnes = new String[Ui.GROUPES.length + 1];
        colonnes[0] = "Receveur \\ Donneur";
        System.arraycopy(Ui.GROUPES, 0, colonnes, 1, Ui.GROUPES.length);
        matrice = Ui.modele(colonnes);
        JTable table = new JTable(matrice);
        table.setRowHeight(24);
        table.setDefaultRenderer(Object.class, new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable t, Object v, boolean s, boolean f, int r, int c) {
                Component comp = super.getTableCellRendererComponent(t, v, s, f, r, c);
                setHorizontalAlignment(CENTER);
                if (c == 0) { comp.setBackground(new Color(240, 240, 240)); comp.setForeground(Color.BLACK); }
                else if ("✔".equals(v)) { comp.setBackground(new Color(210, 240, 220)); comp.setForeground(Ui.VERT); }
                else { comp.setBackground(new Color(250, 225, 228)); comp.setForeground(Ui.ROUGE); }
                return comp;
            }
        });
        JPanel panMatrice = new JPanel(new BorderLayout());
        panMatrice.setBorder(BorderFactory.createTitledBorder("Matrice de compatibilité pour le produit choisi (8 appels groupesDonneursCompatibles)"));
        panMatrice.add(Ui.bouton("Calculer la matrice", this::calculerMatrice), BorderLayout.NORTH);
        panMatrice.add(new JScrollPane(table), BorderLayout.CENTER);

        JPanel centre = new JPanel(new GridLayout(2, 1, 8, 8));
        centre.add(resultat);
        centre.add(panMatrice);
        add(form, BorderLayout.NORTH);
        add(centre, BorderLayout.CENTER);
    }

    private void verifier() {
        String d = (String) donneur.getSelectedItem();
        String r = (String) receveur.getSelectedItem();
        String p = (String) produit.getSelectedItem();
        Ui.tache(this, () -> soap.verifierCompatibilite(d, r, p), this::afficher);
    }

    /** Envoie volontairement un groupe inexistant : le serveur répond par un SOAP Fault. */
    private void testerFault() {
        Ui.tache(this, () -> soap.verifierCompatibilite("C+", (String) receveur.getSelectedItem(),
                (String) produit.getSelectedItem()), this::afficher);
    }

    private void afficher(ResultatCompatibilite res) {
        verdict.setText(res.isCompatible() ? "✔ COMPATIBLE" : "✘ INCOMPATIBLE");
        verdict.setForeground(res.isCompatible() ? Ui.VERT : Ui.ROUGE);
        explication.setText(res.getGroupeDonneur() + " → " + res.getGroupeReceveur() + " (" + res.getTypeProduit()
                + ")\n" + res.getExplication());
    }

    private void calculerMatrice() {
        String p = (String) produit.getSelectedItem();
        Ui.tache(this, () -> {
            Map<String, List<String>> m = new LinkedHashMap<>();
            for (String r : Ui.GROUPES) m.put(r, soap.groupesDonneursCompatibles(r, p));
            return m;
        }, m -> {
            matrice.setRowCount(0);
            for (Map.Entry<String, List<String>> e : m.entrySet()) {
                Object[] ligne = new Object[Ui.GROUPES.length + 1];
                ligne[0] = e.getKey();
                for (int i = 0; i < Ui.GROUPES.length; i++) {
                    ligne[i + 1] = e.getValue().contains(Ui.GROUPES[i]) ? "✔" : "✘";
                }
                matrice.addRow(ligne);
            }
        });
    }
}
