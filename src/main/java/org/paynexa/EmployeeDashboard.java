
package org.paynexa;

import java.time.LocalDate;
import java.util.List;

import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.print.PrinterJob;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.ButtonBar;
import javafx.scene.control.ButtonType;
import javafx.scene.control.Label;
import javafx.scene.control.ScrollPane;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.ColumnConstraints;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;
import javafx.scene.text.Font;
import javafx.stage.Stage;

import java.io.File;
import javafx.stage.FileChooser;

public class EmployeeDashboard {

    private final String BLUE = "#243B64";
    private final String LIGHT_BLUE = "#EAF0F8";
    private final String TEXT = "#243B64";

    private Stage stage;
    private BorderPane root;

    private loginCred.UserRecord loggedInUser;
    private employeeDB.EmployeeRecord employeeRecord;

    public void show(Stage primaryStage, loginCred.UserRecord user) {

    stage = primaryStage;

    // Store the logged-in user
    loggedInUser = user;

    // Retrieve employee information from the database
    employeeRecord = employeeDB.getEmployeeByUsername(user.username());

    root = new BorderPane();
    root.setStyle("-fx-background-color: #F5F7FB;");

    root.setLeft(createSidebar(primaryStage));

    ScrollPane scrollPane = new ScrollPane(createDashboard());
    scrollPane.setFitToWidth(true);
    scrollPane.setHbarPolicy(ScrollPane.ScrollBarPolicy.ALWAYS);
    scrollPane.setVbarPolicy(ScrollPane.ScrollBarPolicy.ALWAYS);

    root.setCenter(scrollPane);

    Scene scene = new Scene(root, 1100, 700);

    stage.setTitle("PayNexa | Employee Dashboard");
    stage.setScene(scene);
    stage.setMinWidth(900);
    stage.setMinHeight(600);
    stage.show();
}

    // SIDEBAR
    private VBox createSidebar(Stage primaryStage) {

        VBox sidebar = new VBox(15);
        sidebar.setPadding(new Insets(30, 18, 25, 18));
        sidebar.setPrefWidth(235);
        sidebar.setStyle("-fx-background-color: white;");

        Button logoutButton = new Button("↪ Log Out");


        logoutButton.setOnAction(event -> {
            Alert confirmation = new Alert(Alert.AlertType.CONFIRMATION);

            confirmation.setTitle("Confirm Log Out");
            confirmation.setHeaderText("Are you sure you want to log out?");
            confirmation.setContentText("You will be returned to the Employee Login screen.");

            ButtonType logoutChoice = new ButtonType(
                    "Log Out", ButtonBar.ButtonData.OK_DONE
            );

            ButtonType cancelChoice = ButtonType.CANCEL;

            confirmation.getButtonTypes().setAll(logoutChoice, cancelChoice);

            confirmation.showAndWait().ifPresent(response -> {
                if (response == logoutChoice) {
                    Login login = new Login();
                    login.show(primaryStage, "Employee");
                }
            });
        });

        Label logo = new Label("PayNexa");
        logo.setFont(Font.font("Arial", 23));
        logo.setTextFill(Color.web(BLUE));
        logo.setStyle("-fx-font-weight: bold;");

        Label menuLabel = new Label("MAIN MENU");
        menuLabel.setStyle(
                "-fx-text-fill: #929BAA;" +
                        "-fx-font-size: 11px;" +
                        "-fx-font-weight: bold;"
        );

        Button dashboardBtn = navButton("⌂", "Dashboard");
        Button profileBtn = navButton("◉", "My Profile");
        profileBtn.setOnAction(e -> showProfilePage());
        Button payrollBtn = navButton("▦", "Payroll Period");
        Button attendanceBtn = navButton("◷", "Attendance Log");
        Button compensationBtn = navButton("₱", "Compensation");
        Button payslipBtn = navButton("▤", "Payslip");

        dashboardBtn.setStyle(selectedButtonStyle());

        dashboardBtn.setOnAction(e -> {
            ScrollPane dashboardScrollPane = new ScrollPane(createDashboard());

            dashboardScrollPane.setFitToWidth(true);
            dashboardScrollPane.setHbarPolicy(ScrollPane.ScrollBarPolicy.NEVER);
            dashboardScrollPane.setVbarPolicy(ScrollPane.ScrollBarPolicy.ALWAYS);

            root.setCenter(dashboardScrollPane);
       });

        payrollBtn.setOnAction(e -> showPayrollPeriodPage());
        attendanceBtn.setOnAction(e -> showAttendancePage());
        compensationBtn.setOnAction(e -> showCompensationPage());
        payslipBtn.setOnAction(e -> showPayslipPage());

        Region spacer = new Region();
        VBox.setVgrow(spacer, Priority.ALWAYS);

        Label accountLabel = new Label("EMPLOYEE ACCOUNT");
        accountLabel.setStyle(
                "-fx-text-fill: #929BAA;" +
                        "-fx-font-size: 11px;" +
                        "-fx-font-weight: bold;"
        );

        Label accountName = new Label(loggedInUser.fullName());
        accountName.setStyle(
                "-fx-font-size: 14px;" +
                        "-fx-font-weight: bold;" +
                        "-fx-text-fill: " + BLUE + ";"
        );

        sidebar.getChildren().addAll(
                logo,
                new Region(),
                menuLabel,
                dashboardBtn,
                profileBtn,
                payrollBtn,
                attendanceBtn,
                compensationBtn,
                payslipBtn,
                spacer,
                accountLabel,
                accountName
        );

        sidebar.getChildren().add(logoutButton);

        return sidebar;
    }

