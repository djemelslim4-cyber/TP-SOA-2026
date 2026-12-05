package model;

import jakarta.persistence.*;

import java.io.Serializable;
import java.time.LocalDate;

/** Entité JPA : une ligne de la table donneur. Sérialisée en JSON par Jersey (JSON-B). */
@Entity
@Table(name = "donneur")
public class Donneur implements Serializable {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true, length = 8)
    private String cin;

    @Column(nullable = false, length = 60)
    private String nom;

    @Column(nullable = false, length = 60)
    private String prenom;

    @Column(nullable = false, length = 1)
    private String sexe;            // H ou F

    @Column(name = "date_naissance", nullable = false)
    private LocalDate dateNaissance;

    @Column(nullable = false)
    private double poids;

    @Column(name = "groupe_sanguin", nullable = false, length = 3)
    private String groupeSanguin;

    @Column(length = 8)
    private String telephone;

    @Column(length = 100)
    private String email;

    @Column(name = "dernier_don")
    private LocalDate dernierDon;

    @Column(nullable = false)
    private boolean actif = true;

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
