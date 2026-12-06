package domain;

import java.util.*;

/**
 * Parser pour la nomenclature des tuiles Carcassonne selon le sujet.
 * 
 * Format: B-B-B-B ou B-B-B-B:A (avec abbaye)
 * où B = bord = Z ou Z V Z (avec voie traversante)
 * 
 * Exemples:
 * - c-f-c1-f : ville en haut, champ à droite, autre ville en bas, champ à
 * gauche
 * - f-frf-f-frf : route droite (champs avec routes traversantes)
 * - C-frf0-f0rf-C : deux villes avec blason et route en L
 */
public class TileParser {

    /**
     * Parse une description de tuile et retourne une Tile.
     * 
     * @param description format "B-B-B-B" ou "B-B-B-B:A"
     * @return la tuile correspondante
     */
    public static Tile parse(String description) {
        if (description == null || description.isEmpty()) {
            throw new IllegalArgumentException("Empty tile description");
        }

        boolean hasAbbey = false;
        String tileDesc = description;

        // Vérifier si abbaye (:A à la fin)
        if (description.endsWith(":A")) {
            hasAbbey = true;
            tileDesc = description.substring(0, description.length() - 2);
        }

        // Séparer les 4 bords
        String[] borders = tileDesc.split("-");
        if (borders.length != 4) {
            throw new IllegalArgumentException("Tile must have 4 borders: " + description);
        }

        // Parser chaque bord
        List<BorderInfo> borderInfos = new ArrayList<>();
        Set<Segment> allSegments = new HashSet<>();

        for (int i = 0; i < 4; i++) {
            BorderInfo info = parseBorder(borders[i]);
            borderInfos.add(info);
            allSegments.addAll(info.segments);
        }

        // Créer la tuile
        Tile tile = new Tile(
                description,
                borderInfos.get(0).mainType, // Nord
                borderInfos.get(1).mainType, // Est
                borderInfos.get(2).mainType, // Sud
                borderInfos.get(3).mainType, // Ouest
                hasAbbey);

        tile.setDescription(description);
        tile.setSegments(new ArrayList<>(allSegments));
        tile.setBorderInfos(borderInfos);

        return tile;
    }

    /**
     * Parse un bord de tuile.
     * Formats:
     * - "c" : bord simple ville
     * - "frf" : champ-route-champ (route traversante)
     * - "f0rf1" : segments numérotés
     */
    private static BorderInfo parseBorder(String border) {
        BorderInfo info = new BorderInfo();

        if (border.length() == 1 || (border.length() == 2 && Character.isDigit(border.charAt(1)))) {
            // Bord simple (ex: "c", "f", "c1")
            Segment seg = Segment.parse(border);
            info.mainType = seg.getType();
            info.segments.add(seg);
            info.hasRoad = false;
        } else {
            // Bord avec voie traversante (ex: "frf", "f0rf1")
            info.hasRoad = true;

            // Trouver la position de 'r' ou 's' (voie)
            int roadPos = -1;
            for (int i = 0; i < border.length(); i++) {
                char c = border.charAt(i);
                if (c == 'r' || c == 's') {
                    roadPos = i;
                    break;
                }
            }

            if (roadPos > 0) {
                // Segment gauche (avant la route)
                String leftPart = extractSegment(border, 0, roadPos);
                info.segments.add(Segment.parse(leftPart));

                // Segment route
                String roadPart = extractSegment(border, roadPos, border.length());
                Segment roadSeg = Segment.parse(roadPart);
                info.segments.add(roadSeg);
                info.mainType = roadSeg.getType(); // La route est le type principal

                // Segment droite (après la route)
                int afterRoad = roadPos + 1;
                if (afterRoad < border.length() && Character.isDigit(border.charAt(afterRoad))) {
                    afterRoad++;
                }
                if (afterRoad < border.length()) {
                    String rightPart = extractSegment(border, afterRoad, border.length());
                    info.segments.add(Segment.parse(rightPart));
                }
            } else {
                // Pas de route trouvée, traiter comme bord simple
                Segment seg = Segment.parse(border.substring(0, 1));
                info.mainType = seg.getType();
                info.segments.add(seg);
            }
        }

        return info;
    }

    /**
     * Extrait un segment d'une notation de bord.
     */
    private static String extractSegment(String border, int start, int maxEnd) {
        if (start >= border.length())
            return "";

        StringBuilder sb = new StringBuilder();
        sb.append(border.charAt(start));

        if (start + 1 < maxEnd && start + 1 < border.length()) {
            char next = border.charAt(start + 1);
            if (Character.isDigit(next)) {
                sb.append(next);
            }
        }

        return sb.toString();
    }

    /**
     * Information sur un bord de tuile.
     */
    public static class BorderInfo {
        public TerrainType mainType;
        public List<Segment> segments = new ArrayList<>();
        public boolean hasRoad;

        @Override
        public String toString() {
            return mainType + (hasRoad ? " (road)" : "") + " " + segments;
        }
    }
}
