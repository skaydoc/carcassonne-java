package domain;

import java.util.*;

/**
 * Représente le plateau de jeu Carcassonne.
 * 
 * Le plateau est modélisé comme une grille infinie de positions (x, y),
 * où chaque position peut contenir au plus une tuile. Le système de coordonnées
 * est centré sur la tuile de départ placée en (0, 0).
 * 
 * Cette classe gère :
 * - Le stockage des tuiles placées (via une HashMap Position → Tile)
 * - La validation des placements selon les règles de Carcassonne
 * - La recherche des positions valides pour une tuile donnée
 */
public class Board {

    /**
     * Stockage des tuiles placées sur le plateau.
     * La clé est la position (x, y) et la valeur est la tuile placée.
     * L'utilisation d'une HashMap permet un accès O(1) à chaque position.
     */
    private final Map<Position, Tile> tiles;

    /**
     * Constructeur : crée un plateau vide.
     */
    public Board() {
        this.tiles = new HashMap<>();
    }

    /**
     * Place la tuile de départ au centre du plateau (position 0,0).
     * Cette méthode doit être appelée en début de partie avec la première tuile.
     * 
     * @param tile la tuile de départ à placer
     */
    public void placeStartingTile(Tile tile) {
        tiles.put(new Position(0, 0), tile);
    }

    /**
     * Récupère la tuile à une position donnée.
     * 
     * @param position la position à interroger
     * @return la tuile présente à cette position, ou null si la case est vide
     */
    public Tile getTileAt(Position position) {
        return tiles.get(position);
    }

    /**
     * Vérifie si une position est déjà occupée par une tuile.
     * 
     * @param position la position à vérifier
     * @return true si une tuile est déjà placée à cette position
     */
    public boolean isOccupied(Position position) {
        return tiles.containsKey(position);
    }

    /**
     * Tente de placer une tuile à une position donnée en respectant les règles.
     * Le placement est validé avant d'être effectué : la position doit être vide,
     * adjacente à au moins une tuile, et les bords doivent être compatibles.
     * 
     * @param tile     la tuile à placer
     * @param position la position cible
     * @return true si le placement a réussi, false si les règles l'interdisent
     */
    public boolean placeTile(Tile tile, Position position) {
        // Vérifie d'abord la validité du placement selon les règles
        if (!canPlaceTile(tile, position)) {
            return false;
        }
        // Placement validé : on ajoute la tuile à la map
        tiles.put(position, tile);
        lastPlacedPosition = position;
        return true;
    }

    /**
     * Force le placement d'une tuile sans vérification des règles.
     * Utile pour les démonstrations, les tests, ou le replay de parties.
     * 
     * @param tile     la tuile à placer
     * @param position la position cible
     */
    public void forcePlaceTile(Tile tile, Position position) {
        tiles.put(position, tile);
    }

    /**
     * Retire une tuile du plateau à la position donnée.
     * 
     * @param position la position de la tuile à retirer
     * @return la tuile retirée, ou null si la case était vide
     */
    public Tile removeTile(Position position) {
        return tiles.remove(position);
    }

