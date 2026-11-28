CREATE DATABASE playmatch;
USE playmatch;

CREATE TABLE utilisateur (
  id INT AUTO_INCREMENT PRIMARY KEY,
  nom VARCHAR(100) NOT NULL,
  email VARCHAR(150) NOT NULL UNIQUE,
  mot_de_passe VARCHAR(255) NOT NULL,
  role ENUM('JOUEUR','PROPRIETAIRE','ADMIN') NOT NULL,
  solde DECIMAL(10,2) NOT NULL DEFAULT 0
);

CREATE TABLE terrain (
  id INT AUTO_INCREMENT PRIMARY KEY,
  id_proprietaire INT NOT NULL,
  nom VARCHAR(100) NOT NULL,
  ville VARCHAR(100) NOT NULL,
  format_max INT NOT NULL,          -- ex: 8 = jusqu'à 8v8
  prix_heure DECIMAL(10,2) NOT NULL,
  FOREIGN KEY (id_proprietaire) REFERENCES utilisateur(id)
);

CREATE TABLE equipe (
  id INT AUTO_INCREMENT PRIMARY KEY,
  nom VARCHAR(100) NOT NULL UNIQUE,
  id_capitaine INT NOT NULL,
  FOREIGN KEY (id_capitaine) REFERENCES utilisateur(id)
);

CREATE TABLE membre_equipe (
  id_equipe INT NOT NULL,
  id_joueur INT NOT NULL,
  PRIMARY KEY (id_equipe, id_joueur),
  FOREIGN KEY (id_equipe) REFERENCES equipe(id),
  FOREIGN KEY (id_joueur) REFERENCES utilisateur(id)
);

CREATE TABLE profil_joueur (
  id INT AUTO_INCREMENT PRIMARY KEY,
  id_utilisateur INT NOT NULL UNIQUE,
  poste ENUM('GARDIEN','DEFENSEUR','MILIEU','ATTAQUANT') NOT NULL,
  niveau ENUM('DEBUTANT','INTERMEDIAIRE','AVANCE') NOT NULL,
  ville VARCHAR(100) NOT NULL,
  FOREIGN KEY (id_utilisateur) REFERENCES utilisateur(id)
);

CREATE TABLE defi (
  id INT AUTO_INCREMENT PRIMARY KEY,
  id_equipe_defiante INT NOT NULL,
  id_equipe_defiee INT NOT NULL,
  statut ENUM('ENVOYE','ACCEPTE','REFUSE','EXPIRE') NOT NULL DEFAULT 'ENVOYE',
  date_creation DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
  FOREIGN KEY (id_equipe_defiante) REFERENCES equipe(id),
  FOREIGN KEY (id_equipe_defiee) REFERENCES equipe(id),
  CHECK (id_equipe_defiante <> id_equipe_defiee)
);

CREATE TABLE match_foot (
  id INT AUTO_INCREMENT PRIMARY KEY,
  id_defi INT NOT NULL UNIQUE,
  id_terrain INT NOT NULL,
  date_match DATE NOT NULL,
  heure_debut TIME NOT NULL,
  heure_fin TIME NOT NULL,
  taille_equipe INT NOT NULL,
  statut ENUM('EN_ATTENTE_PROPRIETAIRE','ACCEPTE','REJETE','CONFIRME','JOUE','ANNULE')
         NOT NULL DEFAULT 'EN_ATTENTE_PROPRIETAIRE',
  FOREIGN KEY (id_defi) REFERENCES defi(id),
  FOREIGN KEY (id_terrain) REFERENCES terrain(id),
  CHECK (taille_equipe BETWEEN 5 AND 8),
  CHECK (heure_fin > heure_debut)
);

CREATE TABLE paiement (
  id INT AUTO_INCREMENT PRIMARY KEY,
  id_joueur INT NOT NULL,
  id_match INT NOT NULL,
  montant_terrain DECIMAL(10,2) NOT NULL,
  frais_app DECIMAL(10,2) NOT NULL,
  statut ENUM('EN_ATTENTE','CONFIRME','LIBERE','REMBOURSE') NOT NULL DEFAULT 'EN_ATTENTE',
  date_paiement DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
  UNIQUE (id_joueur, id_match),
  FOREIGN KEY (id_joueur) REFERENCES utilisateur(id),
  FOREIGN KEY (id_match) REFERENCES match_foot(id)
);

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

INSERT INTO terrain (id_proprietaire, nom, ville, format_max, prix_heure) VALUES
(2,'Stade Soccer Zone','Sousse',8,60.00),
(2,'Mini Foot Center','Sousse',5,40.00);

INSERT INTO equipe (nom, id_capitaine) VALUES ('Lions',3),('Eagles',8);

INSERT INTO membre_equipe (id_equipe, id_joueur) VALUES
(1,3),(1,4),(1,5),(1,6),(1,7),
(2,8),(2,9),(2,10),(2,11),(2,12);

INSERT INTO defi (id_equipe_defiante, id_equipe_defiee, statut) VALUES (1,2,'ACCEPTE');

INSERT INTO match_foot (id_defi, id_terrain, date_match, heure_debut, heure_fin, taille_equipe, statut)
VALUES (1,1,'2026-12-05','18:00','19:00',5,'CONFIRME');

INSERT INTO paiement (id_joueur, id_match, montant_terrain, frais_app, statut) VALUES
(3,1,6.00,0.60,'CONFIRME'),(4,1,6.00,0.60,'CONFIRME'),(5,1,6.00,0.60,'CONFIRME'),
(6,1,6.00,0.60,'CONFIRME'),(7,1,6.00,0.60,'CONFIRME'),(8,1,6.00,0.60,'CONFIRME'),
(9,1,6.00,0.60,'CONFIRME'),(10,1,6.00,0.60,'CONFIRME'),(11,1,6.00,0.60,'CONFIRME'),
(12,1,6.00,0.60,'CONFIRME');
