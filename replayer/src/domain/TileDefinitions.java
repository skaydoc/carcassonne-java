package domain;

import java.util.*;

/**
 * Définitions des 72 tuiles du jeu de base Carcassonne.
 * Source: https://wikicarpedia.com/car/Base_game
 * 
 * Nomenclature selon le sujet (Table 3):
 * - c = ville, C = ville+blason, f = champ, r = route
 * - Format: Nord-Est-Sud-Ouest[:A pour abbaye]
 */
public class TileDefinitions {

    /** Mapping description -> lettre image (tile-X.png) */
    private static final Map<String, String> IMAGE_IDS = new LinkedHashMap<>();
    static {
        IMAGE_IDS.put("f-f-frf-f:A", "a");
        IMAGE_IDS.put("f-f-f-f:A", "b");
        IMAGE_IDS.put("C-C-C-C", "c");
        IMAGE_IDS.put("c-frf-f-frf", "d");
        IMAGE_IDS.put("c-f-f-f", "e");
        IMAGE_IDS.put("C-C-f-f", "f");
        IMAGE_IDS.put("c-c-f-f", "g");
        IMAGE_IDS.put("c-f-c1-f", "h");
        IMAGE_IDS.put("c-f-c-f", "i");
        IMAGE_IDS.put("c-frf-frf-f", "j");
        IMAGE_IDS.put("c-f-frf-frf", "k");
        IMAGE_IDS.put("c-frf-frf-frf", "l");
        IMAGE_IDS.put("C-C-f-C", "m");
        IMAGE_IDS.put("c-c-f-c", "n");
        IMAGE_IDS.put("C-C-frf-C", "o");
        IMAGE_IDS.put("c-c-frf-c", "p");
        IMAGE_IDS.put("C-C-frf-f", "q");
        IMAGE_IDS.put("c-c-frf-f", "r");
        IMAGE_IDS.put("f-frf-frf-frf", "s");
        IMAGE_IDS.put("frf-frf-frf-frf", "t");
        IMAGE_IDS.put("f-frf-f-frf", "u");
        IMAGE_IDS.put("f-f-frf-frf", "v");
    }

    public static String getImageId(String description) {
        return IMAGE_IDS.get(description);
    }

    /**
     * Retourne toutes les tuiles du jeu de base avec leurs quantités.
     * 
     * @return Map description -> quantité
     */
    public static Map<String, Integer> getBaseTileCounts() {
        Map<String, Integer> tiles = new LinkedHashMap<>();

        // === VILLES ===
        // Ville complète (4 côtés)
        tiles.put("C-C-C-C", 1); // Ville 4 côtés avec blason

        // Ville 3 côtés
        tiles.put("c-c-f-c", 3); // Ville 3 côtés
        tiles.put("C-C-f-C", 1); // Ville 3 côtés avec blason
        tiles.put("c-c-frf-c", 1); // Ville 3 côtés avec route
        tiles.put("C-C-frf-C", 2); // Ville 3 côtés avec route et blason

        // Ville 2 côtés (opposés)
        tiles.put("c-f-c-f", 1); // Deux villes opposées (non connectées)
        tiles.put("c-f-c1-f", 2); // Deux villes opposées séparées

        // Ville 2 côtés (adjacents) - en coin
        tiles.put("c-c-f-f", 3); // Ville en coin
        tiles.put("C-C-f-f", 2); // Ville en coin avec blason
        tiles.put("c-c-frf-f", 3); // Ville en coin avec route
        tiles.put("C-C-frf-f", 2); // Ville en coin avec route et blason

        // Ville 1 côté
        tiles.put("c-f-f-f", 5); // Ville simple
        tiles.put("c-frf-f-frf", 4); // Ville avec route droite
        tiles.put("c-f-frf-frf", 3); // Ville avec route courbe
        tiles.put("c-frf-frf-f", 3); // Ville avec route courbe (autre sens)
        tiles.put("c-frf-frf-frf", 3); // Ville avec 3 routes

        // === ROUTES ===
        // Route droite
        tiles.put("f-frf-f-frf", 8); // Route droite

        // Route courbe
        tiles.put("f-f-frf-frf", 9); // Route courbe

        // Croisement 3 routes
        tiles.put("f-frf-frf-frf", 4); // T intersection

        // Croisement 4 routes
        tiles.put("frf-frf-frf-frf", 1); // Carrefour

        // === ABBAYES ===
        tiles.put("f-f-f-f:A", 4); // Abbaye seule
        tiles.put("f-f-frf-f:A", 2); // Abbaye avec route

        return tiles;
    }

    /**
     * Crée un deck complet de tuiles pour une partie.
     * 
     * @return Stack de tuiles mélangées
     */
    public static Stack<Tile> createDeck() {
        Stack<Tile> deck = new Stack<>();
        Map<String, Integer> tileCounts = getBaseTileCounts();

        int tileId = 1;
        for (Map.Entry<String, Integer> entry : tileCounts.entrySet()) {
            String description = entry.getKey();
            int count = entry.getValue();
            String imageId = getImageId(description);

            for (int i = 0; i < count; i++) {
                Tile tile = TileParser.parse(description);
                if (imageId != null) tile.setTileImageId(imageId);
                deck.push(tile);
                tileId++;
            }
        }

        Collections.shuffle(deck);
        return deck;
    }

    /**
     * Retourne la tuile de départ standard.
     * C'est la tuile avec une ville en haut, route à droite et gauche, champ en
     * bas.
     */
    public static Tile getStartingTile() {
        Tile tile = TileParser.parse("c-frf-f-frf");
        tile.setTileImageId("d");
        return tile;
    }

    /**
     * Retourne le nombre total de tuiles dans le jeu de base.
     */
    public static int getTotalTileCount() {
        return getBaseTileCounts().values().stream()
                .mapToInt(Integer::intValue)
                .sum();
    }

    /**
     * Affiche un résumé des tuiles disponibles.
     */
    public static String getSummary() {
        StringBuilder sb = new StringBuilder();
        sb.append("=== Tuiles Carcassonne (Base Game) ===\n");
        sb.append("Total: ").append(getTotalTileCount()).append(" tuiles\n\n");

        Map<String, Integer> tiles = getBaseTileCounts();
        for (Map.Entry<String, Integer> entry : tiles.entrySet()) {
            sb.append(String.format("%-20s x%d\n", entry.getKey(), entry.getValue()));
        }

        return sb.toString();
    }
}
