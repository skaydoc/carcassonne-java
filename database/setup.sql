-- ============================================
-- Script de creation de la base Carcassonne
-- ============================================

-- Creer la base de donnees
CREATE DATABASE IF NOT EXISTS carcassonne_db 
CHARACTER SET utf8mb4 
COLLATE utf8mb4_unicode_ci;

USE carcassonne_db;

-- ============================================
-- Table des JOUEURS
-- ============================================
CREATE TABLE IF NOT EXISTS joueurs (
    id INT AUTO_INCREMENT PRIMARY KEY,
    pseudo VARCHAR(50) UNIQUE NOT NULL,
    password_hash VARCHAR(256) NOT NULL,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    last_login TIMESTAMP NULL,
    parties_jouees INT DEFAULT 0,
    parties_gagnees INT DEFAULT 0,
    parties_perdues INT DEFAULT 0,
    score_total INT DEFAULT 0
);

-- ============================================
-- Table des SPECTATEURS (temporaires)
-- ============================================
CREATE TABLE IF NOT EXISTS spectateurs (
    id INT AUTO_INCREMENT PRIMARY KEY,
    pseudo VARCHAR(100) UNIQUE NOT NULL,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    last_activity TIMESTAMP NULL
);

-- ============================================
-- Table des ARBITRES
-- ============================================
CREATE TABLE IF NOT EXISTS arbitres (
    id INT AUTO_INCREMENT PRIMARY KEY,
    pseudo VARCHAR(50) UNIQUE NOT NULL,
    password_hash VARCHAR(256) NOT NULL,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    last_login TIMESTAMP NULL,
    parties_arbitrees INT DEFAULT 0
);

-- ============================================
-- Table des PARTIES (2 à 4 joueurs + arbitrage)
-- ============================================
CREATE TABLE IF NOT EXISTS parties (
    id INT AUTO_INCREMENT PRIMARY KEY,
    seed BIGINT DEFAULT 0,
    INDEX idx_parties_statut (statut),
    joueur1_id INT NOT NULL,
    joueur2_id INT NOT NULL,
    joueur3_id INT NULL,
    joueur4_id INT NULL,
    score_joueur1 INT DEFAULT 0,
    score_joueur2 INT DEFAULT 0,
    score_joueur3 INT DEFAULT 0,
    score_joueur4 INT DEFAULT 0,
    type_arbitrage ENUM('auto', 'manuel') DEFAULT 'auto',
    arbitre_id INT NULL,
    statut ENUM('en_cours', 'terminee', 'en_attente') DEFAULT 'en_cours',
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    FOREIGN KEY (joueur1_id) REFERENCES joueurs(id),
    FOREIGN KEY (joueur2_id) REFERENCES joueurs(id),
    FOREIGN KEY (joueur3_id) REFERENCES joueurs(id),
    FOREIGN KEY (joueur4_id) REFERENCES joueurs(id),
    FOREIGN KEY (arbitre_id) REFERENCES arbitres(id)
);



-- ============================================
-- Table des COUPS (échange de coups entre clients)
-- ============================================
CREATE TABLE IF NOT EXISTS coups (
    id INT AUTO_INCREMENT PRIMARY KEY,
    partie_id INT NOT NULL,
    joueur_pseudo VARCHAR(50) NOT NULL,
    type_coup ENUM('PLACE_TILE', 'PLACE_MEEPLE', 'SKIP_MEEPLE', 'ROTATE') NOT NULL,
    tile_desc VARCHAR(100),
    pos_x INT,
    pos_y INT,
    meeple_direction VARCHAR(10),
    meeple_type VARCHAR(20),
    rotation INT DEFAULT 0,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    INDEX idx_coups_partie (partie_id, id),
    FOREIGN KEY (partie_id) REFERENCES parties(id)
);
