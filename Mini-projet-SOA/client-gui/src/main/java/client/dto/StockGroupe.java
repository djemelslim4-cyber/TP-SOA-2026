package client.dto;

/** Représentation JSON du stock d'un groupe (ressource /poches/stock). */
public class StockGroupe {

    private String groupeSanguin;
    private long nombrePoches;
    private long volumeTotal;
    private String niveau;

    public StockGroupe() {}

    public String getGroupeSanguin() { return groupeSanguin; }
    public void setGroupeSanguin(String groupeSanguin) { this.groupeSanguin = groupeSanguin; }

    public long getNombrePoches() { return nombrePoches; }
    public void setNombrePoches(long nombrePoches) { this.nombrePoches = nombrePoches; }

    public long getVolumeTotal() { return volumeTotal; }
    public void setVolumeTotal(long volumeTotal) { this.volumeTotal = volumeTotal; }

    public String getNiveau() { return niveau; }
    public void setNiveau(String niveau) { this.niveau = niveau; }
}
