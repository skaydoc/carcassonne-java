package domain;

import java.util.*;

/**
 * Gère une partie complète de Carcassonne à 2 joueurs.
 * 
 * Flux d'un tour:
 * 1. Piocher une tuile (automatique)
 * 2. Placer la tuile sur une position valide (le joueur peut la tourner avant)
 * 3. Optionnellement placer un meeple sur la tuile posée
 * 4. Scorer les features complétées et rendre les meeples
 * 5. Passer au joueur suivant
 */
public class Game {
    private final List<Player> players;
    private final Board board;
    private final Stack<Tile> deck;
    private Tile currentTile;
    private int currentPlayerIndex;
    private GameState state;
    private TurnPhase turnPhase;
    private final List<String> scoreLog;

    public enum GameState {
        NOT_STARTED, IN_PROGRESS, FINISHED
    }

    public enum TurnPhase {
        PLACE_TILE, PLACE_MEEPLE
    }

    public Game() {
        this.players = new ArrayList<>();
        this.board = new Board();
        this.deck = new Stack<>();
        this.currentPlayerIndex = 0;
        this.state = GameState.NOT_STARTED;
        this.turnPhase = TurnPhase.PLACE_TILE;
        this.scoreLog = new ArrayList<>();
    }

    public void addPlayer(String name, String colorName) {
        if (state != GameState.NOT_STARTED) {
            throw new IllegalStateException("Cannot add player after game started");
        }
        players.add(new Player(name, colorName));
    }

    /**
     * Démarre la partie: place la tuile de départ, mélange la pioche, tire la première tuile.
     */
    public void start() {
        if (players.size() < 2) {
            throw new IllegalStateException("Need at least 2 players");
        }

        Tile startTile = TileDefinitions.getStartingTile();
        board.placeStartingTile(startTile);
        List<Tile> tiles = TileDefinitions.createDeck();
        Collections.shuffle(tiles);
        deck.addAll(tiles);

        state = GameState.IN_PROGRESS;
        drawNextTile();
    }

    /**
     * Démarre la partie avec un seed pour mélange déterministe du deck.
     * Les deux clients doivent utiliser le même seed pour avoir le même ordre de tuiles.
     */
    public void start(long seed) {
        if (players.size() < 2) {
            throw new IllegalStateException("Need at least 2 players");
        }

        Tile startTile = TileDefinitions.getStartingTile();
        board.placeStartingTile(startTile);
        List<Tile> tiles = TileDefinitions.createDeck();
        Collections.shuffle(tiles, new Random(seed));
        deck.addAll(tiles);

        state = GameState.IN_PROGRESS;
        drawNextTile();
    }

    private void drawNextTile() {
        if (deck.isEmpty()) {
            calculateFinalScores();
            state = GameState.FINISHED;
            return;
        }

        currentTile = deck.pop();
        turnPhase = TurnPhase.PLACE_TILE;

        // Vérifier que la tuile peut être placée dans au moins une rotation
        if (!canTileBePlaced(currentTile)) {
            // Tuile injouable, on la défausse et on pioche la suivante
            drawNextTile();
        }
    }

    private boolean canTileBePlaced(Tile tile) {
        String desc = tile.getDescription();
        if (desc == null) return true;

        Tile testTile = TileParser.parse(desc);
        for (int rot = 0; rot < 4; rot++) {
            if (!board.getValidPositions(testTile).isEmpty()) {
                return true;
            }
            testTile.rotate();
        }
        return false;
    }

    /**
     * Place la tuile courante à une position.
     * Passe ensuite en phase PLACE_MEEPLE.
     */
    public boolean placeCurrentTile(Position position) {
        if (state != GameState.IN_PROGRESS || turnPhase != TurnPhase.PLACE_TILE) {
            return false;
        }
        if (currentTile == null) return false;

        if (!board.placeTile(currentTile, position)) {
            return false;
        }

        turnPhase = TurnPhase.PLACE_MEEPLE;
        return true;
    }

    /**
     * Tourne la tuile courante (avant de la poser).
     */
    public void rotateCurrentTile() {
        if (currentTile != null && turnPhase == TurnPhase.PLACE_TILE) {
            currentTile.rotate();
        }
    }

    /**
     * Retourne les placements de meeple valides sur la tuile qui vient d'être posée.
     */
    public List<Board.MeeplePlacement> getValidMeeplePlacements() {
        if (turnPhase != TurnPhase.PLACE_MEEPLE) return Collections.emptyList();
        Position pos = board.getLastPlacedPosition();
        if (pos == null) return Collections.emptyList();
        Player current = getCurrentPlayer();
        if (!current.hasMeepleAvailable()) return Collections.emptyList();
        return board.getValidMeeplePlacements(pos);
    }

