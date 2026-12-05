package service;

import jakarta.jws.WebMethod;
import jakarta.jws.WebParam;
import jakarta.jws.WebService;
import model.Eligibilite;
import model.ResultatCompatibilite;

import java.util.List;

/**
 * Contrat du service web SOAP (devient le portType "CompatibiliteWS" du WSDL).
 * Les hôpitaux interrogent ce service avant toute transfusion.
 */
@WebService(name = "CompatibiliteWS")
public interface ICompatibiliteWS {

    @WebMethod(operationName = "verifierCompatibilite")
    ResultatCompatibilite verifierCompatibilite(
            @WebParam(name = "groupeDonneur") String groupeDonneur,
            @WebParam(name = "groupeReceveur") String groupeReceveur,
            @WebParam(name = "typeProduit") String typeProduit) throws DonneeInvalideException;

    @WebMethod(operationName = "groupesDonneursCompatibles")
    List<String> groupesDonneursCompatibles(
            @WebParam(name = "groupeReceveur") String groupeReceveur,
            @WebParam(name = "typeProduit") String typeProduit) throws DonneeInvalideException;

    @WebMethod(operationName = "verifierEligibilite")
    Eligibilite verifierEligibilite(
            @WebParam(name = "dateNaissance") String dateNaissance,
            @WebParam(name = "sexe") String sexe,
            @WebParam(name = "poids") double poids,
            @WebParam(name = "dateDernierDon") String dateDernierDon) throws DonneeInvalideException;
}
