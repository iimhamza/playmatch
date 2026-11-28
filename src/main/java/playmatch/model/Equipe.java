package playmatch.model;

public class Equipe {
    private int id;
    private String nom;
    private int idCapitaine;

    public Equipe() { }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }
    public String getNom() { return nom; }
    public void setNom(String nom) { this.nom = nom; }
    public int getIdCapitaine() { return idCapitaine; }
    public void setIdCapitaine(int idCapitaine) { this.idCapitaine = idCapitaine; }

    @Override
    public String toString() {
        return "Equipe{" + "id=" + id + ", " + "nom=" + nom + ", " + "idCapitaine=" + idCapitaine + "}";
    }
}
