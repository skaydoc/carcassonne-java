package domain;

import java.util.*;

/**
 * Affichage ASCII du plateau de jeu Carcassonne.
 * 
 * Transforme l'état du plateau (Board) en une représentation textuelle
 * lisible dans la console. Chaque tuile est dessinée sous forme d'un
 * rectangle de caractères ASCII avec ses types de terrain sur chaque bord.
 * 
 * Exemple de rendu d'une seule tuile (ville au nord, route à l'est et au sud,
 * champ à l'ouest) :
 * ┌─CCC─┐
 * │F + R│
 * └─RRR─┘
 */
public class BoardRenderer {

    /**
     * Largeur d'une tuile en caractères (bordures + 3 caractères de terrain +
     * espaces)
     */
    private static final int TILE_WIDTH = 7;
    /** Hauteur d'une tuile en caractères (ligne du haut, centre, ligne du bas) */
    private static final int TILE_HEIGHT = 3;

    /**
     * Génère une représentation ASCII complète du plateau sans coordonnées.
     * 
     * Algorithme :
     * 1. Détermine les limites du plateau (min/max X et Y)
     * 2. Parcourt la grille de haut en bas (Y décroissant) et de gauche à droite
     * 3. Pour chaque position, génère les 3 lignes ASCII de la tuile (ou un espace
     * vide)
     * 4. Concatène horizontalement les tuiles d'une même ligne
     * 
     * @param board le plateau à afficher
     * @return la chaîne de caractères représentant le plateau
     */
    public static String render(Board board) {
        if (board.getTileCount() == 0) {
            return "(plateau vide)";
        }

        // Étape 1 : trouver les limites du plateau pour savoir quelle zone afficher
        int minX = Integer.MAX_VALUE, maxX = Integer.MIN_VALUE;
        int minY = Integer.MAX_VALUE, maxY = Integer.MIN_VALUE;

        for (Position pos : board.getOccupiedPositions()) {
            minX = Math.min(minX, pos.getX());
            maxX = Math.max(maxX, pos.getX());
            minY = Math.min(minY, pos.getY());
            maxY = Math.max(maxY, pos.getY());
        }

        StringBuilder sb = new StringBuilder();

        // Étape 2 : parcourir de haut en bas (Y décroissant car Y croît vers le haut
        // dans Carcassonne)
        for (int y = maxY; y >= minY; y--) {
            // Chaque tuile génère 3 lignes de texte (haut, centre, bas)
            String[] lines = new String[TILE_HEIGHT];
            Arrays.fill(lines, "");

            // Parcourir de gauche à droite pour cette rangée
            for (int x = minX; x <= maxX; x++) {
                Position pos = new Position(x, y);
                Tile tile = board.getTileAt(pos);
                // Génère l'ASCII de cette tuile (ou un espace vide si pas de tuile)
                String[] tileAscii = renderTile(tile, pos);

                // Concatène les 3 lignes de cette tuile aux lignes de la rangée
                for (int i = 0; i < TILE_HEIGHT; i++) {
                    lines[i] += tileAscii[i];
                }
            }

            // Ajoute les 3 lignes de cette rangée au résultat
            for (String line : lines) {
                sb.append(line).append("\n");
            }
        }

        return sb.toString();
    }

    /**
     * Génère les 3 lignes ASCII d'une seule tuile.
     * 
     * Format de rendu :
     * ┌─NNN─┐ N = terrain Nord (3 caractères)
     * │W + E│ W = terrain Ouest, E = terrain Est
     * └─SSS─┘ S = terrain Sud, + = centre (ou A si abbaye)
     * 
     * Si la position est vide (tile == null), retourne 3 lignes d'espaces
     * de la même largeur pour maintenir l'alignement de la grille.
     * 
     * @param tile la tuile à afficher (peut être null pour un espace vide)
     * @param pos  la position de la tuile (non utilisée actuellement mais
     *             disponible)
     * @return un tableau de 3 chaînes représentant les lignes de la tuile
     */
    private static String[] renderTile(Tile tile, Position pos) {
        if (tile == null) {
            // Espace vide : 7 espaces par ligne pour maintenir l'alignement
            return new String[] {
                    "       ",
                    "       ",
                    "       "
            };
        }

        // Récupère le caractère représentant chaque côté de la tuile
        char north = getTerrainChar(tile.getSide(Direction.NORTH));
        char east = getTerrainChar(tile.getSide(Direction.EAST));
        char south = getTerrainChar(tile.getSide(Direction.SOUTH));
        char west = getTerrainChar(tile.getSide(Direction.WEST));
        // Le centre affiche 'A' pour une abbaye, '+' sinon
        char center = tile.hasAbbey() ? 'A' : '+';

        // Construction des 3 lignes avec bordures Unicode (┌─ ─┐, │ │, └─ ─┘)
        return new String[] {
                String.format("┌─%c%c%c─┐", north, north, north), // Ligne du haut : terrain Nord
                String.format("│%c %c %c│", west, center, east), // Ligne centrale : Ouest, centre, Est
                String.format("└─%c%c%c─┘", south, south, south) // Ligne du bas : terrain Sud
        };
    }

