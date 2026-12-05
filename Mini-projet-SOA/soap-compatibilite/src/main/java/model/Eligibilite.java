package model;

import jakarta.xml.bind.annotation.XmlElement;
import jakarta.xml.bind.annotation.XmlRootElement;
import jakarta.xml.bind.annotation.XmlTransient;

/** Résultat de l'opération SOAP verifierEligibilite (objet métier converti en XML par JAXB). */
@XmlRootElement(name = "eligibilite")
public class Eligibilite {

    private boolean eligible;
    private String motif;
    private String prochaineDateDon;   // format yyyy-MM-dd (interopérable avec tout client)
    private int age;
    private String noteInterne;        // jamais envoyée au client (@XmlTransient)

    public Eligibilite() {}

    public Eligibilite(boolean eligible, String motif, String prochaineDateDon, int age) {
        this.eligible = eligible;
        this.motif = motif;
        this.prochaineDateDon = prochaineDateDon;
        this.age = age;
    }

    @XmlElement
    public boolean isEligible() { return eligible; }
    public void setEligible(boolean eligible) { this.eligible = eligible; }

    @XmlElement
    public String getMotif() { return motif; }
    public void setMotif(String motif) { this.motif = motif; }

    @XmlElement
    public String getProchaineDateDon() { return prochaineDateDon; }
    public void setProchaineDateDon(String prochaineDateDon) { this.prochaineDateDon = prochaineDateDon; }

    @XmlElement
    public int getAge() { return age; }
    public void setAge(int age) { this.age = age; }

    @XmlTransient
    public String getNoteInterne() { return noteInterne; }
    public void setNoteInterne(String noteInterne) { this.noteInterne = noteInterne; }
}