    // NAVIGATION BUTTON
    private Button navButton(String icon, String name) {

        Button button = new Button(icon + "     " + name);

        button.setMaxWidth(Double.MAX_VALUE);
        button.setAlignment(Pos.CENTER_LEFT);
        button.setPadding(new Insets(13, 15, 13, 15));

        button.setStyle(
                "-fx-background-color: transparent;" +
                        "-fx-text-fill: #64748B;" +
                        "-fx-font-size: 13px;" +
                        "-fx-background-radius: 8px;" +
                        "-fx-cursor: hand;"
        );

        button.setOnMouseEntered(e -> {
            if (!button.getText().contains("Dashboard")) {
                button.setStyle(
                        "-fx-background-color: " + LIGHT_BLUE + ";" +
                                "-fx-text-fill: " + BLUE + ";" +
                                "-fx-font-size: 13px;" +
                                "-fx-background-radius: 8px;" +
                                "-fx-cursor: hand;"
                );
            }
        });

        button.setOnMouseExited(e -> {
            button.setStyle(
                    "-fx-background-color: transparent;" +
                            "-fx-text-fill: #64748B;" +
                            "-fx-font-size: 13px;" +
                            "-fx-background-radius: 8px;" +
                            "-fx-cursor: hand;"
            );
        });

        return button;
    }

    // MAIN DASHBOARD
    private VBox createDashboard() {

        VBox content = new VBox(25);
        content.setPadding(new Insets(35, 40, 35, 40));

        Label greeting = new Label("Welcome to PayNexa!");
        greeting.setFont(Font.font("Arial", 27));
        greeting.setStyle("-fx-font-weight: bold; -fx-text-fill: " + BLUE + ";");

        Label subtitle = new Label(
                "Here's an overview of your employee account."
        );
        subtitle.setStyle("-fx-text-fill: #8993A4; -fx-font-size: 14px;");

        VBox heading = new VBox(8, greeting, subtitle);

        
// EMPLOYEE INFORMATION
VBox employeeCard = new VBox(8);

// Get actual employee information
String name = employeeRecord != null
        ? employeeRecord.fullName()
        : loggedInUser.fullName();

String employeeId = employeeRecord != null
        ? employeeRecord.employeeId()
        : "Not assigned";

String department = employeeRecord != null
        ? employeeRecord.department()
        : "Not available";

String position = employeeRecord != null
        ? employeeRecord.position()
        : "Not available";

Label employeeName = new Label(name);
employeeName.setStyle(
        "-fx-font-size: 20px;" +
        "-fx-font-weight: bold;" +
        "-fx-text-fill: white;"
);

Label employeeRole = new Label("Employee ID: " + employeeId);
employeeRole.setStyle(
        "-fx-font-size: 13px;" +
        "-fx-text-fill: #E0E8F5;"
);

Label employeeDetails = new Label(
        "Department: " + department +
        "  |  Position: " + position
);
employeeDetails.setStyle(
        "-fx-font-size: 13px;" +
        "-fx-text-fill: #E0E8F5;"
);

employeeCard.getChildren().addAll(
        employeeName,
        employeeRole,
        employeeDetails
);

employeeCard.setPadding(new Insets(25));
employeeCard.setStyle(
        "-fx-background-color: " + BLUE + ";" +
        "-fx-background-radius: 12px;"
);


        // OVERVIEW CARDS
        // OVERVIEW CARDS - DATABASE DATA
HBox overview = new HBox(15);

String payrollStatus = "Pending";
String attendanceDays = "0 Days";
String latestPayslip = "N/A";
String payslipDescription = "No payslip available";

if (employeeRecord != null) {

    // Get this employee's payroll records
    List<PayrollDB.PayrollRecord> payrollRecords =
            PayrollDB.getEmployeePayroll(employeeRecord.employeeId());

    // Get the latest payroll
    if (!payrollRecords.isEmpty()) {

        PayrollDB.PayrollRecord latestPayroll = payrollRecords.get(0);

        payrollStatus = "Generated";

        latestPayslip = String.format(
                "₱%,.2f",
                latestPayroll.netPay()
        );

        payslipDescription =
                latestPayroll.payPeriodStart() + " to "
                + latestPayroll.payPeriodEnd();
    }

    // Count recorded attendance days
    int days = AttendanceDB.getEmployeeAttendance(
            employeeRecord.employeeId()
    ).size();

    attendanceDays = days + (days == 1 ? " Day" : " Days");
}

overview.getChildren().addAll(
    createCard("Payroll Status", payrollStatus, "Latest payroll record"),
    createCard("Attendance", attendanceDays, "Recorded attendance"),
    createCard("Latest Payslip", latestPayslip, payslipDescription)
);

        // QUICK ACCESS
        Label quickTitle = new Label("Quick Access");
        quickTitle.setFont(Font.font("Arial", 20));
        quickTitle.setStyle(
                "-fx-font-weight: bold;" +
                "-fx-text-fill: " + BLUE + ";"
        );

        GridPane quickAccess = new GridPane();
        quickAccess.setHgap(15);
        quickAccess.setVgap(15);

        Button profile = quickButton("My Profile",
                "Personal information");

        Button payroll = quickButton("Payroll Period",
                "Check payroll schedules");

        Button attendance = quickButton("Attendance Log",
                "View attendance records");

        // DYNAMIC COMPENSATION DESCRIPTION
        String compensationDescription = "View your latest salary package";

        if (employeeRecord != null) {
            List<PayrollDB.PayrollRecord> records =
                    PayrollDB.getEmployeePayroll(employeeRecord.employeeId());

            if (!records.isEmpty()) {
                compensationDescription = "Latest net pay: " +
                        String.format("₱%,.2f", records.get(0).netPay());
            } else {
                compensationDescription = "No compensation record yet";
            }
        }

        Button compensation = quickButton(
                "Compensation",
                compensationDescription
        );

        Button payslip = quickButton("Payslip",
                "View and download payslips");

        profile.setOnAction(e -> showProfilePage());
        payroll.setOnAction(e -> showPayrollPeriodPage());
        attendance.setOnAction(e -> showAttendancePage());
        compensation.setOnAction(e -> showCompensationPage());
        payslip.setOnAction(e -> showPayslipPage());

        quickAccess.add(profile, 0, 0);
        quickAccess.add(payroll, 1, 0);
        quickAccess.add(attendance, 0, 1);
        quickAccess.add(compensation, 1, 1);
        quickAccess.add(payslip, 0, 2);

        ColumnConstraints col1 = new ColumnConstraints();
        col1.setPercentWidth(50);

        ColumnConstraints col2 = new ColumnConstraints();
        col2.setPercentWidth(50);

        quickAccess.getColumnConstraints().addAll(col1, col2);

         content.getChildren().addAll(
                heading,
                employeeCard,
                overview,
                quickTitle,
                quickAccess
        );

        return content;
    }

