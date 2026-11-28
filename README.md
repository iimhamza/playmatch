# PlayMatch

Application de réservation et de gestion de matchs de football (Java 21, Swing, MySQL).
Mini-projet de Génie Logiciel – ISITCOM Sousse – 2LM/Licence – Enseignante : Manel Chahed.

**Équipe :** AYARI Hamza, BEN HAMOUDA Takwa, OUCHOUACHA Om Khir

## Fonctionnalités
- Rôles : joueur (capitaine), propriétaire de stade, administrateur
- Création d'équipes (5 à 8 joueurs, un gardien), défis entre équipes
- Réservation de terrain (1h30) validée par le propriétaire
- Paiement retenu par joueur (prix du match ÷ joueurs + 5 % de frais), libéré à la confirmation
- Remboursement selon le délai d'annulation

## Lancer le projet
1. Installer Java 21, Maven et MySQL.
2. Dans MySQL Workbench, exécuter `sql/schema.sql` puis `sql/data.sql`.
3. Dans `src/main/java/playmatch/util/DBConnection.java`, mettre votre mot de passe MySQL.
4. Ouvrir le projet dans IntelliJ IDEA, recharger Maven, lancer `playmatch.view.App`.

## Comptes de test
| Rôle | E-mail | Mot de passe |
|---|---|---|
| Admin | admin@playmatch.tn | admin123 |
| Propriétaire | karim@stade.tn | owner123 |
| Joueur (capitaine Lions) | ali@mail.tn | pass |
| Joueur (capitaine Eagles) | sami@mail.tn | pass |

## Structure
`model` · `dao` · `service` · `view` · `util` (architecture en couches) ; `sql/` scripts de la base ; `docs/` rapport et diagrammes.
