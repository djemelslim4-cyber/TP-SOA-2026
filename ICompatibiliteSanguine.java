package metier;

import model.Eligibilite;
import model.ResultatCompatibilite;

import java.util.List;

/** Contrat de la couche métier (indépendant de SOAP : réutilisable en REST, console, tests...). */
public interface ICompatibiliteSanguine {

    ResultatCompatibilite verifierCompatibilite(String groupeDonneur, String groupeReceveur, String typeProduit);

    List<String> groupesDonneursCompatibles(String groupeReceveur, String typeProduit);

    Eligibilite verifierEligibilite(String dateNaissance, String sexe, double poids, String dateDernierDon);
}
