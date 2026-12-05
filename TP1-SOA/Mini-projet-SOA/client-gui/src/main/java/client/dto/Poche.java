package client.dto;

import java.time.LocalDate;

/** Représentation JSON d'une poche côté client (ressource /poches). */
public class Poche {

    private Long id;
    private Long donneurId;
    private String groupeSanguin;
    private String typeProduit;
    private int volume;
    private LocalDate dateCollecte;
    private LocalDate datePeremption;
    private String statut;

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
