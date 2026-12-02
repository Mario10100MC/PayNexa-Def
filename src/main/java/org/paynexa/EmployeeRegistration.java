
package org.paynexa;

import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;

public class EmployeeRegistration {

    public void show(Stage primaryStage) {

        Label title = new Label("Create Employee Account");
        title.setStyle(
                "-fx-font-size: 28px;" +
                        "-fx-font-weight: bold;" +
                        "-fx-text-fill: #243B64;"
        );

        TextField fullName = new TextField();
        fullName.setPromptText("Full Name");

        TextField email = new TextField();
        email.setPromptText("Email Address");

        TextField username = new TextField();
        username.setPromptText("Username");

        PasswordField password = new PasswordField();
        password.setPromptText("Password");

        PasswordField confirmPassword = new PasswordField();
        confirmPassword.setPromptText("Confirm Password");

        Button createButton = new Button("Create Account");
        createButton.setPrefSize(200, 45);

        Label message = new Label("");

        createButton.setOnAction(event -> {

            String name = fullName.getText().trim();
            String userEmail = email.getText().trim();
            String user = username.getText().trim();
            String pass = password.getText();
            String confirm = confirmPassword.getText();

            if (name.isEmpty() || userEmail.isEmpty()
                    || user.isEmpty() || pass.isEmpty()
                    || confirm.isEmpty()) {

                message.setText("Please complete all fields.");

            } else if (!pass.equals(confirm)) {

                message.setText("Passwords do not match.");

            } else {

                boolean registered = loginCred.registerUser(
                        name, userEmail, user, pass
                );

                if (registered) {

    employeeDB.EmployeeRecord emp = new employeeDB.EmployeeRecord(
            0,
            user,
            name,
            employeeDB.generateNextEmployeeId(),
            25,
            "01/01/1999",
            "Male",
            "09123456789",
            userEmail,
            "123 Main St, Daet",
            "IT Department",
            "Software Developer",
            "01/01/2024"
    );

    boolean employeeCreated = employeeDB.addEmployee(emp);

    if (employeeCreated) {
        message.setText("Account created successfully!");
    } else {
        message.setText("Account created, but employee record failed.");
    }

    } else {

    message.setText("Username already exists.");
}
            }
        });

        Button backButton = new Button("Back to Login");

        backButton.setOnAction(event -> {
            Login login = new Login();
            login.show(primaryStage, "Employee");
        });

        VBox layout = new VBox(
                15,
                title,
                fullName,
                email,
                username,
                password,
                confirmPassword,
                createButton,
                backButton,
                message
        );

        layout.setAlignment(Pos.CENTER);
        layout.setMaxWidth(350);
        layout.setStyle("-fx-background-color: #F5F7FB;");

        Scene scene = new Scene(layout, 1000, 650);

        primaryStage.setTitle("PayNexa - Employee Registration");
        primaryStage.setScene(scene);
        primaryStage.show();
    }
}
