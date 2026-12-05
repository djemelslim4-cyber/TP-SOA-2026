# Tests SoapUI du service SOAP SangLink

1. Lancer `serveur.ServeurJWS` (module `soap-compatibilite`).
2. SoapUI → *File* → *New SOAP Project* → *Initial WSDL* : `http://localhost:8686/CompatibiliteWS?wsdl`.
3. SoapUI génère une requête par opération. Remplacer les `?` par les valeurs ci-dessous et cliquer sur ▶.

Le namespace `http://service/` vient du package Java `service` (valeur par défaut de `targetNamespace`).

## 1. verifierCompatibilite — cas compatible

```xml
<soapenv:Envelope xmlns:soapenv="http://schemas.xmlsoap.org/soap/envelope/" xmlns:ser="http://service/">
   <soapenv:Header/>
   <soapenv:Body>
      <ser:verifierCompatibilite>
         <groupeDonneur>O-</groupeDonneur>
         <groupeReceveur>AB+</groupeReceveur>
         <typeProduit>globules_rouges</typeProduit>
      </ser:verifierCompatibilite>
   </soapenv:Body>
</soapenv:Envelope>
```

Réponse attendue : un élément `<return>` contenant `compatible = true`, l'explication et les deux groupes (objet `ResultatCompatibilite` converti en XML par JAXB).

## 2. verifierCompatibilite — cas incompatible (Rhésus)

Même requête avec `groupeDonneur = A+`, `groupeReceveur = A-` → `compatible = false`, explication « Incompatible Rhésus ».

## 3. groupesDonneursCompatibles

```xml
<ser:groupesDonneursCompatibles>
   <groupeReceveur>A+</groupeReceveur>
   <typeProduit>plasma</typeProduit>
</ser:groupesDonneursCompatibles>
```

Réponse attendue : quatre éléments `<return>` : `A-`, `A+`, `AB-`, `AB+`.

## 4. verifierEligibilite

```xml
<ser:verifierEligibilite>
   <dateNaissance>1995-03-12</dateNaissance>
   <sexe>H</sexe>
   <poids>78.5</poids>
   <dateDernierDon>2026-09-02</dateDernierDon>
</ser:verifierEligibilite>
```

Réponse : objet `Eligibilite` (`eligible`, `motif`, `prochaineDateDon`, `age`). Le champ `noteInterne` n'apparaît pas car il est annoté `@XmlTransient`.

## 5. SOAP Fault (gestion des erreurs)

```xml
<ser:verifierCompatibilite>
   <groupeDonneur>C+</groupeDonneur>
   <groupeReceveur>A+</groupeReceveur>
   <typeProduit>plasma</typeProduit>
</ser:verifierCompatibilite>
```

Réponse attendue (HTTP 500, comme le prévoit SOAP 1.1 pour un Fault) :

```xml
<S:Fault>
   <faultcode>S:Server</faultcode>
   <faultstring>Groupe sanguin invalide 'C+' : valeurs attendues O-, O+, A-, A+, B-, B+, AB-, AB+.</faultstring>
   <detail>
      <ns2:DonneeInvalideFault xmlns:ns2="http://service/">
         <message>Groupe sanguin invalide 'C+' ...</message>
      </ns2:DonneeInvalideFault>
   </detail>
</S:Fault>
```

Autres Faults à tester : `sexe = X`, `dateNaissance = 12/03/1995` (mauvais format), `typeProduit = sang`.

## Captures à insérer dans le rapport

- le WSDL dans le navigateur (`?wsdl`) en repérant `types`, `message`, `portType`, `binding`, `service` ;
- le XSD généré (`?xsd=1`) avec les `complexType` `resultatCompatibilite` et `eligibilite` ;
- une requête/réponse réussie et un SOAP Fault dans SoapUI.
