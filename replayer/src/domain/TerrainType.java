package domain;

/**
 * Types de terrain selon la nomenclature du sujet Carcassonne.
 * 
 * Table 3 du sujet:
 * - c = ville (city)
 * - C = ville avec blason (city with shield)
 * - f = champ (field)
 * - r = route (road)
 * - s = rivière (stream)
 */
public enum TerrainType {
    /** Ville sans blason */
    CITY('c'),
    /** Ville avec blason (bonus de score) */
    CITY_SHIELD('C'),
    /** Champ/prairie */
    FIELD('f'),
    /** Route */
    ROAD('r'),
    /** Rivière (extension) */
    RIVER('s');

    private final char symbol;

    TerrainType(char symbol) {
        this.symbol = symbol;
    }

    public char getSymbol() {
        return symbol;
    }

    /**
     * Parse un caractère de la nomenclature en TerrainType.
     * 
     * @param c le caractère à parser ('c', 'C', 'f', 'r', 's')
     * @return le TerrainType correspondant
     * @throws IllegalArgumentException si le caractère est invalide
     */
    public static TerrainType fromSymbol(char c) {
        for (TerrainType type : values()) {
            if (type.symbol == c) {
                return type;
            }
        }
        throw new IllegalArgumentException("Unknown terrain symbol: " + c);
    }

    /**
     * Vérifie si ce terrain est compatible avec un autre pour le placement.
     * Les villes (avec ou sans blason) sont compatibles entre elles.
     */
    public boolean isCompatibleWith(TerrainType other) {
        if (this == other)
            return true;
        // CITY et CITY_SHIELD sont compatibles
        if ((this == CITY || this == CITY_SHIELD) &&
                (other == CITY || other == CITY_SHIELD)) {
            return true;
        }
        return false;
    }

    /**
     * Vérifie si ce terrain est une ville (avec ou sans blason).
     */
    public boolean isCity() {
        return this == CITY || this == CITY_SHIELD;
    }
}
