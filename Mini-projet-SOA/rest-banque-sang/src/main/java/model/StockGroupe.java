package model;

/** Représentation (non persistée) du stock disponible d'un groupe sanguin : ressource /stock. */
public class StockGroupe {

    private String groupeSanguin;
    private long nombrePoches;
    private long volumeTotal;
    private String niveau;   // critique, faible, correct

    public StockGroupe() {}

    public StockGroupe(String groupeSanguin, long nombrePoches, long volumeTotal) {
        this.groupeSanguin = groupeSanguin;
        this.nombrePoches = nombrePoches;
        this.volumeTotal = volumeTotal;
        this.niveau = nombrePoches == 0 ? "critique" : (nombrePoches < 3 ? "faible" : "correct");
    }

    public String getGroupeSanguin() { return groupeSanguin; }
    public void setGroupeSanguin(String groupeSanguin) { this.groupeSanguin = groupeSanguin; }

    public long getNombrePoches() { return nombrePoches; }
    public void setNombrePoches(long nombrePoches) { this.nombrePoches = nombrePoches; }

    public long getVolumeTotal() { return volumeTotal; }
    public void setVolumeTotal(long volumeTotal) { this.volumeTotal = volumeTotal; }

    public String getNiveau() { return niveau; }
    public void setNiveau(String niveau) { this.niveau = niveau; }
}
