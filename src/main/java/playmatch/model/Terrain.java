package playmatch.model;

public class Terrain {
    private int id;
    private int idProprietaire;
    private String nom;
    private String ville;
    private int formatMax;
    private double prixMatch;

    public Terrain() { }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }
    public int getIdProprietaire() { return idProprietaire; }
    public void setIdProprietaire(int idProprietaire) { this.idProprietaire = idProprietaire; }
    public String getNom() { return nom; }
    public void setNom(String nom) { this.nom = nom; }
    public String getVille() { return ville; }
    public void setVille(String ville) { this.ville = ville; }
    public int getFormatMax() { return formatMax; }
    public void setFormatMax(int formatMax) { this.formatMax = formatMax; }
    public double getPrixMatch() { return prixMatch; }
    public void setPrixMatch(double prixMatch) { this.prixMatch = prixMatch; }

    @Override
    public String toString() {
        return "Terrain{" + "id=" + id + ", " + "idProprietaire=" + idProprietaire + ", " + "nom=" + nom + ", " + "ville=" + ville + ", " + "formatMax=" + formatMax + ", " + "prixMatch=" + prixMatch + "}";
    }
}
