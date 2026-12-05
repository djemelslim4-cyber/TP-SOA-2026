package model;

import jakarta.persistence.*;

import java.io.Serializable;
import java.time.LocalDate;

/**
 * Entité JPA : une poche de sang. La colonne donneur_id est une clé étrangère vers donneur(id)
 * (contrainte fk_poche_donneur du script SQL). En REST, la poche référence son donneur par son id.
 */
@Entity
@Table(name = "poche")
public class Poche implements Serializable {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "donneur_id", nullable = false)
    private Long donneurId;

    @Column(name = "groupe_sanguin", nullable = false, length = 3)
    private String groupeSanguin;

    @Column(name = "type_produit", nullable = false, length = 20)
    private String typeProduit;      // sang_total, globules_rouges, plasma, plaquettes

    @Column(nullable = false)
    private int volume;              // en ml (200 à 500)

    @Column(name = "date_collecte", nullable = false)
    private LocalDate dateCollecte;

    @Column(name = "date_peremption", nullable = false)
    private LocalDate datePeremption;

    @Column(nullable = false, length = 12)
    private String statut = "disponible";   // disponible, reservee, utilisee, perimee

    public Poche() {}

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public Long getDonneurId() { return donneurId; }
    public void setDonneurId(Long donneurId) { this.donneurId = donneurId; }

    public String getGroupeSanguin() { return groupeSanguin; }
    public void setGroupeSanguin(String groupeSanguin) { this.groupeSanguin = groupeSanguin; }

    public String getTypeProduit() { return typeProduit; }
    public void setTypeProduit(String typeProduit) { this.typeProduit = typeProduit; }

    public int getVolume() { return volume; }
    public void setVolume(int volume) { this.volume = volume; }

    public LocalDate getDateCollecte() { return dateCollecte; }
    public void setDateCollecte(LocalDate dateCollecte) { this.dateCollecte = dateCollecte; }

    public LocalDate getDatePeremption() { return datePeremption; }
    public void setDatePeremption(LocalDate datePeremption) { this.datePeremption = datePeremption; }

    public String getStatut() { return statut; }
    public void setStatut(String statut) { this.statut = statut; }
}
