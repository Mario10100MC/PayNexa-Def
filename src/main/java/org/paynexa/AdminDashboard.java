
package org.paynexa;

import javafx.beans.property.ReadOnlyStringWrapper;
import javafx.collections.FXCollections;
import javafx.geometry.Insets;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.ButtonType;
import javafx.scene.control.ComboBox;
import javafx.scene.control.DatePicker;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.scene.control.Tooltip;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;
import javafx.util.StringConverter;

public class AdminDashboard {

    public void show(Stage primaryStage) {

        /* sidebar logo*/
        Label logo = new Label("PayNexa");
        logo.setStyle(
                "-fx-font-size: 26px;" +
                        "-fx-font-weight: bold;" +
                        "-fx-text-fill: white;"
        );

        // BACK ARROW
        Button backButton = new Button("←");
        backButton.setStyle(
                "-fx-background-color: transparent;" +
                        "-fx-text-fill: white;" +
                        "-fx-font-size: 25px;" +
                        "-fx-cursor: hand;"
        );

        backButton.setTooltip(
                new Tooltip("Back to Login")
        );

        backButton.setOnAction(event -> {
            Login login = new Login();
            login.show(primaryStage, "Administrator");
        });

        // SIDEBAR NAVIGATION
       Button dashboardBtn = new Button("Dashboard");
       Button employeesBtn = new Button("Employees");
       Button attendanceBtn = new Button("Attendance");
       Button payrollBtn = new Button("Payroll");
       Button reportsBtn = new Button("Reports");
       Button settingsBtn = new Button("Settings");

       // STYLE SIDEBAR BUTTONS
Button[] sidebarButtons = {
        dashboardBtn,
        employeesBtn,
        attendanceBtn,
        payrollBtn,
        reportsBtn,
        settingsBtn
};

for (Button button : sidebarButtons) {
    button.setPrefWidth(170);
    button.setStyle(
            "-fx-background-color: transparent;" +
            "-fx-text-fill: white;" +
            "-fx-font-size: 15px;" +
            "-fx-alignment: CENTER_LEFT;" +
            "-fx-cursor: hand;"
    );
}

        VBox sidebar = new VBox(
                25,
                logo,
                backButton,
                dashboardBtn,
                employeesBtn,
                attendanceBtn,
                payrollBtn,
                reportsBtn,
                settingsBtn
        );

        sidebar.setPadding(new Insets(30));
        sidebar.setPrefWidth(230);
        sidebar.setStyle("-fx-background-color: #243B64;");
        payrollBtn.setVisible(true);
        payrollBtn.setManaged(true);

        // HEADER
        Label heading = new Label("Administrator Dashboard");
        heading.setStyle(
                "-fx-font-size: 26px;" +
                        "-fx-font-weight: bold;" +
                        "-fx-text-fill: #243B64;"
        );

        Label greeting = new Label("Welcome, Administrator!");

        VBox header = new VBox(8, heading, greeting);

        // DASHBOARD CARDS
        VBox employeesCard = createCard(
                "Total Employees", "0"
        );

        VBox payrollCard = createCard(
                "Total Payroll", "₱0.00"
        );

        VBox pendingCard = createCard(
                "Pending Payroll", "0"
        );

        HBox cards = new HBox(
                20,
                employeesCard,
                payrollCard,
                pendingCard
        );

        // MAIN CONTENT
        VBox content = new VBox(30, header, cards);
        content.setPadding(new Insets(35));
        content.setStyle("-fx-background-color: #F5F7FB;");

        BorderPane root = new BorderPane();
        root.setLeft(sidebar);
        root.setCenter(content);

        attendanceBtn.setOnAction(event -> {
        root.setCenter(createAttendancePage(() -> root.setCenter(content)));
        });

        payrollBtn.setOnAction(event -> {
        root.setCenter(createPayrollPage(() -> root.setCenter(content)));
        });

        // WINDOW
        Scene scene = new Scene(root, 1100, 700);

        primaryStage.setTitle(
                "PayNexa - Administrator Dashboard"
        );

        primaryStage.setScene(scene);
        primaryStage.show();
    }

    // ADMIN ATTENDANCE MANAGEMENT PAGE
    
    private VBox createCard(String title, String value) {

        Label titleLabel = new Label(title);
        Label valueLabel = new Label(value);

        titleLabel.setStyle("-fx-text-fill: #64748b;");

        valueLabel.setStyle(
                "-fx-font-size: 26px;" +
                "-fx-font-weight: bold;" +
                "-fx-text-fill: #243B64;"
        );

        VBox card = new VBox(15, titleLabel, valueLabel);

        card.setPadding(new Insets(25));
        card.setPrefSize(230, 130);

        card.setStyle(
                "-fx-background-color: white;" +
                "-fx-background-radius: 12px;"
        );

        return card;
    }

