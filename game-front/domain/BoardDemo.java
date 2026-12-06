package domain;

/**
 * Programme de démonstration de l'affichage ASCII du plateau Carcassonne.
 * 
 * Ce programme simule une fin de partie en plaçant manuellement 25 tuiles
 * sur un plateau, puis affiche le résultat en ASCII avec les coordonnées.
 * Les tuiles sont placées avec forcePlaceTile() (sans validation des règles)
 * pour pouvoir construire librement un plateau complexe.
 * 
 * Le plateau simulé contient :
 * - Une grande ville (3 tuiles) en haut (Y=2)
 * - Des routes horizontales traversant le centre (Y=0)
 * - Une abbaye en (-1, -1)
 * - Des villes isolées en bas à droite (Y=-2)
 * 
 * Usage : java domain.BoardDemo
 */
public class BoardDemo {

        /**
         * Point d'entrée : construit un plateau de démonstration et l'affiche.
         */
        public static void main(String[] args) {
                System.out.println("=== Demonstration Fin de Partie Carcassonne ===\n");

                // Création d'un plateau vide
                Board board = new Board();

                // =====================================================================
                // Placement des tuiles avec forcePlaceTile() (ignore les validations)
                // pour construire un plateau réaliste de fin de partie.
                //
                // Rappel de l'ordre des paramètres de createTile :
                // createTile(Nord, Est, Sud, Ouest)
                // =====================================================================

                // === Ligne Y=2 : grande ville connectée (3 tuiles) ===
                // Tuile gauche de la ville : ouverte au Nord, Est et Sud, champ à l'Ouest
                board.forcePlaceTile(
                                createTile(TerrainType.CITY, TerrainType.CITY, TerrainType.CITY, TerrainType.FIELD),
                                new Position(-1, 2));
                // Tuile centrale de la ville : ville sur les 4 côtés
                board.forcePlaceTile(createTile(TerrainType.CITY, TerrainType.CITY, TerrainType.CITY, TerrainType.CITY),
                                new Position(0, 2));
                // Tuile droite de la ville : ouverte au Nord, Sud et Ouest, champ à l'Est
                board.forcePlaceTile(
                                createTile(TerrainType.CITY, TerrainType.FIELD, TerrainType.CITY, TerrainType.CITY),
                                new Position(1, 2));

                // === Ligne Y=1 : transition ville/routes (5 tuiles) ===
                // Route horizontale est-ouest
                board.forcePlaceTile(
                                createTile(TerrainType.FIELD, TerrainType.ROAD, TerrainType.ROAD, TerrainType.FIELD),
                                new Position(-2, 1));
                // Carrefour sous la ville : ville au Nord, routes sur les 3 autres côtés
                board.forcePlaceTile(createTile(TerrainType.CITY, TerrainType.ROAD, TerrainType.ROAD, TerrainType.ROAD),
                                new Position(-1, 1));
                // Idem pour la tuile centrale
                board.forcePlaceTile(createTile(TerrainType.CITY, TerrainType.ROAD, TerrainType.ROAD, TerrainType.ROAD),
                                new Position(0, 1));
                // Tuile de transition : ville au Nord, routes au Sud et Ouest
                board.forcePlaceTile(
                                createTile(TerrainType.CITY, TerrainType.FIELD, TerrainType.ROAD, TerrainType.ROAD),
                                new Position(1, 1));
                // Terminaison de route : route qui arrive du Sud
                board.forcePlaceTile(
                                createTile(TerrainType.FIELD, TerrainType.FIELD, TerrainType.ROAD, TerrainType.FIELD),
                                new Position(2, 1));

                // === Ligne Y=0 : axe routier principal est-ouest (7 tuiles) ===
                // Grande route horizontale traversant tout le plateau
                board.forcePlaceTile(
                                createTile(TerrainType.ROAD, TerrainType.ROAD, TerrainType.FIELD, TerrainType.ROAD),
                                new Position(-3, 0));
                board.forcePlaceTile(createTile(TerrainType.ROAD, TerrainType.ROAD, TerrainType.ROAD, TerrainType.ROAD),
                                new Position(-2, 0));
                board.forcePlaceTile(
                                createTile(TerrainType.ROAD, TerrainType.ROAD, TerrainType.FIELD, TerrainType.ROAD),
                                new Position(-1, 0));
                // Tuile centrale du plateau (position 0,0) : carrefour principal
                board.forcePlaceTile(
                                createTile(TerrainType.ROAD, TerrainType.ROAD, TerrainType.FIELD, TerrainType.ROAD),
                                new Position(0, 0));
                board.forcePlaceTile(createTile(TerrainType.ROAD, TerrainType.ROAD, TerrainType.ROAD, TerrainType.ROAD),
                                new Position(1, 0));
                board.forcePlaceTile(
                                createTile(TerrainType.ROAD, TerrainType.ROAD, TerrainType.FIELD, TerrainType.ROAD),
                                new Position(2, 0));
                // Terminaison de route à droite : cul-de-sac
                board.forcePlaceTile(
                                createTile(TerrainType.FIELD, TerrainType.FIELD, TerrainType.FIELD, TerrainType.ROAD),
                                new Position(3, 0));

                // === Ligne Y=-1 : zone mixte avec abbaye (5 tuiles) ===
                // Route verticale
                board.forcePlaceTile(
                                createTile(TerrainType.ROAD, TerrainType.FIELD, TerrainType.ROAD, TerrainType.FIELD),
                                new Position(-2, -1));
                // Abbaye ! Tuile spéciale avec hasAbbey=true, entourée de champs
                board.forcePlaceTile(
                                createTile(TerrainType.FIELD, TerrainType.FIELD, TerrainType.FIELD, TerrainType.FIELD,
                                                true),
                                new Position(-1, -1));
                // Virage de route : du Sud vers l'Est
                board.forcePlaceTile(
                                createTile(TerrainType.FIELD, TerrainType.ROAD, TerrainType.ROAD, TerrainType.FIELD),
                                new Position(0, -1));
                // Carrefour de routes
                board.forcePlaceTile(createTile(TerrainType.ROAD, TerrainType.ROAD, TerrainType.ROAD, TerrainType.ROAD),
                                new Position(1, -1));
                // Début d'une ville en bas à droite
                board.forcePlaceTile(
                                createTile(TerrainType.FIELD, TerrainType.CITY, TerrainType.CITY, TerrainType.ROAD),
                                new Position(2, -1));

                // === Ligne Y=-2 : rangée du bas avec villes (5 tuiles) ===
                board.forcePlaceTile(
                                createTile(TerrainType.ROAD, TerrainType.ROAD, TerrainType.FIELD, TerrainType.ROAD),
                                new Position(-2, -2));
                // Route verticale reliant Y=-1 à Y=-2
                board.forcePlaceTile(
                                createTile(TerrainType.FIELD, TerrainType.ROAD, TerrainType.FIELD, TerrainType.ROAD),
                                new Position(-1, -2));
                board.forcePlaceTile(
                                createTile(TerrainType.ROAD, TerrainType.ROAD, TerrainType.FIELD, TerrainType.ROAD),
                                new Position(0, -2));
                // Ville avec route : transition entre route et ville
                board.forcePlaceTile(createTile(TerrainType.ROAD, TerrainType.CITY, TerrainType.CITY, TerrainType.ROAD),
                                new Position(1, -2));
                // Grande tuile ville : ville sur 3 côtés
                board.forcePlaceTile(
                                createTile(TerrainType.CITY, TerrainType.CITY, TerrainType.FIELD, TerrainType.CITY),
                                new Position(2, -2));

                // =====================================================================
                // Affichage du plateau avec coordonnées et légende
                // =====================================================================
                System.out.println(BoardRenderer.renderWithCoordinates(board));

                // Légende pour interpréter les caractères ASCII
                System.out.println("Legende:");
                System.out.println("  C = Ville (City)     R = Route (Road)");
                System.out.println("  F = Champ (Field)    A = Abbaye (Abbey)");
                System.out.println("  + = Centre de tuile");

                // Résumé : nombre total de tuiles placées
                System.out.println("\n" + board.getTileCount() + " tuiles placees - Fin de partie!");
        }

        /**
         * Méthode utilitaire pour créer une tuile standard (sans abbaye).
         * Les paramètres correspondent aux 4 côtés dans l'ordre : Nord, Est, Sud,
         * Ouest.
         * 
         * @param n type de terrain au Nord
         * @param e type de terrain à l'Est
         * @param s type de terrain au Sud
         * @param w type de terrain à l'Ouest
         * @return une nouvelle tuile avec les terrains spécifiés
         */
        private static Tile createTile(TerrainType n, TerrainType e, TerrainType s, TerrainType w) {
                return new Tile("t", n, e, s, w);
        }

        /**
         * Méthode utilitaire pour créer une tuile avec abbaye.
         * Identique à la version standard mais ajoute un flag abbaye.
         * 
         * @param n     type de terrain au Nord
         * @param e     type de terrain à l'Est
         * @param s     type de terrain au Sud
         * @param w     type de terrain à l'Ouest
         * @param abbey true si la tuile contient une abbaye au centre
         * @return une nouvelle tuile avec abbaye
         */
        private static Tile createTile(TerrainType n, TerrainType e, TerrainType s, TerrainType w, boolean abbey) {
                return new Tile("t", n, e, s, w, abbey);
        }
}