    /**
     * Vérifie si une tuile peut être légalement placée à une position donnée.
     * 
     * Les 3 conditions vérifiées (règles de Carcassonne) sont :
     * 1. La position doit être vide (pas de tuile déjà placée)
     * 2. La tuile doit être adjacente à au moins une tuile existante
     * 3. Chaque bord en contact avec un voisin doit être compatible
     * (même type de terrain : ville-ville, route-route, champ-champ)
     * 
     * @param tile     la tuile à tester
     * @param position la position cible
     * @return true si le placement est valide selon les règles
     */
    public boolean canPlaceTile(Tile tile, Position position) {
        // Condition 1 : la position doit être libre
        if (isOccupied(position)) {
            return false;
        }

        // On va parcourir les 4 voisins (N, E, S, O)
        boolean hasNeighbor = false;

        // Condition 3 : vérification de la compatibilité des bords avec chaque voisin
        for (Direction direction : Direction.values()) {
            Position neighborPos = position.neighbor(direction); // Position du voisin dans cette direction
            Tile neighbor = getTileAt(neighborPos); // Tuile présente (ou null)

            if (neighbor != null) {
                hasNeighbor = true; // Au moins un voisin trouvé (condition 2)
                // Vérifie que le bord de notre tuile est compatible avec le bord opposé du
                // voisin
                if (!tile.canConnect(neighbor, direction)) {
                    return false; // Bords incompatibles → placement interdit
                }
            }
        }

        // Cas spécial : première tuile du jeu (plateau vide) → toujours autorisé
        if (tiles.isEmpty()) {
            return true;
        }

        // Condition 2 : il faut au moins un voisin
        return hasNeighbor;
    }

    /**
     * Recherche toutes les positions valides où une tuile pourrait être placée.
     * 
     * Algorithme en deux étapes :
     * 1. Collecte des positions candidates : toutes les cases vides adjacentes
     * aux tuiles déjà placées (ensemble de positions "en bordure" du plateau)
     * 2. Filtrage : on ne garde que les positions où la tuile respecte les règles
     * 
     * @param tile la tuile pour laquelle chercher les positions valides
     * @return la liste des positions où cette tuile peut être légalement placée
     */
    public List<Position> getValidPositions(Tile tile) {
        List<Position> validPositions = new ArrayList<>();

        // Cas spécial : plateau vide → seule la position (0,0) est possible
        if (tiles.isEmpty()) {
            validPositions.add(new Position(0, 0));
            return validPositions;
        }

        // Étape 1 : collecter toutes les positions candidates (cases vides en bordure)
        // On utilise un Set pour éviter les doublons (une case peut être adjacente à
        // plusieurs tuiles)
        Set<Position> candidates = new HashSet<>();
        for (Position occupied : tiles.keySet()) {
            for (Direction direction : Direction.values()) {
                Position neighbor = occupied.neighbor(direction);
                if (!isOccupied(neighbor)) {
                    candidates.add(neighbor); // Case vide adjacente à une tuile → candidate
                }
            }
        }

        // Étape 2 : filtrer les candidates en vérifiant les règles de compatibilité
        for (Position candidate : candidates) {
            if (canPlaceTile(tile, candidate)) {
                validPositions.add(candidate);
            }
        }

        return validPositions;
    }

    /**
     * Retourne le nombre total de tuiles actuellement placées sur le plateau.
     * 
     * @return le nombre de tuiles placées
     */
    public int getTileCount() {
        return tiles.size();
    }

    /**
     * Retourne l'ensemble (non modifiable) de toutes les positions occupées.
     * La vue retournée est en lecture seule pour protéger l'état interne.
     * 
     * @return un Set immuable des positions où des tuiles sont placées
     */
    public Set<Position> getOccupiedPositions() {
        return Collections.unmodifiableSet(tiles.keySet());
    }

    // === Gestion des Meeples ===
    private final List<Meeple> meeples = new ArrayList<>();
    private Position lastPlacedPosition = null;

    public Position getLastPlacedPosition() {
        return lastPlacedPosition;
    }

    public List<Meeple> getMeeples() {
        return Collections.unmodifiableList(meeples);
    }

    public void placeMeeple(Meeple meeple) {
        meeples.add(meeple);
    }

    public void removeMeeple(Meeple meeple) {
        meeples.remove(meeple);
    }

    // === Traçage de features pour validation des meeples (règles Carcassonne) ===

    /**
     * Noeud dans un graphe de feature: position + direction sur le plateau.
     */
    public static class FeatureNode {
        public final Position position;
        public final Direction direction;

        public FeatureNode(Position position, Direction direction) {
            this.position = position;
            this.direction = direction;
        }

