import javafx.animation.*;
import javafx.application.Application;
import javafx.scene.Scene;
import javafx.scene.control.Label;
import javafx.scene.control.ProgressBar;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.StackPane;
import javafx.scene.paint.Color;
import javafx.scene.shape.Rectangle;
import javafx.stage.Stage;
import javafx.util.Duration;

public class LoadingApp extends Application {

    @Override
    public void start(Stage stage) {

        // --- Background Setup ---
        StackPane root = new StackPane();
        try {
            ImageView background = new ImageView(
                    new Image("file:public/Loading.jpg"));
            background.setFitWidth(1000);
            background.setFitHeight(600);
            root.getChildren().add(background);
        } catch (Exception e) {
            System.err.println("Warning: Loading image not found. Using fallback.");
            Rectangle placeholder = new Rectangle(1000, 600, Color.DARKSLATEBLUE);
            root.getChildren().add(placeholder);
            Label errorLabel = new Label("Image loading.jpg introuvable");
            errorLabel.setTextFill(Color.WHITE);
            root.getChildren().add(errorLabel);
        }

        // --- Progress Bar Setup ---
        ProgressBar bar = new ProgressBar(0);
        bar.getStyleClass().add("loading-bar");
        bar.setMaxWidth(300);

        StackPane.setAlignment(bar, javafx.geometry.Pos.BOTTOM_CENTER);
        StackPane.setMargin(bar, new javafx.geometry.Insets(0, 0, 40, 0));
        root.getChildren().add(bar);

        // --- Scene Setup ---
        Scene scene = new Scene(root, 1000, 600);
        try {
            scene.getStylesheets().add("file:styles/main.css");
        } catch (Exception e) {
            System.err.println("Warning: CSS not found.");
        }

        stage.setTitle("Carcassonne");
        stage.setScene(scene);
        stage.show();

        // --- Animation & Transition Setup ---
        Timeline loading = new Timeline(
                new KeyFrame(Duration.seconds(3),
                        new KeyValue(bar.progressProperty(), 1)));

        loading.setOnFinished(e -> {
            FadeTransition fade = new FadeTransition(Duration.seconds(0.6), root);
            fade.setToValue(0);
            fade.setOnFinished(ev -> {
                // Switch to Role Selection screen
                RoleSelectionApp roleApp = new RoleSelectionApp();
                scene.setRoot(roleApp.createContent());

                // Fade back in
                FadeTransition fadeIn = new FadeTransition(Duration.seconds(0.6), scene.getRoot());
                fadeIn.setFromValue(0);
                fadeIn.setToValue(1);
                fadeIn.play();
            });
            fade.play();
        });

        loading.play();
    }

    public static void main(String[] args) {
        launch(args);
    }
}
