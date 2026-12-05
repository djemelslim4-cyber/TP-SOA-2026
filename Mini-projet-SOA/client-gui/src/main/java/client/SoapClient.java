package client;

import client.generated.CompatibiliteWS;
import client.generated.CompatibiliteWSService;
import client.generated.Eligibilite;
import client.generated.ResultatCompatibilite;
import jakarta.xml.ws.WebServiceException;

import java.util.List;

/**
 * Client du service SOAP : utilise le PROXY (stub) généré par wsimport à partir du WSDL.
 * Les appels ressemblent à des appels locaux ; le proxy construit l'enveloppe SOAP, l'envoie en HTTP POST
 * et désérialise (JAXB) la réponse XML en objets Java.
 */
public class SoapClient {

    private CompatibiliteWS port;

    /** Création paresseuse du proxy : le WSDL est lu au premier appel. */
    private CompatibiliteWS port() {
        if (port == null) {
            try {
                CompatibiliteWSService service = new CompatibiliteWSService();
                port = service.getCompatibiliteWSPort();
            } catch (WebServiceException e) {
                throw new ServiceException("Service SOAP injoignable (http://localhost:8686/CompatibiliteWS?wsdl).\n"
                        + "Lancez d'abord serveur.ServeurJWS.");
            }
        }
        return port;
    }

    public ResultatCompatibilite verifierCompatibilite(String donneur, String receveur, String produit) {
        try {
            ResultatCompatibilite r = port().verifierCompatibilite(donneur, receveur, produit);
            SangLinkApp.statut("SOAP verifierCompatibilite(" + donneur + ", " + receveur + ", " + produit + ") → OK");
            return r;
        } catch (Exception e) {
            throw traduire(e);
        }
    }

    public List<String> groupesDonneursCompatibles(String receveur, String produit) {
        try {
            List<String> l = port().groupesDonneursCompatibles(receveur, produit);
            SangLinkApp.statut("SOAP groupesDonneursCompatibles(" + receveur + ", " + produit + ") → " + l);
            return l;
        } catch (Exception e) {
            throw traduire(e);
        }
    }

    public Eligibilite verifierEligibilite(String dateNaissance, String sexe, double poids, String dernierDon) {
        try {
            Eligibilite e = port().verifierEligibilite(dateNaissance, sexe, poids, dernierDon);
            SangLinkApp.statut("SOAP verifierEligibilite → " + (e.isEligible() ? "éligible" : "non éligible"));
            return e;
        } catch (Exception e) {
            throw traduire(e);
        }
    }

    /**
     * L'exception déclarée dans le WSDL (DonneeInvalideFault) est générée par wsimport comme exception
     * vérifiée : son message est le faultstring du SOAP Fault envoyé par le serveur.
     */
    private RuntimeException traduire(Exception e) {
        if (e instanceof ServiceException se) return se;
        if (e instanceof jakarta.xml.ws.soap.SOAPFaultException) {
            return new ServiceException("SOAP Fault — " + e.getMessage());
        }
        if (e instanceof WebServiceException) {
            port = null;   // on recréera le proxy au prochain appel
            return new ServiceException("Service SOAP injoignable : " + e.getMessage());
        }
        return new ServiceException("SOAP Fault — " + e.getMessage());
    }
}
