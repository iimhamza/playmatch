package playmatch.service;

import playmatch.dao.*;
import playmatch.model.*;

import java.sql.SQLException;
import java.time.Duration;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

/** Règles métier : défis, réservation, paiement bloqué, remboursement. */
public class MatchService {
    public static final int DUREE_MINUTES = 90;
    public static final int TAILLE_MIN = 5;
    public static final int TAILLE_MAX = 8;

    private final EquipeDAO equipeDAO = new EquipeDAO();
    private final MembreEquipeDAO membreDAO = new MembreEquipeDAO();
    private final DefiDAO defiDAO = new DefiDAO();
    private final TerrainDAO terrainDAO = new TerrainDAO();
    private final MatchFootDAO matchDAO = new MatchFootDAO();
    private final PaiementDAO paiementDAO = new PaiementDAO();
    private final UtilisateurDAO utilisateurDAO = new UtilisateurDAO();
    private final ConsultationDAO conso = new ConsultationDAO();

    // ---------- Règle : équipes équilibrées ----------
    public Defi lancerDefi(int idCapitaine, int idEquipeDefiante, int idEquipeDefiee)
            throws SQLException, RegleMetierException {
        Equipe a = equipeDAO.trouverParId(idEquipeDefiante);
        Equipe b = equipeDAO.trouverParId(idEquipeDefiee);
        if (a == null || b == null) throw new RegleMetierException("Équipe introuvable");
        if (a.getIdCapitaine() != idCapitaine) throw new RegleMetierException("Seul le capitaine peut lancer un défi");
        if (a.getId() == b.getId()) throw new RegleMetierException("Une équipe ne peut pas se défier elle-même");

        int na = membreDAO.compter(a.getId());
        int nb = membreDAO.compter(b.getId());
        if (na < TAILLE_MIN || na > TAILLE_MAX)
            throw new RegleMetierException("L'équipe " + a.getNom() + " doit avoir entre 5 et 8 joueurs (actuellement " + na + ")");
        if (na != nb)
            throw new RegleMetierException("Les deux équipes doivent avoir le même nombre de joueurs (" + na + " contre " + nb + ")");
        if (!membreDAO.aUnGardien(a.getId())) throw new RegleMetierException("L'équipe " + a.getNom() + " n'a pas de gardien");
        if (!membreDAO.aUnGardien(b.getId())) throw new RegleMetierException("L'équipe " + b.getNom() + " n'a pas de gardien");
        Set<Integer> idsA = new HashSet<>();
        for (Utilisateur u : membreDAO.listerJoueurs(a.getId())) idsA.add(u.getId());
        for (Utilisateur u : membreDAO.listerJoueurs(b.getId()))
            if (idsA.contains(u.getId()))
                throw new RegleMetierException("Le joueur " + u.getNom() + " fait partie des deux équipes : il ne peut pas jouer contre lui-même");

        Defi d = new Defi();
        d.setIdEquipeDefiante(a.getId());
        d.setIdEquipeDefiee(b.getId());
        d.setStatut(StatutDefi.ENVOYE);
        defiDAO.creer(d);
        return d;
    }

    public void repondreDefi(int idDefi, int idCapitaine, boolean accepter) throws SQLException, RegleMetierException {
        Defi d = defiDAO.trouverParId(idDefi);
        if (d == null) throw new RegleMetierException("Défi introuvable");
        Equipe defiee = equipeDAO.trouverParId(d.getIdEquipeDefiee());
        if (defiee.getIdCapitaine() != idCapitaine)
            throw new RegleMetierException("Seul le capitaine de l'équipe défiée peut répondre");
        if (d.getStatut() != StatutDefi.ENVOYE) throw new RegleMetierException("Ce défi a déjà reçu une réponse");
        d.setStatut(accepter ? StatutDefi.ACCEPTE : StatutDefi.REFUSE);
        defiDAO.modifier(d);
    }

    // ---------- Règle : disponibilité du terrain ----------
    public MatchFoot demanderReservation(int idDefi, int idTerrain, LocalDate date, LocalTime debut)
            throws SQLException, RegleMetierException {
        return demanderReservation(null, idDefi, idTerrain, date, debut);
    }