    /**
     * Place un meeple puis termine le tour.
     */
    public boolean placeMeeple(Board.MeeplePlacement placement) {
        if (turnPhase != TurnPhase.PLACE_MEEPLE) return false;
        Player player = getCurrentPlayer();
        if (!player.hasMeepleAvailable()) return false;

        Position pos = board.getLastPlacedPosition();
        if (pos == null) return false;

        Meeple meeple = player.getAvailableMeeple();
        Tile tile = board.getTileAt(pos);
        meeple.place(tile, pos, placement.direction, placement.type);
        board.placeMeeple(meeple);

        finishTurn();
        return true;
    }

    /**
     * Passe le placement de meeple et termine le tour.
     */
    public void skipMeeple() {
        if (turnPhase != TurnPhase.PLACE_MEEPLE) return;
        finishTurn();
    }

    private void finishTurn() {
        scoreLog.clear();
        scoreCompletedFeatures();
        currentPlayerIndex = (currentPlayerIndex + 1) % players.size();
        drawNextTile();
    }

    // === SCORING DES FEATURES COMPLÉTÉES ===

    private void scoreCompletedFeatures() {
        Position placed = board.getLastPlacedPosition();
        if (placed == null) return;
        Tile tile = board.getTileAt(placed);
        if (tile == null) return;

        Set<String> scoredKeys = new HashSet<>();

        // Villes
        for (Direction dir : Direction.values()) {
            if (tile.getSide(dir).isCity()) {
                Set<Board.FeatureNode> feature = board.traceCityFeature(placed, dir);
                String key = featureKey(feature);
                if (scoredKeys.contains(key)) continue;
                scoredKeys.add(key);

                if (board.isCityComplete(feature)) {
                    scoreCityComplete(feature);
                }
            }
        }

        // Routes
        for (Direction dir : Direction.values()) {
            if (tile.getSide(dir) == TerrainType.ROAD) {
                Set<Board.FeatureNode> feature = board.traceRoadFeature(placed, dir);
                String key = featureKey(feature);
                if (scoredKeys.contains(key)) continue;
                scoredKeys.add(key);

                if (board.isRoadComplete(feature)) {
                    scoreRoadComplete(feature);
                }
            }
        }

        // Monastères (vérifier les 9 cases autour de la tuile posée)
        for (int dx = -1; dx <= 1; dx++) {
            for (int dy = -1; dy <= 1; dy++) {
                Position checkPos = new Position(placed.getX() + dx, placed.getY() + dy);
                Tile checkTile = board.getTileAt(checkPos);
                if (checkTile != null && checkTile.hasAbbey() && board.isMonasteryComplete(checkPos)) {
                    Meeple monk = board.getMeepleOnMonastery(checkPos);
                    if (monk != null) {
                        Player owner = monk.getOwner();
                        owner.addScore(9);
                        scoreLog.add(owner.getName() + " +9 pts (abbaye)");
                        monk.retrieve();
                        board.removeMeeple(monk);
                    }
                }
            }
        }
    }

    private void scoreCityComplete(Set<Board.FeatureNode> feature) {
        List<Meeple> featureMeeples = board.getMeeplesOnFeature(feature);
        if (featureMeeples.isEmpty()) return;

        Set<Position> positions = board.getFeatureTilePositions(feature);
        int numTiles = positions.size();
        int shields = board.countShieldsInFeature(feature);

        int points;
        if (numTiles <= 2 && shields == 0) {
            // Exception: ville de 2 tuiles sans blason = 2 points
            points = 2;
        } else {
            points = numTiles * 2 + shields * 2;
        }

        awardPointsAndReturnMeeples(featureMeeples, points, "ville");
    }

    private void scoreRoadComplete(Set<Board.FeatureNode> feature) {
        List<Meeple> featureMeeples = board.getMeeplesOnFeature(feature);
        if (featureMeeples.isEmpty()) return;

        Set<Position> positions = board.getFeatureTilePositions(feature);
        int points = positions.size();

        awardPointsAndReturnMeeples(featureMeeples, points, "route");
    }

