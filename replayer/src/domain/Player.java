package domain;

import java.util.ArrayList;
import java.util.List;

/**
 * Représente un joueur du jeu Carcassonne.
 */
public class Player {
    /** Nombre de meeples par joueur au début */
    public static final int INITIAL_MEEPLES = 7;

    /** Nom du joueur */
    private final String name;

    /** Couleur du joueur (RED, BLUE, etc.) */
    private final String colorName;

    /** Score actuel */
    private int score;

    /** Liste des meeples du joueur */
    private final List<Meeple> meeples;

    public Player(String name) {
        this(name, "BLUE");
    }

    public Player(String name, String colorName) {
        this.name = name;
        this.colorName = colorName;
        this.score = 0;
        this.meeples = new ArrayList<>();

        // Initialise les 7 meeples
        for (int i = 0; i < INITIAL_MEEPLES; i++) {
            meeples.add(new Meeple(this));
        }
    }

    /**
     * Ajoute des points au score du joueur.
     */
    public void addScore(int points) {
        this.score += points;
    }

    /**
     * Retourne le nombre de meeples disponibles (non placés).
     */
    public int getAvailableMeepleCount() {
        return (int) meeples.stream().filter(m -> !m.isPlaced()).count();
    }

    /**
     * Retourne un meeple disponible, ou null si aucun n'est disponible.
     */
    public Meeple getAvailableMeeple() {
        return meeples.stream()
                .filter(m -> !m.isPlaced())
                .findFirst()
                .orElse(null);
    }

    /**
     * Vérifie si le joueur a au moins un meeple disponible.
     */
    public boolean hasMeepleAvailable() {
        return getAvailableMeepleCount() > 0;
    }

    public String getName() {
        return name;
    }

    public String getColorName() {
        return colorName;
    }

    public int getScore() {
        return score;
    }

    public List<Meeple> getMeeples() {
        return meeples;
    }

    @Override
    public String toString() {
        return String.format("Player[%s, score=%d, meeples=%d/%d]",
                name, score, getAvailableMeepleCount(), INITIAL_MEEPLES);
    }
}