        @Override
        public boolean equals(Object o) {
            if (this == o) return true;
            if (!(o instanceof FeatureNode fn)) return false;
            return Objects.equals(position, fn.position) && direction == fn.direction;
        }

        @Override
        public int hashCode() {
            return Objects.hash(position, direction);
        }
    }

    /**
     * Représente un placement de meeple possible.
     */
    public static class MeeplePlacement {
        public final Position position;
        public final Direction direction; // null pour abbaye (centre)
        public final TerrainType type;    // null pour abbaye

        public MeeplePlacement(Position pos, Direction dir, TerrainType type) {
            this.position = pos;
            this.direction = dir;
            this.type = type;
        }
    }

    /**
     * Trace toutes les tuiles/directions qui font partie de la même ville connectée.
     * Suit les connexions internes (même segment ID) et externes (bords adjacents).
     */
    public Set<FeatureNode> traceCityFeature(Position startPos, Direction startDir) {
        Set<FeatureNode> visited = new HashSet<>();
        Queue<FeatureNode> queue = new LinkedList<>();
        queue.add(new FeatureNode(startPos, startDir));

        while (!queue.isEmpty()) {
            FeatureNode current = queue.poll();
            if (visited.contains(current)) continue;

            Tile tile = getTileAt(current.position);
            if (tile == null || !tile.getSide(current.direction).isCity()) continue;

            visited.add(current);

            // Traverser vers la tuile voisine
            Position neighborPos = current.position.neighbor(current.direction);
            Tile neighborTile = getTileAt(neighborPos);
            if (neighborTile != null) {
                Direction neighborDir = current.direction.opposite();
                if (neighborTile.getSide(neighborDir).isCity()) {
                    queue.add(new FeatureNode(neighborPos, neighborDir));
                }
            }

            // Connexions internes: autres bords de la même tuile connectés à la même ville
            for (Direction otherDir : Direction.values()) {
                if (otherDir == current.direction) continue;
                if (tile.areCitiesInternallyConnected(current.direction, otherDir)) {
                    queue.add(new FeatureNode(current.position, otherDir));
                }
            }
        }

        return visited;
    }

    /**
     * Trace toutes les tuiles/directions qui font partie de la même route connectée.
     * Les intersections (3+ sorties) terminent les routes indépendamment.
     */
    public Set<FeatureNode> traceRoadFeature(Position startPos, Direction startDir) {
        Set<FeatureNode> visited = new HashSet<>();
        Queue<FeatureNode> queue = new LinkedList<>();
        queue.add(new FeatureNode(startPos, startDir));

        while (!queue.isEmpty()) {
            FeatureNode current = queue.poll();
            if (visited.contains(current)) continue;

            Tile tile = getTileAt(current.position);
            if (tile == null || tile.getSide(current.direction) != TerrainType.ROAD) continue;

            visited.add(current);

            // Traverser vers la tuile voisine
            Position neighborPos = current.position.neighbor(current.direction);
            Tile neighborTile = getTileAt(neighborPos);
            if (neighborTile != null) {
                Direction neighborDir = current.direction.opposite();
                if (neighborTile.getSide(neighborDir) == TerrainType.ROAD) {
                    queue.add(new FeatureNode(neighborPos, neighborDir));
                }
            }

            // Connexions internes: routes connectées dans la tuile (seulement si 2 sorties)
            for (Direction otherDir : Direction.values()) {
                if (otherDir == current.direction) continue;
                if (tile.areRoadsInternallyConnected(current.direction, otherDir)) {
                    queue.add(new FeatureNode(current.position, otherDir));
                }
            }
        }

        return visited;
    }

    /**
     * Vérifie si une feature tracée contient déjà un meeple du type donné.
     */
    private boolean isFeatureOccupiedBy(Set<FeatureNode> feature, TerrainType type) {
        for (Meeple m : meeples) {
            if (!m.isPlaced()) continue;
            if (m.getPlacedOn() == null) continue; // meeple d'abbaye
            TerrainType mType = m.getFeatureType();
            if (mType == null) continue;
            if (type.isCity() && !mType.isCity()) continue;
            if (!type.isCity() && mType != type) continue;
            FeatureNode fn = new FeatureNode(m.getPosition(), m.getPlacedOn());
            if (feature.contains(fn)) return true;
        }
        return false;
    }