    // DASHBOARD CARD
    private VBox createAttendancePage(Runnable backAction) {

        VBox page = new VBox(20);
        page.setPadding(new Insets(35));
        page.setStyle("-fx-background-color: #F5F7FB;");

        Label heading = new Label("Attendance Management");
        heading.setStyle(
                "-fx-font-size: 26px;" +
                "-fx-font-weight: bold;" +
                "-fx-text-fill: #243B64;"
        );

        Label subtitle = new Label(
                "View and manage employee attendance records."
        );

        Button backButton = new Button("← Back to Dashboard");
        backButton.setOnAction(e -> backAction.run());

        TableView<AttendanceDB.AttendanceRecord> table =
                new TableView<>();

        TableColumn<AttendanceDB.AttendanceRecord, String> idColumn =
                new TableColumn<>("Employee ID");

        idColumn.setCellValueFactory(data ->
                new ReadOnlyStringWrapper(data.getValue().employeeId()));

        TableColumn<AttendanceDB.AttendanceRecord, String> nameColumn =
                new TableColumn<>("Employee Name");

        nameColumn.setCellValueFactory(data ->
                new ReadOnlyStringWrapper(data.getValue().employeeName()));

        TableColumn<AttendanceDB.AttendanceRecord, String> dateColumn =
                new TableColumn<>("Date");

        dateColumn.setCellValueFactory(data ->
                new ReadOnlyStringWrapper(data.getValue().date()));

        TableColumn<AttendanceDB.AttendanceRecord, String> timeInColumn =
                new TableColumn<>("Time In");

        timeInColumn.setCellValueFactory(data ->
                new ReadOnlyStringWrapper(
                        data.getValue().timeIn() == null
                                ? "-"
                                : data.getValue().timeIn()
                ));

        TableColumn<AttendanceDB.AttendanceRecord, String> timeOutColumn =
                new TableColumn<>("Time Out");

        timeOutColumn.setCellValueFactory(data ->
                new ReadOnlyStringWrapper(
                        data.getValue().timeOut() == null
                                ? "-"
                                : data.getValue().timeOut()
                ));

        TableColumn<AttendanceDB.AttendanceRecord, String> statusColumn =
                new TableColumn<>("Status");

        statusColumn.setCellValueFactory(data ->
                new ReadOnlyStringWrapper(data.getValue().status()));

        table.getColumns().addAll(
                idColumn,
                nameColumn,
                dateColumn,
                timeInColumn,
                timeOutColumn,
                statusColumn
        );

        table.setColumnResizePolicy(
                TableView.CONSTRAINED_RESIZE_POLICY_FLEX_LAST_COLUMN
        );

        table.setPrefHeight(450);

        Button refreshButton = new Button("Refresh Records");

        refreshButton.setOnAction(e ->
                table.getItems().setAll(AttendanceDB.getAllAttendance())
        );

        VBox tableCard = new VBox(15,
                new Label("Employee Attendance Records"),
                table,
                refreshButton
        );

        tableCard.setPadding(new Insets(25));
        tableCard.setStyle(
                "-fx-background-color: white;" +
                "-fx-background-radius: 12px;"
        );

        table.getItems().setAll(AttendanceDB.getAllAttendance());

        page.getChildren().addAll(
                backButton,
                heading,
                subtitle,
                tableCard
        );

        return page;
    }

private VBox createPayrollPage(Runnable backAction) {

    VBox page = new VBox(20);
    page.setPadding(new Insets(35));
    page.setStyle("-fx-background-color: #F5F7FB;");

    Label heading = new Label("Payroll Management");
    heading.setStyle(
            "-fx-font-size: 26px;" +
            "-fx-font-weight: bold;" +
            "-fx-text-fill: #243B64;"
    );

    Label subtitle = new Label(
            "Generate and manage employee payroll records."
    );

    Button backButton = new Button("← Back to Dashboard");
    backButton.setOnAction(e -> backAction.run());

    // EMPLOYEE SELECTION
    ComboBox<employeeDB.EmployeeRecord> employeeBox =
            new ComboBox<>();

    employeeBox.setItems(
            FXCollections.observableArrayList(
                    employeeDB.getAllEmployees()
            )
    );

    employeeBox.setPromptText("Select Employee");
    employeeBox.setPrefWidth(300);

    employeeBox.setConverter(new StringConverter<>() {
        @Override
        public String toString(employeeDB.EmployeeRecord employee) {
            if (employee == null) return "";
            return employee.fullName() + " (" + employee.employeeId() + ")";
        }

        @Override
        public employeeDB.EmployeeRecord fromString(String value) {
            return null;
        }
    });

    // PAY PERIOD
    DatePicker startDate = new DatePicker();
    startDate.setPromptText("Start Date");

    DatePicker endDate = new DatePicker();
    endDate.setPromptText("End Date");

    // SALARY INPUTS
    TextField basicSalary = new TextField();
    basicSalary.setPromptText("Basic Salary");

    TextField allowances = new TextField();
    allowances.setPromptText("Allowances (optional)");

    TextField deductions = new TextField();
    deductions.setPromptText("Deductions (optional)");

    Label preview = new Label(
            "Gross Pay: ₱0.00     Net Pay: ₱0.00"
    );

    preview.setStyle(
            "-fx-font-size: 15px;" +
            "-fx-font-weight: bold;" +
            "-fx-text-fill: #243B64;"
    );

    basicSalary.textProperty().addListener((obs, oldValue, newValue) ->
            updatePayrollPreview(basicSalary, allowances, deductions, preview)
    );

    allowances.textProperty().addListener((obs, oldValue, newValue) ->
            updatePayrollPreview(basicSalary, allowances, deductions, preview)
    );

    deductions.textProperty().addListener((obs, oldValue, newValue) ->
            updatePayrollPreview(basicSalary, allowances, deductions, preview)
    );

    // PAYROLL TABLE
    TableView<PayrollDB.PayrollRecord> table =
            new TableView<>();

    TableColumn<PayrollDB.PayrollRecord, String> employeeColumn =
            new TableColumn<>("Employee");

    employeeColumn.setCellValueFactory(data ->
            new ReadOnlyStringWrapper(data.getValue().employeeName()));

    TableColumn<PayrollDB.PayrollRecord, String> idColumn =
            new TableColumn<>("Employee ID");

    idColumn.setCellValueFactory(data ->
            new ReadOnlyStringWrapper(data.getValue().employeeId()));

    TableColumn<PayrollDB.PayrollRecord, String> periodColumn =
            new TableColumn<>("Pay Period");

    periodColumn.setCellValueFactory(data ->
            new ReadOnlyStringWrapper(
                    data.getValue().payPeriodStart()
                    + " to " +
                    data.getValue().payPeriodEnd()
            ));

    TableColumn<PayrollDB.PayrollRecord, String> basicColumn =
            new TableColumn<>("Basic Salary");

    basicColumn.setCellValueFactory(data ->
            new ReadOnlyStringWrapper(
                    money(data.getValue().basicSalary())
            ));

    TableColumn<PayrollDB.PayrollRecord, String> allowanceColumn =
            new TableColumn<>("Allowances");

    allowanceColumn.setCellValueFactory(data ->
            new ReadOnlyStringWrapper(
                    money(data.getValue().allowances())
            ));

    TableColumn<PayrollDB.PayrollRecord, String> deductionColumn =
            new TableColumn<>("Deductions");

    deductionColumn.setCellValueFactory(data ->
            new ReadOnlyStringWrapper(
                    money(data.getValue().deductions())
            ));

    TableColumn<PayrollDB.PayrollRecord, String> grossColumn =
            new TableColumn<>("Gross Pay");

    grossColumn.setCellValueFactory(data ->
            new ReadOnlyStringWrapper(
                    money(data.getValue().grossPay())
            ));

    TableColumn<PayrollDB.PayrollRecord, String> netColumn =
            new TableColumn<>("Net Pay");

    netColumn.setCellValueFactory(data ->
            new ReadOnlyStringWrapper(
                    money(data.getValue().netPay())
            ));

    table.getColumns().addAll(
            employeeColumn,
            idColumn,
            periodColumn,
            basicColumn,
            allowanceColumn,
            deductionColumn,
            grossColumn,
            netColumn
    );

    table.setColumnResizePolicy(
            TableView.CONSTRAINED_RESIZE_POLICY_FLEX_LAST_COLUMN
    );

    table.setPrefHeight(350);

    // REFRESH TABLE
    Button refreshButton = new Button("Refresh Records");

    refreshButton.setOnAction(e ->
            table.getItems().setAll(PayrollDB.getAllPayroll())
    );

    // SAVE PAYROLL
    Button saveButton = new Button("Generate Payroll");

    saveButton.setStyle(
            "-fx-background-color: #243B64;" +
            "-fx-text-fill: white;" +
            "-fx-font-weight: bold;" +
            "-fx-padding: 10 20 10 20;"
    );

    saveButton.setOnAction(e -> {

        employeeDB.EmployeeRecord employee =
                employeeBox.getValue();

        if (employee == null ||
                startDate.getValue() == null ||
                endDate.getValue() == null ||
                basicSalary.getText().isBlank()) {

            new Alert(
                    Alert.AlertType.WARNING,
                    "Please select an employee, enter the pay period, and provide a basic salary."
            ).showAndWait();

            return;
        }

        if (endDate.getValue().isBefore(startDate.getValue())) {
            new Alert(
                    Alert.AlertType.WARNING,
                    "The end date cannot be earlier than the start date."
            ).showAndWait();

            return;
        }

        try {

            double basic = Double.parseDouble(basicSalary.getText().trim());

            double allowance = allowances.getText().isBlank()
                    ? 0
                    : Double.parseDouble(allowances.getText().trim());

            double deduction = deductions.getText().isBlank()
                    ? 0
                    : Double.parseDouble(deductions.getText().trim());

            if (!Double.isFinite(basic) ||
                    !Double.isFinite(allowance) ||
                    !Double.isFinite(deduction) ||
                    basic < 0 || allowance < 0 || deduction < 0) {

                throw new NumberFormatException();
            }

            boolean saved = PayrollDB.addPayroll(
                    employee.employeeId(),
                    startDate.getValue().toString(),
                    endDate.getValue().toString(),
                    basic,
                    allowance,
                    deduction
            );

            if (saved) {

                new Alert(
                        Alert.AlertType.INFORMATION,
                        "Payroll successfully generated!"
                ).showAndWait();

                table.getItems().setAll(PayrollDB.getAllPayroll());

                basicSalary.clear();
                allowances.clear();
                deductions.clear();
                startDate.setValue(null);
                endDate.setValue(null);

                updatePayrollPreview(
                        basicSalary, allowances, deductions, preview
                );

            } else {

                new Alert(
                        Alert.AlertType.WARNING,
                        "Unable to save payroll. Check that the net pay is not negative and that this employee does not already have payroll for the same period."
                ).showAndWait();
            }

        } catch (NumberFormatException ex) {

            new Alert(
                    Alert.AlertType.ERROR,
                    "Please enter valid numeric amounts."
            ).showAndWait();
        }
    });

    // DELETE PAYROLL
    Button deleteButton = new Button("Delete Selected Payroll");

    deleteButton.setOnAction(e -> {

        PayrollDB.PayrollRecord selected =
                table.getSelectionModel().getSelectedItem();

        if (selected == null) {
            new Alert(
                    Alert.AlertType.WARNING,
                    "Please select a payroll record first."
            ).showAndWait();

            return;
        }

        Alert confirm = new Alert(Alert.AlertType.CONFIRMATION);
        confirm.setTitle("Delete Payroll");
        confirm.setHeaderText("Delete this payroll record?");
        confirm.setContentText(
                "Employee: " + selected.employeeName()
        );

        if (confirm.showAndWait().orElse(ButtonType.CANCEL)
                == ButtonType.OK) {

            if (PayrollDB.deletePayroll(selected.id())) {

                table.getItems().setAll(PayrollDB.getAllPayroll());

                new Alert(
                        Alert.AlertType.INFORMATION,
                        "Payroll record deleted."
                ).showAndWait();
            }
        }
    });

    HBox employeeRow = new HBox(12, employeeBox);
    HBox dateRow = new HBox(12, startDate, endDate);
    HBox salaryRow = new HBox(
            12, basicSalary, allowances, deductions
    );

    VBox formCard = new VBox(
            15,
            new Label("Generate Employee Payroll"),
            employeeRow,
            dateRow,
            salaryRow,
            preview,
            saveButton
    );

    formCard.setPadding(new Insets(25));
    formCard.setStyle(
            "-fx-background-color: white;" +
            "-fx-background-radius: 12px;"
    );

    HBox tableButtons = new HBox(10, refreshButton, deleteButton);

    VBox tableCard = new VBox(
            15,
            new Label("Payroll Records"),
            table,
            tableButtons
    );

    tableCard.setPadding(new Insets(25));
    tableCard.setStyle(
            "-fx-background-color: white;" +
            "-fx-background-radius: 12px;"
    );

    table.getItems().setAll(PayrollDB.getAllPayroll());

    page.getChildren().addAll(
            backButton,
            heading,
            subtitle,
            formCard,
            tableCard
    );

    return page;
}

// PAYROLL CALCULATION PREVIEW
private void updatePayrollPreview(
        TextField basic,
        TextField allowance,
        TextField deduction,
        Label preview) {

    try {
        double b = basic.getText().isBlank()
                ? 0 : Double.parseDouble(basic.getText());

        double a = allowance.getText().isBlank()
                ? 0 : Double.parseDouble(allowance.getText());

        double d = deduction.getText().isBlank()
                ? 0 : Double.parseDouble(deduction.getText());

        double gross = b + a;
        double net = gross - d;

        preview.setText(
                "Gross Pay: " + money(gross) +
                "     Net Pay: " + money(net)
        );

    } catch (NumberFormatException ex) {
        preview.setText("Enter valid amounts to calculate payroll.");
    }
}

// CURRENCY FORMAT
private String money(double amount) {
    return String.format("₱%,.2f", amount);
}

}
