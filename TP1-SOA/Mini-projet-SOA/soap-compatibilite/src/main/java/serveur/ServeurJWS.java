package serveur;

import jakarta.xml.ws.Endpoint;
import service.CompatibiliteWS;

/**
 * Publication autonome du service SOAP (sans serveur d'application) grâce à Endpoint.publish.
 *  - WSDL (contrat)  : http://localhost:8686/CompatibiliteWS?wsdl
 *  - XSD généré      : http://localhost:8686/CompatibiliteWS?xsd=1
 */
public class ServeurJWS {
    public static void main(String[] args) {
        String url = "http://localhost:8686/CompatibiliteWS";
        Endpoint.publish(url, new CompatibiliteWS());
        System.out.println("Service SOAP SangLink publié à : " + url);
        System.out.println("Contrat WSDL : " + url + "?wsdl");
        System.out.println("XSD généré   : " + url + "?xsd=1");
    }
}
