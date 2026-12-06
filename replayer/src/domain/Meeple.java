package domain;

/**
 * Représente un meeple (pion) du jeu Carcassonne.
 * Chaque joueur dispose de 7 meeples au début de la partie.
 */
public class Meeple {
    /** Joueur propriétaire du meeple */
    private final Player owner;

    /** Position où le meeple est placé (null si en réserve) */
    private Position position;

    /** Tuile sur laquelle le meeple est placé */
    private Tile tile;

    /** Direction/zone de la tuile où le meeple est placé */
    private Direction placedOn;

    /** Type de feature sur laquelle le meeple est posé (CITY, ROAD, FIELD, ou null pour abbaye) */
    private TerrainType featureType;

    public Meeple(Player owner) {
        this.owner = owner;
        this.position = null;
        this.tile = null;
        this.placedOn = null;
        this.featureType = null;
    }

    /**
     * Place le meeple sur une tuile à une position donnée.
     */
    public void place(Tile tile, Position position, Direction zone) {
        this.tile = tile;
        this.position = position;
        this.placedOn = zone;
        if (zone == null && tile.hasAbbey()) {
            this.featureType = null;
        } else if (zone != null) {
            this.featureType = tile.getSide(zone);
        }
    }

    /**
     * Place le meeple sur une tuile avec un type de feature spécifique.
     */
    public void place(Tile tile, Position position, Direction zone, TerrainType featureType) {
        this.tile = tile;
        this.position = position;
        this.placedOn = zone;
        this.featureType = featureType;
    }

    /**
     * Récupère le meeple (le remet dans la réserve du joueur).
     */
    public void retrieve() {
        this.tile = null;
        this.position = null;
        this.placedOn = null;
        this.featureType = null;
    }

    /**
     * Vérifie si le meeple est actuellement placé sur le plateau.
     */
    public boolean isPlaced() {
        return position != null;
    }

    public Player getOwner() {
        return owner;
    }

    public Position getPosition() {
        return position;
    }

    public Tile getTile() {
        return tile;
    }

    public Direction getPlacedOn() {
        return placedOn;
    }

    public TerrainType getFeatureType() {
        return featureType;
    }

    @Override
    public String toString() {
        if (isPlaced()) {
            return String.format("Meeple[%s at %s]", owner.getName(), position);
        }
        return String.format("Meeple[%s, available]", owner.getName());
    }
}