    /**
     * Vérifie si un meeple peut être placé sur le segment donné.
     * Règle de Carcassonne: la feature connectée ne doit pas déjà avoir de meeple.
     */
    public boolean canPlaceMeeple(Position pos, Direction dir, TerrainType type) {
        Tile tile = getTileAt(pos);
        if (tile == null) return false;

        if (dir == null) {
            // Abbaye - vérifier qu'il n'y a pas déjà un moine
            if (!tile.hasAbbey()) return false;
            for (Meeple m : meeples) {
                if (m.isPlaced() && m.getPosition().equals(pos) && m.getPlacedOn() == null) {
                    return false;
                }
            }
            return true;
        }

        if (type != null && type.isCity()) {
            if (!tile.getSide(dir).isCity()) return false;
            Set<FeatureNode> feature = traceCityFeature(pos, dir);
            return !isFeatureOccupiedBy(feature, type);
        } else if (type == TerrainType.ROAD) {
            if (tile.getSide(dir) != TerrainType.ROAD) return false;
            Set<FeatureNode> feature = traceRoadFeature(pos, dir);
            return !isFeatureOccupiedBy(feature, type);
        } else if (type == TerrainType.FIELD) {
            // Simplifié pour les champs: vérifier pas de meeple sur ce segment exact
            for (Meeple m : meeples) {
                if (m.isPlaced() && m.getPosition().equals(pos) && m.getPlacedOn() == dir
                        && m.getFeatureType() == TerrainType.FIELD) {
                    return false;
                }
            }
            return true;
        }

        return false;
    }

    /**
     * Retourne la liste des placements de meeple valides pour la tuile à la position donnée.
     * Respecte les règles de Carcassonne:
     * - Chevalier sur ville si la ville connectée n'a pas de meeple
     * - Voleur sur route si la route connectée n'a pas de meeple
     * - Moine sur abbaye si l'abbaye n'a pas de moine
     * - Paysan sur champ (simplifié)
     */
    public List<MeeplePlacement> getValidMeeplePlacements(Position pos) {
        List<MeeplePlacement> placements = new ArrayList<>();
        Tile tile = getTileAt(pos);
        if (tile == null) return placements;

        Set<String> addedFeatures = new HashSet<>();

        for (Direction dir : Direction.values()) {
            TerrainType sideType = tile.getSide(dir);

            // Vérifier les villes (chevalier)
            if (sideType.isCity()) {
                boolean alreadyAdded = false;
                for (Direction otherDir : Direction.values()) {
                    if (otherDir == dir) continue;
                    if (addedFeatures.contains("city-" + otherDir.name())
                            && tile.areCitiesInternallyConnected(dir, otherDir)) {
                        alreadyAdded = true;
                        break;
                    }
                }
                if (!alreadyAdded && canPlaceMeeple(pos, dir, sideType)) {
                    placements.add(new MeeplePlacement(pos, dir, sideType));
                    addedFeatures.add("city-" + dir.name());
                }
            }

            // Vérifier les routes (voleur)
            if (sideType == TerrainType.ROAD) {
                boolean alreadyAdded = false;
                for (Direction otherDir : Direction.values()) {
                    if (otherDir == dir) continue;
                    if (addedFeatures.contains("road-" + otherDir.name())
                            && tile.areRoadsInternallyConnected(dir, otherDir)) {
                        alreadyAdded = true;
                        break;
                    }
                }
                if (!alreadyAdded && canPlaceMeeple(pos, dir, TerrainType.ROAD)) {
                    placements.add(new MeeplePlacement(pos, dir, TerrainType.ROAD));
                    addedFeatures.add("road-" + dir.name());
                }
            }
        }

        // Abbaye (moine)
        if (tile.hasAbbey() && canPlaceMeeple(pos, null, null)) {
            placements.add(new MeeplePlacement(pos, null, null));
        }

        return placements;
    }