    /**
     * Attribution des points avec règle de majorité et retour des meeples.
     */
    private void awardPointsAndReturnMeeples(List<Meeple> featureMeeples, int points, String featureType) {
        // Compter les meeples par joueur
        Map<Player, Integer> counts = new HashMap<>();
        for (Meeple m : featureMeeples) {
            counts.merge(m.getOwner(), 1, Integer::sum);
        }

        // Trouver la majorité
        int maxCount = counts.values().stream().mapToInt(Integer::intValue).max().orElse(0);

        // Attribuer les points aux joueurs avec la majorité
        for (Map.Entry<Player, Integer> entry : counts.entrySet()) {
            if (entry.getValue() == maxCount) {
                entry.getKey().addScore(points);
                scoreLog.add(entry.getKey().getName() + " +" + points + " pts (" + featureType + ")");
            }
        }

        // Rendre TOUS les meeples de la feature
        for (Meeple m : featureMeeples) {
            m.retrieve();
            board.removeMeeple(m);
        }
    }

    // === SCORING DE FIN DE PARTIE ===

    private void calculateFinalScores() {
        scoreLog.add("=== Fin de partie ===");

        Set<String> scoredKeys = new HashSet<>();

        // Villes incomplètes: 1pt/tuile + 1pt/blason
        for (Position pos : board.getOccupiedPositions()) {
            Tile tile = board.getTileAt(pos);
            if (tile == null) continue;
            for (Direction dir : Direction.values()) {
                if (tile.getSide(dir).isCity()) {
                    Set<Board.FeatureNode> feature = board.traceCityFeature(pos, dir);
                    String key = featureKey(feature);
                    if (scoredKeys.contains(key)) continue;
                    scoredKeys.add(key);

                    if (!board.isCityComplete(feature)) {
                        List<Meeple> featureMeeples = board.getMeeplesOnFeature(feature);
                        if (!featureMeeples.isEmpty()) {
                            Set<Position> positions = board.getFeatureTilePositions(feature);
                            int shields = board.countShieldsInFeature(feature);
                            int points = positions.size() + shields;
                            awardPointsAndReturnMeeples(featureMeeples, points, "ville incomplete");
                        }
                    }
                }
            }
        }

        // Routes incomplètes: 1pt/tuile
        scoredKeys.clear();
        for (Position pos : board.getOccupiedPositions()) {
            Tile tile = board.getTileAt(pos);
            if (tile == null) continue;
            for (Direction dir : Direction.values()) {
                if (tile.getSide(dir) == TerrainType.ROAD) {
                    Set<Board.FeatureNode> feature = board.traceRoadFeature(pos, dir);
                    String key = featureKey(feature);
                    if (scoredKeys.contains(key)) continue;
                    scoredKeys.add(key);

                    if (!board.isRoadComplete(feature)) {
                        List<Meeple> featureMeeples = board.getMeeplesOnFeature(feature);
                        if (!featureMeeples.isEmpty()) {
                            Set<Position> positions = board.getFeatureTilePositions(feature);
                            int points = positions.size();
                            awardPointsAndReturnMeeples(featureMeeples, points, "route incomplete");
                        }
                    }
                }
            }
        }

        // Monastères incomplets: 1pt + nombre de voisins
        for (Position pos : board.getOccupiedPositions()) {
            Tile tile = board.getTileAt(pos);
            if (tile != null && tile.hasAbbey()) {
                Meeple monk = board.getMeepleOnMonastery(pos);
                if (monk != null) {
                    int points = 1 + board.countMonasteryNeighbors(pos);
                    monk.getOwner().addScore(points);
                    scoreLog.add(monk.getOwner().getName() + " +" + points + " pts (abbaye incomplete)");
                    monk.retrieve();
                    board.removeMeeple(monk);
                }
            }
        }
    }

    private String featureKey(Set<Board.FeatureNode> feature) {
        List<String> parts = new ArrayList<>();
        for (Board.FeatureNode fn : feature) {
            parts.add(fn.position.getX() + ":" + fn.position.getY() + ":" + fn.direction.ordinal());
        }
        Collections.sort(parts);
        return String.join("|", parts);
    }

    // === GETTERS ===

    public Player getCurrentPlayer() {
        if (players.isEmpty()) return null;
        return players.get(currentPlayerIndex);
    }

    public int getCurrentPlayerIndex() {
        return currentPlayerIndex;
    }

    public Tile getCurrentTile() { return currentTile; }
    public Board getBoard() { return board; }
    public List<Player> getPlayers() { return Collections.unmodifiableList(players); }
    public GameState getState() { return state; }
    public TurnPhase getTurnPhase() { return turnPhase; }
    public int getRemainingTiles() { return deck.size(); }
    public List<String> getScoreLog() { return Collections.unmodifiableList(scoreLog); }

    public List<Position> getValidPositions() {
        if (currentTile == null || state != GameState.IN_PROGRESS || turnPhase != TurnPhase.PLACE_TILE) {
            return Collections.emptyList();
        }
        return board.getValidPositions(currentTile);
    }
}
