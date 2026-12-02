package org.paynexa;

import java.io.IOException;

import javafx.fxml.FXMLLoader;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Cursor;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.CheckBox;
import javafx.scene.control.Hyperlink;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.scene.text.Text;
import javafx.scene.text.TextAlignment;
import javafx.scene.text.TextFlow;
import javafx.stage.Stage;

/**
 * Login screen: brand panel on the left, form panel on the right.
 * Same entry point and navigation as before: show(Stage, role).
 * Needs login.css in src/main/resources.
 */
public class Login {


   private static java.util.concurrent.atomic.AtomicInteger lockoutCount = new java.util.concurrent.atomic.AtomicInteger(0);
  private static java.util.concurrent.atomic.AtomicLong lockoutStart = new java.util.concurrent.atomic.AtomicLong(0);

  public void show(Stage primaryStage, String role) {

    boolean isAdmin = role.equals("Administrator");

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

    // Top bar: back link (left) + account link (right)
    Hyperlink backButton = new Hyperlink("← Back to Role Selection");
    backButton.getStyleClass().addAll("plain-link", "back-link");

    // Employee: create an account. Administrator: administrator access.
    Label newHere = new Label(isAdmin ? "Need access?" : "New here?");
    newHere.getStyleClass().add("top-text");
    Hyperlink registerLink = new Hyperlink(
        isAdmin ? "Administrator Access" : "Create an account");
    registerLink.getStyleClass().addAll("plain-link", "top-link");
    HBox topRight = new HBox(4, newHere, registerLink);
    topRight.setAlignment(Pos.CENTER_RIGHT);

    Region topSpacer = new Region();
    HBox.setHgrow(topSpacer, Priority.ALWAYS);
    HBox topBar = new HBox(backButton, topSpacer, topRight);
    topBar.setAlignment(Pos.CENTER);

    // Form
    Label roleLabel = new Label(role + " Login");
    roleLabel.getStyleClass().add("role-label");

    Label title = new Label("Welcome back!");
    title.getStyleClass().add("form-title");

    Label lead = new Label("Enter your details to pick up where you left off.");
    lead.getStyleClass().add("form-lead");

    Label emailLabel = new Label("Username");
    emailLabel.getStyleClass().add("field-label");
    TextField usernameField = new TextField();
    usernameField.setPromptText("Enter your username");
    usernameField.getStyleClass().add("input");

    Label passwordLabel = new Label("Password");
    passwordLabel.getStyleClass().add("field-label");

    PasswordField passwordField = new PasswordField();
    passwordField.setPromptText("Enter your password");
    passwordField.getStyleClass().addAll("input", "password-input");

    // Plain text twin of the password field, used by the Show/Hide toggle
    TextField visiblePassword = new TextField();
    visiblePassword.setPromptText("Enter your password");
    visiblePassword.getStyleClass().addAll("input", "password-input");
    visiblePassword.setVisible(false);
    visiblePassword.setManaged(false);
    visiblePassword.textProperty().bindBidirectional(passwordField.textProperty());

    Button showButton = new Button("Show");
    showButton.getStyleClass().add("show-button");
    showButton.setCursor(Cursor.HAND);
    showButton.setFocusTraversable(false);
    showButton.setOnAction(event -> {
      boolean showing = visiblePassword.isVisible();
      visiblePassword.setVisible(!showing);
      visiblePassword.setManaged(!showing);
      passwordField.setVisible(showing);
      passwordField.setManaged(showing);
      showButton.setText(showing ? "Show" : "Hide");
    });

    StackPane passwordBox = new StackPane(passwordField, visiblePassword, showButton);
    StackPane.setAlignment(showButton, Pos.CENTER_RIGHT);
    StackPane.setMargin(showButton, new Insets(0, 11, 0, 0));

    CheckBox rememberCheck = new CheckBox("Remember me");
    rememberCheck.getStyleClass().add("remember");
    Hyperlink forgotLink = new Hyperlink("Forgot password?");
    forgotLink.getStyleClass().addAll("plain-link", "forgot-link");
    Region rowSpacer = new Region();
    HBox.setHgrow(rowSpacer, Priority.ALWAYS);
    HBox optionsRow = new HBox(rememberCheck, rowSpacer, forgotLink);
    optionsRow.setAlignment(Pos.CENTER);

    Button loginButton = new Button("Sign in");
    loginButton.getStyleClass().add("primary-button");
    loginButton.setMaxWidth(Double.MAX_VALUE);
    loginButton.setCursor(Cursor.HAND);

    Label message = new Label("");
    message.getStyleClass().add("message");
    message.setWrapText(true);

    Text t1 = new Text("By continuing, you agree to our ");
    Hyperlink terms = new Hyperlink("Terms of Service");
    Text t2 = new Text("\nand ");
    Hyperlink privacy = new Hyperlink("Privacy Policy");
    Text t3 = new Text(".");
    for (Text t : new Text[] { t1, t2, t3 })
      t.getStyleClass().add("legal-text");
    terms.getStyleClass().addAll("plain-link", "legal-link");
    privacy.getStyleClass().addAll("plain-link", "legal-link");
    TextFlow legal = new TextFlow(t1, terms, t2, privacy, t3);
    legal.setTextAlignment(TextAlignment.CENTER);

    VBox form = new VBox(
        roleLabel, title, lead,
        emailLabel, usernameField,
        passwordLabel, passwordBox,
        optionsRow,
        loginButton,
        message,
        legal);
    form.setMaxWidth(270);
    form.setPrefWidth(270);

    VBox.setMargin(title, new Insets(6, 0, 0, 0));
    VBox.setMargin(lead, new Insets(8, 0, 28, 0));
    VBox.setMargin(usernameField, new Insets(7, 0, 20, 0));
    VBox.setMargin(passwordBox, new Insets(7, 0, 16, 0));
    VBox.setMargin(optionsRow, new Insets(4, 0, 24, 0));
    VBox.setMargin(message, new Insets(10, 0, 0, 0));
    VBox.setMargin(legal, new Insets(16, 0, 0, 0));

    StackPane formCenter = new StackPane(form);
    formCenter.setAlignment(Pos.CENTER);

    // Footer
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

        // LOGIN BUTTON
    
    loginButton.setOnAction(event -> {

    String username = usernameField.getText().trim();
    String password = passwordField.getText();

    if (username.isEmpty() || password.isEmpty()) {
        message.setText("Please fill in all fields.");
        return;
    }

    // Check lockout
    if (lockoutCount.get() >= 5
            && System.currentTimeMillis() - lockoutStart.get() < 30000) {

        int remaining = 30 - (int) (
                (System.currentTimeMillis() - lockoutStart.get()) / 1000
        );

        message.setText("Account locked. Try again in " + remaining + " seconds.");
        return;
    }

    loginCred.UserRecord user = loginCred.loginUser(username, password);
    passwordField.clear();

    if (user == null) {
        message.setText("Invalid username or password.");
        lockoutCount.incrementAndGet();

    } else if (isAdmin && !"ADMIN".equalsIgnoreCase(user.role())) {
        message.setText("This account is not authorized for Administrator access.");

    } else if (!isAdmin && !"EMPLOYEE".equalsIgnoreCase(user.role())) {
        message.setText("Please use the Administrator login.");

    } else {
        lockoutCount.set(0);

        if (isAdmin) {
            AdminDbWUserConfi dashboard = new AdminDbWUserConfi();
            dashboard.start(primaryStage);
        } else {
            EmployeeDashboard dashboard = new EmployeeDashboard();
            dashboard.show(primaryStage, user);
        }

        return;
    }

    // Lockout after 5 failed login attempts
    if (lockoutCount.get() >= 5) {
        lockoutStart.set(System.currentTimeMillis());
        message.setText("Account locked. Try again in 30 seconds.");
    }



      // Check if locked out
      if (lockoutCount.get() >= 5) {
        lockoutStart.set(System.currentTimeMillis());
        message.setText("Account locked. Try again in 30 seconds.");
      }
    });

    // ROLE-SPECIFIC REGISTRATION
    if (isAdmin) {
      registerLink.setOnAction(event -> {
        try {
          var fxmlLocation = getClass().getResource("/adminCreateNew.fxml");

    System.out.println("=== ADMIN FXML RESOURCE ===");
    System.out.println("FXML location: " + fxmlLocation);

    FXMLLoader panlaag = new FXMLLoader(fxmlLocation);
Parent root = panlaag.load();

System.out.println("=== FXML FIELD CHECK ===");
System.out.println("Controller: " + panlaag.getController().getClass().getName());

System.out.println("fullNameBox: " + panlaag.getNamespace().get("fullNameBox"));
System.out.println("emailBox: " + panlaag.getNamespace().get("emailBox"));
System.out.println("usernameBox: " + panlaag.getNamespace().get("usernameBox"));
System.out.println("passBox: " + panlaag.getNamespace().get("passBox"));
System.out.println("confPassBox: " + panlaag.getNamespace().get("confPassBox"));

          primaryStage.setScene(new Scene(root));
          primaryStage.setTitle("PayNexa | Create New Admin Account");
          primaryStage.show();
        } catch (IOException e) {
          e.printStackTrace();
        }
      });
    } else

    {
      registerLink.setOnAction(event -> {
        EmployeeRegistration registration = new EmployeeRegistration();
            try {
              FXMLLoader ikaag = new FXMLLoader(getClass().getResource("/employeeCreateNew.fxml"));
              Parent root = ikaag.load();
              primaryStage.setScene(new Scene(root));
              primaryStage.setTitle("PayNexa | Create New Employee Account");
              primaryStage.show();
            } catch (IOException e) {
              e.printStackTrace();
            }
          });
    }

    // BACK BUTTON
    backButton.setOnAction(event -> {
      RoleSelection roleSelection = new RoleSelection();
      roleSelection.show(primaryStage);
    });

    // ---------------- Window ----------------
    HBox root = new HBox(brandPanel, formPanel);
    root.getStyleClass().add("root-pane");

    // Brand 43% / Form 57%
    brandPanel.prefWidthProperty().bind(root.widthProperty().multiply(0.43));
    brandPanel.minWidthProperty().bind(root.widthProperty().multiply(0.43));
    brandPanel.maxWidthProperty().bind(root.widthProperty().multiply(0.43));
    HBox.setHgrow(formPanel, Priority.ALWAYS);

    Scene scene = new Scene(root, 1000,
        650);
    scene.getStylesheets().add(Login.class.getResource("/login.css").toExternalForm());

    primaryStage.setTitle("PayNexa - Login");
    primaryStage.setScene(scene);
    primaryStage.show();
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