    /** idUtilisateur : le capitaine qui réserve (null = pas de contrôle, utilisé par les tests). */
    public MatchFoot demanderReservation(Integer idUtilisateur, int idDefi, int idTerrain, LocalDate date, LocalTime debut)
            throws SQLException, RegleMetierException {
        Defi d = defiDAO.trouverParId(idDefi);
        if (d == null || d.getStatut() != StatutDefi.ACCEPTE)
            throw new RegleMetierException("Le défi doit d'abord être accepté par l'équipe adverse");
        if (idUtilisateur != null) verifierCapitaine(d, idUtilisateur);

        MatchFoot existant = null;
        for (MatchFoot m : matchDAO.listerTous()) if (m.getIdDefi() == idDefi) existant = m;
        if (existant != null && existant.getStatut() != StatutMatch.REJETE)
            throw new RegleMetierException("Une réservation existe déjà pour ce défi");   // un refus du propriétaire permet de redemander
        if (LocalDateTime.of(date, debut).isBefore(LocalDateTime.now()))
            throw new RegleMetierException("Impossible de réserver dans le passé");

        Terrain t = terrainDAO.trouverParId(idTerrain);
        if (t == null) throw new RegleMetierException("Terrain introuvable");

        int taille = membreDAO.compter(d.getIdEquipeDefiante());
        if (taille != membreDAO.compter(d.getIdEquipeDefiee()))
            throw new RegleMetierException("Les équipes n'ont plus la même taille");
        if (taille < TAILLE_MIN || taille > TAILLE_MAX)
            throw new RegleMetierException("Chaque équipe doit avoir entre 5 et 8 joueurs");
        if (taille > t.getFormatMax())
            throw new RegleMetierException("Ce terrain ne supporte pas un match " + taille + " contre " + taille);

        LocalTime fin = debut.plusMinutes(DUREE_MINUTES);
        if (fin.isBefore(debut)) throw new RegleMetierException("Le match (1h30) doit se terminer avant minuit");
        for (MatchFoot m : matchDAO.listerParTerrainEtDate(idTerrain, date)) {
            if (debut.isBefore(m.getHeureFin()) && fin.isAfter(m.getHeureDebut()))
                throw new RegleMetierException("Terrain indisponible : un match occupe déjà le créneau "
                        + m.getHeureDebut() + " - " + m.getHeureFin());
        }
        int idExclu = existant == null ? 0 : existant.getId();
        for (Utilisateur u : joueursDuDefi(d))
            if (conso.joueurOccupe(u.getId(), date, debut, fin, idExclu))
                throw new RegleMetierException(u.getNom() + " a déjà un match à cette heure");

        MatchFoot m = existant != null ? existant : new MatchFoot();
        m.setIdDefi(idDefi);
        m.setIdTerrain(idTerrain);
        m.setDateMatch(date);
        m.setHeureDebut(debut);
        m.setHeureFin(fin);
        m.setTailleEquipe(taille);
        m.setStatut(StatutMatch.EN_ATTENTE_PROPRIETAIRE);
        if (existant != null) matchDAO.modifier(m); else matchDAO.creer(m);
        return m;
    }

    public void repondreReservation(int idMatch, int idProprietaire, boolean accepter)
            throws SQLException, RegleMetierException {
        MatchFoot m = chargerMatch(idMatch);
        Terrain t = terrainDAO.trouverParId(m.getIdTerrain());
        if (t.getIdProprietaire() != idProprietaire)
            throw new RegleMetierException("Seul le propriétaire du terrain peut répondre");
        if (m.getStatut() != StatutMatch.EN_ATTENTE_PROPRIETAIRE)
            throw new RegleMetierException("Cette réservation a déjà reçu une réponse");
        m.setStatut(accepter ? StatutMatch.ACCEPTE : StatutMatch.REJETE);
        matchDAO.modifier(m);
    }

    // ---------- Règle : paiement bloqué, match confirmé quand tous ont payé ----------
    public double montantAPayer(int idMatch) throws SQLException, RegleMetierException {
        MatchFoot m = chargerMatch(idMatch);
        Terrain t = terrainDAO.trouverParId(m.getIdTerrain());
        return TarifService.total(t.getPrixMatch(), m.getTailleEquipe());
    }

    public List<Utilisateur> joueursDuMatch(MatchFoot m) throws SQLException {
        return joueursDuDefi(defiDAO.trouverParId(m.getIdDefi()));
    }

    private List<Utilisateur> joueursDuDefi(Defi d) throws SQLException {
        List<Utilisateur> joueurs = new ArrayList<>(membreDAO.listerJoueurs(d.getIdEquipeDefiante()));
        joueurs.addAll(membreDAO.listerJoueurs(d.getIdEquipeDefiee()));
        return joueurs;
    }

