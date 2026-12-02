
package org.paynexa;

import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.Node;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;
import javafx.scene.text.Text;
import javafx.stage.Stage;

public class employeeController {

    @FXML private TextField employeeIdBox;
    @FXML private TextField userName;
    @FXML private PasswordField pass;
    @FXML private PasswordField confPass;
    @FXML private Text statLabel;

    @FXML
    private void addInfoDB() {

        String employeeId = employeeIdBox.getText().trim();
        String username = userName.getText().trim();
        String password = pass.getText();
        String confirmPassword = confPass.getText();

        if (employeeId.isEmpty() || username.isEmpty()
                || password.isEmpty() || confirmPassword.isEmpty()) {
            showError("Please complete all fields.");
            return;
        }

        if (password.length() < 6) {
            showError("Password must be at least 6 characters.");
            return;
        }

        if (!password.equals(confirmPassword)) {
            showError("Passwords do not match.");
            return;
        }

        try {
            boolean created = loginCred.registerEmployeeAccount(
                    employeeId,
                    username,
                    password
            );

            if (created) {
                statLabel.setStyle("-fx-fill: #2e7d32;");
                statLabel.setText(
                        "Account created! You can now log in."
                );

                employeeIdBox.clear();
                userName.clear();
                pass.clear();
                confPass.clear();

            } else {
                showError(
                        "Registration failed. Check your Employee ID "
                        + "or use another username."
                );
            }

        } catch (RuntimeException e) {
            e.printStackTrace();
            showError("A database error occurred. Please try again.");
        }
    }

    private void showError(String message) {
        statLabel.setStyle("-fx-fill: #c62828;");
        statLabel.setText(message);
    }

    @FXML
    private void backToMenu(ActionEvent event) {

        Stage primaryStage = (Stage) ((Node) event.getSource())
                .getScene()
                .getWindow();

        Login loginMenu = new Login();
        loginMenu.show(primaryStage, "Employee");
    }
}
