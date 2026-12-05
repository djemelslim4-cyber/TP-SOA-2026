package xml;

import org.w3c.dom.Document;
import org.w3c.dom.NodeList;
import org.xml.sax.SAXException;

import javax.xml.XMLConstants;
import javax.xml.parsers.DocumentBuilder;
import javax.xml.parsers.DocumentBuilderFactory;
import javax.xml.transform.stream.StreamSource;
import javax.xml.validation.Schema;
import javax.xml.validation.SchemaFactory;
import javax.xml.validation.Validator;
import javax.xml.xpath.XPath;
import javax.xml.xpath.XPathConstants;
import javax.xml.xpath.XPathExpression;
import javax.xml.xpath.XPathFactory;
import java.io.InputStream;
import java.net.URL;

/**
 * SangLink - Partie A1 : technologies XML avec JAXP.
 *  1. Validation XML / XSD (SchemaFactory + Validator)
 *  2. Interrogation XPath (XPathFactory + XPathExpression)
 */
public class BanqueSangXml {

    public static void main(String[] args) throws Exception {
        URL xsd = BanqueSangXml.class.getResource("/banque-sang.xsd");

        System.out.println("========== 1. VALIDATION XML / XSD ==========");
        valider(xsd, "/banque-sang.xml");
        valider(xsd, "/banque-sang-invalide.xml");   // doit échouer (démonstration)

        System.out.println();
        System.out.println("========== 2. INTERROGATION XPATH ==========");
        Document doc = charger("/banque-sang.xml");
        XPath xpath = XPathFactory.newInstance().newXPath();

        // Q1 : noms complets de tous les donneurs
        afficherNoeuds(xpath, doc, "Q1 - Noms de tous les donneurs",
                "/banqueSang/donneurs/donneur  puis  concat(nom, ' ', prenom)", true);

        // Q2 : donneurs universels (groupe O-) qui sont actifs
        afficherNoeuds(xpath, doc, "Q2 - Donneurs actifs de groupe O- (donneurs universels)",
                "//donneur[groupeSanguin='O-' and @statut='actif']/nom", false);

        // Q3 : nombre de poches disponibles
        afficherValeur(xpath, doc, "Q3 - Nombre de poches disponibles",
                "count(//poche[@statut='disponible'])");

        // Q4 : volume total (ml) des poches disponibles
        afficherValeur(xpath, doc, "Q4 - Volume total disponible (ml)",
                "sum(//poche[@statut='disponible']/volume)");

        // Q5 : poches données par le donneur D001
        afficherNoeuds(xpath, doc, "Q5 - Poches du donneur D001",
                "//poche[@donneurRef='D001']/@id", false);

        // Q6 : nom du donneur de la poche P003 (jointure poche.donneurRef -> donneur.id)
        afficherValeur(xpath, doc, "Q6 - Donneur de la poche P003 (jointure IDREF -> ID)",
                "string(//donneur[@id = //poche[@id='P003']/@donneurRef]/nom)");

        // Q7 : demandes vitales en attente
        afficherNoeuds(xpath, doc, "Q7 - Hôpitaux ayant une demande vitale en attente",
                "//demande[@urgence='vitale' and @etat='en_attente']/hopital", false);

        // Q8 : hôpitaux dont le nom contient "CHU"
        afficherNoeuds(xpath, doc, "Q8 - Demandes provenant d'un CHU (contains)",
                "//demande[contains(hopital,'CHU')]/hopital", false);

        // Q9 : donneurs de plus de 80 kg
        afficherNoeuds(xpath, doc, "Q9 - Donneurs de plus de 80 kg",
                "//donneur[poids > 80]/prenom", false);

        // Q10 : dernière poche enregistrée (fonction last())
        afficherValeur(xpath, doc, "Q10 - Identifiant de la dernière poche",
                "string(//poches/poche[last()]/@id)");

        // Q11 : donneurs joignables uniquement par e-mail
        afficherNoeuds(xpath, doc, "Q11 - Donneurs joignables par e-mail",
                "//donneur[contact/email]/contact/email", false);
    }

    /** Validation d'un document XML par rapport au schéma XSD. */
    static void valider(URL xsd, String ressourceXml) {
        try {
            SchemaFactory factory = SchemaFactory.newInstance(XMLConstants.W3C_XML_SCHEMA_NS_URI);
            Schema schema = factory.newSchema(xsd);
            Validator validator = schema.newValidator();
            // ErrorHandler : on collecte TOUTES les erreurs au lieu de s'arrêter à la première
            java.util.List<String> erreurs = new java.util.ArrayList<>();
            validator.setErrorHandler(new org.xml.sax.helpers.DefaultHandler() {
                @Override public void error(org.xml.sax.SAXParseException e) {
                    erreurs.add("ligne " + e.getLineNumber() + " : " + e.getMessage());
                }
            });
            try (InputStream in = BanqueSangXml.class.getResourceAsStream(ressourceXml)) {
                validator.validate(new StreamSource(in));
            }
            if (erreurs.isEmpty()) {
                System.out.println("[OK]     " + ressourceXml + " est valide par rapport à banque-sang.xsd");
            } else {
                System.out.println("[ERREUR] " + ressourceXml + " est invalide (" + erreurs.size() + " erreurs) :");
                erreurs.forEach(err -> System.out.println("         - " + err));
            }
        } catch (SAXException e) {
            System.out.println("[ERREUR] " + ressourceXml + " invalide : " + e.getMessage());
        } catch (Exception e) {
            System.out.println("[ERREUR] " + e.getMessage());
        }
    }

    /** Chargement du document XML dans un arbre DOM. */
    static Document charger(String ressourceXml) throws Exception {
        DocumentBuilderFactory dbf = DocumentBuilderFactory.newInstance();
        DocumentBuilder builder = dbf.newDocumentBuilder();
        try (InputStream in = BanqueSangXml.class.getResourceAsStream(ressourceXml)) {
            return builder.parse(in);
        }
    }

    static void afficherNoeuds(XPath xpath, Document doc, String titre, String requete, boolean concat)
            throws Exception {
        System.out.println("\n" + titre + "\n   XPath : " + requete);
        if (concat) {
            // XPath 1.0 (JAXP) : concat() s'applique nœud par nœud
            NodeList donneurs = (NodeList) xpath.evaluate("/banqueSang/donneurs/donneur", doc, XPathConstants.NODESET);
            XPathExpression nomComplet = xpath.compile("concat(nom, ' ', prenom)");
            for (int i = 0; i < donneurs.getLength(); i++) {
                System.out.println("   -> " + nomComplet.evaluate(donneurs.item(i)));
            }
            return;
        }
        XPathExpression expr = xpath.compile(requete);
        NodeList res = (NodeList) expr.evaluate(doc, XPathConstants.NODESET);
        if (res.getLength() == 0) System.out.println("   -> (aucun résultat)");
        for (int i = 0; i < res.getLength(); i++) {
            System.out.println("   -> " + res.item(i).getTextContent());
        }
    }

    static void afficherValeur(XPath xpath, Document doc, String titre, String requete) throws Exception {
        XPathExpression expr = xpath.compile(requete);
        System.out.println("\n" + titre + "\n   XPath : " + requete + "\n   -> " + expr.evaluate(doc));
    }
}
