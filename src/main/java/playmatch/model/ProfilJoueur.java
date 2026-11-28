package playmatch.model;

public class ProfilJoueur {
    private int id;
    private int idUtilisateur;
    private Poste poste;
    private Niveau niveau;
    private String ville;

    public ProfilJoueur() { }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }
    public int getIdUtilisateur() { return idUtilisateur; }
    public void setIdUtilisateur(int idUtilisateur) { this.idUtilisateur = idUtilisateur; }
    public Poste getPoste() { return poste; }
    public void setPoste(Poste poste) { this.poste = poste; }
    public Niveau getNiveau() { return niveau; }
    public void setNiveau(Niveau niveau) { this.niveau = niveau; }
    public String getVille() { return ville; }
    public void setVille(String ville) { this.ville = ville; }

    @Override
    public String toString() {
        return "ProfilJoueur{" + "id=" + id + ", " + "idUtilisateur=" + idUtilisateur + ", " + "poste=" + poste + ", " + "niveau=" + niveau + ", " + "ville=" + ville + "}";
    }
}
