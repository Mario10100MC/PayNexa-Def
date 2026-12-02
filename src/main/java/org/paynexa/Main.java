package org.paynexa;

import javafx.application.Application;
import javafx.stage.Stage;

public class Main extends Application {

    @Override
    public void start(Stage primaryStage) {
        System.out.println("Database location: " + Database.getDatabasePath());

        loginCred.initialize();
        employeeDB.initialize();
        PayrollDB.initialize();
        AttendanceDB.initialize();

        WelcomeScreen welcomeScreen = new WelcomeScreen();
        welcomeScreen.show(primaryStage);
    }

    public static void main(String[] args) {
        launch(args);
    }
}