    // OVERVIEW CARD
    private VBox createCard(String title, String value, String description) {

        Label titleLabel = new Label(title);
        titleLabel.setStyle(
                "-fx-font-size: 12px;" +
                        "-fx-text-fill: #8490A2;"
        );

        Label valueLabel = new Label(value);
        valueLabel.setStyle(
                "-fx-font-size: 21px;" +
                        "-fx-font-weight: bold;" +
                        "-fx-text-fill: " + BLUE + ";"
        );

        Label descriptionLabel = new Label(description);
        descriptionLabel.setStyle(
                "-fx-font-size: 11px;" +
                        "-fx-text-fill: #A0A9B7;"
        );

        VBox card = new VBox(12,
                titleLabel, valueLabel, descriptionLabel);

        card.setPadding(new Insets(18));
        card.setPrefWidth(200);
        card.setMaxWidth(Double.MAX_VALUE);
        card.setStyle(
                "-fx-background-color: white;" +
                        "-fx-background-radius: 10px;" +
                        "-fx-border-color: #E8EDF4;" +
                        "-fx-border-radius: 10px;"
        );

        HBox.setHgrow(card, Priority.ALWAYS);

        return card;
    }

    // QUICK ACCESS BUTTON
    private Button quickButton(String title, String description) {

        Label titleLabel = new Label(title);
        titleLabel.setStyle(
                "-fx-font-size: 14px;" +
                        "-fx-font-weight: bold;" +
                        "-fx-text-fill: " + BLUE + ";"
        );

        Label descriptionLabel = new Label(description);
        descriptionLabel.setStyle(
                "-fx-font-size: 11px;" +
                        "-fx-text-fill: #8993A4;"
        );

        VBox buttonContent = new VBox(8, titleLabel, descriptionLabel);

        Button button = new Button();
        button.setGraphic(buttonContent);
        button.setAlignment(Pos.CENTER_LEFT);
        button.setMaxWidth(Double.MAX_VALUE);
        button.setPrefHeight(85);
        button.setPadding(new Insets(15));

        button.setStyle(
                "-fx-background-color: white;" +
                        "-fx-background-radius: 10px;" +
                        "-fx-border-color: #E8EDF4;" +
                        "-fx-border-radius: 10px;" +
                        "-fx-cursor: hand;"
        );

        GridPane.setHgrow(button, Priority.ALWAYS);

        return button;
    }

