package domain;

import java.util.*;

/**
 * Calcul du score à Carcassonne.
 * 
 * Règles de base:
 * - Ville complète: 2 points par tuile (4 avec blason)
 * - Ville incomplète (fin de partie): 1 point par tuile (2 avec blason)
 * - Route complète: 1 point par tuile
 * - Route incomplète: 1 point par tuile
 * - Abbaye complète (8 tuiles autour): 9 points
 * - Abbaye incomplète: 1 + nombre de tuiles adjacentes
 * - Champs: 3 points par ville adjacente complète (fin de partie)
 */
public class ScoreCalculator {

    private final Board board;

    public ScoreCalculator(Board board) {
        this.board = board;
    }

    /**
     * Calcule le score d'une ville complétée.
     * 
     * @param cityTiles tuiles faisant partie de la ville
     * @return score (2 pts/tuile, 4 avec blason)
     */
    public int calculateCityScore(Set<Tile> cityTiles, boolean isComplete) {
        int score = 0;
        int multiplier = isComplete ? 2 : 1;

        for (Tile tile : cityTiles) {
            score += multiplier;

            // Bonus blason
            for (Segment segment : tile.getSegments()) {
                if (segment.getType() == TerrainType.CITY_SHIELD) {
                    score += multiplier;
                }
            }
        }

        return score;
    }

    /**
     * Calcule le score d'une route complétée.
     * 
     * @param roadTiles tuiles faisant partie de la route
     * @return score (1 pt/tuile)
     */
    public int calculateRoadScore(Set<Tile> roadTiles) {
        return roadTiles.size();
    }

    /**
     * Calcule le score d'une abbaye.
     * 
     * @param abbeyPosition position de l'abbaye
     * @return score (1 + nombre de tuiles adjacentes, max 9)
     */
    public int calculateAbbeyScore(Position abbeyPosition) {
        int adjacentTiles = 0;

        // Vérifier les 8 cases autour de l'abbaye
        for (int dx = -1; dx <= 1; dx++) {
            for (int dy = -1; dy <= 1; dy++) {
                if (dx == 0 && dy == 0)
                    continue;

                Position neighbor = new Position(
                        abbeyPosition.getX() + dx,
                        abbeyPosition.getY() + dy);

                if (board.isOccupied(neighbor)) {
                    adjacentTiles++;
                }
            }
        }

        return 1 + adjacentTiles;
    }

    /**
     * Vérifie si une abbaye est complète (8 tuiles autour).
     */
    public boolean isAbbeyComplete(Position abbeyPosition) {
        return calculateAbbeyScore(abbeyPosition) == 9;
    }

    /**
     * Trouve toutes les tuiles connectées à une ville à partir d'une position.
     * 
     * @param startPos  position de départ
     * @param direction direction du segment ville
     * @return ensemble des tuiles de la ville
     */
    public Set<Tile> findConnectedCity(Position startPos, Direction direction) {
        Set<Tile> cityTiles = new HashSet<>();
        Set<Position> visited = new HashSet<>();
        Queue<PositionDirection> toVisit = new LinkedList<>();

        toVisit.add(new PositionDirection(startPos, direction));

        while (!toVisit.isEmpty()) {
            PositionDirection current = toVisit.poll();

            if (visited.contains(current.position))
                continue;
            visited.add(current.position);

            Tile tile = board.getTileAt(current.position);
            if (tile == null)
                continue;

            TerrainType terrain = tile.getSide(current.direction);
            if (!terrain.isCity())
                continue;

            cityTiles.add(tile);

            // Explorer les côtés adjacents de la même tuile qui sont aussi ville
            for (Direction dir : Direction.values()) {
                if (tile.getSide(dir).isCity()) {
                    Position neighbor = current.position.neighbor(dir);
                    if (!visited.contains(neighbor)) {
                        toVisit.add(new PositionDirection(neighbor, dir.opposite()));
                    }
                }
            }
        }

        return cityTiles;
    }

    /**
     * Vérifie si une ville est complète (tous les bords ville sont connectés).
     */
    public boolean isCityComplete(Set<Tile> cityTiles) {
        for (Tile tile : cityTiles) {
            for (Direction dir : Direction.values()) {
                if (tile.getSide(dir).isCity()) {
                    // Vérifier qu'il y a une tuile adjacente avec ville
                    // TODO: implémenter la vérification complète
                }
            }
        }
        return true; // Simplification pour le prototype
    }

    /**
     * Classe helper pour stocker position + direction.
     */
    private static class PositionDirection {
        Position position;
        Direction direction;

        PositionDirection(Position p, Direction d) {
            this.position = p;
            this.direction = d;
        }
    }
}
