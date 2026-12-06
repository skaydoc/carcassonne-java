package domain;

import java.util.*;

/**
 * Représente une tuile du jeu Carcassonne.
 * 
 * Chaque tuile a 4 côtés avec un type de terrain, peut contenir une abbaye,
 * et possède des segments internes pour le calcul du score.
 */
public class Tile {
    /** Types de terrain pour chaque côté (Nord, Est, Sud, Ouest) */
    private TerrainType[] sides;

    /** Indique si la tuile contient une abbaye au centre */
    private boolean hasAbbey;

    /** Identifiant unique de la tuile */
    private final String id;

    /** Description selon la nomenclature du sujet (ex: "c-frf-c-frf") */
    private String description;

    /** Segments de la tuile (villes, routes, champs) */
    private List<Segment> segments;

    /** Informations détaillées sur chaque bord */
    private List<TileParser.BorderInfo> borderInfos;

    /** ID pour le fichier image (ex: "d" → tile-d.png) */
    private String tileImageId;

    /** Nombre de rotations appliquées (0-3) */
    private int rotationCount = 0;

    /**
     * Crée une tuile avec les terrains spécifiés pour chaque côté.
     */
    public Tile(String id, TerrainType north, TerrainType east, TerrainType south, TerrainType west) {
        this.id = id;
        this.sides = new TerrainType[] { north, east, south, west };
        this.hasAbbey = false;
        this.segments = new ArrayList<>();
        this.borderInfos = new ArrayList<>();
    }

    /**
     * Crée une tuile avec une abbaye au centre.
     */
    public Tile(String id, TerrainType north, TerrainType east, TerrainType south, TerrainType west, boolean hasAbbey) {
        this(id, north, east, south, west);
        this.hasAbbey = hasAbbey;
    }

    /**
     * Crée une tuile depuis une description du sujet.
     */
    public static Tile fromDescription(String description) {
        return TileParser.parse(description);
    }

    /**
     * Retourne le type de terrain pour une direction donnée.
     */
    public TerrainType getSide(Direction direction) {
        return sides[direction.getIndex()];
    }

    /**
     * Effectue une rotation de 90° dans le sens horaire.
     */
    public void rotate() {
        TerrainType[] rotated = new TerrainType[4];
        for (Direction dir : Direction.values()) {
            Direction newDir = dir.rotateClockwise();
            rotated[newDir.getIndex()] = sides[dir.getIndex()];
        }
        this.sides = rotated;

        rotationCount = (rotationCount + 1) % 4;

        // Faire tourner aussi les borderInfos
        if (borderInfos != null && borderInfos.size() == 4) {
            List<TileParser.BorderInfo> rotatedInfos = new ArrayList<>();
            rotatedInfos.add(borderInfos.get(3)); // Ouest -> Nord
            rotatedInfos.add(borderInfos.get(0)); // Nord -> Est
            rotatedInfos.add(borderInfos.get(1)); // Est -> Sud
            rotatedInfos.add(borderInfos.get(2)); // Sud -> Ouest
            this.borderInfos = rotatedInfos;
        }
    }

    /**
     * Vérifie si cette tuile peut se connecter à une autre tuile.
     * Les terrains des côtés adjacents doivent être compatibles.
     */
    public boolean canConnect(Tile other, Direction direction) {
        if (other == null) {
            return true;
        }
        TerrainType mySide = this.getSide(direction);
        TerrainType otherSide = other.getSide(direction.opposite());
        return mySide.isCompatibleWith(otherSide);
    }

    /**
     * Retourne les segments d'un type donné.
     */
    public List<Segment> getSegmentsByType(TerrainType type) {
        List<Segment> result = new ArrayList<>();
        for (Segment seg : segments) {
            if (seg.getType() == type ||
                    (type.isCity() && seg.getType().isCity())) {
                result.add(seg);
            }
        }
        return result;
    }

    /**
     * Retourne les segments sur un bord donné.
     */
    public List<Segment> getSegmentsOnBorder(Direction direction) {
        if (borderInfos == null || borderInfos.size() <= direction.getIndex()) {
            return Collections.emptyList();
        }
        return borderInfos.get(direction.getIndex()).segments;
    }

    /**
     * Vérifie si le bord dans la direction donnée a une route traversante.
     */
    public boolean hasRoadOnBorder(Direction direction) {
        if (borderInfos == null || borderInfos.size() <= direction.getIndex()) {
            return false;
        }
        return borderInfos.get(direction.getIndex()).hasRoad;
    }

    // Getters et Setters
    public String getId() {
        return id;
    }

    public boolean hasAbbey() {
        return hasAbbey;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public List<Segment> getSegments() {
        return segments;
    }

    public void setSegments(List<Segment> segments) {
        this.segments = segments;
    }

    public void setBorderInfos(List<TileParser.BorderInfo> borderInfos) {
        this.borderInfos = borderInfos;
    }

    public List<TileParser.BorderInfo> getBorderInfos() {
        return borderInfos;
    }

    public String getTileImageId() {
        return tileImageId;
    }

    public void setTileImageId(String tileImageId) {
        this.tileImageId = tileImageId;
    }

    public int getRotationCount() {
        return rotationCount;
    }

    /**
     * Compte le nombre de sorties route sur la tuile.
     */
    public int getRoadExitCount() {
        int count = 0;
        for (Direction dir : Direction.values()) {
            if (getSide(dir) == TerrainType.ROAD) count++;
        }
        return count;
    }

    /**
     * Vérifie si deux bords portant des routes sont connectés à l'intérieur de la tuile.
     * En Carcassonne, les routes se connectent à travers le centre uniquement s'il y a 2 sorties.
     * Les intersections (3-4 routes) terminent chaque route indépendamment.
     */
    public boolean areRoadsInternallyConnected(Direction dir1, Direction dir2) {
        if (getSide(dir1) != TerrainType.ROAD || getSide(dir2) != TerrainType.ROAD) return false;
        return getRoadExitCount() <= 2;
    }

    /**
     * Vérifie si deux bords portant des villes sont connectés à l'intérieur de la tuile.
     * Utilise les IDs de segments pour déterminer la connectivité.
     */
    public boolean areCitiesInternallyConnected(Direction dir1, Direction dir2) {
        if (!getSide(dir1).isCity() || !getSide(dir2).isCity()) return false;
        List<Segment> segs1 = getSegmentsOnBorder(dir1);
        List<Segment> segs2 = getSegmentsOnBorder(dir2);
        for (Segment s1 : segs1) {
            if (!s1.getType().isCity()) continue;
            for (Segment s2 : segs2) {
                if (!s2.getType().isCity()) continue;
                if (s1.sameGroup(s2)) return true;
            }
        }
        return false;
    }

    @Override
    public String toString() {
        if (description != null) {
            return String.format("Tile[%s]", description);
        }
        return String.format("Tile[%s: N=%s, E=%s, S=%s, W=%s%s]",
                id,
                sides[0], sides[1], sides[2], sides[3],
                hasAbbey ? ", ABBEY" : "");
    }
}
