import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Parent;
import javafx.scene.control.Label;
import javafx.scene.control.ScrollPane;
import javafx.scene.layout.*;
import javafx.scene.shape.Rectangle;

import java.sql.*;

/**
 * Page Top 10 — Affiche les 10 meilleurs joueurs du jeu.
 * Design premium style médiéval/Carcassonne.
 * Accessible depuis HomeView (joueur) et SpectatorView (spectateur).
 */
public class Top10View {

    private final Runnable onBack;

    public Top10View(Runnable onBack) {
        this.onBack = onBack;
    }

    public Parent createContent() {
        BorderPane root = new BorderPane();
        root.getStyleClass().add("root");

        // ===== TOP: Header =====
        HBox header = new HBox(15);
        header.setAlignment(Pos.CENTER);
        header.setPadding(new Insets(15, 20, 15, 20));
        header.getStyleClass().add("menu-bar");

        Label trophy = new Label("🏆");
        trophy.setStyle("-fx-font-size: 28px;");

        Label title = new Label("TOP 10 — Meilleurs Joueurs");
        title.setStyle(
                "-fx-font-size: 24px; -fx-font-family: 'Serif'; -fx-font-weight: bold; -fx-text-fill: #d4a017;");

        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);

        Label backBtn = new Label("← Retour");
        backBtn.setStyle(
                "-fx-text-fill: #f2e6d4; -fx-font-size: 14px; -fx-cursor: hand; " +
                        "-fx-padding: 6 15; -fx-background-color: rgba(255,255,255,0.1); -fx-background-radius: 8;");
        backBtn.setOnMouseEntered(e -> backBtn.setStyle(
                "-fx-text-fill: #d4a017; -fx-font-size: 14px; -fx-cursor: hand; " +
                        "-fx-padding: 6 15; -fx-background-color: rgba(255,255,255,0.2); -fx-background-radius: 8;"));
        backBtn.setOnMouseExited(e -> backBtn.setStyle(
                "-fx-text-fill: #f2e6d4; -fx-font-size: 14px; -fx-cursor: hand; " +
                        "-fx-padding: 6 15; -fx-background-color: rgba(255,255,255,0.1); -fx-background-radius: 8;"));
        backBtn.setOnMouseClicked(e -> onBack.run());

        header.getChildren().addAll(trophy, title, spacer, backBtn);
        root.setTop(header);

        // ===== CENTER: Leaderboard =====
        VBox contentBox = new VBox(0);
        contentBox.setAlignment(Pos.TOP_CENTER);
        contentBox.setPadding(new Insets(25, 40, 25, 40));

        // Table header
        HBox tableHeader = createRow("#", "JOUEUR", "SCORE", "VICTOIRES", "DÉFAITES", "PARTIES", "WIN RATE", true, 0);
        contentBox.getChildren().add(tableHeader);

        try {
            Connection conn = DatabaseConnection.getInstance().getConnection();
            Statement stmt = conn.createStatement();
            ResultSet rs = stmt.executeQuery(
                    "SELECT pseudo, score_total, parties_jouees, parties_gagnees, parties_perdues " +
                            "FROM joueurs ORDER BY score_total DESC, parties_gagnees DESC LIMIT 10");

            int rank = 1;
            int maxScore = 1;

            // First pass to find max score for bar visualization
            java.util.List<Object[]> rows = new java.util.ArrayList<>();
            while (rs.next()) {
                String pseudo = rs.getString("pseudo");
                int score = rs.getInt("score_total");
                int played = rs.getInt("parties_jouees");
                int won = rs.getInt("parties_gagnees");
                int lost = rs.getInt("parties_perdues");
                if (score > maxScore)
                    maxScore = score;
                rows.add(new Object[] { pseudo, score, played, won, lost });
            }
            rs.close();
            stmt.close();

            for (Object[] data : rows) {
                String pseudo = (String) data[0];
                int score = (int) data[1];
                int played = (int) data[2];
                int won = (int) data[3];
                int lost = (int) data[4];

                String scoreStr = score > 0 ? String.valueOf(score) : "N/A";
                String wonStr = won > 0 ? String.valueOf(won) : "N/A";
                String lostStr = lost > 0 ? String.valueOf(lost) : "N/A";
                String playedStr = played > 0 ? String.valueOf(played) : "N/A";
                String winRate = played > 0 ? String.format("%.0f%%", (double) won / played * 100) : "N/A";

                HBox row = createRow(
                        String.valueOf(rank), pseudo, scoreStr, wonStr, lostStr, playedStr, winRate,
                        false, rank);

                // Score bar overlay
                if (score > 0) {
                    double ratio = (double) score / maxScore;
                    String barColor = getRankColor(rank);
                    row.setStyle(row.getStyle() +
                            "-fx-background-color: linear-gradient(to right, " +
                            barColor + " 0%, " + barColor + " " + String.format("%.0f", ratio * 100) + "%, " +
                            "transparent " + String.format("%.0f", ratio * 100) + "%);");
                }

                contentBox.getChildren().add(row);
                rank++;
            }

            if (rows.isEmpty()) {
                Label noData = new Label("Aucun joueur inscrit pour le moment.");
                noData.setStyle("-fx-text-fill: #8c6a3d; -fx-font-size: 16px; -fx-padding: 30;");
                contentBox.getChildren().add(noData);
            }

        } catch (SQLException e) {
            Label err = new Label("Erreur : " + e.getMessage());
            err.setStyle("-fx-text-fill: #ff6b6b; -fx-font-size: 14px; -fx-padding: 20;");
            contentBox.getChildren().add(err);
        }

