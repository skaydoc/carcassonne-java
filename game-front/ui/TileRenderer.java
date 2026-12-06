package ui;

import domain.*;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.paint.Color;

/**
 * Dessine une tuile Carcassonne avec JavaFX Canvas.
 * Chaque cote est un triangle colore depuis le centre vers le bord.
 */
public class TileRenderer {

    public static final int TILE_SIZE = 80;

    // Couleurs des terrains
    private static final Color CITY_COLOR = Color.rgb(139, 90, 43);
    private static final Color CITY_SHIELD_COLOR = Color.rgb(160, 82, 45);
    private static final Color FIELD_COLOR = Color.rgb(76, 153, 0);
    private static final Color ROAD_COLOR = Color.rgb(200, 190, 170);
    private static final Color RIVER_COLOR = Color.rgb(65, 105, 225);
    private static final Color ABBEY_COLOR = Color.rgb(220, 180, 80);
    private static final Color BORDER_COLOR = Color.rgb(60, 60, 60);

    // Cache pour les images de tuiles
    private static final java.util.Map<String, javafx.scene.image.Image> imageCache = new java.util.HashMap<>();

    // URL de base pour les images locales
    public static String IMAGE_BASE_URL = java.nio.file.Path.of(System.getenv().getOrDefault("TILES_DIR", "tuiles")).toAbsolutePath().toUri().toString();

    /**
     * Correction de rotation globale pour aligner les PNG avec les donnees du jeu.
     * Les images PNG ont la ville decalee de 90° CW par rapport a l'orientation des donnees.
     * 3 = rotation de 270° CW (= 90° CCW) pour corriger.
     */
    public static int IMAGE_ROTATION_OFFSET = 3;

    /**
     * Genere le nom de l'image base sur l'ID de la tuile.
     */
    private static String getTileImageName(Tile tile) {
        // Utiliser le tileImageId s'il existe (lettre = tile-x.png)
        String imageId = tile.getTileImageId();
        if (imageId != null && !imageId.isEmpty()) {
            return "tile-" + imageId.toLowerCase() + ".png";
        }

        // Fallback: ID court (1-2 caractères = lettre de tuile)
        String id = tile.getId();
        if (id != null && id.length() <= 2 && !id.isEmpty()) {
            return "tile-" + id.toLowerCase() + ".png";
        }

        return null;
    }

    /**
     * Dessine une tuile aux coordonnees pixel donnees.
     */
    public static void drawTile(GraphicsContext gc, Tile tile, double px, double py) {
        double size = TILE_SIZE;
        String imageName = getTileImageName(tile);

        // Essayer de charger l'image
        javafx.scene.image.Image img = (imageName != null) ? imageCache.computeIfAbsent(imageName, k -> {
            try {
                javafx.scene.image.Image newImg = new javafx.scene.image.Image(java.nio.file.Path.of(java.net.URI.create(IMAGE_BASE_URL)).resolve(k).toUri().toString(), true);
                return newImg;
            } catch (Exception e) {
                return null;
            }
        }) : null;

        // Si l'image est bien chargee et prete, on la dessine avec rotation
        if (img != null && !img.isError() && img.getProgress() == 1.0) {
            int rot = (tile.getRotationCount() + IMAGE_ROTATION_OFFSET) % 4;
            if (rot != 0) {
                gc.save();
                double cx = px + size / 2;
                double cy = py + size / 2;
                gc.translate(cx, cy);
                gc.rotate(rot * 90);
                gc.drawImage(img, -size / 2, -size / 2, size, size);
                gc.restore();
            } else {
                gc.drawImage(img, px, py, size, size);
            }

            // Bordure
            gc.setStroke(BORDER_COLOR);
            gc.setLineWidth(1.5);
            gc.strokeRect(px, py, size, size);
            return;
        }

        // --- FALLBACK : Dessin avec des formes vectorielles si pas d'image ---

        double cx = px + size / 2;
        double cy = py + size / 2;

        // Nord (triangle en haut)
        drawTriangle(gc, tile.getSide(Direction.NORTH),
                cx, cy, px, py, px + size, py);
        // Est (triangle a droite)
        drawTriangle(gc, tile.getSide(Direction.EAST),
                cx, cy, px + size, py, px + size, py + size);
        // Sud (triangle en bas)
        drawTriangle(gc, tile.getSide(Direction.SOUTH),
                cx, cy, px + size, py + size, px, py + size);
        // Ouest (triangle a gauche)
        drawTriangle(gc, tile.getSide(Direction.WEST),
                cx, cy, px, py + size, px, py);

        // Routes
        drawRoads(gc, tile, px, py, size);

        // Abbaye
        if (tile.hasAbbey()) {
            drawAbbey(gc, cx, cy);
        }

        // Bordure
        gc.setStroke(BORDER_COLOR);
        gc.setLineWidth(1.5);
        gc.strokeRect(px, py, size, size);
    }

