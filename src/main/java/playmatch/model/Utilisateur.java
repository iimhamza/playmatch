package playmatch.model;

public class Utilisateur {
    private int id;
    private String nom;
    private String email;
    private String motDePasse;
    private Role role;
    private double solde;

    public Utilisateur() { }

    public Utilisateur(int id, String nom, String email, String motDePasse, Role role, double solde) {
        this.id = id;
        this.nom = nom;
        this.email = email;
        this.motDePasse = motDePasse;
        this.role = role;
        this.solde = solde;
    }

    /** Ajoute de l'argent au portefeuille. */
    public void crediter(double montant) {
        if (montant <= 0) throw new IllegalArgumentException("Le montant doit être positif");
        solde += montant;
    }

    /** Retire de l'argent du portefeuille (solde suffisant obligatoire). */
    public void debiter(double montant) {
        if (montant <= 0) throw new IllegalArgumentException("Le montant doit être positif");
        if (montant > solde) throw new IllegalStateException("Solde insuffisant");
        solde -= montant;
    }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }
    public String getNom() { return nom; }
    public void setNom(String nom) { this.nom = nom; }
    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }
    public String getMotDePasse() { return motDePasse; }
    public void setMotDePasse(String motDePasse) { this.motDePasse = motDePasse; }
    public Role getRole() { return role; }
    public void setRole(Role role) { this.role = role; }
    public double getSolde() { return solde; }
    public void setSolde(double solde) { this.solde = solde; }

    @Override
    public String toString() {
        return id + " | " + nom + " | " + email + " | " + role + " | solde=" + solde;
    }
}
