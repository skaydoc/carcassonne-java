package tests;

import domain.*;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.BeforeEach;
import static org.junit.jupiter.api.Assertions.*;

/**
 * Tests pour le calculateur de score.
 */
public class ScoreCalculatorTest {

    private Board board;
    private ScoreCalculator calculator;

    @BeforeEach
    void setUp() {
        board = new Board();
        calculator = new ScoreCalculator(board);
    }

    @Test
    void testAbbeyScoreEmpty() {
        Tile abbey = TileParser.parse("f-f-f-f:A");
        board.placeStartingTile(abbey);

        // Abbaye seule = 1 point
        int score = calculator.calculateAbbeyScore(new Position(0, 0));
        assertEquals(1, score);
    }

    @Test
    void testAbbeyScoreWithNeighbors() {
        Tile abbey = TileParser.parse("f-f-f-f:A");
        board.placeStartingTile(abbey);

        // Ajouter une tuile au sud
        Tile neighbor = TileParser.parse("f-f-f-f");
        board.placeTile(neighbor, new Position(0, -1));

        // Abbaye avec 1 voisin = 2 points
        int score = calculator.calculateAbbeyScore(new Position(0, 0));
        assertEquals(2, score);
    }

    @Test
    void testAbbeyScoreWithFourNeighbors() {
        Tile abbey = TileParser.parse("f-f-f-f:A");
        board.placeStartingTile(abbey);

        // Placer les 4 tuiles orthogonales
        board.placeTile(TileParser.parse("f-f-f-f"), new Position(0, -1)); // sud
        board.placeTile(TileParser.parse("f-f-f-f"), new Position(1, 0)); // est
        board.placeTile(TileParser.parse("f-f-f-f"), new Position(0, 1)); // nord
        board.placeTile(TileParser.parse("f-f-f-f"), new Position(-1, 0)); // ouest

        // Abbaye avec 4 voisins orthogonaux = 5 points
        assertEquals(5, calculator.calculateAbbeyScore(new Position(0, 0)));
        // Pas encore complète (il manque les 4 diagonales)
        assertFalse(calculator.isAbbeyComplete(new Position(0, 0)));
    }
}
