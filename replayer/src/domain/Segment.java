package domain;

import java.util.Objects;

/**
 * Représente un segment continu sur une tuile (ville, route, champ).
 * 
 * Une tuile peut contenir plusieurs segments du même type qui ne sont pas
 * connectés entre eux. Par exemple, une tuile avec deux villes séparées
 * aura deux segments CITY distincts.
 * 
 * Nomenclature du sujet: c0, c1, f, r2, etc.
 */
public class Segment {
    /** Type de terrain du segment */
    private final TerrainType type;

    /** Identifiant optionnel pour distinguer les segments du même type (0-9) */
    private final int id;

    /** Indique si un meeple est placé sur ce segment */
    private boolean hasMeeple;

    /** Propriétaire du meeple (null si pas de meeple) */
    private Player owner;

    /**
     * Crée un segment avec un identifiant.
     * 
     * @param type type de terrain
     * @param id   identifiant (0-9, ou -1 si pas d'ID spécifique)
     */
    public Segment(TerrainType type, int id) {
        this.type = type;
        this.id = id;
        this.hasMeeple = false;
        this.owner = null;
    }

    /**
     * Crée un segment sans identifiant spécifique.
     */
    public Segment(TerrainType type) {
        this(type, -1);
    }

    /**
     * Parse un segment depuis la notation du sujet.
     * Exemples: "c", "c1", "C", "f0", "r"
     */
    public static Segment parse(String notation) {
        if (notation == null || notation.isEmpty()) {
            throw new IllegalArgumentException("Empty segment notation");
        }

        char typeChar = notation.charAt(0);
        TerrainType type = TerrainType.fromSymbol(typeChar);

        int id = -1;
        if (notation.length() > 1) {
            char idChar = notation.charAt(1);
            if (Character.isDigit(idChar)) {
                id = Character.getNumericValue(idChar);
            }
        }

        return new Segment(type, id);
    }

    /**
     * Vérifie si deux segments sont du même groupe (même type et même id).
     * Deux segments du même groupe sur des tuiles adjacentes sont connectés.
     */
    public boolean sameGroup(Segment other) {
        if (other == null)
            return false;
        if (!this.type.isCompatibleWith(other.type))
            return false;
        // Si l'un des deux a un ID explicite, les deux doivent avoir le même ID
        if (this.id >= 0 || other.id >= 0) {
            return this.id == other.id;
        }
        // Aucun ID explicite: ils font partie du même groupe
        return true;
    }

    /**
     * Place un meeple sur ce segment.
     */
    public void placeMeeple(Player player) {
        if (hasMeeple) {
            throw new IllegalStateException("Segment already has a meeple");
        }
        this.hasMeeple = true;
        this.owner = player;
    }

    /**
     * Retire le meeple de ce segment.
     */
    public void removeMeeple() {
        this.hasMeeple = false;
        this.owner = null;
    }

    public TerrainType getType() {
        return type;
    }

    public int getId() {
        return id;
    }

    public boolean hasMeeple() {
        return hasMeeple;
    }

    public Player getOwner() {
        return owner;
    }

    /**
     * Retourne la notation du segment (ex: "c1", "f", "C")
     */
    public String getNotation() {
        String notation = String.valueOf(type.getSymbol());
        if (id >= 0) {
            notation += id;
        }
        return notation;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o)
            return true;
        if (o == null || getClass() != o.getClass())
            return false;
        Segment segment = (Segment) o;
        return id == segment.id && type == segment.type;
    }

    @Override
    public int hashCode() {
        return Objects.hash(type, id);
    }

    @Override
    public String toString() {
        return getNotation();
    }
}