    /**
     * Convertit un type de terrain en son caractère d'affichage ASCII.
     * 
     * Correspondance :
     * CITY / CITY_SHIELD → 'C' (ville)
     * FIELD → 'F' (champ)
     * ROAD → 'R' (route)
     * RIVER → '~' (rivière)
     * 
     * @param type le type de terrain à convertir
     * @return le caractère représentant ce terrain
     */
    private static char getTerrainChar(TerrainType type) {
        if (type == null)
            return ' ';
        switch (type) {
            case CITY:
            case CITY_SHIELD:
                return 'C'; // Les deux types de ville partagent le même caractère
            case FIELD:
                return 'F';
            case ROAD:
                return 'R';
            case RIVER:
                return '~';
            default:
                return '?'; // Type inconnu
        }
    }

    /**
     * Raccourci pour afficher le plateau directement dans la console.
     * 
     * @param board le plateau à afficher
     */
    public static void print(Board board) {
        System.out.println(render(board));
    }

    /**
     * Génère une représentation ASCII du plateau avec les coordonnées X et Y.
     * 
     * Ajoute :
     * - Un en-tête avec les coordonnées X au-dessus des colonnes
     * - Les coordonnées Y à gauche de chaque rangée (sur la première ligne de la
     * tuile)
     * 
     * Cela permet de repérer facilement la position de chaque tuile sur le plateau.
     * 
     * @param board le plateau à afficher
     * @return la chaîne de caractères avec coordonnées
     */
    public static String renderWithCoordinates(Board board) {
        if (board.getTileCount() == 0) {
            return "(plateau vide)";
        }

        // Calcul des limites du plateau
        int minX = Integer.MAX_VALUE, maxX = Integer.MIN_VALUE;
        int minY = Integer.MAX_VALUE, maxY = Integer.MIN_VALUE;

        for (Position pos : board.getOccupiedPositions()) {
            minX = Math.min(minX, pos.getX());
            maxX = Math.max(maxX, pos.getX());
            minY = Math.min(minY, pos.getY());
            maxY = Math.max(maxY, pos.getY());
        }

        StringBuilder sb = new StringBuilder();

        // En-tête : affichage des coordonnées X centrées au-dessus de chaque colonne
        sb.append("     "); // Marge pour les coordonnées Y à gauche
        for (int x = minX; x <= maxX; x++) {
            sb.append(String.format("  %3d   ", x)); // Chaque colonne fait 8 caractères (7 + 1 espace)
        }
        sb.append("\n");

        // Parcours de chaque rangée de haut en bas (Y décroissant)
        for (int y = maxY; y >= minY; y--) {
            String[] lines = new String[TILE_HEIGHT];
            Arrays.fill(lines, "");

            // Construction des tuiles de cette rangée
            for (int x = minX; x <= maxX; x++) {
                Position pos = new Position(x, y);
                Tile tile = board.getTileAt(pos);
                String[] tileAscii = renderTile(tile, pos);

                // Ajoute un espace entre les tuiles pour la lisibilité
                for (int i = 0; i < TILE_HEIGHT; i++) {
                    lines[i] += tileAscii[i] + " ";
                }
            }

            // Ligne 1 de la rangée : coordonnée Y à gauche + première ligne des tuiles
            sb.append(String.format(" %3d ", y)).append(lines[0]).append("\n");
            // Lignes 2 et 3 : marge vide à gauche (pas de coordonnée Y répétée)
            sb.append("     ").append(lines[1]).append("\n");
            sb.append("     ").append(lines[2]).append("\n");
        }

        return sb.toString();
    }
}