        // Legend
        HBox legend = new HBox(25);
        legend.setAlignment(Pos.CENTER);
        legend.setPadding(new Insets(20, 0, 0, 0));
        legend.getChildren().addAll(
                legendItem("🥇 1er", "#ffd700"),
                legendItem("🥈 2e", "#c0c0c0"),
                legendItem("🥉 3e", "#cd7f32"),
                legendItem("Score", "#d4a017"),
                legendItem("Victoires", "#4CAF50"),
                legendItem("Défaites", "#ff6b6b"));
        contentBox.getChildren().add(legend);

        ScrollPane scroll = new ScrollPane(contentBox);
        scroll.setFitToWidth(true);
        scroll.setStyle("-fx-background: transparent; -fx-background-color: transparent;");
        root.setCenter(scroll);

        return root;
    }

    /**
     * Crée une ligne du tableau.
     */
    private HBox createRow(String rank, String pseudo, String score, String wins, String losses,
            String played, String winRate, boolean isHeader, int rowNum) {
        HBox row = new HBox();
        row.setAlignment(Pos.CENTER);
        row.setPadding(new Insets(12, 20, 12, 20));
        row.setMaxWidth(820);
        row.setMinWidth(820);

        if (isHeader) {
            row.setStyle(
                    "-fx-background-color: rgba(212, 160, 23, 0.15); -fx-background-radius: 10 10 0 0; " +
                            "-fx-border-width: 0 0 2 0; -fx-border-color: #d4a017;");
        } else {
            String bgAlpha = rowNum % 2 == 0 ? "0.06" : "0.02";
            row.setStyle(
                    "-fx-background-color: rgba(255,255,255," + bgAlpha + "); " +
                            (rowNum <= 3
                                    ? "-fx-border-width: 0 0 0 3; -fx-border-color: " + getRankBorderColor(rowNum) + ";"
                                    : ""));
        }

        String textColor = isHeader ? "#d4a017" : "#f2e6d4";
        String fontSize = isHeader ? "12px" : "14px";

        // Rank display with medals
        String displayRank = rank;
        if (!isHeader) {
            switch (rank) {
                case "1":
                    displayRank = "🥇";
                    break;
                case "2":
                    displayRank = "🥈";
                    break;
                case "3":
                    displayRank = "🥉";
                    break;
            }
        }

        Label rankCell = new Label(displayRank);
        rankCell.setPrefWidth(50);
        rankCell.setAlignment(Pos.CENTER);
        rankCell.setStyle("-fx-text-fill: " + textColor + "; -fx-font-size: " + (isHeader ? fontSize : "18px")
                + "; -fx-font-weight: bold;");

        Label pseudoCell = new Label(pseudo);
        pseudoCell.setPrefWidth(150);
        pseudoCell
                .setStyle("-fx-text-fill: " + textColor + "; -fx-font-size: " + fontSize + "; -fx-font-weight: bold;");

        Label scoreCell = new Label(score);
        scoreCell.setPrefWidth(90);
        scoreCell.setAlignment(Pos.CENTER);
        scoreCell.setStyle("-fx-text-fill: " + (isHeader ? textColor : "#d4a017") + "; -fx-font-size: " + fontSize
                + "; -fx-font-weight: bold;");

        Label winsCell = new Label(wins);
        winsCell.setPrefWidth(90);
        winsCell.setAlignment(Pos.CENTER);
        winsCell.setStyle(
                "-fx-text-fill: " + (isHeader ? textColor : "#4CAF50") + "; -fx-font-size: " + fontSize + ";");

        Label lossesCell = new Label(losses);
        lossesCell.setPrefWidth(90);
        lossesCell.setAlignment(Pos.CENTER);
        lossesCell.setStyle(
                "-fx-text-fill: " + (isHeader ? textColor : "#ff6b6b") + "; -fx-font-size: " + fontSize + ";");

        Label playedCell = new Label(played);
        playedCell.setPrefWidth(80);
        playedCell.setAlignment(Pos.CENTER);
        playedCell.setStyle(
                "-fx-text-fill: " + (isHeader ? textColor : "#8c6a3d") + "; -fx-font-size: " + fontSize + ";");

        Label winRateCell = new Label(winRate);
        winRateCell.setPrefWidth(90);
        winRateCell.setAlignment(Pos.CENTER);
        winRateCell.setStyle("-fx-text-fill: " + (isHeader ? textColor : "#4fc3f7") + "; -fx-font-size: " + fontSize
                + "; -fx-font-weight: bold;");

        row.getChildren().addAll(rankCell, pseudoCell, scoreCell, winsCell, lossesCell, playedCell, winRateCell);

        // Hover effect for non-header
        if (!isHeader) {
            String baseStyle = row.getStyle();
            row.setOnMouseEntered(e -> row.setStyle(baseStyle +
                    "-fx-background-color: rgba(212, 160, 23, 0.1); -fx-cursor: hand;"));
            row.setOnMouseExited(e -> row.setStyle(baseStyle));
        }

        return row;
    }

    private String getRankColor(int rank) {
        switch (rank) {
            case 1:
                return "rgba(255, 215, 0, 0.12)";
            case 2:
                return "rgba(192, 192, 192, 0.08)";
            case 3:
                return "rgba(205, 127, 50, 0.08)";
            default:
                return "transparent";
        }
    }

    private String getRankBorderColor(int rank) {
        switch (rank) {
            case 1:
                return "#ffd700";
            case 2:
                return "#c0c0c0";
            case 3:
                return "#cd7f32";
            default:
                return "transparent";
        }
    }

    private HBox legendItem(String text, String color) {
        HBox item = new HBox(5);
        item.setAlignment(Pos.CENTER);
        Label label = new Label(text);
        label.setStyle("-fx-text-fill: " + color + "; -fx-font-size: 12px; -fx-font-weight: bold;");
        item.getChildren().add(label);
        return item;
    }
}