    public Paiement payer(int idMatch, int idJoueur) throws SQLException, RegleMetierException {
        MatchFoot m = chargerMatch(idMatch);
        if (m.getStatut() == StatutMatch.CONFIRME)
            throw new RegleMetierException("Tous les joueurs ont déjà payé : le match est confirmé");
        if (m.getStatut() != StatutMatch.ACCEPTE)
            throw new RegleMetierException("Le paiement n'est possible qu'après l'acceptation du propriétaire");
        List<Utilisateur> joueurs = joueursDuMatch(m);
        if (joueurs.stream().noneMatch(u -> u.getId() == idJoueur))
            throw new RegleMetierException("Ce joueur ne participe pas à ce match");
        for (Paiement p : paiementDAO.listerParMatch(idMatch))
            if (p.getIdJoueur() == idJoueur) throw new RegleMetierException("Ce joueur a déjà payé");

        Terrain t = terrainDAO.trouverParId(m.getIdTerrain());
        double part = TarifService.partTerrain(t.getPrixMatch(), m.getTailleEquipe());
        double frais = TarifService.frais(part);
        double total = TarifService.arrondir(part + frais);

        Utilisateur u = utilisateurDAO.trouverParId(idJoueur);
        if (u.getSolde() < total)
            throw new RegleMetierException("Solde insuffisant : " + total + " DT à payer, solde actuel " + u.getSolde() + " DT");
        u.debiter(total);                      // l'argent est bloqué (retiré du portefeuille)
        utilisateurDAO.modifier(u);

        Paiement p = new Paiement();
        p.setIdJoueur(idJoueur);
        p.setIdMatch(idMatch);
        p.setMontantTerrain(part);
        p.setFraisApp(frais);
        p.setStatut(StatutPaiement.EN_ATTENTE);
        paiementDAO.creer(p);

        List<Paiement> tous = paiementDAO.listerParMatch(idMatch);
        if (tous.size() == joueurs.size()) {   // tout le monde a payé : le match est confirmé
            for (Paiement x : tous) { x.setStatut(StatutPaiement.CONFIRME); paiementDAO.modifier(x); }
            m.setStatut(StatutMatch.CONFIRME);
            matchDAO.modifier(m);
        }
        return p;
    }

    // ---------- Règle : remboursement selon le délai ----------
    public void annuler(int idMatch, boolean parUnJoueur) throws SQLException, RegleMetierException {
        annuler(idMatch, parUnJoueur, LocalDateTime.now());
    }

    /** Annulation d'un match. Par un joueur : 100 % si plus de 24 h, 50 % du terrain (sans les frais) entre 2 h et 24 h,
     *  rien si moins de 2 h. Sinon (propriétaire, match incomplet) : remboursement complet. */
    public void annuler(int idMatch, boolean parUnJoueur, LocalDateTime maintenant)
            throws SQLException, RegleMetierException {
        MatchFoot m = chargerMatch(idMatch);
        if (m.getStatut() == StatutMatch.JOUE || m.getStatut() == StatutMatch.ANNULE || m.getStatut() == StatutMatch.REJETE)
            throw new RegleMetierException("Ce match ne peut plus être annulé");

        double tauxTerrain = 1, tauxFrais = 1;
        if (parUnJoueur) {
            long minutes = Duration.between(maintenant, LocalDateTime.of(m.getDateMatch(), m.getHeureDebut())).toMinutes();
            if (minutes >= 24 * 60) { tauxTerrain = 1; tauxFrais = 1; }
            else if (minutes >= 2 * 60) { tauxTerrain = 0.5; tauxFrais = 0; }
            else { tauxTerrain = 0; tauxFrais = 0; }
        }
        for (Paiement p : paiementDAO.listerParMatch(idMatch)) {
            double remb = TarifService.arrondir(p.getMontantTerrain() * tauxTerrain + p.getFraisApp() * tauxFrais);
            if (remb > 0) {
                Utilisateur u = utilisateurDAO.trouverParId(p.getIdJoueur());
                u.crediter(remb);
                utilisateurDAO.modifier(u);
            }
            p.setMontantRembourse(remb);
            p.setStatut(StatutPaiement.REMBOURSE);
            paiementDAO.modifier(p);
        }
        m.setStatut(StatutMatch.ANNULE);
        matchDAO.modifier(m);
    }

