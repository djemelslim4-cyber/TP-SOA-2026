package model;

import jakarta.xml.bind.annotation.XmlElement;
import jakarta.xml.bind.annotation.XmlRootElement;

/**
 * Objet métier échangé par le service SOAP.
 * Annoté JAXB : il est automatiquement converti en XML dans le message SOAP
 * (et apparaît comme complexType dans le XSD généré : http://localhost:8686/CompatibiliteWS?xsd=1).
 */
@XmlRootElement(name = "resultatCompatibilite")
public class ResultatCompatibilite {

    private String groupeDonneur;
    private String groupeReceveur;
    private String typeProduit;
    private boolean compatible;
    private String explication;

    public ResultatCompatibilite() {}   // constructeur vide obligatoire pour JAXB

    public ResultatCompatibilite(String groupeDonneur, String groupeReceveur, String typeProduit,
                                 boolean compatible, String explication) {
        this.groupeDonneur = groupeDonneur;
        this.groupeReceveur = groupeReceveur;
        this.typeProduit = typeProduit;
        this.compatible = compatible;
        this.explication = explication;
    }

    @XmlElement
    public String getGroupeDonneur() { return groupeDonneur; }
    public void setGroupeDonneur(String groupeDonneur) { this.groupeDonneur = groupeDonneur; }

    @XmlElement
    public String getGroupeReceveur() { return groupeReceveur; }
    public void setGroupeReceveur(String groupeReceveur) { this.groupeReceveur = groupeReceveur; }

    @XmlElement
    public String getTypeProduit() { return typeProduit; }
    public void setTypeProduit(String typeProduit) { this.typeProduit = typeProduit; }

    @XmlElement
    public boolean isCompatible() { return compatible; }
    public void setCompatible(boolean compatible) { this.compatible = compatible; }

    @XmlElement
    public String getExplication() { return explication; }
    public void setExplication(String explication) { this.explication = explication; }
}