    // TEMPORARY PLACEHOLDER PAGES
    private void showPage(String title, String description) {

        VBox page = new VBox(20);
        page.setPadding(new Insets(40));

        Button backButton = new Button("←  Back to Dashboard");
        backButton.setStyle(
                "-fx-background-color: transparent;" +
                        "-fx-text-fill: " + BLUE + ";" +
                        "-fx-font-size: 13px;" +
                        "-fx-cursor: hand;"
        );

        backButton.setOnAction(event -> {
            ScrollPane dashboardScrollPane = new ScrollPane(createDashboard());

            dashboardScrollPane.setFitToWidth(true);
            dashboardScrollPane.setHbarPolicy(ScrollPane.ScrollBarPolicy.NEVER);
            dashboardScrollPane.setVbarPolicy(ScrollPane.ScrollBarPolicy.AS_NEEDED);

            root.setCenter(dashboardScrollPane);
        });

        Label pageTitle = new Label(title);
        pageTitle.setFont(Font.font("Arial", 27));
        pageTitle.setStyle(
                "-fx-font-weight: bold;" +
                        "-fx-text-fill: " + BLUE + ";"
        );

        Label pageDescription = new Label(description);
        pageDescription.setStyle(
                "-fx-font-size: 14px;" +
                        "-fx-text-fill: #8993A4;"
        );

        Label comingSoon = new Label("Interface coming soon.");
        comingSoon.setStyle(
                "-fx-font-size: 14px;" +
                        "-fx-text-fill: #8993A4;"
        );

        VBox placeholder = new VBox(15, pageTitle,
                pageDescription, comingSoon);

        placeholder.setPadding(new Insets(30));
        placeholder.setStyle(
                "-fx-background-color: white;" +
                        "-fx-background-radius: 12px;"
        );

        page.getChildren().addAll(backButton, placeholder);

        ScrollPane scrollPane = new ScrollPane(page);

        scrollPane.setFitToWidth(true);
        scrollPane.setHbarPolicy(ScrollPane.ScrollBarPolicy.ALWAYS);
        scrollPane.setVbarPolicy(ScrollPane.ScrollBarPolicy.ALWAYS);

        root.setCenter(scrollPane);
    }

// ATTENDANCE LOG PAGE
private void showAttendancePage() {

    VBox page = new VBox(20);
    page.setPadding(new Insets(35, 40, 35, 40));

    Label title = new Label("Attendance Log");
    title.setFont(Font.font("Arial", 27));
    title.setStyle(
            "-fx-font-weight: bold;" +
            "-fx-text-fill: " + BLUE + ";"
    );

    Label subtitle = new Label(
            "Record your daily attendance and review your attendance history."
    );
    subtitle.setStyle(
            "-fx-font-size: 14px;" +
            "-fx-text-fill: #8993A4;"
    );

    Button backButton = new Button("← Back to Dashboard");
    backButton.setOnAction(e -> {
        ScrollPane scrollPane = new ScrollPane(createDashboard());
        scrollPane.setFitToWidth(true);
        scrollPane.setHbarPolicy(ScrollPane.ScrollBarPolicy.NEVER);
        scrollPane.setVbarPolicy(ScrollPane.ScrollBarPolicy.AS_NEEDED);
        root.setCenter(scrollPane);
    });

    VBox attendanceCard = new VBox(15);
    attendanceCard.setPadding(new Insets(25));
    attendanceCard.setStyle(
            "-fx-background-color: white;" +
            "-fx-background-radius: 12px;" +
            "-fx-border-color: #E8EDF4;" +
            "-fx-border-radius: 12px;"
    );

    Label todayLabel = new Label("Today's Attendance");
    todayLabel.setStyle(
            "-fx-font-size: 18px;" +
            "-fx-font-weight: bold;" +
            "-fx-text-fill: " + BLUE + ";"
    );

    Label dateLabel = new Label("Date: " + LocalDate.now());

    Label employeeLabel = new Label(
            "Employee ID: " +
            (employeeRecord != null
                    ? employeeRecord.employeeId()
                    : "Not assigned")
    );

    Label statusLabel = new Label();

    Button timeInButton = new Button("Time In");
    Button timeOutButton = new Button("Time Out");

    timeInButton.setStyle(
            "-fx-background-color: #243B64;" +
            "-fx-text-fill: white;" +
            "-fx-font-weight: bold;" +
            "-fx-padding: 10 25;" +
            "-fx-background-radius: 7px;" +
            "-fx-cursor: hand;"
    );

    timeOutButton.setStyle(
            "-fx-background-color: #EAF0F8;" +
            "-fx-text-fill: #243B64;" +
            "-fx-font-weight: bold;" +
            "-fx-padding: 10 25;" +
            "-fx-background-radius: 7px;" +
            "-fx-cursor: hand;"
    );

    HBox actionButtons = new HBox(12, timeInButton, timeOutButton);

    VBox historyCard = new VBox(15);
    historyCard.setPadding(new Insets(25));
    historyCard.setStyle(
            "-fx-background-color: white;" +
            "-fx-background-radius: 12px;" +
            "-fx-border-color: #E8EDF4;" +
            "-fx-border-radius: 12px;"
    );

    Label historyTitle = new Label("Attendance History");
    historyTitle.setStyle(
            "-fx-font-size: 18px;" +
            "-fx-font-weight: bold;" +
            "-fx-text-fill: " + BLUE + ";"
    );

    HBox tableHeader = new HBox(10);
    tableHeader.setPadding(new Insets(12));
    tableHeader.setStyle("-fx-background-color: #EAF0F8;");

    tableHeader.getChildren().addAll(
            attendanceCell("Date", 110),
            attendanceCell("Time In", 90),
            attendanceCell("Time Out", 90),
            attendanceCell("Status", 90)
    );

    VBox recordsList = new VBox(8);

    // Refresh attendance information
    Runnable refreshAttendance = () -> {

        recordsList.getChildren().clear();

        if (employeeRecord == null) {
            statusLabel.setText("Employee record not found.");
            timeInButton.setDisable(true);
            timeOutButton.setDisable(true);
            return;
        }

        var records = AttendanceDB.getEmployeeAttendance(
                employeeRecord.employeeId()
        );

        AttendanceDB.AttendanceRecord todayRecord = null;

        for (AttendanceDB.AttendanceRecord record : records) {

            if (record.date().equals(LocalDate.now().toString())) {
                todayRecord = record;
            }

            HBox row = new HBox(10);
            row.setPadding(new Insets(12));
            row.setStyle(
                    "-fx-background-color: #F8FAFD;" +
                    "-fx-background-radius: 7px;"
            );

            row.getChildren().addAll(
                    attendanceCell(record.date(), 110),
                    attendanceCell(
                            record.timeIn() == null ? "-" : record.timeIn(),
                            90
                    ),
                    attendanceCell(
                            record.timeOut() == null ? "-" : record.timeOut(),
                            90
                    ),
                    attendanceCell(record.status(), 90)
            );

            recordsList.getChildren().add(row);
        }

        if (todayRecord == null) {
            statusLabel.setText("Status: Not yet timed in today.");
            timeInButton.setDisable(false);
            timeOutButton.setDisable(true);

        } else if (todayRecord.timeOut() == null) {
            statusLabel.setText(
                    "Status: Timed in at " + todayRecord.timeIn()
            );
            timeInButton.setDisable(true);
            timeOutButton.setDisable(false);

        } else {
            statusLabel.setText(
                    "Status: Completed. Time out: " + todayRecord.timeOut()
            );
            timeInButton.setDisable(true);
            timeOutButton.setDisable(true);
        }

        if (records.isEmpty()) {
            recordsList.getChildren().add(
                    new Label("No attendance records found.")
            );
        }
    };

    // TIME IN ACTION
    timeInButton.setOnAction(e -> {

        if (employeeRecord == null) {
            return;
        }

        boolean success = AttendanceDB.timeIn(
                employeeRecord.employeeId()
        );

        if (success) {
            new Alert(
                    Alert.AlertType.INFORMATION,
                    "Time In recorded successfully!"
            ).showAndWait();
        } else {
            new Alert(
                    Alert.AlertType.WARNING,
                    "You have already recorded your Time In today."
            ).showAndWait();
        }

        refreshAttendance.run();
    });

    // TIME OUT ACTION
    timeOutButton.setOnAction(e -> {

        if (employeeRecord == null) {
            return;
        }

        boolean success = AttendanceDB.timeOut(
                employeeRecord.employeeId()
        );

        if (success) {
            new Alert(
                    Alert.AlertType.INFORMATION,
                    "Time Out recorded successfully!"
            ).showAndWait();
        } else {
            new Alert(
                    Alert.AlertType.WARNING,
                    "Unable to record Time Out. Please check your attendance."
            ).showAndWait();
        }

        refreshAttendance.run();
    });

    attendanceCard.getChildren().addAll(
            todayLabel,
            dateLabel,
            employeeLabel,
            statusLabel,
            actionButtons
    );

    historyCard.getChildren().addAll(
            historyTitle,
            tableHeader,
            recordsList
    );

    page.getChildren().addAll(
            backButton,
            title,
            subtitle,
            attendanceCard,
            historyCard
    );

    refreshAttendance.run();

    ScrollPane scrollPane = new ScrollPane(page);
    scrollPane.setFitToWidth(true);
    scrollPane.setHbarPolicy(ScrollPane.ScrollBarPolicy.NEVER);
    scrollPane.setVbarPolicy(ScrollPane.ScrollBarPolicy.AS_NEEDED);

    root.setCenter(scrollPane);
}

// ATTENDANCE TABLE CELL
private Label attendanceCell(String value, double width) {

    Label label = new Label(value);
    label.setMinWidth(width);
    label.setPrefWidth(width);
    label.setStyle(
            "-fx-font-size: 12px;" +
            "-fx-text-fill: #243B64;"
    );

    return label;
}


// PAYROLL PERIOD PAGE
private void showPayrollPeriodPage() {

    VBox page = new VBox(20);
    page.setPadding(new Insets(35, 40, 35, 40));

    Label title = new Label("Payroll Period");
    title.setFont(Font.font("Arial", 27));
    title.setStyle(
            "-fx-font-weight: bold;" +
            "-fx-text-fill: " + BLUE + ";"
    );

    Label subtitle = new Label(
            "View your current and previous payroll records."
    );
    subtitle.setStyle(
            "-fx-font-size: 14px;" +
            "-fx-text-fill: #8993A4;"
    );

    Button backButton = new Button("← Back to Dashboard");
    backButton.setOnAction(e -> {
        ScrollPane scrollPane = new ScrollPane(createDashboard());
        scrollPane.setFitToWidth(true);
        scrollPane.setHbarPolicy(ScrollPane.ScrollBarPolicy.NEVER);
        scrollPane.setVbarPolicy(ScrollPane.ScrollBarPolicy.AS_NEEDED);
        root.setCenter(scrollPane);
    });

    VBox recordsCard = new VBox(15);
    recordsCard.setPadding(new Insets(25));
    recordsCard.setStyle(
            "-fx-background-color: white;" +
            "-fx-background-radius: 12px;" +
            "-fx-border-color: #E8EDF4;" +
            "-fx-border-radius: 12px;"
    );

    Label recordsTitle = new Label("My Payroll History");
    recordsTitle.setStyle(
            "-fx-font-size: 18px;" +
            "-fx-font-weight: bold;" +
            "-fx-text-fill: " + BLUE + ";"
    );

    HBox tableHeader = new HBox(10);
    tableHeader.setPadding(new Insets(12));
    tableHeader.setStyle("-fx-background-color: #EAF0F8;");

    tableHeader.getChildren().addAll(
            attendanceCell("Pay Period", 190),
            attendanceCell("Basic Salary", 110),
            attendanceCell("Allowances", 100),
            attendanceCell("Deductions", 100),
            attendanceCell("Gross Pay", 110),
            attendanceCell("Net Pay", 110)
    );

    VBox recordsList = new VBox(8);

    if (employeeRecord == null) {

        recordsList.getChildren().add(
                new Label("Employee information could not be found.")
        );

    } else {

        List<PayrollDB.PayrollRecord> payrollRecords =
                PayrollDB.getEmployeePayroll(employeeRecord.employeeId());

        if (payrollRecords.isEmpty()) {

            Label emptyMessage = new Label(
                    "No payroll records available yet."
            );

            emptyMessage.setStyle(
                    "-fx-text-fill: #8993A4;" +
                    "-fx-font-size: 13px;"
            );

            recordsList.getChildren().add(emptyMessage);

        } else {

            for (PayrollDB.PayrollRecord record : payrollRecords) {

                String payPeriod =
                        record.payPeriodStart() + " to "
                        + record.payPeriodEnd();

                HBox row = new HBox(10);
                row.setPadding(new Insets(12));
                row.setStyle(
                        "-fx-background-color: #F8FAFD;" +
                        "-fx-background-radius: 7px;"
                );

                row.getChildren().addAll(
                        attendanceCell(payPeriod, 190),
                        attendanceCell(
                                String.format("₱%,.2f", record.basicSalary()),
                                110
                        ),
                        attendanceCell(
                                String.format("₱%,.2f", record.allowances()),
                                100
                        ),
                        attendanceCell(
                                String.format("₱%,.2f", record.deductions()),
                                100
                        ),
                        attendanceCell(
                                String.format("₱%,.2f", record.grossPay()),
                                110
                        ),
                        attendanceCell(
                                String.format("₱%,.2f", record.netPay()),
                                110
                        )
                );

                recordsList.getChildren().add(row);
            }
        }
    }

    recordsCard.getChildren().addAll(
            recordsTitle,
            tableHeader,
            recordsList
    );

    page.getChildren().addAll(
            backButton,
            title,
            subtitle,
            recordsCard
    );

    ScrollPane scrollPane = new ScrollPane(page);
    scrollPane.setFitToWidth(true);
    scrollPane.setHbarPolicy(ScrollPane.ScrollBarPolicy.AS_NEEDED);
    scrollPane.setVbarPolicy(ScrollPane.ScrollBarPolicy.AS_NEEDED);

    root.setCenter(scrollPane);
}


