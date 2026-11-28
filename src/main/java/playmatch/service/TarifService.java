package playmatch.service;

/** Calcul du prix par joueur : prix du match / nombre de joueurs, plus 5 % de frais fixes. */
public class TarifService {
    public static final double TAUX_FRAIS = 0.05;

    private TarifService() { }

    /** Part du terrain pour un joueur = prix du match / (2 x taille d'une équipe). */
    public static double partTerrain(double prixMatch, int tailleEquipe) {
        return arrondir(prixMatch / (2.0 * tailleEquipe));
    }

    public static double frais(double partTerrain) {
        return arrondir(partTerrain * TAUX_FRAIS);
    }

    /** Montant total à payer par un joueur. */
    public static double total(double prixMatch, int tailleEquipe) {
        double part = partTerrain(prixMatch, tailleEquipe);
        return arrondir(part + frais(part));
    }

    public static double arrondir(double valeur) {
        return Math.round(valeur * 100.0) / 100.0;
    }
}
