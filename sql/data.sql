USE playmatch;

INSERT INTO utilisateur (nom, email, mot_de_passe, role, solde) VALUES
('Admin', 'admin@playmatch.tn', 'admin123', 'ADMIN', 0),
('Karim Owner', 'karim@stade.tn', 'owner123', 'PROPRIETAIRE', 0),
('Ali', 'ali@mail.tn', 'pass', 'JOUEUR', 50),
('Omar', 'omar@mail.tn', 'pass', 'JOUEUR', 50),
('Youssef', 'youssef@mail.tn', 'pass', 'JOUEUR', 50),
('Hamza', 'hamza@mail.tn', 'pass', 'JOUEUR', 50),
('Nizar', 'nizar@mail.tn', 'pass', 'JOUEUR', 50),
('Sami', 'sami@mail.tn', 'pass', 'JOUEUR', 50),
('Walid', 'walid@mail.tn', 'pass', 'JOUEUR', 50),
('Mehdi', 'mehdi@mail.tn', 'pass', 'JOUEUR', 50),
('Rami', 'rami@mail.tn', 'pass', 'JOUEUR', 50),
('Fares', 'fares@mail.tn', 'pass', 'JOUEUR', 50);

INSERT INTO profil_joueur (id_utilisateur, poste, niveau, ville) VALUES
(3,'GARDIEN','AVANCE','Sousse'),(4,'DEFENSEUR','INTERMEDIAIRE','Sousse'),
(5,'DEFENSEUR','INTERMEDIAIRE','Sousse'),(6,'MILIEU','AVANCE','Sousse'),
(7,'ATTAQUANT','DEBUTANT','Sousse'),(8,'GARDIEN','INTERMEDIAIRE','Sousse'),
(9,'DEFENSEUR','AVANCE','Sousse'),(10,'MILIEU','INTERMEDIAIRE','Sousse'),
(11,'MILIEU','DEBUTANT','Sousse'),(12,'ATTAQUANT','AVANCE','Sousse');

INSERT INTO terrain (id_proprietaire, nom, ville, format_max, prix_match) VALUES
(2,'Stade Soccer Zone','Sousse',8,60.00),
(2,'Mini Foot Center','Sousse',5,80.00);

INSERT INTO equipe (nom, id_capitaine) VALUES ('Lions',3),('Eagles',8);

INSERT INTO membre_equipe (id_equipe, id_joueur) VALUES
(1,3),(1,4),(1,5),(1,6),(1,7),
(2,8),(2,9),(2,10),(2,11),(2,12);

INSERT INTO defi (id_equipe_defiante, id_equipe_defiee, statut) VALUES (1,2,'ACCEPTE');

INSERT INTO match_foot (id_defi, id_terrain, date_match, heure_debut, heure_fin, taille_equipe, statut)
VALUES (1,1,'2026-12-05','18:00','19:30',5,'CONFIRME');

INSERT INTO paiement (id_joueur, id_match, montant_terrain, frais_app, statut) VALUES
(3,1,6.00,0.30,'CONFIRME'),(4,1,6.00,0.30,'CONFIRME'),(5,1,6.00,0.30,'CONFIRME'),
(6,1,6.00,0.30,'CONFIRME'),(7,1,6.00,0.30,'CONFIRME'),(8,1,6.00,0.30,'CONFIRME'),
(9,1,6.00,0.30,'CONFIRME'),(10,1,6.00,0.30,'CONFIRME'),(11,1,6.00,0.30,'CONFIRME'),
(12,1,6.00,0.30,'CONFIRME');