    // COMPENSATION PAGE
    private void showCompensationPage() {

        VBox page = new VBox(20);
        page.setPadding(new Insets(35, 40, 35, 40));

        Label title = new Label("Compensation");
        title.setFont(Font.font("Arial", 27));
        title.setStyle(
                "-fx-font-weight: bold;" +
                "-fx-text-fill: " + BLUE + ";"
        );

        Label subtitle = new Label(
                "View your salary, allowances, and deductions."
        );
        subtitle.setStyle(
                "-fx-font-size: 14px;" +
                "-fx-text-fill: #8993A4;"
        );

        Button backButton = new Button("← Back to Dashboard");
        backButton.setOnAction(e -> {
            ScrollPane scrollPane = new ScrollPane(createDashboard());
            scrollPane.setFitToWidth(true);
            scrollPane.setHbarPolicy(ScrollPane.ScrollBarPolicy.NEVER);
            scrollPane.setVbarPolicy(ScrollPane.ScrollBarPolicy.AS_NEEDED);
            root.setCenter(scrollPane);
        });

        VBox compensationCard = new VBox(18);
        compensationCard.setPadding(new Insets(25));
        compensationCard.setStyle(
                "-fx-background-color: white;" +
                "-fx-background-radius: 12px;" +
                "-fx-border-color: #E8EDF4;" +
                "-fx-border-radius: 12px;"
        );

        Label cardTitle = new Label("Salary Breakdown");
        cardTitle.setStyle(
                "-fx-font-size: 18px;" +
                "-fx-font-weight: bold;" +
                "-fx-text-fill: " + BLUE + ";"
        );

        compensationCard.getChildren().add(cardTitle);

        if (employeeRecord == null) {

            compensationCard.getChildren().add(
                    new Label("Employee information could not be found.")
            );

        } else {

            List<PayrollDB.PayrollRecord> records =
                    PayrollDB.getEmployeePayroll(employeeRecord.employeeId());

            if (records.isEmpty()) {

                compensationCard.getChildren().add(
                        new Label("No compensation records available yet.")
                );

            } else {

                PayrollDB.PayrollRecord latest = records.get(0);

                Label period = new Label(
                        "Pay Period: " + latest.payPeriodStart()
                        + " to " + latest.payPeriodEnd()
                );
                period.setStyle(
                        "-fx-font-size: 13px;" +
                        "-fx-text-fill: #8993A4;"
                );

                compensationCard.getChildren().add(period);

                compensationCard.getChildren().addAll(
                        createProfileField(
                                "Basic Salary",
                                String.format("₱%,.2f", latest.basicSalary())
                        ),
                        createProfileField(
                                "Allowances",
                                String.format("₱%,.2f", latest.allowances())
                        ),
                        createProfileField(
                                "Deductions",
                                String.format("₱%,.2f", latest.deductions())
                        ),
                        createProfileField(
                                "Gross Pay",
                                String.format("₱%,.2f", latest.grossPay())
                        ),
                        createProfileField(
                                "Net Pay",
                                String.format("₱%,.2f", latest.netPay())
                        )
                );
            }
        }

        page.getChildren().addAll(
                backButton,
                title,
                subtitle,
                compensationCard
        );

        ScrollPane scrollPane = new ScrollPane(page);
        scrollPane.setFitToWidth(true);
        scrollPane.setHbarPolicy(ScrollPane.ScrollBarPolicy.NEVER);
        scrollPane.setVbarPolicy(ScrollPane.ScrollBarPolicy.AS_NEEDED);

        root.setCenter(scrollPane);
    }


