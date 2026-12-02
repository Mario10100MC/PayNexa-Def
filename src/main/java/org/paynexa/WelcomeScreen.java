package org.paynexa;

import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Cursor;
import javafx.scene.Group;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Region;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;
import javafx.scene.shape.Circle;
import javafx.stage.Stage;

/**
 * Welcome screen in the same style as the login screen.
 * Needs welcome.css in src/main/resources.
 */
public class WelcomeScreen {

    public void show(Stage primaryStage) {

        // content left
        Label logo = new Label("PayNexa");
        logo.getStyleClass().add("welcome-logo");

        Label tagline = new Label(
                "Simplifying Payroll, Empowering People.".toUpperCase()
        );
        tagline.getStyleClass().add("welcome-eyebrow");

        Label welcome = new Label(
                "Your payroll management starts here."
        );
        welcome.getStyleClass().add("welcome-headline");
        welcome.setWrapText(true);
        welcome.setMaxWidth(520);

        Label description = new Label(
                "Manage employee payroll with ease, accuracy, and confidence."
        );
        description.getStyleClass().add("welcome-description");
        description.setWrapText(true);
        description.setMaxWidth(420);

        HBox dashes = new HBox(8, dash(74), dash(21), dash(21));
        dashes.setAlignment(Pos.CENTER_LEFT);

        Button startButton = new Button("Get Started");
        startButton.getStyleClass().add("welcome-button");
        startButton.setPrefSize(180, 45);
        startButton.setCursor(Cursor.HAND);

        VBox content = new VBox(tagline, welcome, description, dashes, startButton);
        content.setAlignment(Pos.CENTER_LEFT);
        VBox.setMargin(welcome, new Insets(22, 0, 0, 0));
        VBox.setMargin(description, new Insets(24, 0, 0, 0));
        VBox.setMargin(dashes, new Insets(34, 0, 0, 0));
        VBox.setMargin(startButton, new Insets(34, 0, 0, 0));

        Label footer = new Label("SECURE. SIMPLE. RELIABLE");
        footer.getStyleClass().add("welcome-footer");

        BorderPane layout = new BorderPane();
        layout.setPadding(new Insets(40, 56, 32, 56));
        layout.setTop(logo);
        layout.setCenter(content);
        layout.setBottom(footer);
        BorderPane.setAlignment(content, Pos.CENTER_LEFT);

        // ---------------- Decoration (right) ----------------
        Circle ringOuter = new Circle(300);
        ringOuter.setFill(Color.TRANSPARENT);
        ringOuter.setStroke(Color.web("#ffffff", 0.10));
        ringOuter.setStrokeWidth(1.5);

        Circle ringMiddle = new Circle(210);
        ringMiddle.setFill(Color.web("#ffffff", 0.04));
        ringMiddle.setStroke(Color.web("#ffffff", 0.14));
        ringMiddle.setStrokeWidth(1.5);

        Circle ringInner = new Circle(110);
        ringInner.setFill(Color.web("#3b82f6", 0.30));

        Group decoration = new Group(ringOuter, ringMiddle, ringInner);
        decoration.setTranslateX(190);
        decoration.setMouseTransparent(true);

        // ---------------- Root ----------------
        StackPane root = new StackPane(decoration, layout);
        root.getStyleClass().add("welcome-root");
        StackPane.setAlignment(decoration, Pos.CENTER_RIGHT);

        // ---------------- Actions ----------------
        startButton.setOnAction(e -> {
            RoleSelection roleSelection = new RoleSelection();
            roleSelection.show(primaryStage);
        });

        Scene scene = new Scene(root, 1000, 650);
        scene.getStylesheets().add(
                WelcomeScreen.class.getResource("/welcome.css").toExternalForm()
        );

        primaryStage.setTitle("PayNexa");
        primaryStage.setScene(scene);
        primaryStage.show();
    }

    private Region dash(double width) {
        Region r = new Region();
        r.getStyleClass().add("welcome-dash");
        r.setMinSize(width, 2);
        r.setPrefSize(width, 2);
        r.setMaxSize(width, 2);
        return r;
    }
}