    /** Le propriétaire confirme que le match a eu lieu : les paiements sont libérés. */
    public void terminerMatch(int idMatch, int idProprietaire) throws SQLException, RegleMetierException {
        MatchFoot m = chargerMatch(idMatch);
        Terrain t = terrainDAO.trouverParId(m.getIdTerrain());
        if (t.getIdProprietaire() != idProprietaire)
            throw new RegleMetierException("Seul le propriétaire du terrain peut confirmer la tenue du match");
        if (m.getStatut() != StatutMatch.CONFIRME)
            throw new RegleMetierException("Seul un match confirmé (tous les joueurs ont payé) peut être terminé");
        for (Paiement p : paiementDAO.listerParMatch(idMatch)) {
            p.setStatut(StatutPaiement.LIBERE);
            paiementDAO.modifier(p);
        }
        m.setStatut(StatutMatch.JOUE);
        matchDAO.modifier(m);
    }

    // ---------- Annulations avec contrôle des droits ----------
    /** Annulation par un capitaine : remboursement selon le délai (100 % / 50 % / 0 %). */
    public void annulerParCapitaine(int idMatch, int idUtilisateur) throws SQLException, RegleMetierException {
        MatchFoot m = chargerMatch(idMatch);
        verifierCapitaine(defiDAO.trouverParId(m.getIdDefi()), idUtilisateur);
        annuler(idMatch, true);
    }

    /** Annulation par le propriétaire du terrain : remboursement complet. */
    public void annulerParProprietaire(int idMatch, int idProprietaire) throws SQLException, RegleMetierException {
        MatchFoot m = chargerMatch(idMatch);
        if (terrainDAO.trouverParId(m.getIdTerrain()).getIdProprietaire() != idProprietaire)
            throw new RegleMetierException("Seul le propriétaire du terrain peut annuler ce match");
        annuler(idMatch, false);
    }

    /** Le capitaine de l'équipe défiante retire un défi qui n'a pas encore reçu de réponse. */
    public void annulerDefi(int idDefi, int idCapitaine) throws SQLException, RegleMetierException {
        Defi d = defiDAO.trouverParId(idDefi);
        if (d == null) throw new RegleMetierException("Défi introuvable");
        if (equipeDAO.trouverParId(d.getIdEquipeDefiante()).getIdCapitaine() != idCapitaine)
            throw new RegleMetierException("Seul le capitaine de l'équipe défiante peut annuler ce défi");
        if (d.getStatut() != StatutDefi.ENVOYE) throw new RegleMetierException("Ce défi a déjà reçu une réponse");
        d.setStatut(StatutDefi.EXPIRE);
        defiDAO.modifier(d);
    }

    private void verifierCapitaine(Defi d, int idUtilisateur) throws SQLException, RegleMetierException {
        Equipe a = equipeDAO.trouverParId(d.getIdEquipeDefiante());
        Equipe b = equipeDAO.trouverParId(d.getIdEquipeDefiee());
        if (a.getIdCapitaine() != idUtilisateur && b.getIdCapitaine() != idUtilisateur)
            throw new RegleMetierException("Seul un capitaine des deux équipes peut effectuer cette action");
    }

    // ---------- Consultations pour l'interface ----------
    public List<Vues.DefiInfo> defisDuJoueur(int idJoueur) throws SQLException { return conso.defisDuJoueur(idJoueur); }
    public List<Vues.MatchInfo> matchsDuJoueur(int idJoueur) throws SQLException { return conso.matchsDuJoueur(idJoueur); }
    public List<Vues.MatchInfo> matchsDuProprietaire(int idProprio) throws SQLException { return conso.matchsDuProprietaire(idProprio); }

    /** Défis acceptés, sans réservation en cours, pour lesquels le joueur est capitaine. */
    public List<Vues.DefiInfo> defisReservables(int idUtilisateur) throws SQLException {
        List<Vues.DefiInfo> liste = new ArrayList<>();
        for (Vues.DefiInfo d : conso.defisDuJoueur(idUtilisateur))
            if (d.statut().equals("ACCEPTE") && !d.aUnMatch()
                    && (d.idCapitaineDefiante() == idUtilisateur || d.idCapitaineDefiee() == idUtilisateur)) liste.add(d);
        return liste;
    }

    private MatchFoot chargerMatch(int idMatch) throws SQLException, RegleMetierException {
        MatchFoot m = matchDAO.trouverParId(idMatch);
        if (m == null) throw new RegleMetierException("Match introuvable");
        return m;
    }
}
