
package org.paynexa;

import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.Node;
import javafx.scene.control.Alert;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;
import javafx.stage.Stage;

public class adminController {

    @FXML private TextField fullNameBox;
    @FXML private TextField emailBox;
    @FXML private TextField usernameBox;
    @FXML private PasswordField passBox;
    @FXML private PasswordField confPassBox;

    @FXML
private void initialize() {
    System.out.println("=== ADMIN FXML INITIALIZATION ===");
    System.out.println("fullNameBox: " + (fullNameBox != null));
    System.out.println("emailBox: " + (emailBox != null));
    System.out.println("usernameBox: " + (usernameBox != null));
    System.out.println("passBox: " + (passBox != null));
    System.out.println("confPassBox: " + (confPassBox != null));
}

    @FXML
    private void addInfoDB() {

        System.out.println("ADMIN REGISTER BUTTON CLICKED!");

        // Check if FXML fields were connected properly
        if (fullNameBox == null || emailBox == null ||
            usernameBox == null || passBox == null ||
            confPassBox == null) {

            System.out.println("ERROR: One or more FXML fields are NULL!");
            return;
        }

        String name = fullNameBox.getText().trim();
        String email = emailBox.getText().trim();
        String user = usernameBox.getText().trim();
        String pass = passBox.getText();
        String conf = confPassBox.getText();

        if (name.isEmpty() || email.isEmpty() || user.isEmpty()
                || pass.isEmpty() || conf.isEmpty()) {
            showError("Please complete all fields.");
            return;
        }

        if (pass.length() < 6) {
            showError("Password must be at least 6 characters.");
            return;
        }

        if (!pass.equals(conf)) {
            showError("Passwords do not match.");
            return;
        }

        System.out.println("Attempting to register admin: " + user);

        boolean created = loginCred.registerAdminUser(
                name, email, user, pass
        );

        if (created) {
            System.out.println("ADMIN ACCOUNT CREATED!");

            Alert ok = new Alert(
                    Alert.AlertType.INFORMATION,
                    "Admin account created. You can now log in."
            );
            ok.setHeaderText("Success");
            ok.showAndWait();

            backToMenu(null);

        } else {
            System.out.println("ADMIN REGISTRATION FAILED!");

            showError("Could not register. Username may already be taken.");
        }
    }

    private void showError(String msg) {
        Alert a = new Alert(Alert.AlertType.ERROR, msg);
        a.setHeaderText("Registration failed");
        a.showAndWait();
    }

    @FXML
    private void backToMenu(ActionEvent event) {

        Stage stage;

        if (event != null && event.getSource() != null) {
            stage = (Stage) ((Node) event.getSource())
                    .getScene().getWindow();
        } else {
            stage = (Stage) fullNameBox.getScene().getWindow();
        }

        new Login().show(stage, "Administrator");
    }
}
