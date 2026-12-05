package client.ui;

import client.dto.Donneur;

import javax.swing.*;
import java.awt.*;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;

/**
 * Formulaire de saisie d'un donneur. Seuls les contrôles de format sont faits ici ;
 * les règles métier (âge, poids, unicité CIN...) sont vérifiées par le service REST,
 * qui renvoie un code 400 / 409 dont le message est affiché à l'utilisateur.
 */
final class DonneurDialog {

    private DonneurDialog() {}

    static Donneur saisir(Component parent, Donneur existant) {
        JTextField cin = new JTextField(10);
        JTextField nom = new JTextField(15);
        JTextField prenom = new JTextField(15);
        JComboBox<String> sexe = new JComboBox<>(new String[]{"H", "F"});
        JTextField naissance = new JTextField("1995-01-01", 10);
        JTextField poids = new JTextField("70", 6);
        JComboBox<String> groupe = new JComboBox<>(Ui.GROUPES);
        JTextField tel = new JTextField(10);
        JTextField email = new JTextField(18);
        JTextField dernierDon = new JTextField(10);
        JCheckBox actif = new JCheckBox("Donneur actif", true);

        if (existant != null) {
            cin.setText(existant.getCin());
            nom.setText(existant.getNom());
            prenom.setText(existant.getPrenom());
            sexe.setSelectedItem(existant.getSexe());
            naissance.setText(String.valueOf(existant.getDateNaissance()));
            poids.setText(String.valueOf(existant.getPoids()));
            groupe.setSelectedItem(existant.getGroupeSanguin());
            tel.setText(existant.getTelephone() == null ? "" : existant.getTelephone());
            email.setText(existant.getEmail() == null ? "" : existant.getEmail());
            dernierDon.setText(existant.getDernierDon() == null ? "" : existant.getDernierDon().toString());
            actif.setSelected(existant.isActif());
        }

        JPanel p = new JPanel(new GridLayout(0, 2, 6, 6));
        p.add(new JLabel("CIN (8 chiffres)")); p.add(cin);
        p.add(new JLabel("Nom")); p.add(nom);
        p.add(new JLabel("Prénom")); p.add(prenom);
        p.add(new JLabel("Sexe")); p.add(sexe);
        p.add(new JLabel("Date de naissance (yyyy-MM-dd)")); p.add(naissance);
        p.add(new JLabel("Poids (kg)")); p.add(poids);
        p.add(new JLabel("Groupe sanguin")); p.add(groupe);
        p.add(new JLabel("Téléphone")); p.add(tel);
        p.add(new JLabel("E-mail")); p.add(email);
        p.add(new JLabel("Dernier don (facultatif)")); p.add(dernierDon);
        p.add(new JLabel("")); p.add(actif);

        while (true) {
            int choix = JOptionPane.showConfirmDialog(parent, p,
                    existant == null ? "Nouveau donneur" : "Modifier le donneur " + existant.getId(),
                    JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);
            if (choix != JOptionPane.OK_OPTION) return null;
            try {
                Donneur d = new Donneur();
                d.setCin(cin.getText().trim());
                d.setNom(nom.getText().trim());
                d.setPrenom(prenom.getText().trim());
                d.setSexe((String) sexe.getSelectedItem());
                d.setDateNaissance(LocalDate.parse(naissance.getText().trim()));
                d.setPoids(Double.parseDouble(poids.getText().trim().replace(',', '.')));
                d.setGroupeSanguin((String) groupe.getSelectedItem());
                d.setTelephone(tel.getText().trim().isEmpty() ? null : tel.getText().trim());
                d.setEmail(email.getText().trim().isEmpty() ? null : email.getText().trim());
                String dd = dernierDon.getText().trim();
                d.setDernierDon(dd.isEmpty() ? null : LocalDate.parse(dd));
                d.setActif(actif.isSelected());
                return d;
            } catch (DateTimeParseException e) {
                JOptionPane.showMessageDialog(parent, "Date invalide : utilisez le format yyyy-MM-dd.");
            } catch (NumberFormatException e) {
                JOptionPane.showMessageDialog(parent, "Le poids doit être un nombre.");
            }
        }
    }
}
