package client.dto;

import java.time.LocalDate;

/** Représentation JSON d'un donneur côté client (ressource /donneurs). */
public class Donneur {

    private Long id;
    private String cin;
    private String nom;
    private String prenom;
    private String sexe;
    private LocalDate dateNaissance;
    private double poids;
    private String groupeSanguin;
    private String telephone;
    private String email;
    private LocalDate dernierDon;
    private boolean actif;

    public Donneur() {}

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getCin() { return cin; }
    public void setCin(String cin) { this.cin = cin; }

    public String getNom() { return nom; }
    public void setNom(String nom) { this.nom = nom; }

    public String getPrenom() { return prenom; }
    public void setPrenom(String prenom) { this.prenom = prenom; }

    public String getSexe() { return sexe; }
    public void setSexe(String sexe) { this.sexe = sexe; }

    public LocalDate getDateNaissance() { return dateNaissance; }
    public void setDateNaissance(LocalDate dateNaissance) { this.dateNaissance = dateNaissance; }

    public double getPoids() { return poids; }
    public void setPoids(double poids) { this.poids = poids; }

    public String getGroupeSanguin() { return groupeSanguin; }
    public void setGroupeSanguin(String groupeSanguin) { this.groupeSanguin = groupeSanguin; }

    public String getTelephone() { return telephone; }
    public void setTelephone(String telephone) { this.telephone = telephone; }

    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }

    public LocalDate getDernierDon() { return dernierDon; }
    public void setDernierDon(LocalDate dernierDon) { this.dernierDon = dernierDon; }

    public boolean isActif() { return actif; }
    public void setActif(boolean actif) { this.actif = actif; }
}