    // PAYSLIP PAGE
    private void showPayslipPage() {

        VBox page = new VBox(20);
        page.setPadding(new Insets(35, 40, 35, 40));

        Label title = new Label("My Payslip");
        title.setFont(Font.font("Arial", 27));
        title.setStyle(
                "-fx-font-weight: bold;" +
                "-fx-text-fill: " + BLUE + ";"
        );

        Label subtitle = new Label(
                "View your latest generated payslip."
        );
        subtitle.setStyle(
                "-fx-font-size: 14px;" +
                "-fx-text-fill: #8993A4;"
        );

        Button backButton = new Button("← Back to Dashboard");
        backButton.setOnAction(e -> {
            ScrollPane scrollPane = new ScrollPane(createDashboard());
            scrollPane.setFitToWidth(true);
            scrollPane.setHbarPolicy(ScrollPane.ScrollBarPolicy.NEVER);
            scrollPane.setVbarPolicy(ScrollPane.ScrollBarPolicy.AS_NEEDED);
            root.setCenter(scrollPane);
        });

        VBox payslipCard = new VBox(18);
        payslipCard.setPadding(new Insets(30));
        payslipCard.setStyle(
                "-fx-background-color: white;" +
                "-fx-background-radius: 12px;" +
                "-fx-border-color: #E8EDF4;" +
                "-fx-border-radius: 12px;"
        );

        Label company = new Label("PAYNEXA");
        company.setFont(Font.font("Arial", 24));
        company.setStyle(
                "-fx-font-weight: bold;" +
                "-fx-text-fill: " + BLUE + ";"
        );

        Label payslipHeading = new Label("EMPLOYEE PAYSLIP");
        payslipHeading.setStyle(
                "-fx-font-size: 15px;" +
                "-fx-font-weight: bold;" +
                "-fx-text-fill: " + BLUE + ";"
        );

        payslipCard.getChildren().addAll(company, payslipHeading);

        if (employeeRecord == null) {

            payslipCard.getChildren().add(
                    new Label("Employee information could not be found.")
            );

        } else {

            List<PayrollDB.PayrollRecord> records =
                    PayrollDB.getEmployeePayroll(employeeRecord.employeeId());

            if (records.isEmpty()) {

                payslipCard.getChildren().add(
                        new Label("No payslip has been generated yet.")
                );

            } else {

                PayrollDB.PayrollRecord record = records.get(0);

                Label employeeInfo = new Label(
                        "Employee Name: " + employeeRecord.fullName() +
                        "\nEmployee ID: " + employeeRecord.employeeId() +
                        "\nDepartment: " + employeeRecord.department() +
                        "\nPosition: " + employeeRecord.position()
                );

                employeeInfo.setStyle(
                        "-fx-font-size: 13px;" +
                        "-fx-text-fill: " + TEXT + ";" +
                        "-fx-line-spacing: 8px;"
                );

                Label period = new Label(
                        "Pay Period: " + record.payPeriodStart() +
                        " to " + record.payPeriodEnd()
                );

                period.setStyle(
                        "-fx-font-size: 13px;" +
                        "-fx-font-weight: bold;" +
                        "-fx-text-fill: " + BLUE + ";"
                );

                payslipCard.getChildren().addAll(
                        employeeInfo,
                        new javafx.scene.control.Separator(),
                        period,
                        createProfileField(
                                "Basic Salary",
                                String.format("₱%,.2f", record.basicSalary())
                        ),
                        createProfileField(
                                "Allowances",
                                String.format("₱%,.2f", record.allowances())
                        ),
                        createProfileField(
                                "Gross Pay",
                                String.format("₱%,.2f", record.grossPay())
                        ),
                        createProfileField(
                                "Deductions",
                                String.format("₱%,.2f", record.deductions())
                        ),
                        new javafx.scene.control.Separator(),
                        createProfileField(
                                "NET PAY",
                                String.format("₱%,.2f", record.netPay())
                        )
                );
            }
        }

        
            Button savePdfButton = new Button("Save as PDF");
            savePdfButton.setStyle(
                    "-fx-background-color: " + BLUE + ";" +
                    "-fx-text-fill: white;" +
                    "-fx-font-size: 13px;" +
                    "-fx-font-weight: bold;" +
                    "-fx-background-radius: 8px;" +
                    "-fx-padding: 12px 20px;" +
                    "-fx-cursor: hand;"
            );

            Button printButton = new Button("Print Payslip");
            printButton.setStyle(
                    "-fx-background-color: " + LIGHT_BLUE + ";" +
                    "-fx-text-fill: " + BLUE + ";" +
                    "-fx-font-size: 13px;" +
                    "-fx-font-weight: bold;" +
                    "-fx-background-radius: 8px;" +
                    "-fx-padding: 12px 20px;" +
                    "-fx-cursor: hand;"
            );

            // Disable buttons if there is no payslip record
            List<PayrollDB.PayrollRecord> checkRecords = (employeeRecord != null)
                    ? PayrollDB.getEmployeePayroll(employeeRecord.employeeId())
                    : List.of();

            if (checkRecords.isEmpty()) {
                    savePdfButton.setDisable(true);
                    printButton.setDisable(true);
            }

            // SAVE AS PDF ACTION (Using OpenPDF via pdfBuild)
            savePdfButton.setOnAction(e -> {
                    if (employeeRecord == null || checkRecords.isEmpty()) return;

                    PayrollDB.PayrollRecord record = checkRecords.get(0);
                    String periodText = record.payPeriodStart() + " to " + record.payPeriodEnd();

                    FileChooser fileChooser = new FileChooser();
                    fileChooser.setTitle("Save Payslip PDF");
                    fileChooser.getExtensionFilters().add(
                            new FileChooser.ExtensionFilter("PDF Files (*.pdf)", "*.pdf")
                    );
                    fileChooser.setInitialFileName(
                            "Payslip_" + employeeRecord.employeeId() + "_" + record.payPeriodEnd() + ".pdf"
                    );

                    File targetFile = fileChooser.showSaveDialog(stage);
                    if (targetFile != null) {
                            try {
                                    String[] earnNames = { "Basic Salary", "Allowances", "Gross Pay" };
                                    double[] earnAmts  = { record.basicSalary(), record.allowances(), record.grossPay() };

                                    String[] dedNames  = { "Total Deductions" };
                                    double[] dedAmts   = { record.deductions() };

                                    pdfBuild.exportPayslip(
                                            targetFile,
                                            employeeRecord.fullName(),
                                            employeeRecord.employeeId(),
                                            employeeRecord.department(),
                                            employeeRecord.position(),
                                            periodText,
                                            earnNames, earnAmts,
                                            dedNames, dedAmts,
                                            record.netPay()
                                    );

                                    Alert success = new Alert(Alert.AlertType.INFORMATION);
                                    success.setTitle("PDF Saved");
                                    success.setHeaderText("Payslip exported successfully!");
                                    success.setContentText("Saved to: " + targetFile.getAbsolutePath());
                                    success.showAndWait();

                            } catch (Exception ex) {
                                    ex.printStackTrace();
                                    Alert error = new Alert(Alert.AlertType.ERROR);
                                    error.setTitle("Export Error");
                                    error.setHeaderText("Failed to generate PDF");
                                    error.setContentText(ex.getMessage());
                                    error.showAndWait();
                            }
                    }
            });


        
printButton.setOnAction(e -> {

    System.out.println("Print button clicked!");

    PrinterJob job = PrinterJob.createPrinterJob();

    if (job == null) {
        System.out.println("No printer available!");

        Alert alert = new Alert(Alert.AlertType.ERROR);
        alert.setTitle("Printing Error");
        alert.setHeaderText("Printer unavailable");
        alert.setContentText("No available printer was found.");
        alert.showAndWait();
        return;
    }

    System.out.println("Printer job created!");

    boolean dialogShown = job.showPrintDialog(stage);

    if (dialogShown) {

        System.out.println("Print dialog accepted!");

        

payslipCard.applyCss();
payslipCard.layout();

double printableWidth =
        job.getJobSettings().getPageLayout().getPrintableWidth();

double printableHeight =
        job.getJobSettings().getPageLayout().getPrintableHeight();

double originalScaleX = payslipCard.getScaleX();
double originalScaleY = payslipCard.getScaleY();
double originalTranslateX = payslipCard.getTranslateX();
double originalTranslateY = payslipCard.getTranslateY();

double cardWidth = payslipCard.getLayoutBounds().getWidth();
double cardHeight = payslipCard.getLayoutBounds().getHeight();

double scale = Math.min(
        printableWidth / cardWidth,
        printableHeight / cardHeight
);

// Scale the payslip
payslipCard.setScaleX(scale);
payslipCard.setScaleY(scale);

// Move the payslip to the printable area's top-left corner
double offsetX = payslipCard.getBoundsInParent().getMinX();
double offsetY = payslipCard.getBoundsInParent().getMinY();

payslipCard.setTranslateX(originalTranslateX - offsetX);
payslipCard.setTranslateY(originalTranslateY - offsetY);

boolean success = job.printPage(payslipCard);

// Restore the original screen appearance
payslipCard.setScaleX(originalScaleX);
payslipCard.setScaleY(originalScaleY);
payslipCard.setTranslateX(originalTranslateX);
payslipCard.setTranslateY(originalTranslateY);


        if (success) {
            job.endJob();
            System.out.println("Payslip sent to printer!");
        } else {
            job.cancelJob();

            Alert alert = new Alert(Alert.AlertType.ERROR);
            alert.setTitle("Printing Error");
            alert.setHeaderText("Unable to print payslip");
            alert.setContentText("Please try again.");
            alert.showAndWait();
        }

    } else {
        job.cancelJob();
        System.out.println("Print dialog cancelled or unavailable.");
    }
});


            HBox actionBar = new HBox(12, savePdfButton, printButton);

            page.getChildren().addAll(
                    backButton,
                    title,
                    subtitle,
                    payslipCard,
                    actionBar
            );


        ScrollPane scrollPane = new ScrollPane(page);
        scrollPane.setFitToWidth(true);
        scrollPane.setHbarPolicy(ScrollPane.ScrollBarPolicy.NEVER);
        scrollPane.setVbarPolicy(ScrollPane.ScrollBarPolicy.AS_NEEDED);

        root.setCenter(scrollPane);
    }


// MY PROFILE PAGE
private void showProfilePage() {

    VBox page = new VBox(20);
    page.setPadding(new Insets(35, 40, 35, 40));

    Label title = new Label("My Profile");
    title.setFont(Font.font("Arial", 27));
    title.setStyle(
            "-fx-font-weight: bold;" +
            "-fx-text-fill: " + BLUE + ";"
    );

    Label subtitle = new Label(
            "View your personal and employment information."
    );
    subtitle.setStyle(
            "-fx-font-size: 14px;" +
            "-fx-text-fill: #8993A4;"
    );

    Button backButton = new Button("← Back to Dashboard");
    backButton.setOnAction(e -> {
        ScrollPane scrollPane = new ScrollPane(createDashboard());
        scrollPane.setFitToWidth(true);
        scrollPane.setHbarPolicy(ScrollPane.ScrollBarPolicy.NEVER);
        scrollPane.setVbarPolicy(ScrollPane.ScrollBarPolicy.AS_NEEDED);
        root.setCenter(scrollPane);
    });

    VBox detailsCard = new VBox(15);
    detailsCard.setPadding(new Insets(25));
    detailsCard.setStyle(
            "-fx-background-color: white;" +
            "-fx-background-radius: 12px;" +
            "-fx-border-color: #E8EDF4;" +
            "-fx-border-radius: 12px;"
    );

    if (employeeRecord == null) {
        Label missing = new Label(
                "Employee information could not be found."
        );
        detailsCard.getChildren().add(missing);
    } else {

        detailsCard.getChildren().addAll(
                createProfileField("Full Name", employeeRecord.fullName()),
                createProfileField("Employee ID", employeeRecord.employeeId()),
                createProfileField("Username", employeeRecord.username()),
                createProfileField("Age", String.valueOf(employeeRecord.age())),
                createProfileField("Date of Birth", employeeRecord.dateOfBirth()),
                createProfileField("Gender", employeeRecord.gender()),
                createProfileField("Contact Number", employeeRecord.contactNumber()),
                createProfileField("Email Address", employeeRecord.emailAddress()),
                createProfileField("Home Address", employeeRecord.homeAddress()),
                createProfileField("Department", employeeRecord.department()),
                createProfileField("Position", employeeRecord.position()),
                createProfileField("Date Hired", employeeRecord.dateHired())
        );
    }

    Label notice = new Label(
            "For corrections or updates to your information, " +
            "please contact your Administrator."
    );
    notice.setWrapText(true);
    notice.setStyle(
            "-fx-font-size: 12px;" +
            "-fx-text-fill: #8993A4;"
    );

    page.getChildren().addAll(
            backButton,
            title,
            subtitle,
            detailsCard,
            notice
    );

    ScrollPane scrollPane = new ScrollPane(page);
    scrollPane.setFitToWidth(true);
    scrollPane.setHbarPolicy(ScrollPane.ScrollBarPolicy.NEVER);
    scrollPane.setVbarPolicy(ScrollPane.ScrollBarPolicy.AS_NEEDED);

    root.setCenter(scrollPane);
}

// PROFILE FIELD
private VBox createProfileField(String fieldName, String fieldValue) {

    Label nameLabel = new Label(fieldName);
    nameLabel.setStyle(
            "-fx-font-size: 12px;" +
            "-fx-text-fill: #8993A4;"
    );

    Label valueLabel = new Label(
            fieldValue == null || fieldValue.isBlank()
                    ? "Not provided"
                    : fieldValue
    );
    valueLabel.setWrapText(true);
    valueLabel.setStyle(
            "-fx-font-size: 14px;" +
            "-fx-font-weight: bold;" +
            "-fx-text-fill: " + BLUE + ";"
    );

    VBox field = new VBox(5, nameLabel, valueLabel);
    return field;
}

    private String selectedButtonStyle() {
        return "-fx-background-color: " + LIGHT_BLUE + ";" +
                "-fx-text-fill: " + BLUE + ";" +
                "-fx-font-size: 13px;" +
                "-fx-background-radius: 8px;" +
                "-fx-font-weight: bold;";
    }
}
