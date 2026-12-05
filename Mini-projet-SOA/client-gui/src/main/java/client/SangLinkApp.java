package client;

import client.ui.CompatibilitePanel;
import client.ui.DemandePanel;
import client.ui.DonneursPanel;
import client.ui.PochesPanel;
import client.ui.StockPanel;
import client.ui.Ui;

import javax.swing.*;
import java.awt.*;

/**
 * Interface graphique Swing de SangLink (remplace la console).
 * Elle consomme les DEUX services :
 *   - le service REST (Tomcat, MySQL)  : donneurs, poches, stock        -> RestClient
 *   - le service SOAP (Endpoint)       : compatibilité, éligibilité     -> SoapClient (proxy wsimport)
 */
public class SangLinkApp extends JFrame {

    private static JLabel barreStatut;

    public SangLinkApp() {
        super("SangLink — Banque de sang régionale de Sfax");
        RestClient rest = new RestClient();
        SoapClient soap = new SoapClient();

        JTabbedPane onglets = new JTabbedPane();
        onglets.addTab("Donneurs (REST)", new DonneursPanel(rest, soap));
        onglets.addTab("Poches de sang (REST)", new PochesPanel(rest));
        onglets.addTab("Stock (REST)", new StockPanel(rest));
        onglets.addTab("Compatibilité (SOAP)", new CompatibilitePanel(soap));
        onglets.addTab("Demande hôpital (SOAP + REST)", new DemandePanel(rest, soap));

        JLabel entete = new JLabel("  SangLink  ·  donneurs, poches et compatibilité transfusionnelle");
        entete.setOpaque(true);
        entete.setBackground(Ui.ROUGE);
        entete.setForeground(Color.WHITE);
        entete.setFont(entete.getFont().deriveFont(Font.BOLD, 16f));
        entete.setPreferredSize(new Dimension(100, 40));

        barreStatut = new JLabel(" Prêt — REST : " + RestClient.URL_BASE + "  |  SOAP : http://localhost:8686/CompatibiliteWS");
        barreStatut.setBorder(BorderFactory.createEmptyBorder(4, 8, 4, 8));

        setLayout(new BorderLayout());
        add(entete, BorderLayout.NORTH);
        add(onglets, BorderLayout.CENTER);
        add(barreStatut, BorderLayout.SOUTH);

        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setSize(1100, 650);
        setLocationRelativeTo(null);
    }

    /** Affiche la dernière opération (requête HTTP / appel SOAP) en bas de la fenêtre. */
    public static void statut(String texte) {
        if (barreStatut != null) {
            SwingUtilities.invokeLater(() -> barreStatut.setText(" " + texte));
        }
    }

    public static void main(String[] args) {
        try {
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
        } catch (Exception ignored) {
            // look and feel par défaut
        }
        SwingUtilities.invokeLater(() -> new SangLinkApp().setVisible(true));
    }
}
