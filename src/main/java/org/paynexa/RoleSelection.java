package org.paynexa;

import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Cursor;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.ContentDisplay;
import javafx.scene.control.Hyperlink;
import javafx.scene.control.Label;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;

/**
 * Role selection in the same style as the login screen:
 * brand panel on the left, role cards on the right.
 * Needs roleselection.css in src/main/resources.
 */
public class RoleSelection {

    public void show(Stage primaryStage) {

        // ---------------- brand panel (left) ----------------
        BorderPane brandPanel = new BorderPane();
        brandPanel.getStyleClass().add("brand-panel");
        brandPanel.setPadding(new Insets(40, 38, 32, 38));

        Label logo = new Label("PayNexa");
        logo.getStyleClass().add("brand-logo");

        Label eyebrow = new Label("SMARTER PAYROLL. SIMPLER WORK");
        eyebrow.getStyleClass().add("brand-eyebrow");

        Label headline = new Label("Precision in every paycheck.");
        headline.getStyleClass().add("brand-headline");
        headline.setWrapText(true);
        headline.setMaxWidth(340);

        Label subhead = new Label("MANAGE YOUR PAYROLL SECURELY AND EFFICIENTLY.");
        subhead.getStyleClass().add("brand-subhead");
        subhead.setWrapText(true);

        HBox dashes = new HBox(8, dash(74), dash(21), dash(21));
        dashes.setAlignment(Pos.CENTER_LEFT);

        VBox brandContent = new VBox(eyebrow, headline, subhead, dashes);
        brandContent.setAlignment(Pos.CENTER_LEFT);
        VBox.setMargin(headline, new Insets(22, 0, 0, 0));
        VBox.setMargin(subhead, new Insets(26, 0, 0, 0));
        VBox.setMargin(dashes, new Insets(36, 0, 0, 0));

        Label brandFooter = new Label("SECURE. SIMPLE. RELIABLE");
        brandFooter.getStyleClass().add("brand-footer");

        brandPanel.setTop(logo);
        brandPanel.setCenter(brandContent);
        brandPanel.setBottom(brandFooter);
        BorderPane.setAlignment(brandContent, Pos.CENTER_LEFT);

        // ---------------- Form panel (right) ----------------
        BorderPane formPanel = new BorderPane();
        formPanel.getStyleClass().add("form-panel");
        formPanel.setPadding(new Insets(32, 52, 24, 52));

        Hyperlink backLink = new Hyperlink("← Back");
        backLink.getStyleClass().addAll("plain-link", "back-link");
        HBox topBar = new HBox(backLink);
        topBar.setAlignment(Pos.CENTER_LEFT);

        Label title = new Label("Choose Your Role");
        title.getStyleClass().add("form-title");

        Label subtitle = new Label("Select your account type to continue.");
        subtitle.getStyleClass().add("form-lead");

        Button adminButton = roleCard(
                "Administrator",
                "Manage employees, payroll and reports."
        );
        Button employeeButton = roleCard(
                "Employee",
                "View your payslips and account details."
        );

        VBox form = new VBox(14, title, subtitle, adminButton, employeeButton);
        form.setMaxWidth(300);
        form.setPrefWidth(300);
        VBox.setMargin(subtitle, new Insets(-6, 0, 14, 0));

        StackPane formCenter = new StackPane(form);
        formCenter.setAlignment(Pos.CENTER);

        Label copyright = new Label("© 2026 PayNexa");
        copyright.getStyleClass().add("footer-text");
        Label needHand = new Label("Need a hand?");
        needHand.getStyleClass().add("footer-text");
        Hyperlink contact = new Hyperlink("Get in touch");
        contact.getStyleClass().addAll("plain-link", "footer-text");
        HBox help = new HBox(4, needHand, contact);
        help.setAlignment(Pos.CENTER_RIGHT);
        Region footerSpacer = new Region();
        HBox.setHgrow(footerSpacer, Priority.ALWAYS);
        HBox footer = new HBox(copyright, footerSpacer, help);
        footer.setAlignment(Pos.CENTER);

        formPanel.setTop(topBar);
        formPanel.setCenter(formCenter);
        formPanel.setBottom(footer);

        // ---------------- Actions (same logic as before) ----------------
        adminButton.setOnAction(e -> {
            Login login = new Login();
            login.show(primaryStage, "Administrator");
        });

        employeeButton.setOnAction(e -> {
            Login login = new Login();
            login.show(primaryStage, "Employee");
        });

        backLink.setOnAction(e -> {
            WelcomeScreen welcomeScreen = new WelcomeScreen();
            welcomeScreen.show(primaryStage);
        });

        // ---------------- Window ----------------
        HBox root = new HBox(brandPanel, formPanel);
        root.getStyleClass().add("root-pane");

        // Brand 43% / Form 57%
        brandPanel.prefWidthProperty().bind(root.widthProperty().multiply(0.43));
        brandPanel.minWidthProperty().bind(root.widthProperty().multiply(0.43));
        brandPanel.maxWidthProperty().bind(root.widthProperty().multiply(0.43));
        HBox.setHgrow(formPanel, Priority.ALWAYS);

        Scene scene = new Scene(root, 1000, 650);
        scene.getStylesheets().add(
                RoleSelection.class.getResource("/roleselection.css").toExternalForm()
        );

        primaryStage.setScene(scene);
        primaryStage.setTitle("PayNexa - Select Role");
        primaryStage.show();
    }

    /** A clickable card: role name + short description + arrow. */
    private Button roleCard(String name, String description) {
        Label nameLabel = new Label(name);
        nameLabel.getStyleClass().add("role-card-title");

        Label descLabel = new Label(description);
        descLabel.getStyleClass().add("role-card-desc");
        descLabel.setWrapText(true);

        VBox text = new VBox(4, nameLabel, descLabel);
        text.setAlignment(Pos.CENTER_LEFT);

        Label arrow = new Label("→");
        arrow.getStyleClass().add("role-card-arrow");

        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);

        HBox graphic = new HBox(text, spacer, arrow);
        graphic.setAlignment(Pos.CENTER_LEFT);

        Button card = new Button();
        card.setGraphic(graphic);
        card.setContentDisplay(ContentDisplay.GRAPHIC_ONLY);
        card.getStyleClass().add("role-card");
        card.setMaxWidth(Double.MAX_VALUE);
        card.setPrefHeight(72);
        card.setAlignment(Pos.CENTER_LEFT);
        card.setCursor(Cursor.HAND);

        // keep the arrow at the right edge of the card
        graphic.prefWidthProperty().bind(card.widthProperty().subtract(40));

        return card;
    }

    private Region dash(double width) {
        Region r = new Region();
        r.getStyleClass().add("brand-dash");
        r.setMinSize(width, 2);
        r.setPrefSize(width, 2);
        r.setMaxSize(width, 2);
        return r;
    }
}