    private static void drawTriangle(GraphicsContext gc, TerrainType type,
            double cx, double cy, double x1, double y1, double x2, double y2) {
        gc.setFill(getTerrainColor(type));
        gc.fillPolygon(
                new double[] { cx, x1, x2 },
                new double[] { cy, y1, y2 },
                3);

        // Contour leger
        gc.setStroke(getTerrainColor(type).darker());
        gc.setLineWidth(0.5);
        gc.strokePolygon(
                new double[] { cx, x1, x2 },
                new double[] { cy, y1, y2 },
                3);

        // Blason pour CITY_SHIELD
        if (type == TerrainType.CITY_SHIELD) {
            double mx = (cx + x1 + x2) / 3;
            double my = (cy + y1 + y2) / 3;
            gc.setFill(Color.GOLD);
            gc.fillOval(mx - 4, my - 4, 8, 8);
            gc.setStroke(Color.BLACK);
            gc.setLineWidth(0.8);
            gc.strokeOval(mx - 4, my - 4, 8, 8);
        }
    }

    private static void drawRoads(GraphicsContext gc, Tile tile, double px, double py, double size) {
        double cx = px + size / 2;
        double cy = py + size / 2;

        gc.setStroke(ROAD_COLOR.darker());
        gc.setLineWidth(3);

        boolean n = tile.getSide(Direction.NORTH) == TerrainType.ROAD;
        boolean e = tile.getSide(Direction.EAST) == TerrainType.ROAD;
        boolean s = tile.getSide(Direction.SOUTH) == TerrainType.ROAD;
        boolean w = tile.getSide(Direction.WEST) == TerrainType.ROAD;

        if (n)
            gc.strokeLine(cx, cy, cx, py);
        if (e)
            gc.strokeLine(cx, cy, px + size, cy);
        if (s)
            gc.strokeLine(cx, cy, cx, py + size);
        if (w)
            gc.strokeLine(cx, cy, px, cy);

        // Point central pour les croisements
        int count = (n ? 1 : 0) + (e ? 1 : 0) + (s ? 1 : 0) + (w ? 1 : 0);
        if (count >= 2 && !tile.hasAbbey()) {
            gc.setFill(ROAD_COLOR);
            gc.fillOval(cx - 4, cy - 4, 8, 8);
        }
    }

    private static void drawAbbey(GraphicsContext gc, double cx, double cy) {
        gc.setFill(ABBEY_COLOR);
        gc.fillOval(cx - 10, cy - 10, 20, 20);
        gc.setStroke(ABBEY_COLOR.darker());
        gc.setLineWidth(1.5);
        gc.strokeOval(cx - 10, cy - 10, 20, 20);

        // Croix
        gc.setStroke(Color.rgb(139, 69, 19));
        gc.setLineWidth(2);
        gc.strokeLine(cx, cy - 6, cx, cy + 6);
        gc.strokeLine(cx - 4, cy - 2, cx + 4, cy - 2);
    }

    public static Color getTerrainColor(TerrainType type) {
        if (type == null)
            return Color.LIGHTGRAY;
        return switch (type) {
            case CITY -> CITY_COLOR;
            case CITY_SHIELD -> CITY_SHIELD_COLOR;
            case FIELD -> FIELD_COLOR;
            case ROAD -> ROAD_COLOR;
            case RIVER -> RIVER_COLOR;
        };
    }

    /**
     * Retourne la couleur JavaFX associée à un nom de couleur de joueur.
     */
    public static Color getPlayerColor(String colorName) {
        if (colorName == null) return Color.BLUE;
        return switch (colorName) {
            case "RED" -> Color.rgb(220, 50, 50);
            case "BLUE" -> Color.DODGERBLUE;
            case "GREEN" -> Color.LIMEGREEN;
            case "YELLOW" -> Color.GOLD;
            case "BLACK" -> Color.rgb(50, 50, 50);
            default -> Color.BLUE;
        };
    }

    /**
     * Dessine un meeple (pion) sur une tuile.
     */
    public static void drawMeeple(GraphicsContext gc, Meeple meeple, double px, double py) {
        double size = TILE_SIZE;
        double cx = px + size / 2;
        double cy = py + size / 2;

        // Decalage en fonction de la zone (Direction ou Centre)
        Direction dir = meeple.getPlacedOn();
        if (dir != null) {
            switch (dir) {
                case NORTH -> cy -= size * 0.35;
                case SOUTH -> cy += size * 0.35;
                case EAST -> cx += size * 0.35;
                case WEST -> cx -= size * 0.35;
            }
        }

        // Couleur du joueur
        Color playerColor = getPlayerColor(meeple.getOwner().getColorName());
        gc.setFill(playerColor);
        gc.setStroke(Color.WHITE);
        gc.setLineWidth(1.5);

        double radius = size * 0.12;
        gc.fillOval(cx - radius, cy - radius, radius * 2, radius * 2);
        gc.strokeOval(cx - radius, cy - radius, radius * 2, radius * 2);

        // Indicateur du type de feature au centre du meeple
        TerrainType ft = meeple.getFeatureType();
        if (ft != null && ft.isCity()) {
            gc.setFill(Color.GOLD);  // Chevalier
        } else if (ft == TerrainType.ROAD) {
            gc.setFill(Color.LIGHTGRAY); // Voleur
        } else {
            gc.setFill(Color.WHITE); // Moine ou autre
        }
        gc.fillOval(cx - radius * 0.35, cy - radius * 0.35, radius * 0.7, radius * 0.7);
    }
}
