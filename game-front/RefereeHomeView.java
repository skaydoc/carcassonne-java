import javafx.application.Platform;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.scene.shape.Rectangle;

import java.sql.*;
import java.util.List;
import java.util.Optional;

/**
 * Console d'arbitrage — Design unique avec thème Emeraude/Sombre.
 * Navbar : Tableau de bord | Liste des Joueurs | Chat | Déconnexion | Quitter
 * Dashboard avec charts visuels et stats dynamiques.
 */
public class RefereeHomeView {

    // Palette de couleurs unique — Emeraude & Nuit
    private static final String BG_DARK = "#0d1117";
    private static final String BG_CARD = "#161b22";
    private static final String BG_CARD_HOVER = "#1c2333";
    private static final String ACCENT_PRIMARY = "#00d68f"; // Vert émeraude
    private static final String ACCENT_SECONDARY = "#0095ff"; // Bleu électrique
    private static final String ACCENT_WARN = "#ff6b6b"; // Rouge doux
    private static final String ACCENT_GOLD = "#ffaa00"; // Or
    private static final String TEXT_PRIMARY = "#e6edf3";
    private static final String TEXT_SECONDARY = "#8b949e";
    private static final String BORDER_COLOR = "#30363d";

    private final Runnable onLogout;
    private final Scene scene;
    private BorderPane root;

    public RefereeHomeView(Runnable onLogout, Scene scene) {
        this.onLogout = onLogout;
        this.scene = scene;
    }

    public Parent createContent() {
        root = new BorderPane();
        root.setStyle("-fx-background-color: " + BG_DARK + ";");

        root.setTop(createNavbar());

        VBox dashboard = createDashboardPage();
        ScrollPane scrollPane = wrapInScroll(dashboard);
        root.setCenter(scrollPane);

        return root;
    }

    // ===================================================================
    // NAVBAR
    // ===================================================================

    private HBox createNavbar() {
        HBox navbar = new HBox(6);
        navbar.setAlignment(Pos.CENTER_LEFT);
        navbar.setPadding(new Insets(10, 20, 10, 20));
        navbar.setStyle(
                "-fx-background-color: " + BG_CARD + "; " +
                        "-fx-border-width: 0 0 1 0; -fx-border-color: " + BORDER_COLOR + ";");

        // Logo / Titre
        Label logo = new Label("⚖");
        logo.setStyle("-fx-font-size: 24px;");

        Label titleLabel = new Label("CONSOLE D'ARBITRAGE");
        titleLabel.setStyle("-fx-text-fill: " + ACCENT_PRIMARY
                + "; -fx-font-size: 18px; -fx-font-weight: bold; -fx-font-family: 'Monospace';");

        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);

        // Pseudo arbitre
        String refPseudo = getRefPseudo();
        Label pseudoLabel = new Label(refPseudo);
        pseudoLabel.setStyle(
                "-fx-text-fill: " + TEXT_PRIMARY + "; -fx-font-size: 13px; -fx-font-weight: bold; " +
                        "-fx-background-color: " + BG_DARK + "; -fx-background-radius: 15; -fx-padding: 4 12; " +
                        "-fx-border-color: " + ACCENT_PRIMARY + "; -fx-border-radius: 15; -fx-border-width: 1;");

        Button dashBtn = navButton("Dashboard", false);
        dashBtn.setOnAction(e -> switchToPage("dashboard"));

        Button playersBtn = navButton("Joueurs", false);
        playersBtn.setOnAction(e -> switchToPage("players"));

        Button chatBtn = navButton("Chat", false);
        chatBtn.setOnAction(e -> {
            String chatName = getRefPseudo();
            ChatView chatView = new ChatView(chatName, "ARBITRE", () -> scene.setRoot(createContent()));
            scene.setRoot(chatView.createContent());
        });

        Region navSpacer = new Region();
        navSpacer.setPrefWidth(15);

        Button logoutBtn = navButton("Déconnexion", false);
        logoutBtn.setStyle(logoutBtn.getStyle().replace(TEXT_SECONDARY, ACCENT_GOLD));

        logoutBtn.setOnAction(e -> onLogout.run());