    // === Méthodes de vérification de complétion ===

    /**
     * Vérifie si une ville est complète (tous les bords ont un voisin avec une ville).
     */
    public boolean isCityComplete(Set<FeatureNode> cityFeature) {
        for (FeatureNode node : cityFeature) {
            Position neighborPos = node.position.neighbor(node.direction);
            FeatureNode match = new FeatureNode(neighborPos, node.direction.opposite());
            if (!cityFeature.contains(match)) return false;
        }
        return true;
    }

    /**
     * Vérifie si une route est complète (tous les bords ont un voisin avec une route).
     */
    public boolean isRoadComplete(Set<FeatureNode> roadFeature) {
        for (FeatureNode node : roadFeature) {
            Position neighborPos = node.position.neighbor(node.direction);
            FeatureNode match = new FeatureNode(neighborPos, node.direction.opposite());
            if (!roadFeature.contains(match)) return false;
        }
        return true;
    }

    /**
     * Vérifie si un monastère est complet (les 8 cases autour sont occupées).
     */
    public boolean isMonasteryComplete(Position monasteryPos) {
        for (int dx = -1; dx <= 1; dx++) {
            for (int dy = -1; dy <= 1; dy++) {
                if (dx == 0 && dy == 0) continue;
                if (!isOccupied(new Position(monasteryPos.getX() + dx, monasteryPos.getY() + dy)))
                    return false;
            }
        }
        return true;
    }

    /**
     * Retourne les positions uniques de tuiles composant une feature.
     */
    public Set<Position> getFeatureTilePositions(Set<FeatureNode> feature) {
        Set<Position> positions = new HashSet<>();
        for (FeatureNode fn : feature) {
            positions.add(fn.position);
        }
        return positions;
    }

    /**
     * Compte les blasons (CITY_SHIELD) dans une feature de ville.
     */
    public int countShieldsInFeature(Set<FeatureNode> feature) {
        Set<Position> shieldPositions = new HashSet<>();
        for (FeatureNode fn : feature) {
            Tile tile = getTileAt(fn.position);
            if (tile != null && tile.getSide(fn.direction) == TerrainType.CITY_SHIELD) {
                shieldPositions.add(fn.position);
            }
        }
        return shieldPositions.size();
    }

    /**
     * Trouve tous les meeples placés sur une feature donnée.
     */
    public List<Meeple> getMeeplesOnFeature(Set<FeatureNode> feature) {
        List<Meeple> result = new ArrayList<>();
        for (Meeple m : meeples) {
            if (!m.isPlaced() || m.getPlacedOn() == null) continue;
            FeatureNode fn = new FeatureNode(m.getPosition(), m.getPlacedOn());
            if (feature.contains(fn)) result.add(m);
        }
        return result;
    }

    /**
     * Trouve le meeple (moine) placé sur un monastère à une position donnée.
     */
    public Meeple getMeepleOnMonastery(Position pos) {
        for (Meeple m : meeples) {
            if (m.isPlaced() && m.getPosition().equals(pos) && m.getPlacedOn() == null) {
                return m;
            }
        }
        return null;
    }

    /**
     * Compte le nombre de tuiles voisines autour d'un monastère (max 8).
     */
    public int countMonasteryNeighbors(Position monasteryPos) {
        int count = 0;
        for (int dx = -1; dx <= 1; dx++) {
            for (int dy = -1; dy <= 1; dy++) {
                if (dx == 0 && dy == 0) continue;
                if (isOccupied(new Position(monasteryPos.getX() + dx, monasteryPos.getY() + dy)))
                    count++;
            }
        }
        return count;
    }
}
