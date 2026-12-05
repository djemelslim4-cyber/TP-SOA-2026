package service;

import jakarta.jws.WebService;
import metier.CompatibiliteSanguine;
import metier.ICompatibiliteSanguine;
import model.Eligibilite;
import model.ResultatCompatibilite;

import java.util.List;

/**
 * Implémentation du service SOAP.
 * endpointInterface sépare le contrat (ICompatibiliteWS) de l'implémentation.
 * La classe ne fait que DÉLÉGUER à la couche métier et traduire les erreurs en SOAP Fault.
 */
@WebService(endpointInterface = "service.ICompatibiliteWS",
            serviceName = "CompatibiliteWSService",
            portName = "CompatibiliteWSPort")
public class CompatibiliteWS implements ICompatibiliteWS {

    private final ICompatibiliteSanguine metier = new CompatibiliteSanguine();

    @Override
    public ResultatCompatibilite verifierCompatibilite(String groupeDonneur, String groupeReceveur, String typeProduit)
            throws DonneeInvalideException {
        try {
            return metier.verifierCompatibilite(groupeDonneur, groupeReceveur, typeProduit);
        } catch (IllegalArgumentException e) {
            throw new DonneeInvalideException(e.getMessage());
        }
    }

    @Override
    public List<String> groupesDonneursCompatibles(String groupeReceveur, String typeProduit)
            throws DonneeInvalideException {
        try {
            return metier.groupesDonneursCompatibles(groupeReceveur, typeProduit);
        } catch (IllegalArgumentException e) {
            throw new DonneeInvalideException(e.getMessage());
        }
    }

    @Override
    public Eligibilite verifierEligibilite(String dateNaissance, String sexe, double poids, String dateDernierDon)
            throws DonneeInvalideException {
        try {
            return metier.verifierEligibilite(dateNaissance, sexe, poids, dateDernierDon);
        } catch (IllegalArgumentException e) {
            throw new DonneeInvalideException(e.getMessage());
        }
    }
}