        Button quitBtn = navButton("Quitter", true);
        quitBtn.setOnAction(e -> handleQuitRequest());

        navbar.getChildren().addAll(
                logo, titleLabel, spacer, pseudoLabel, dashBtn, playersBtn, chatBtn,
                navSpacer, logoutBtn, quitBtn);
        return navbar;
    }

    private Button navButton(String text, boolean isDanger) {
        Button btn = new Button(text);
        String color = isDanger ? ACCENT_WARN : TEXT_SECONDARY;
        btn.setStyle(
                "-fx-text-fill: " + color + "; -fx-font-size: 12px; " +
                        "-fx-background-color: transparent; -fx-cursor: hand; -fx-padding: 6 12;");
        btn.setOnMouseEntered(e -> btn.setStyle(
                "-fx-text-fill: " + (isDanger ? ACCENT_WARN : ACCENT_PRIMARY) + "; -fx-font-size: 12px; " +
                        "-fx-background-color: rgba(255,255,255,0.05); -fx-background-radius: 6; " +
                        "-fx-cursor: hand; -fx-padding: 6 12;"));
        btn.setOnMouseExited(e -> btn.setStyle(
                "-fx-text-fill: " + color + "; -fx-font-size: 12px; " +
                        "-fx-background-color: transparent; -fx-cursor: hand; -fx-padding: 6 12;"));
        return btn;
    }

    // ===================================================================
    // PAGE SWITCHING
    // ===================================================================

    private void switchToPage(String page) {
        VBox content;
        if ("players".equals(page)) {
            content = createPlayersPage();
        } else {
            content = createDashboardPage();
        }
        root.setCenter(wrapInScroll(content));
    }

    private ScrollPane wrapInScroll(VBox content) {
        ScrollPane sp = new ScrollPane(content);
        sp.setFitToWidth(true);
        sp.setStyle("-fx-background: " + BG_DARK + "; -fx-background-color: " + BG_DARK + ";");
        return sp;
    }

    // ===================================================================
    // PAGE : DASHBOARD
    // ===================================================================

    private VBox createDashboardPage() {
        VBox page = new VBox(25);
        page.setAlignment(Pos.TOP_CENTER);
        page.setPadding(new Insets(30, 40, 30, 40));
        page.setStyle("-fx-background-color: " + BG_DARK + ";");

        // Bienvenue
        Label welcome = new Label("Bienvenue, " + getRefPseudo());
        welcome.setStyle("-fx-font-size: 28px; -fx-font-weight: bold; -fx-text-fill: " + TEXT_PRIMARY + ";");

        Label subtitle = new Label("Votre tableau de bord d'arbitrage");
        subtitle.setStyle("-fx-font-size: 14px; -fx-text-fill: " + TEXT_SECONDARY + ";");

        VBox welcomeBox = new VBox(5, welcome, subtitle);
        welcomeBox.setAlignment(Pos.CENTER_LEFT);

        // --- Stats Cards Row ---
        int[] stats = getStats();
        HBox statsRow = new HBox(15);
        statsRow.setAlignment(Pos.CENTER);
        statsRow.getChildren().addAll(
                createStatCard("Joueurs Inscrits", String.valueOf(stats[0]), ACCENT_PRIMARY, "👥"),
                createStatCard("Parties en Cours", String.valueOf(stats[1]), ACCENT_SECONDARY, "🎮"),
                createStatCard("Parties Terminées", String.valueOf(stats[2]), ACCENT_GOLD, "🏆"),
                createStatCard("Arbitres Actifs", String.valueOf(stats[3]), "#ce93d8", "⚖"));

        // --- Charts Section ---
        Label chartsTitle = new Label("Statistiques visuelles");
        chartsTitle.setStyle("-fx-font-size: 20px; -fx-font-weight: bold; -fx-text-fill: " + TEXT_PRIMARY + ";");

        HBox chartsRow = new HBox(20);
        chartsRow.setAlignment(Pos.CENTER);

        // Chart 1: Bar chart — Top 5 joueurs par score
        VBox barChart = createBarChart();

        // Chart 2: Win rate distribution
        VBox winRateChart = createWinRateChart();

        chartsRow.getChildren().addAll(barChart, winRateChart);

        // --- Parties en cours ---
        Label gamesTitle = new Label("Parties en cours");
        gamesTitle.setStyle("-fx-font-size: 20px; -fx-font-weight: bold; -fx-text-fill: " + TEXT_PRIMARY + ";");

        FlowPane gamesGrid = new FlowPane();
        gamesGrid.setHgap(15);
        gamesGrid.setVgap(15);
        gamesGrid.setAlignment(Pos.CENTER);

        List<GameService.GameInfo> activeGames = GameService.getActiveGames();
        if (activeGames.isEmpty()) {
            Label noGames = new Label("Aucune partie en cours.");
            noGames.setStyle("-fx-text-fill: " + TEXT_SECONDARY + ";");
            gamesGrid.getChildren().add(noGames);
        } else {
            for (GameService.GameInfo game : activeGames) {
                gamesGrid.getChildren().add(createGameCard(game));
            }
        }

        // --- Actions rapides ---
        Label actionsTitle = new Label("Actions rapides");
        actionsTitle.setStyle("-fx-font-size: 20px; -fx-font-weight: bold; -fx-text-fill: " + TEXT_PRIMARY + ";");

        HBox actionsRow = new HBox(15);
        actionsRow.setAlignment(Pos.CENTER);
        actionsRow.getChildren().addAll(
                createActionButton("Lancer Combat Robots", ACCENT_SECONDARY),
                createActionButton("Arbitrer une Partie", ACCENT_PRIMARY));

        page.getChildren().addAll(
                welcomeBox, statsRow, chartsTitle, chartsRow, gamesTitle, gamesGrid, actionsTitle, actionsRow);
        return page;
    }

    // ===================================================================
    // VISUAL BAR CHART
    // ===================================================================

    private VBox createBarChart() {
        VBox chart = new VBox(10);
        chart.setAlignment(Pos.TOP_CENTER);
        chart.setPadding(new Insets(20));
        chart.setPrefWidth(400);
        chart.setStyle(
                "-fx-background-color: " + BG_CARD + "; -fx-background-radius: 12; " +
                        "-fx-border-color: " + BORDER_COLOR + "; -fx-border-radius: 12; -fx-border-width: 1;");

        Label title = new Label("Top 5 — Score Total");
        title.setStyle("-fx-font-size: 15px; -fx-font-weight: bold; -fx-text-fill: " + TEXT_PRIMARY + ";");

        VBox barsBox = new VBox(8);
        barsBox.setAlignment(Pos.CENTER_LEFT);

        try {
            Connection conn = DatabaseConnection.getInstance().getConnection();
            Statement stmt = conn.createStatement();
            ResultSet rs = stmt.executeQuery(
                    "SELECT pseudo, score_total FROM joueurs ORDER BY score_total DESC LIMIT 5");

            int maxScore = 1;
            java.util.List<String[]> data = new java.util.ArrayList<>();
            while (rs.next()) {
                String pseudo = rs.getString("pseudo");
                int score = rs.getInt("score_total");
                if (score > maxScore)
                    maxScore = score;
                data.add(new String[] { pseudo, String.valueOf(score) });
            }
            rs.close();
            stmt.close();

            String[] barColors = { ACCENT_PRIMARY, ACCENT_SECONDARY, ACCENT_GOLD, "#ce93d8", ACCENT_WARN };

            for (int i = 0; i < data.size(); i++) {
                String pseudo = data.get(i)[0];
                int score = Integer.parseInt(data.get(i)[1]);
                double ratio = (double) score / maxScore;

                HBox barRow = new HBox(10);
                barRow.setAlignment(Pos.CENTER_LEFT);

                Label nameLabel = new Label(pseudo);
                nameLabel.setPrefWidth(100);
                nameLabel.setStyle("-fx-text-fill: " + TEXT_PRIMARY + "; -fx-font-size: 12px;");

                StackPane barContainer = new StackPane();
                barContainer.setAlignment(Pos.CENTER_LEFT);
                barContainer.setPrefWidth(200);
                barContainer.setPrefHeight(22);
                barContainer.setStyle("-fx-background-color: rgba(255,255,255,0.05); -fx-background-radius: 4;");

                Rectangle bar = new Rectangle(Math.max(ratio * 200, 5), 22);
                bar.setArcWidth(4);
                bar.setArcHeight(4);
                bar.setStyle("-fx-fill: " + barColors[i % barColors.length] + ";");
                StackPane.setAlignment(bar, Pos.CENTER_LEFT);

                barContainer.getChildren().add(bar);

                Label scoreLabel = new Label(String.valueOf(score));
                scoreLabel
                        .setStyle("-fx-text-fill: " + TEXT_SECONDARY + "; -fx-font-size: 12px; -fx-font-weight: bold;");

                barRow.getChildren().addAll(nameLabel, barContainer, scoreLabel);
                barsBox.getChildren().add(barRow);
            }
        } catch (SQLException e) {
            Label err = new Label("Erreur chargement");
            err.setStyle("-fx-text-fill: " + ACCENT_WARN + ";");
            barsBox.getChildren().add(err);
        }

        chart.getChildren().addAll(title, barsBox);
        return chart;
    }

    // ===================================================================
    // WIN RATE CHART
    // ===================================================================

    private VBox createWinRateChart() {
        VBox chart = new VBox(10);
        chart.setAlignment(Pos.TOP_CENTER);
        chart.setPadding(new Insets(20));
        chart.setPrefWidth(400);
        chart.setStyle(
                "-fx-background-color: " + BG_CARD + "; -fx-background-radius: 12; " +
                        "-fx-border-color: " + BORDER_COLOR + "; -fx-border-radius: 12; -fx-border-width: 1;");

        Label title = new Label("Top 5 — Taux de Victoire");
        title.setStyle("-fx-font-size: 15px; -fx-font-weight: bold; -fx-text-fill: " + TEXT_PRIMARY + ";");

        VBox barsBox = new VBox(10);
        barsBox.setAlignment(Pos.CENTER_LEFT);

        try {
            Connection conn = DatabaseConnection.getInstance().getConnection();
            Statement stmt = conn.createStatement();
            ResultSet rs = stmt.executeQuery(
                    "SELECT pseudo, parties_jouees, parties_gagnees, parties_perdues " +
                            "FROM joueurs WHERE parties_jouees > 0 " +
                            "ORDER BY (parties_gagnees / parties_jouees) DESC, parties_gagnees DESC LIMIT 5");

            while (rs.next()) {
                String pseudo = rs.getString("pseudo");
                int played = rs.getInt("parties_jouees");
                int won = rs.getInt("parties_gagnees");
                int lost = rs.getInt("parties_perdues");

                double winRate = played > 0 ? (double) won / played * 100 : 0;

                HBox row = new HBox(10);
                row.setAlignment(Pos.CENTER_LEFT);

                Label nameLabel = new Label(pseudo);
                nameLabel.setPrefWidth(100);
                nameLabel.setStyle("-fx-text-fill: " + TEXT_PRIMARY + "; -fx-font-size: 12px;");

                // Win/Lose stacked bar
                StackPane barContainer = new StackPane();
                barContainer.setAlignment(Pos.CENTER_LEFT);
                barContainer.setPrefWidth(180);
                barContainer.setPrefHeight(18);
                barContainer.setStyle("-fx-background-color: rgba(255,255,255,0.05); -fx-background-radius: 4;");

                double winWidth = played > 0 ? ((double) won / played) * 180 : 0;
                double loseWidth = played > 0 ? ((double) lost / played) * 180 : 0;

                HBox stacked = new HBox(0);
                stacked.setAlignment(Pos.CENTER_LEFT);

                Rectangle winBar = new Rectangle(Math.max(winWidth, 0), 18);
                winBar.setArcWidth(4);
                winBar.setArcHeight(4);
                winBar.setStyle("-fx-fill: " + ACCENT_PRIMARY + ";");

                Rectangle loseBar = new Rectangle(Math.max(loseWidth, 0), 18);
                loseBar.setStyle("-fx-fill: " + ACCENT_WARN + ";");

                stacked.getChildren().addAll(winBar, loseBar);
                barContainer.getChildren().add(stacked);

                Label rateLabel = new Label(String.format("%.0f%%", winRate));
                rateLabel.setPrefWidth(45);
                rateLabel
                        .setStyle("-fx-text-fill: " + ACCENT_PRIMARY + "; -fx-font-size: 12px; -fx-font-weight: bold;");

                Label detailLabel = new Label(won + "W / " + lost + "L");
                detailLabel.setStyle("-fx-text-fill: " + TEXT_SECONDARY + "; -fx-font-size: 11px;");

                row.getChildren().addAll(nameLabel, barContainer, rateLabel, detailLabel);
                barsBox.getChildren().add(row);
            }
            rs.close();
            stmt.close();
        } catch (SQLException e) {
            Label err = new Label("Erreur chargement");
            err.setStyle("-fx-text-fill: " + ACCENT_WARN + ";");
            barsBox.getChildren().add(err);
        }

        // Légende
        HBox legend = new HBox(15);
        legend.setAlignment(Pos.CENTER);
        legend.getChildren().addAll(
                createLegendItem("Victoires", ACCENT_PRIMARY),
                createLegendItem("Défaites", ACCENT_WARN));

        chart.getChildren().addAll(title, barsBox, legend);
        return chart;
    }

    private HBox createLegendItem(String text, String color) {
        HBox item = new HBox(5);
        item.setAlignment(Pos.CENTER);
        Rectangle dot = new Rectangle(10, 10);
        dot.setArcWidth(3);
        dot.setArcHeight(3);
        dot.setStyle("-fx-fill: " + color + ";");
        Label label = new Label(text);
        label.setStyle("-fx-text-fill: " + TEXT_SECONDARY + "; -fx-font-size: 11px;");
        item.getChildren().addAll(dot, label);
        return item;
    }

    // ===================================================================
    // GAME CARDS
    // ===================================================================

    private VBox createGameCard(GameService.GameInfo game) {
        VBox card = new VBox(6);
        card.setAlignment(Pos.CENTER);
        card.setPadding(new Insets(15));
        card.setPrefWidth(260);
        card.setStyle(
                "-fx-background-color: " + BG_CARD + "; -fx-background-radius: 10; " +
                        "-fx-border-color: " + BORDER_COLOR + "; -fx-border-width: 1; -fx-border-radius: 10; " +
                        "-fx-cursor: hand;");

        Label matchLabel = new Label("Match #" + game.id);
        matchLabel.setStyle("-fx-font-size: 15px; -fx-font-weight: bold; -fx-text-fill: " + ACCENT_PRIMARY + ";");

        Label countLabel = new Label(game.getPlayerCount() + " Joueurs");
        countLabel.setStyle(
                "-fx-font-size: 10px; -fx-text-fill: " + BG_DARK + "; -fx-font-weight: bold; " +
                        "-fx-background-color: " + ACCENT_SECONDARY + "; -fx-background-radius: 8; -fx-padding: 2 8;");

        HBox header = new HBox(8, matchLabel, countLabel);
        header.setAlignment(Pos.CENTER);

        VBox playersBox = new VBox(3);
        playersBox.setAlignment(Pos.CENTER);
        playersBox.getChildren().add(scoreRow(game.joueur1Pseudo, game.scoreJoueur1, ACCENT_PRIMARY));
        playersBox.getChildren().add(scoreRow(game.joueur2Pseudo, game.scoreJoueur2, ACCENT_SECONDARY));
        if (game.joueur3Pseudo != null)
            playersBox.getChildren().add(scoreRow(game.joueur3Pseudo, game.scoreJoueur3, ACCENT_GOLD));
        if (game.joueur4Pseudo != null)
            playersBox.getChildren().add(scoreRow(game.joueur4Pseudo, game.scoreJoueur4, "#ce93d8"));

        // Arbitrage
        boolean isManuel = "manuel".equalsIgnoreCase(game.typeArbitrage);
        Label arbLabel = new Label(isManuel ? "Manuel" : "Auto");
        arbLabel.setStyle("-fx-font-size: 10px; -fx-font-weight: bold; -fx-text-fill: " +
                (isManuel ? ACCENT_GOLD : ACCENT_PRIMARY) + ";");

        Label arbDetail = new Label("");
        if (isManuel) {
            if (game.arbitrePseudo != null) {
                arbDetail.setText("Arbitre: " + game.arbitrePseudo);
                arbDetail.setStyle("-fx-font-size: 11px; -fx-text-fill: " + TEXT_SECONDARY + ";");
            } else {
                arbDetail.setText("En attente d'arbitre...");
                arbDetail.setStyle("-fx-font-size: 11px; -fx-text-fill: " + ACCENT_GOLD + "; -fx-font-style: italic;");
            }
        }

        card.getChildren().addAll(header, playersBox, arbLabel, arbDetail);

        card.setOnMouseEntered(e -> card.setStyle(
                "-fx-background-color: " + BG_CARD_HOVER + "; -fx-background-radius: 10; " +
                        "-fx-border-color: " + ACCENT_PRIMARY + "; -fx-border-width: 1; -fx-border-radius: 10; " +
                        "-fx-cursor: hand; -fx-scale-x: 1.02; -fx-scale-y: 1.02;"));
        card.setOnMouseExited(e -> card.setStyle(
                "-fx-background-color: " + BG_CARD + "; -fx-background-radius: 10; " +
                        "-fx-border-color: " + BORDER_COLOR + "; -fx-border-width: 1; -fx-border-radius: 10; " +
                        "-fx-cursor: hand;"));

        return card;
    }

    private HBox scoreRow(String pseudo, int score, String color) {
        HBox row = new HBox(8);
        row.setAlignment(Pos.CENTER);
        Label name = new Label(pseudo);
        name.setStyle("-fx-font-size: 12px; -fx-text-fill: " + TEXT_PRIMARY + ";");
        Label sc = new Label(score + " pts");
        sc.setStyle("-fx-font-size: 12px; -fx-font-weight: bold; -fx-text-fill: " + color + ";");
        row.getChildren().addAll(name, sc);
        return row;
    }

    // ===================================================================
    // PAGE : LISTE DES JOUEURS
    // ===================================================================

    private VBox createPlayersPage() {
        VBox page = new VBox(20);
        page.setAlignment(Pos.TOP_CENTER);
        page.setPadding(new Insets(30, 40, 30, 40));
        page.setStyle("-fx-background-color: " + BG_DARK + ";");

        Label title = new Label("Liste des Joueurs");
        title.setStyle("-fx-font-size: 26px; -fx-font-weight: bold; -fx-text-fill: " + TEXT_PRIMARY + ";");

        // Table container
        VBox tableBox = new VBox(0);
        tableBox.setAlignment(Pos.TOP_CENTER);
        tableBox.setStyle(
                "-fx-background-color: " + BG_CARD + "; -fx-background-radius: 12; " +
                        "-fx-border-color: " + BORDER_COLOR + "; -fx-border-radius: 12; -fx-border-width: 1;");
        tableBox.setMaxWidth(900);

        // Header
        HBox header = createTableRow("#", "PSEUDO", "SCORE", "VICTOIRES", "DÉFAITES", "PARTIES", "WIN RATE",
                "DERNIÈRE CO.", true, 0);
        tableBox.getChildren().add(header);

        try {
            Connection conn = DatabaseConnection.getInstance().getConnection();
            Statement stmt = conn.createStatement();
            ResultSet rs = stmt.executeQuery(
                    "SELECT pseudo, score_total, parties_jouees, parties_gagnees, parties_perdues, last_login " +
                            "FROM joueurs ORDER BY score_total DESC, parties_gagnees DESC");

            int rank = 1;
            while (rs.next()) {
                String pseudo = rs.getString("pseudo");
                int score = rs.getInt("score_total");
                int played = rs.getInt("parties_jouees");
                int won = rs.getInt("parties_gagnees");
                int lost = rs.getInt("parties_perdues");
                Timestamp lastLogin = rs.getTimestamp("last_login");

                String scoreStr = score > 0 ? String.valueOf(score) : "N/A";
                String wonStr = won > 0 ? String.valueOf(won) : "N/A";
                String lostStr = lost > 0 ? String.valueOf(lost) : "N/A";
                String playedStr = played > 0 ? String.valueOf(played) : "N/A";
                String winRate = played > 0 ? String.format("%.0f%%", (double) won / played * 100) : "N/A";
                String lastStr = lastLogin != null ? lastLogin.toString().substring(0, 16) : "N/A";

                HBox row = createTableRow(
                        String.valueOf(rank), pseudo, scoreStr, wonStr, lostStr, playedStr, winRate, lastStr,
                        false, rank);
                tableBox.getChildren().add(row);
                rank++;
            }
            rs.close();
            stmt.close();

        } catch (SQLException e) {
            Label err = new Label("Erreur : " + e.getMessage());
            err.setStyle("-fx-text-fill: " + ACCENT_WARN + ";");
            tableBox.getChildren().add(err);
        }

        Button backBtn = createActionButton("Retour au Dashboard", ACCENT_PRIMARY);
        backBtn.setOnAction(e -> switchToPage("dashboard"));

        page.getChildren().addAll(title, tableBox, backBtn);
        return page;
    }

    private HBox createTableRow(String rank, String pseudo, String score, String wins, String losses,
            String played, String winRate, String lastLogin, boolean isHeader, int rowNum) {
        HBox row = new HBox();
        row.setAlignment(Pos.CENTER);
        row.setPadding(new Insets(10, 15, 10, 15));

        if (isHeader) {
            row.setStyle("-fx-border-width: 0 0 1 0; -fx-border-color: " + BORDER_COLOR + ";");
        } else if (rowNum % 2 == 0) {
            row.setStyle("-fx-background-color: rgba(255,255,255,0.02);");
        }

        String color = isHeader ? ACCENT_PRIMARY : TEXT_PRIMARY;
        String scoreColor = isHeader ? ACCENT_PRIMARY : ACCENT_GOLD;
        String fontSize = isHeader ? "12px" : "13px";
        String weight = isHeader ? "bold" : "normal";

        // Medal for top 3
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

        row.getChildren().addAll(
                tableCell(displayRank, 40, color, fontSize, weight),
                tableCell(pseudo, 130, isHeader ? color : TEXT_PRIMARY, fontSize, "bold"),
                tableCell(score, 80, scoreColor, fontSize, weight),
                tableCell(wins, 80, isHeader ? color : ACCENT_PRIMARY, fontSize, weight),
                tableCell(losses, 80, isHeader ? color : ACCENT_WARN, fontSize, weight),
                tableCell(played, 70, color, fontSize, weight),
                tableCell(winRate, 80, isHeader ? color : ACCENT_SECONDARY, fontSize, "bold"),
                tableCell(lastLogin, 140, isHeader ? color : TEXT_SECONDARY, "11px", weight));

        return row;
    }

    private Label tableCell(String text, double width, String color, String fontSize, String weight) {
        Label cell = new Label(text);
        cell.setPrefWidth(width);
        cell.setAlignment(Pos.CENTER);
        cell.setStyle(
                "-fx-text-fill: " + color + "; -fx-font-size: " + fontSize + "; -fx-font-weight: " + weight + ";");
        return cell;
    }

    // ===================================================================
    // STAT CARDS
    // ===================================================================

    private VBox createStatCard(String label, String value, String color, String icon) {
        VBox card = new VBox(8);
        card.setAlignment(Pos.CENTER);
        card.setPadding(new Insets(20));
        card.setPrefWidth(190);
        card.setStyle(
                "-fx-background-color: " + BG_CARD + "; -fx-background-radius: 12; " +
                        "-fx-border-color: " + BORDER_COLOR + "; -fx-border-radius: 12; -fx-border-width: 1;");

        Label iconLabel = new Label(icon);
        iconLabel.setStyle("-fx-font-size: 28px;");

        Label valueLabel = new Label(value);
        valueLabel.setStyle("-fx-font-size: 32px; -fx-font-weight: bold; -fx-text-fill: " + color + ";");

        Label labelLbl = new Label(label);
        labelLbl.setStyle("-fx-font-size: 11px; -fx-text-fill: " + TEXT_SECONDARY + "; -fx-text-alignment: center;");
        labelLbl.setWrapText(true);

        card.getChildren().addAll(iconLabel, valueLabel, labelLbl);

        card.setOnMouseEntered(e -> card.setStyle(
                "-fx-background-color: " + BG_CARD_HOVER + "; -fx-background-radius: 12; " +
                        "-fx-border-color: " + color + "; -fx-border-radius: 12; -fx-border-width: 1;"));
        card.setOnMouseExited(e -> card.setStyle(
                "-fx-background-color: " + BG_CARD + "; -fx-background-radius: 12; " +
                        "-fx-border-color: " + BORDER_COLOR + "; -fx-border-radius: 12; -fx-border-width: 1;"));

        return card;
    }

    // ===================================================================
    // ACTION BUTTONS
    // ===================================================================

    private Button createActionButton(String text, String color) {
        Button btn = new Button(text);
        btn.setStyle(
                "-fx-background-color: transparent; -fx-text-fill: " + color + "; " +
                        "-fx-font-size: 14px; -fx-font-weight: bold; " +
                        "-fx-border-color: " + color + "; -fx-border-radius: 8; -fx-border-width: 1; " +
                        "-fx-padding: 12 30; -fx-cursor: hand; -fx-background-radius: 8;");
        btn.setOnMouseEntered(e -> btn.setStyle(
                "-fx-background-color: " + color + "; -fx-text-fill: " + BG_DARK + "; " +
                        "-fx-font-size: 14px; -fx-font-weight: bold; " +
                        "-fx-border-color: " + color + "; -fx-border-radius: 8; -fx-border-width: 1; " +
                        "-fx-padding: 12 30; -fx-cursor: hand; -fx-background-radius: 8;"));
        btn.setOnMouseExited(e -> btn.setStyle(
                "-fx-background-color: transparent; -fx-text-fill: " + color + "; " +
                        "-fx-font-size: 14px; -fx-font-weight: bold; " +
                        "-fx-border-color: " + color + "; -fx-border-radius: 8; -fx-border-width: 1; " +
                        "-fx-padding: 12 30; -fx-cursor: hand; -fx-background-radius: 8;"));
        return btn;
    }

    // ===================================================================
    // HELPERS
    // ===================================================================

    private String getRefPseudo() {
        AuthResult auth = LoginView.getLastAuthResult();
        if (auth != null && auth.getPseudo() != null)
            return auth.getPseudo();
        return "Arbitre";
    }

    private int[] getStats() {
        int[] stats = { 0, 0, 0, 0 };
        try {
            Connection conn = DatabaseConnection.getInstance().getConnection();
            Statement stmt = conn.createStatement();

            ResultSet rs1 = stmt.executeQuery("SELECT COUNT(*) FROM joueurs");
            if (rs1.next())
                stats[0] = rs1.getInt(1);
            rs1.close();

            ResultSet rs2 = stmt.executeQuery("SELECT COUNT(*) FROM parties WHERE statut = 'en_cours'");
            if (rs2.next())
                stats[1] = rs2.getInt(1);
            rs2.close();

            ResultSet rs3 = stmt.executeQuery("SELECT COUNT(*) FROM parties WHERE statut = 'terminee'");
            if (rs3.next())
                stats[2] = rs3.getInt(1);
            rs3.close();

            ResultSet rs4 = stmt.executeQuery("SELECT COUNT(*) FROM arbitres");
            if (rs4.next())
                stats[3] = rs4.getInt(1);
            rs4.close();

            stmt.close();
        } catch (SQLException e) {
            System.err.println("[Arbitre] Erreur stats : " + e.getMessage());
        }
        return stats;
    }

    private void handleQuitRequest() {
        Alert alert = new Alert(Alert.AlertType.CONFIRMATION);
        alert.setTitle("Quitter");
        alert.setHeaderText(null);
        alert.setContentText("Voulez-vous fermer la console d'arbitrage ?");
        Optional<ButtonType> result = alert.showAndWait();
        if (result.isPresent() && result.get() == ButtonType.OK) {
            Platform.exit();
            System.exit(0);
        }
    }
}
