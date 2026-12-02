package org.paynexa;

import javafx.application.Application;
import javafx.application.Platform;
import javafx.collections.FXCollections;
import javafx.collections.ListChangeListener;
import javafx.collections.ObservableList;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Cursor;
import javafx.scene.Group;
import javafx.scene.Node;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.scene.paint.Color;
import javafx.scene.shape.Circle;
import javafx.scene.shape.SVGPath;
import javafx.scene.shape.StrokeLineCap;
import javafx.scene.shape.StrokeLineJoin;
import javafx.stage.Stage;
import javafx.stage.Window;
import javafx.util.StringConverter;

import java.io.IOException;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.Period;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.*;
import java.util.function.Consumer;
import java.util.stream.Collectors;
import java.sql.*;

public class AdminDbWUserConfi extends Application {
    private final UserRepository repo = new UserRepository();

    private Stage stage;
    private HBox dashboardNav;
    private HBox userConfigNav;
    private HBox attendanceNav;
    private HBox activeNav;
    private HBox payrollNav;

    private BorderPane mainArea;
    private DashboardView dashboardView;
    private UserConfigView userConfigView;
    private AttendanceView attendanceView;
    private PayrollView payrollView;
    private static String username;

    public void start(Stage stage) {
        this.stage = stage;

    employeeDB.initialize();
    PayrollDB.initialize();
    AttendanceDB.initialize();

    dashboardView = new DashboardView(repo);
    userConfigView = new UserConfigView(repo);
    attendanceView = new AttendanceView();
    payrollView = new PayrollView();

        BorderPane root = new BorderPane();
        root.setStyle("-fx-background-color: " + Theme.BG + ";" + Theme.FONT);
        root.setLeft(buildSidebar());
        root.setCenter(buildMain());

        showDashboard();

        stage.setTitle("PayNexa · Administrator Dashboard");
        stage.setMinWidth(980);
        stage.setMinHeight(640);
        stage.setScene(new Scene(root, 1100, 720));
        stage.show();
    }

    private void showDashboard() {
        setActive(dashboardNav);
        mainArea.setCenter(dashboardView);
    }

    private void showUserConfig() {
        setActive(userConfigNav);
        userConfigView.showMain();
        mainArea.setCenter(userConfigView);
    }

    private void showAttendance() {
    setActive(attendanceNav);
    mainArea.setCenter(attendanceView);
    }

    private void showPayroll() {
    setActive(payrollNav);
    payrollView.refresh();
    mainArea.setCenter(payrollView);
    }

    private void setActive(HBox item) {
    activeNav = item;

    styleNav(dashboardNav, dashboardNav == activeNav, false);
    styleNav(userConfigNav, userConfigNav == activeNav, false);
    styleNav(attendanceNav, attendanceNav == activeNav, false);
    styleNav(payrollNav, payrollNav == activeNav, false);
}

    private void styleNav(HBox item, boolean active, boolean hover) {
        String bg = active ? Theme.ACTIVE : (hover ? "rgba(255,255,255,0.07)" : "transparent");
        item.setStyle("-fx-background-color: " + bg + "; -fx-background-radius: 6;");
        ((Label) item.getChildren().get(1)).setStyle(Theme.FONT + "-fx-font-size: 14px;"
                + "-fx-text-fill: " + (active ? "white" : Theme.SIDEBAR_TEXT) + ";"
                + (active ? "-fx-font-weight: bold;" : ""));
    }

    private void logout() {
        if (UserDialogs.confirm(stage, "Log out", "Do you want to log out of PayNexa?", "Log out")) {
            Login login = new Login();
            login.show(stage, "Administrator");
        }
    }

    private VBox buildSidebar() {
        VBox brandBox = new VBox(8,
                Theme.label("PayNexa", 28, "white", true),
                Theme.label("ADMIN WORKSPACE", 10, Theme.SIDEBAR_TEXT, false));
        brandBox.setPadding(new Insets(0, 0, 18, 8));

        Color ic = Color.web("#E6EBF7");
        dashboardNav = navItem("Dashboard",
        Icons.stroked(ic, 20, Icons.HOME), this::showDashboard);

    userConfigNav = navItem("User Configuration",
        Icons.stroked(ic, 20, Icons.USERS), this::showUserConfig);

    attendanceNav = navItem("Attendance",
        Icons.stroked(ic, 20, Icons.CALENDAR), this::showAttendance);

        payrollNav = navItem("Payroll",
    Icons.stroked(ic, 20, Icons.PESO), this::showPayroll);

        Region divider = Theme.line("rgba(255,255,255,0.25)");

        Label logout = Theme.label("Log out", 14, "white", false);
        logout.setCursor(Cursor.HAND);
        logout.setOnMouseClicked(e -> logout());

        Label footer = Theme.label("PayNexa administration", 11, Theme.SIDEBAR_TEXT, false);

        VBox sidebar = new VBox(
        6,
        brandBox,
        dashboardNav,
        userConfigNav,
        attendanceNav,
        payrollNav,
        Theme.spacer(),
        divider,
        logout,
        footer
);
        VBox.setMargin(divider, new Insets(0, 8, 6, 8));
        VBox.setMargin(logout, new Insets(8, 0, 10, 8));
        VBox.setMargin(footer, new Insets(0, 0, 0, 8));
        sidebar.setStyle("-fx-background-color: " + Theme.SIDEBAR + ";");
        sidebar.setPadding(new Insets(28, 12, 20, 12));
        sidebar.setPrefWidth(250);
        sidebar.setMinWidth(250);
        return sidebar;
    }

    private HBox navItem(String text, Node icon, Runnable onClick) {
        HBox box = new HBox(10, icon, new Label(text));
        box.setAlignment(Pos.CENTER_LEFT);
        box.setPadding(new Insets(0, 12, 0, 12));
        box.setPrefHeight(46);
        box.setCursor(Cursor.HAND);
        box.setOnMouseClicked(e -> onClick.run());
        box.setOnMouseEntered(e -> { if (box != activeNav) styleNav(box, false, true); });
        box.setOnMouseExited(e -> { if (box != activeNav) styleNav(box, false, false); });
        styleNav(box, false, false);
        return box;
    }

    private BorderPane buildMain() {
        mainArea = new BorderPane();
        mainArea.setStyle("-fx-background-color: " + Theme.BG + ";");
        mainArea.setTop(buildHeader());
        return mainArea;
    }

    private HBox buildHeader() {
        Region vline = new Region();
        vline.setStyle("-fx-background-color: #E6E8F0;");
        vline.setPrefWidth(1);
        vline.setMinWidth(1);
        vline.setMaxWidth(1);
        vline.setPrefHeight(40);

        Group avatar = Icons.avatar();
        avatar.setScaleX(1.4);
        avatar.setScaleY(1.4);
        StackPane avatarBox = new StackPane(avatar);
        Theme.size(avatarBox, 34, 34);

        HBox profile = new HBox(10, avatarBox, Theme.label("Administrator", 14, Theme.NAVY, true));
        profile.setAlignment(Pos.CENTER_LEFT);
        profile.setPadding(new Insets(0, 24, 0, 0));

        HBox header = new HBox(18,
                Theme.label("Administrator Dashboard", 18, Theme.NAVY, true),
                Theme.spacer(),
                Icons.stroked(Color.web(Theme.NAVY), 24, Icons.BELL),
                vline, profile);
        HBox.setMargin(vline, new Insets(0, 0, 0, 6));
        header.setAlignment(Pos.CENTER_LEFT);
        header.setPadding(new Insets(0, 8, 0, 22));
        header.setPrefHeight(64);
        header.setMinHeight(64);
        header.setStyle("-fx-background-color: white;"
                + "-fx-border-color: transparent transparent #E6E8F0 transparent;"
                + "-fx-border-width: 0 0 1 0;");
        return header;
    }

    
static class AttendanceView extends VBox {

    private final TableView<AttendanceDB.AttendanceRecord> table =
            new TableView<>();

    AttendanceView() {

        Label heading = Theme.label(
                "Attendance Management", 26, Theme.NAVY, true);

        Label subtitle = Theme.label(
                "View and manage employee attendance records.",
                13, Theme.MUTED, false);

        TableColumn<AttendanceDB.AttendanceRecord, String> idColumn =
                new TableColumn<>("Employee ID");
        idColumn.setCellValueFactory(data ->
                new javafx.beans.property.ReadOnlyStringWrapper(
                        data.getValue().employeeId()));

        TableColumn<AttendanceDB.AttendanceRecord, String> nameColumn =
                new TableColumn<>("Employee Name");
        nameColumn.setCellValueFactory(data ->
                new javafx.beans.property.ReadOnlyStringWrapper(
                        data.getValue().employeeName()));

        TableColumn<AttendanceDB.AttendanceRecord, String> dateColumn =
                new TableColumn<>("Date");
        dateColumn.setCellValueFactory(data ->
                new javafx.beans.property.ReadOnlyStringWrapper(
                        data.getValue().date()));

        TableColumn<AttendanceDB.AttendanceRecord, String> timeInColumn =
                new TableColumn<>("Time In");
        timeInColumn.setCellValueFactory(data ->
                new javafx.beans.property.ReadOnlyStringWrapper(
                        data.getValue().timeIn() == null
                                ? "-" : data.getValue().timeIn()));

        TableColumn<AttendanceDB.AttendanceRecord, String> timeOutColumn =
                new TableColumn<>("Time Out");
        timeOutColumn.setCellValueFactory(data ->
                new javafx.beans.property.ReadOnlyStringWrapper(
                        data.getValue().timeOut() == null
                                ? "-" : data.getValue().timeOut()));

        TableColumn<AttendanceDB.AttendanceRecord, String> statusColumn =
                new TableColumn<>("Status");
        statusColumn.setCellValueFactory(data ->
                new javafx.beans.property.ReadOnlyStringWrapper(
                        data.getValue().status()));

        table.getColumns().addAll(
                idColumn, nameColumn, dateColumn,
                timeInColumn, timeOutColumn, statusColumn
        );

        table.setColumnResizePolicy(
                TableView.CONSTRAINED_RESIZE_POLICY_FLEX_LAST_COLUMN);
        table.setPrefHeight(450);

        Button refreshButton = Theme.button(
                "Refresh Records", Theme.Kind.PRIMARY);

        Button editButton = Theme.button(
                "Edit Selected", Theme.Kind.PRIMARY);

        Button deleteButton = Theme.button(
                "Delete Selected", Theme.Kind.PRIMARY);
        Button addButton = Theme.button(
        "Add Attendance Record", Theme.Kind.PRIMARY);

        refreshButton.setOnAction(e -> refresh());
        editButton.setOnAction(e -> editSelected());
        deleteButton.setOnAction(e -> deleteSelected());
        addButton.setOnAction(e -> addAttendance());



        VBox card = new VBox(
                15,
                Theme.label("Employee Attendance Records",
                        18, Theme.NAVY, true),
                table,
                Theme.buttonRow(addButton, refreshButton, editButton, deleteButton)
        );

        card.setPadding(new Insets(22));
        card.setStyle(Theme.CARD);

        getChildren().addAll(heading, subtitle, card);
        setSpacing(18);
        setPadding(new Insets(28));
        setStyle("-fx-background-color: " + Theme.BG + ";");

        refresh();
    }

    private void refresh() {
        table.getItems().setAll(AttendanceDB.getAllAttendance());
    }


    // ADMIN: ADD MANUAL ATTENDANCE
    private void addAttendance() {

        javafx.scene.control.Dialog<javafx.scene.control.ButtonType> dialog =
                new javafx.scene.control.Dialog<>();

        dialog.setTitle("Add Attendance Record");
        dialog.setHeaderText("Manually record employee attendance");

        javafx.scene.control.TextField employeeIdField =
                new javafx.scene.control.TextField();
        employeeIdField.setPromptText("Employee ID");

        javafx.scene.control.TextField dateField =
                new javafx.scene.control.TextField(
                        java.time.LocalDate.now().toString());

        javafx.scene.control.TextField timeInField =
                new javafx.scene.control.TextField();
        timeInField.setPromptText("HH:mm or HH:mm:ss");

        javafx.scene.control.TextField timeOutField =
                new javafx.scene.control.TextField();
        timeOutField.setPromptText("HH:mm or HH:mm:ss");

        javafx.scene.control.ComboBox<String> statusBox =
                new javafx.scene.control.ComboBox<>();

        statusBox.getItems().addAll(
                "Present", "Absent", "Late", "Half Day", "Leave");

        statusBox.setValue("Present");

        javafx.scene.layout.GridPane grid =
                new javafx.scene.layout.GridPane();

        grid.setHgap(12);
        grid.setVgap(12);
        grid.setPadding(new Insets(15));

        grid.addRow(0, new Label("Employee ID:"), employeeIdField);
        grid.addRow(1, new Label("Date (YYYY-MM-DD):"), dateField);
        grid.addRow(2, new Label("Time In:"), timeInField);
        grid.addRow(3, new Label("Time Out:"), timeOutField);
        grid.addRow(4, new Label("Status:"), statusBox);

        dialog.getDialogPane().setContent(grid);

        dialog.getDialogPane().getButtonTypes().addAll(
                javafx.scene.control.ButtonType.OK,
                javafx.scene.control.ButtonType.CANCEL);

        java.util.Optional<javafx.scene.control.ButtonType> result =
                dialog.showAndWait();

        if (result.isEmpty()
                || result.get() != javafx.scene.control.ButtonType.OK) {
            return;
        }

        try {
            String employeeId = employeeIdField.getText().trim();
            String date = dateField.getText().trim();
            String timeIn = timeInField.getText().trim();
            String timeOut = timeOutField.getText().trim();
            String status = statusBox.getValue();

            if (employeeId.isEmpty()) {
                throw new IllegalArgumentException(
                        "Please enter an Employee ID.");
            }

            java.time.LocalDate.parse(date);

            if (timeIn.isEmpty() && timeOut.isEmpty()
                    && !status.equals("Absent")
                    && !status.equals("Leave")) {
                throw new IllegalArgumentException(
                        "Please enter at least a Time In or choose Absent/Leave.");
            }

            if (!timeIn.isEmpty()) {
                timeIn = normalizeTime(timeIn);
            }

            if (!timeOut.isEmpty()) {
                timeOut = normalizeTime(timeOut);
            }

            boolean added = AttendanceDB.addAttendance(
                    employeeId,
                    date,
                    timeIn.isEmpty() ? null : timeIn,
                    timeOut.isEmpty() ? null : timeOut,
                    status
            );

            if (added) {
                refresh();
                showMessage("Attendance record added successfully!");
            }

        } catch (Exception ex) {
            showMessage("Could not add attendance: "
                    + ex.getMessage());
        }
    }


    // EDIT SELECTED ATTENDANCE
    private void editSelected() {

        AttendanceDB.AttendanceRecord record =
                table.getSelectionModel().getSelectedItem();

        if (record == null) {
            showMessage("Please select an attendance record first.");
            return;
        }

        javafx.scene.control.Dialog<javafx.scene.control.ButtonType> dialog =
                new javafx.scene.control.Dialog<>();

        dialog.setTitle("Edit Attendance");
        dialog.setHeaderText(
                "Employee: " + record.employeeName()
                        + " (" + record.employeeId() + ")");

        javafx.scene.control.TextField dateField =
                new javafx.scene.control.TextField(record.date());

        javafx.scene.control.TextField timeInField =
                new javafx.scene.control.TextField(
                        record.timeIn() == null ? "" : record.timeIn());

        javafx.scene.control.TextField timeOutField =
                new javafx.scene.control.TextField(
                        record.timeOut() == null ? "" : record.timeOut());

        javafx.scene.control.ComboBox<String> statusBox =
                new javafx.scene.control.ComboBox<>();

        statusBox.getItems().addAll(
                "Present", "Absent", "Late", "Half Day", "Leave");

        if (record.status() != null
                && !statusBox.getItems().contains(record.status())) {
            statusBox.getItems().add(record.status());
        }

        statusBox.setValue(record.status());

        javafx.scene.layout.GridPane grid =
                new javafx.scene.layout.GridPane();

        grid.setHgap(12);
        grid.setVgap(12);
        grid.setPadding(new Insets(15));

        grid.addRow(0, new Label("Date (YYYY-MM-DD):"), dateField);
        grid.addRow(1, new Label("Time In (HH:mm:ss):"), timeInField);
        grid.addRow(2, new Label("Time Out (HH:mm:ss):"), timeOutField);
        grid.addRow(3, new Label("Status:"), statusBox);

        dialog.getDialogPane().setContent(grid);

        dialog.getDialogPane().getButtonTypes().addAll(
                javafx.scene.control.ButtonType.OK,
                javafx.scene.control.ButtonType.CANCEL);

        java.util.Optional<javafx.scene.control.ButtonType> result =
                dialog.showAndWait();

        if (result.isEmpty()
                || result.get() != javafx.scene.control.ButtonType.OK) {
            return;
        }

        try {
            String date = dateField.getText().trim();
            String timeIn = timeInField.getText().trim();
            String timeOut = timeOutField.getText().trim();
            String status = statusBox.getValue();

            java.time.LocalDate.parse(date);

            if (status == null || status.isBlank()) {
                throw new IllegalArgumentException("Please select a status.");
            }

            if (!timeIn.isEmpty()) {
                timeIn = normalizeTime(timeIn);
            }

            if (!timeOut.isEmpty()) {
                timeOut = normalizeTime(timeOut);
            }

            boolean updated = AttendanceDB.updateAttendance(
                    record.id(),
                    date,
                    timeIn.isEmpty() ? null : timeIn,
                    timeOut.isEmpty() ? null : timeOut,
                    status
            );

            if (updated) {
                refresh();
                showMessage("Attendance record updated successfully!");
            } else {
                showMessage("No attendance record was updated.");
            }

        } catch (Exception ex) {
            showMessage("Could not update attendance: "
                    + ex.getMessage());
        }
    }

    // VALIDATE AND FORMAT TIME
    private String normalizeTime(String time) {

        java.time.LocalTime parsed =
                java.time.LocalTime.parse(time);

        return parsed.format(
                java.time.format.DateTimeFormatter.ofPattern("HH:mm:ss"));
    }

    // DELETE SELECTED ATTENDANCE
    private void deleteSelected() {

        AttendanceDB.AttendanceRecord record =
                table.getSelectionModel().getSelectedItem();

        if (record == null) {
            showMessage("Please select an attendance record first.");
            return;
        }

        javafx.scene.control.Alert confirmation =
                new javafx.scene.control.Alert(
                        javafx.scene.control.Alert.AlertType.CONFIRMATION);

        confirmation.setTitle("Delete Attendance");
        confirmation.setHeaderText("Delete this attendance record?");
        confirmation.setContentText(
                "Employee: " + record.employeeName()
                        + "\nDate: " + record.date()
                        + "\n\nThis action cannot be undone.");

        java.util.Optional<javafx.scene.control.ButtonType> result =
                confirmation.showAndWait();

        if (result.isPresent()
                && result.get() == javafx.scene.control.ButtonType.OK) {

            try {
                boolean deleted =
                        AttendanceDB.deleteAttendance(record.id());

                if (deleted) {
                    refresh();
                    showMessage("Attendance record deleted successfully!");
                } else {
                    showMessage("The attendance record could not be deleted.");
                }

            } catch (Exception ex) {
                showMessage("Delete failed: " + ex.getMessage());
            }
        }
    }

    private void showMessage(String message) {

        javafx.scene.control.Alert alert =
                new javafx.scene.control.Alert(
                        javafx.scene.control.Alert.AlertType.INFORMATION);

        alert.setTitle("PayNexa");
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }
}

    public static void main(String[] args) {
        launch(args);
    }

    static final class Theme {
        private Theme() {}

        enum Kind { PRIMARY, SECONDARY, DANGER }

        static final String NAVY = "#1D335F";
        static final String SIDEBAR = "#1D335F";
        static final String ACTIVE = "#2F5090";
        static final String BG = "#F5F7FC";
        static final String BANNER = "#E9E9F8";
        static final String MUTED = "#5A6788";
        static final String SIDEBAR_TEXT = "#C9D2E8";
        static final String ERROR = "#C0392B";

        static final String FONT =
                "-fx-font-family: 'Segoe UI', 'Helvetica Neue', Arial, sans-serif;";

        static final String CARD =
                "-fx-background-color: white; -fx-background-radius: 10;"
                        + "-fx-border-color: #E3E6EF; -fx-border-radius: 10; -fx-border-width: 1;";

        static final String CARD_HOVER =
                "-fx-background-color: white; -fx-background-radius: 10;"
                        + "-fx-border-color: #B9C3E3; -fx-border-radius: 10; -fx-border-width: 1;"
                        + "-fx-effect: dropshadow(gaussian, rgba(27,50,96,0.15), 12, 0, 0, 3);";

        static final String BANNER_BOX =
                "-fx-background-color: " + BANNER + "; -fx-background-radius: 10;";

        static void size(Region r, double w, double h) {
            r.setPrefSize(w, h);
            r.setMinSize(w, h);
            r.setMaxSize(w, h);
        }

        static void fixHeight(Region r, double h) {
            r.setPrefHeight(h);
            r.setMinHeight(h);
            r.setMaxHeight(h);
        }

        /** Empty region that grows in both HBox and VBox. */
        static Region spacer() {
            Region r = new Region();
            HBox.setHgrow(r, Priority.ALWAYS);
            VBox.setVgrow(r, Priority.ALWAYS);
            return r;
        }

        /** 1px horizontal rule. */
        static Region line(String color) {
            Region r = new Region();
            r.setStyle("-fx-background-color: " + color + ";");
            r.setMinHeight(1);
            r.setMaxHeight(1);
            return r;
        }

        static Label label(String text, double size, String color, boolean bold) {
            Label l = new Label(text);
            l.setStyle(FONT + "-fx-font-size: " + size + "px; -fx-text-fill: " + color + ";"
                    + (bold ? "-fx-font-weight: bold;" : ""));
            return l;
        }

        static Button button(String text, Kind kind) {
            String bg, fg, hover, border;
            if (kind == Kind.PRIMARY) {
                bg = NAVY; fg = "white"; hover = ACTIVE; border = NAVY;
            } else if (kind == Kind.DANGER) {
                bg = ERROR; fg = "white"; hover = "#A5301F"; border = ERROR;
            } else {
                bg = "white"; fg = NAVY; hover = "#EEF0F9"; border = "#D5DAE8";
            }
            String common = FONT + "-fx-font-size: 14px; -fx-font-weight: bold; -fx-padding: 12 24;"
                    + "-fx-background-radius: 8; -fx-border-radius: 8; -fx-border-width: 1;"
                    + "-fx-cursor: hand; -fx-text-fill: " + fg + "; -fx-border-color: " + border + ";";
            String normal = common + "-fx-background-color: " + bg + ";";
            String over = common + "-fx-background-color: " + hover + ";";
            Button b = new Button(text);
            b.setStyle(normal);
            b.setOnMouseEntered(e -> b.setStyle(over));
            b.setOnMouseExited(e -> b.setStyle(normal));
            return b;
        }

        static HBox buttonRow(Button... buttons) {
            HBox row = new HBox(10, buttons);
            row.setAlignment(Pos.CENTER_RIGHT);
            return row;
        }

        static void styleField(Control c) {
            Runnable apply = () -> {
                boolean invalid = Boolean.TRUE.equals(c.getProperties().get("invalid"));
                String border = invalid ? ERROR : (c.isFocused() ? ACTIVE : "#D5DAE8");
                c.setStyle(FONT + "-fx-font-size: 14px; -fx-background-color: white;"
                        + "-fx-control-inner-background: white; -fx-background-radius: 8;"
                        + "-fx-border-radius: 8; -fx-border-width: 1; -fx-border-color: " + border + ";"
                        + (c instanceof TextField ? "-fx-padding: 8 10;" : ""));
            };
            c.getProperties().put("restyle", apply);
            c.focusedProperty().addListener((o, a, b) -> apply.run());
            if (!(c instanceof TextArea)) c.setPrefHeight(43);
            apply.run();
        }

        static void setInvalid(Control c, boolean invalid) {
            c.getProperties().put("invalid", invalid);
            Object r = c.getProperties().get("restyle");
            if (r instanceof Runnable) ((Runnable) r).run();
        }

        /** Light banner with the heading text on the left and the users icon on the right. */
        static HBox banner(VBox text) {
            text.setAlignment(Pos.CENTER_LEFT);
            StackPane icon = new StackPane(Icons.stroked(Color.web(NAVY), 80, 0.7, Icons.USERS));
            size(icon, 96, 82);
            HBox b = new HBox(text, spacer(), icon);
            b.setAlignment(Pos.CENTER_LEFT);
            b.setPadding(new Insets(0, 40, 0, 30));
            fixHeight(b, 145);
            b.setStyle(BANNER_BOX);
            return b;
        }

        static GridPane twoColumnGrid(double hgap, double vgap) {
            GridPane g = new GridPane();
            g.setHgap(hgap);
            g.setVgap(vgap);
            for (int i = 0; i < 2; i++) {
                ColumnConstraints c = new ColumnConstraints();
                c.setPercentWidth(50);
                c.setHgrow(Priority.ALWAYS);
                g.getColumnConstraints().add(c);
            }
            return g;
        }

        static HBox pageHeader(String title, String subtitle, Runnable back) {
            VBox text = new VBox(6, label(title, 26, NAVY, true), label(subtitle, 13.5, MUTED, false));
            text.setAlignment(Pos.CENTER_LEFT);
            Button backBtn = button("←  Back to User Configuration", Kind.SECONDARY);
            backBtn.setOnAction(e -> back.run());
            backBtn.setScaleX(1.15);
            backBtn.setScaleY(1.15);
            HBox h = new HBox(14, text, spacer(), backBtn);
            h.setAlignment(Pos.CENTER_LEFT);
            h.setPadding(new Insets(0, 30, 0, 30));
            fixHeight(h, 110);
            h.setStyle(BANNER_BOX);
            return h;
        }

        static VBox sectionCard(String title, Node content) {
            VBox card = new VBox(14, label(title, 18, NAVY, true), line("#E6E8F0"), content);
            card.setPadding(new Insets(18, 20, 20, 20));
            card.setStyle(CARD);
            return card;
        }

        static void setupScrollPage(ScrollPane sp, VBox page) {
            page.setSpacing(16);
            page.setPadding(new Insets(22));
            page.setMaxWidth(920);
            HBox wrap = new HBox(page);
            wrap.setAlignment(Pos.TOP_CENTER);
            HBox.setHgrow(page, Priority.ALWAYS);
            wrap.setStyle("-fx-background-color: " + BG + ";");
            sp.setContent(wrap);
            sp.setFitToWidth(true);
            sp.setHbarPolicy(ScrollPane.ScrollBarPolicy.NEVER);
            sp.setStyle("-fx-background: " + BG + "; -fx-background-color: " + BG + "; -fx-padding: 0;");
        }
    }

    static final class Icons {
        private Icons() {}

        static final String[] HOME = {
                "M3 9l9-7 9 7v11a2 2 0 0 1-2 2H5a2 2 0 0 1-2-2z", "M9 22V12h6v10"};

        static final String[] USERS = {
                "M17 21v-2a4 4 0 0 0-4-4H5a4 4 0 0 0-4 4v2",
                "M9 11a4 4 0 1 0 0-8 4 4 0 0 0 0 8z",
                "M23 21v-2a4 4 0 0 0-3-3.87",
                "M16 3.13a4 4 0 0 1 0 7.75"};

        static final String[] USER_PLUS = {
                "M16 21v-2a4 4 0 0 0-4-4H5a4 4 0 0 0-4 4v2",
                "M8.5 11a4 4 0 1 0 0-8 4 4 0 0 0 0 8z",
                "M20 8v6", "M23 11h-6"};

        static final String[] USER_MINUS = {
                "M16 21v-2a4 4 0 0 0-4-4H5a4 4 0 0 0-4 4v2",
                "M8.5 11a4 4 0 1 0 0-8 4 4 0 0 0 0 8z",
                "M23 11h-6"};

        static final String[] USER_EDIT = {
                "M14 21v-2a4 4 0 0 0-4-4H4a4 4 0 0 0-4 4v2",
                "M7 11a4 4 0 1 0 0-8 4 4 0 0 0 0 8z",
                "M15 20h3l6-6-3-3-6 6z"};

        static final String[] BELL = {
                "M18 8A6 6 0 0 0 6 8c0 7-3 9-3 9h18s-3-2-3-9",
                "M13.73 21a2 2 0 0 1-3.46 0"};

        static final String[] CALENDAR = {
            "M8 2v4M16 2v4M3 10h18M5 4h14a2 2 0 0 1 2 2v14a2 2 0 0 1-2 2H5a2 2 0 0 1-2-2V6a2 2 0 0 1 2-2Z"
        };

        static final String[] PESO = {
          "M7 20V4h6.5a4.5 4.5 0 0 1 0 9H7M4 8h14M4 12h14"
        };

        static final String[] ARROW_RIGHT = {"M5 12h14", "M12 5l7 7-7 7"};

        static Group stroked(Color color, double size, String... paths) {
            return stroked(color, size, 2.0, paths);
        }

        static Group stroked(Color color, double size, double strokeWidth, String... paths) {
            Group g = new Group();
            for (String p : paths) {
                SVGPath s = new SVGPath();
                s.setContent(p);
                s.setFill(Color.TRANSPARENT);
                s.setStroke(color);
                s.setStrokeWidth(strokeWidth);
                s.setStrokeLineCap(StrokeLineCap.ROUND);
                s.setStrokeLineJoin(StrokeLineJoin.ROUND);
                g.getChildren().add(s);
            }
            double scale = size / 24.0;
            g.setScaleX(scale);
            g.setScaleY(scale);
            g.setTranslateX(-(24 - size) / 2.0);
            g.setTranslateY(-(24 - size) / 2.0);

            Pane box = new Pane(g);
            Theme.size(box, size, size);
            return new Group(box);
        }

        static Group avatar() {
            Circle ring = new Circle(11, Color.web(Theme.NAVY));
            Circle head = new Circle(0, -2.5, 3.5, Color.WHITE);
            SVGPath shoulders = new SVGPath();
            shoulders.setContent("M-6.5 7.5 C-6 3.5 6 3.5 6.5 7.5 Z");
            shoulders.setFill(Color.WHITE);
            return new Group(ring, head, shoulders);
        }
    }

    static final class Employee {
        static final DateTimeFormatter DATE_FMT = DateTimeFormatter.ofPattern("MM/dd/yyyy");

        private final String fullName;
        private final String employeeId;
        private final int age;
        private final LocalDate dob;
        private final String gender;
        private final String contact;
        private final String email;
        private final String address;
        private final String department;
        private final String position;
        private final LocalDate dateHired;

        Employee(String fullName, String employeeId, int age, LocalDate dob, String gender,
                 String contact, String email, String address,
                 String department, String position, LocalDate dateHired) {
            this.fullName = fullName;
            this.employeeId = employeeId;
            this.age = age;
            this.dob = dob;
            this.gender = gender;
            this.contact = contact;
            this.email = email;
            this.address = address;
            this.department = department;
            this.position = position;
            this.dateHired = dateHired;
        }

        String getFullName() { return fullName; }
        String getEmployeeId() { return employeeId; }
        int getAge() { return age; }
        LocalDate getDob() { return dob; }
        String getGender() { return gender; }
        String getContact() { return contact; }
        String getEmail() { return email; }
        String getAddress() { return address; }
        String getDepartment() { return department; }
        String getPosition() { return position; }
        LocalDate getDateHired() { return dateHired; }

        static String fmt(LocalDate d) { return d == null ? "" : DATE_FMT.format(d); }

        Map<String, String> fields() {
            Map<String, String> m = new LinkedHashMap<>();
            m.put("Full name", fullName);
            m.put("Employee ID", employeeId);
            m.put("Age", String.valueOf(age));
            m.put("Date of birth", fmt(dob));
            m.put("Gender", gender);
            m.put("Contact number", contact);
            m.put("Email", email);
            m.put("Home address", address);
            m.put("Department", department);
            m.put("Position", position);
            m.put("Date hired", fmt(dateHired));
            return m;
        }

        String ageGroup() {
            return age < 30 ? "Young adult" : age < 40 ? "Adult" : age < 50 ? "Middle-aged" : "Senior";
        }

        String summary() {
            StringBuilder sb = new StringBuilder();
            fields().forEach((k, v) -> sb.append(k).append(":  ").append(v).append("\n"));
            int months = (int) Period.between(dateHired, LocalDate.now()).toTotalMonths();
            return sb + "Length of service:  " + months / 12 + " year(s), " + months % 12 + " month(s)\n"
                    + "Age group:  " + ageGroup();
        }

        String changesTo(Employee after) {
            StringBuilder sb = new StringBuilder();
            Map<String, String> next = after.fields();
            fields().forEach((k, v) -> {
                if (!v.equals(next.get(k))) {
                    sb.append(k).append(":  ").append(v).append("  →  ").append(next.get(k)).append("\n");
                }
            });
            return sb.toString().trim();
        }
    }

    static class UserRepository {
    static final int MAX_ACTIVITY = 100;

    private final ObservableList<Employee> employees = FXCollections.observableArrayList();
    private final ObservableList<String> activity = FXCollections.observableArrayList();

    UserRepository() {
        initializeDatabase();
        load();
    }

    ObservableList<Employee> getEmployees() {
        return employees;
    }

    ObservableList<String> getActivity() {
        return activity;
    }

    private void initializeDatabase() {
        // Initialize the existing shared employee database.
        employeeDB.initialize();

        // Create the activity log in that same database.
        String sql = """
            CREATE TABLE IF NOT EXISTS activity_log (
                id INTEGER PRIMARY KEY AUTOINCREMENT,
                entry TEXT NOT NULL,
                created_at TEXT DEFAULT CURRENT_TIMESTAMP
            );
            """;

        try (Connection conn = Database.getConnection();
             Statement stmt = conn.createStatement()) {
            stmt.execute(sql);
        } catch (SQLException ex) {
            throw new RuntimeException("Could not initialize activity log.", ex);
        }
    }

    String suggestNextId() {
        return employeeDB.generateNextEmployeeId();
    }

    boolean idTaken(String id, Employee except) {
        if (id == null || id.trim().isEmpty()) {
            return false;
        }

        String wanted = id.trim();

        return employees.stream().anyMatch(e ->
                e != except && e.getEmployeeId().equalsIgnoreCase(wanted));
    }

    List<Employee> search(String query) {
        String q = query.trim().toLowerCase();

        List<Employee> exact = employees.stream()
                .filter(e -> e.getEmployeeId().equalsIgnoreCase(q))
                .collect(Collectors.toList());

        if (!exact.isEmpty()) {
            return exact;
        }

        return employees.stream()
                .filter(e -> e.getFullName().toLowerCase().contains(q)
                        || e.getEmployeeId().toLowerCase().contains(q))
                .collect(Collectors.toList());
    }

    private employeeDB.EmployeeRecord toRecord(Employee e) {
        return new employeeDB.EmployeeRecord(
                0,
                null,
                e.getFullName(),
                e.getEmployeeId(),
                e.getAge(),
                e.getDob().toString(),
                e.getGender(),
                e.getContact(),
                e.getEmail(),
                e.getAddress(),
                e.getDepartment(),
                e.getPosition(),
                e.getDateHired().toString()
        );
    }

    private Employee toEmployee(employeeDB.EmployeeRecord r) {
        return new Employee(
                r.fullName(),
                r.employeeId(),
                r.age(),
                parseDate(r.dateOfBirth()),
                r.gender(),
                r.contactNumber(),
                r.emailAddress(),
                r.homeAddress(),
                r.department(),
                r.position(),
                parseDate(r.dateHired())
        );
    }

    private LocalDate parseDate(String value) {
        if (value == null || value.trim().isEmpty()) {
            return null;
        }

        try {
            return LocalDate.parse(value.trim());
        } catch (DateTimeParseException ex) {
            return LocalDate.parse(value.trim(), Employee.DATE_FMT);
        }
    }

    void add(Employee e) throws IOException {
        if (idTaken(e.getEmployeeId(), null)) {
            throw new IOException(
                    "Employee ID \"" + e.getEmployeeId() + "\" already exists.");
        }

        boolean saved = employeeDB.addEmployee(toRecord(e));

        if (!saved) {
            throw new IOException("Could not save the employee record to the database.");
        }

        employees.add(e);
        log("Added employee " + e.getFullName()
                + " (" + e.getEmployeeId() + ")");
    }

    void update(Employee original, Employee updated) throws IOException {
        int index = employees.indexOf(original);

        if (index < 0) {
            throw new IOException("The employee record no longer exists.");
        }

        if (idTaken(updated.getEmployeeId(), original)) {
            throw new IOException(
                    "Employee ID \"" + updated.getEmployeeId()
                            + "\" already exists.");
        }

        boolean saved = employeeDB.updateEmployeeByCode(
                toRecord(updated),
                original.getEmployeeId()
        );

        if (!saved) {
            throw new IOException("Could not update the employee record in the database.");
        }

        employees.set(index, updated);

        log("Modified employee " + updated.getFullName()
                + " (" + updated.getEmployeeId() + ")");
    }

    void remove(Employee e) throws IOException {
        int index = employees.indexOf(e);

        if (index < 0) {
            throw new IOException("The employee record no longer exists.");
        }

        boolean deleted = employeeDB.deleteEmployeeByCode(e.getEmployeeId());

        if (!deleted) {
            throw new IOException("Could not remove the employee record from the database.");
        }

        employees.remove(index);

        log("Removed employee " + e.getFullName()
                + " (" + e.getEmployeeId() + ")");
    }

    private void log(String message) {
        String time = LocalDateTime.now()
                .format(DateTimeFormatter.ofPattern("MMM d, h:mm a"));

        String entry = time + "  ·  " + message;

        activity.add(0, entry);

        if (activity.size() > MAX_ACTIVITY) {
            activity.remove(MAX_ACTIVITY, activity.size());
        }

        String insertSql = "INSERT INTO activity_log (entry) VALUES (?);";

        String trimSql = """
            DELETE FROM activity_log
            WHERE id NOT IN (
                SELECT id FROM activity_log
                ORDER BY id DESC
                LIMIT ?
            );
            """;

        try (Connection conn = Database.getConnection();
             PreparedStatement insertPs = conn.prepareStatement(insertSql);
             PreparedStatement trimPs = conn.prepareStatement(trimSql)) {

            insertPs.setString(1, entry);
            insertPs.executeUpdate();

            trimPs.setInt(1, MAX_ACTIVITY);
            trimPs.executeUpdate();

        } catch (SQLException ex) {
            System.err.println("Could not save activity log: " + ex.getMessage());
        }
    }

    private void load() {
        employees.clear();
        activity.clear();

        try {
            List<employeeDB.EmployeeRecord> records =
                    employeeDB.getAllEmployees();

            for (employeeDB.EmployeeRecord record : records) {
                employees.add(toEmployee(record));
            }

        } catch (Exception ex) {
            System.err.println(
                    "Could not load employees: " + ex.getMessage());
        }

        String sql = """
            SELECT entry
            FROM activity_log
            ORDER BY id DESC
            LIMIT ?;
            """;

        try (Connection conn = Database.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, MAX_ACTIVITY);

            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    activity.add(rs.getString("entry"));
                }
            }

        } catch (SQLException ex) {
            System.err.println(
                    "Could not load activity log: " + ex.getMessage());
        }
    }
}

    static final class UserDialogs {
        private UserDialogs() {}

        private static void style(Dialog<?> d) {
            d.getDialogPane().setStyle(Theme.FONT + "-fx-font-size: 12px;");
        }

        private static void alert(Alert.AlertType type, Window owner, String header, String message) {
            Alert a = new Alert(type, message, ButtonType.OK);
            a.initOwner(owner);
            a.setTitle("PayNexa");
            a.setHeaderText(header);
            a.getDialogPane().setMinWidth(380);
            style(a);
            a.showAndWait();
        }

        static void info(Window owner, String header, String message) {
            alert(Alert.AlertType.INFORMATION, owner, header, message);
        }

        static void error(Window owner, String header, String message) {
            alert(Alert.AlertType.ERROR, owner, header, message);
        }

        static boolean confirm(Window owner, String header, String body, String confirmText) {
            ButtonType yes = new ButtonType(confirmText, ButtonBar.ButtonData.OK_DONE);
            Alert a = new Alert(Alert.AlertType.NONE, body, yes, ButtonType.CANCEL);
            a.initOwner(owner);
            a.setTitle("PayNexa");
            a.setHeaderText(header);
            a.getDialogPane().setMinWidth(420);
            style(a);
            Node b = a.getDialogPane().lookupButton(yes);
            if (b != null) {
                b.setStyle("-fx-background-color: " + Theme.SIDEBAR + "; -fx-text-fill: white;"
                        + "-fx-background-radius: 6; -fx-cursor: hand;");
            }
            return a.showAndWait().filter(r -> r == yes).isPresent();
        }
    }

    static class DashboardView extends VBox {
        private final UserRepository repo;
        private final Label totalValue = Theme.label("", 28, Theme.NAVY, true);
        private final VBox activityBody = new VBox();

        DashboardView(UserRepository repo) {
            this.repo = repo;

            HBox banner = Theme.banner(new VBox(6,
                    Theme.label("Welcome, Administrator!", 24, Theme.NAVY, true),
                    Theme.label("Manage employee accounts and system access for PayNexa.", 13.0, Theme.MUTED, false)));

            HBox stats = new HBox(48, statCard("Total employee", totalValue));
            stats.setAlignment(Pos.CENTER);

            HBox activityWrap = new HBox(buildActivityCard());
            activityWrap.setAlignment(Pos.CENTER);
            VBox.setMargin(activityWrap, new Insets(6, 0, 0, 0));

            getChildren().addAll(banner,
                    Theme.label("Account overview", 16, Theme.NAVY, true),
                    stats, activityWrap, Theme.spacer(),
                    Theme.label("Only administrators can manage users and system access.", 8.5, Theme.MUTED, false));
            setSpacing(16);
            setPadding(new Insets(22, 22, 14, 22));
            setStyle("-fx-background-color: " + Theme.BG + ";");

            repo.getEmployees().addListener((ListChangeListener<Employee>) c -> refresh());
            repo.getActivity().addListener((ListChangeListener<String>) c -> refresh());
            refresh();
        }

        private VBox statCard(String label, Label value) {
            VBox card = new VBox(10, Theme.label(label, 12, "#3A4A70", false), value);
            card.setAlignment(Pos.CENTER);
            card.setPadding(new Insets(14));
            card.setPrefSize(280, 106);
            card.setMinSize(280, 106);
            card.setStyle(Theme.CARD);
            return card;
        }

        private VBox buildActivityCard() {
            Region line = Theme.line("#E6E8F0");
            activityBody.setAlignment(Pos.CENTER);
            VBox.setVgrow(activityBody, Priority.ALWAYS);

            VBox card = new VBox(8,
                    Theme.label("Recent activity", 20, Theme.NAVY, true),
                    Theme.label("Account and access updates appear here.", 13, Theme.MUTED, false),
                    line, activityBody);
            VBox.setMargin(line, new Insets(10, 0, 6, 0));
            card.setPadding(new Insets(26));
            card.setPrefHeight(USE_COMPUTED_SIZE);
            card.setMinHeight(240);
            card.setMaxHeight(USE_COMPUTED_SIZE);
            card.setMinWidth(360);
            card.setMaxWidth(Double.MAX_VALUE);
            card.prefWidthProperty().bind(widthProperty().subtract(44).multiply(0.88));
            card.setStyle(Theme.CARD);
            return card;
        }

        private void refresh() {
            totalValue.setText(String.valueOf(repo.getEmployees().size()));

            activityBody.getChildren().clear();
            if (repo.getActivity().isEmpty()) {
                activityBody.setAlignment(Pos.CENTER);
                activityBody.getChildren().add(emptyState());
            } else {
                VBox list = new VBox(18);
                list.setPadding(new Insets(10, 0, 0, 0));
                for (String entry : repo.getActivity()) {
                    list.getChildren().add(Theme.label(entry, 14, Theme.NAVY, false));
                }
                ScrollPane scroll = new ScrollPane(list);
                scroll.setFitToWidth(true);
                scroll.setHbarPolicy(ScrollPane.ScrollBarPolicy.NEVER);
                scroll.setStyle("-fx-background: transparent; -fx-background-color: transparent; -fx-padding: 0;");
                VBox.setVgrow(scroll, Priority.ALWAYS);
                activityBody.setAlignment(Pos.TOP_LEFT);
                activityBody.getChildren().add(scroll);
            }
        }

        private VBox emptyState() {
            StackPane circle = new StackPane(Icons.stroked(Color.web("#4A5A80"), 16, Icons.USERS));
            Theme.size(circle, 40, 40);
            circle.setStyle("-fx-background-color: #F1F3F9; -fx-background-radius: 20;");

            VBox box = new VBox(8, circle,
                    Theme.label("No activity to display", 11, Theme.NAVY, true),
                    Theme.label("Add, modify or remove an employee and it will appear here.", 9, Theme.MUTED, false));
            box.setAlignment(Pos.CENTER);
            return box;
        }
    }

    static class EmployeeForm extends VBox {
        final TextField fullName = new TextField();
        final TextField employeeId = new TextField();
        final TextField age = new TextField();
        final DatePicker dob = new DatePicker();
        final ComboBox<String> gender = new ComboBox<>();
        final TextField contact = new TextField();
        final TextField email = new TextField();
        final TextArea address = new TextArea();
        final ComboBox<String> department = new ComboBox<>();
        final TextField position = new TextField();
        final DatePicker dateHired = new DatePicker();

        private final List<Control> all;
        private final Label errorLabel = new Label();

        EmployeeForm() {
            gender.getItems().addAll("Male", "Female", "Prefer not to say");
            gender.setPromptText("Select gender");

            department.getItems().addAll("Human Resources", "Finance", "Information Technology",
                    "Operations", "Sales", "Marketing", "Administration");
            department.setEditable(true);
            department.setPromptText("Select or type a department");

            age.setTextFormatter(new TextFormatter<String>(c ->
                    c.getControlNewText().matches("\\d{0,3}") ? c : null));

            for (DatePicker dp : Arrays.asList(dob, dateHired)) {
                dp.setConverter(dateConverter());
                dp.setPromptText("MM/DD/YYYY");
                dp.setDayCellFactory(p -> new DateCell() {
                    @Override
                    public void updateItem(LocalDate item, boolean empty) {
                        super.updateItem(item, empty);
                        setDisable(empty || item.isAfter(LocalDate.now()));
                    }
                });
            }

            fullName.setPromptText("e.g. Juan Dela Cruz");
            employeeId.setPromptText("e.g. EMP-001");
            age.setPromptText("e.g. 28");
            contact.setPromptText("e.g. 09123456789");
            email.setPromptText("e.g. juandelacruz@gmail.com");
            address.setPromptText("House no., street, barangay, city, province");
            address.setPrefRowCount(3);
            address.setWrapText(true);
            position.setPromptText("e.g. Payroll Officer");

            all = Arrays.asList(fullName, employeeId, age, dob, gender, contact, email,
                    address, department, position, dateHired);

            for (Control c : all) {
                c.setMaxWidth(Double.MAX_VALUE);
                Theme.styleField(c);
                if (c instanceof TextInputControl) {
                    ((TextInputControl) c).textProperty().addListener((o, a, b) -> Theme.setInvalid(c, false));
                } else if (c instanceof DatePicker) {
                    ((DatePicker) c).valueProperty().addListener((o, a, b) -> Theme.setInvalid(c, false));
                } else if (c instanceof ComboBox) {
                    ((ComboBox<?>) c).valueProperty().addListener((o, a, b) -> Theme.setInvalid(c, false));
                }
            }
            department.getEditor().textProperty().addListener((o, a, b) -> Theme.setInvalid(department, false));

            GridPane personal = Theme.twoColumnGrid(18, 17);
            personal.add(field("Full Name *", fullName), 0, 0);
            personal.add(field("Employee ID *", employeeId), 1, 0);
            personal.add(field("Age *", age), 0, 1);
            personal.add(field("Date of Birth *", dob), 1, 1);
            personal.add(field("Gender *", gender), 0, 2);
            personal.add(field("Contact Number *", contact), 1, 2);
            personal.add(field("Email Address *", email), 0, 3, 2, 1);
            personal.add(field("Home Address *", address), 0, 4, 2, 1);

            GridPane employment = Theme.twoColumnGrid(18, 17);
            employment.add(field("Department *", department), 0, 0);
            employment.add(field("Position *", position), 1, 0);
            employment.add(field("Date Hired *", dateHired), 0, 1);

            errorLabel.setWrapText(true);
            errorLabel.setVisible(false);
            errorLabel.setManaged(false);
            errorLabel.setMaxWidth(Double.MAX_VALUE);
            errorLabel.setStyle(Theme.FONT + "-fx-font-size: 11px; -fx-text-fill: " + Theme.ERROR + ";"
                    + "-fx-background-color: #FDECEC; -fx-background-radius: 8; -fx-padding: 10 14;");

            getChildren().addAll(
                    Theme.sectionCard("Personal Information", personal),
                    Theme.sectionCard("Employment Information", employment),
                    errorLabel);
            setSpacing(16);
        }

        private static VBox field(String label, Control control) {
            VBox box = new VBox(7, Theme.label(label, 14, "#3A4A70", true), control);
            box.setMaxWidth(Double.MAX_VALUE);
            return box;
        }

        private static StringConverter<LocalDate> dateConverter() {
            return new StringConverter<LocalDate>() {
                @Override
                public String toString(LocalDate d) {
                    return d == null ? "" : Employee.DATE_FMT.format(d);
                }

                @Override
                public LocalDate fromString(String s) {
                    if (s == null || s.trim().isEmpty()) return null;
                    try {
                        return LocalDate.parse(s.trim(), Employee.DATE_FMT);
                    } catch (DateTimeParseException e) {
                        return null;
                    }
                }
            };
        }

        private String departmentText() {
            String t = department.getEditor().getText();
            return t == null ? "" : t.trim();
        }

        private void bad(List<String> errors, Control c, String message) {
            if (errors.isEmpty()) c.requestFocus();
            errors.add(message);
            Theme.setInvalid(c, true);
        }

        List<String> validate(UserRepository repo, Employee editing) {
            List<String> errors = new ArrayList<>();
            all.forEach(c -> Theme.setInvalid(c, false));
            LocalDate today = LocalDate.now();

            String name = fullName.getText().trim();
            if (name.isEmpty()) {
                bad(errors, fullName, "Full Name is required.");
            } else if (name.length() < 2 || !name.matches("^\\p{L}[\\p{L} .'-]*$")) {
                bad(errors, fullName, "Full Name may contain only letters, spaces, periods, apostrophes and hyphens.");
            }

            String id = employeeId.getText().trim();
            if (id.isEmpty()) {
                bad(errors, employeeId, "Employee ID is required.");
            } else if (!id.matches("^[A-Za-z0-9-]{3,20}$")) {
                bad(errors, employeeId, "Employee ID must be 3–20 characters (letters, numbers and hyphens only).");
            } else if (repo.idTaken(id, editing)) {
                bad(errors, employeeId, "Employee ID \"" + id + "\" is already used by another employee.");
            }

            Integer ageVal = null;
            String ageText = age.getText().trim();
            if (ageText.isEmpty()) {
                bad(errors, age, "Age is required.");
            } else {
                int a = Integer.parseInt(ageText);
                if (a < 18 || a > 100) bad(errors, age, "Age must be between 18 and 100.");
                else ageVal = a;
            }

            LocalDate birth = dob.getValue();
            if (birth == null) {
                bad(errors, dob, "Date of Birth is required (format MM/DD/YYYY).");
            } else if (birth.isAfter(today)) {
                bad(errors, dob, "Date of Birth cannot be in the future.");
            } else if (ageVal != null) {
                int actual = Period.between(birth, today).getYears();
                if (actual != ageVal) {
                    bad(errors, age, "Age (" + ageVal + ") does not match the Date of Birth (" + actual + " years old).");
                    Theme.setInvalid(dob, true);
                }
            }

            if (gender.getValue() == null) bad(errors, gender, "Gender is required.");

            String phone = contact.getText().trim().replaceAll("[\\s-]", "");
            if (phone.isEmpty()) {
                bad(errors, contact, "Contact Number is required.");
            } else if (!phone.matches("^(\\+?63|0)\\d{10}$")) {
                bad(errors, contact, "Contact Number must be a valid Philippine number (e.g. 09123456789 or +639123456789).");
            }

            String mail = email.getText().trim();
            if (mail.isEmpty()) {
                bad(errors, email, "Email Address is required.");
            } else if (!mail.matches("^[A-Za-z0-9._%+-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$")) {
                bad(errors, email, "Email Address is not valid (example: name@company.com).");
            }

            if (address.getText().trim().length() < 5) {
                bad(errors, address, "Home Address is required (at least 5 characters).");
            }
            if (departmentText().isEmpty()) bad(errors, department, "Department is required.");
            if (position.getText().trim().isEmpty()) bad(errors, position, "Position is required.");

            LocalDate hired = dateHired.getValue();
            if (hired == null) {
                bad(errors, dateHired, "Date Hired is required (format MM/DD/YYYY).");
            } else if (hired.isAfter(today)) {
                bad(errors, dateHired, "Date Hired cannot be in the future.");
            } else if (birth != null && !birth.isAfter(today) && hired.isBefore(birth.plusYears(18))) {
                bad(errors, dateHired, "Date Hired cannot be earlier than the employee's 18th birthday.");
            }

            return errors;
        }

        Employee build() {
            return new Employee(fullName.getText().trim(), employeeId.getText().trim().toUpperCase(),
                    Integer.parseInt(age.getText().trim()), dob.getValue(), gender.getValue(),
                    contact.getText().trim(), email.getText().trim(), address.getText().trim(),
                    departmentText(), position.getText().trim(), dateHired.getValue());
        }

        void fill(Employee e) {
            hideErrors();
            all.forEach(c -> Theme.setInvalid(c, false));
            fullName.setText(e.getFullName());
            employeeId.setText(e.getEmployeeId());
            age.setText(String.valueOf(e.getAge()));
            dob.setValue(e.getDob());
            gender.setValue(e.getGender());
            contact.setText(e.getContact());
            email.setText(e.getEmail());
            address.setText(e.getAddress());
            department.setValue(e.getDepartment());
            department.getEditor().setText(e.getDepartment());
            position.setText(e.getPosition());
            dateHired.setValue(e.getDateHired());
        }

        void clear() {
            for (TextInputControl t : Arrays.asList(fullName, employeeId, age, contact, email, address, position)) {
                t.clear();
            }
            for (DatePicker dp : Arrays.asList(dob, dateHired)) {
                dp.setValue(null);
                dp.getEditor().clear();
            }
            gender.setValue(null);
            department.setValue(null);
            department.getEditor().clear();
            all.forEach(c -> Theme.setInvalid(c, false));
            hideErrors();
        }

        void showErrors(List<String> errors) {
            StringBuilder sb = new StringBuilder("Please fix the following:");
            for (String e : errors) sb.append("\n•  ").append(e);
            errorLabel.setText(sb.toString());
            errorLabel.setVisible(true);
            errorLabel.setManaged(true);
        }

        void hideErrors() {
            errorLabel.setVisible(false);
            errorLabel.setManaged(false);
        }
    }

    static class SearchPanel extends VBox {
        private final UserRepository repo;
        private final Consumer<Employee> onSelected;
        private final TextField input = new TextField();
        private final ListView<Employee> results = new ListView<>();
        private final Label message = new Label();

        SearchPanel(UserRepository repo, Consumer<Employee> onSelected) {
            this.repo = repo;
            this.onSelected = onSelected;

            input.setPromptText("Search by Employee ID or Full Name");
            Theme.styleField(input);
            HBox.setHgrow(input, Priority.ALWAYS);

            Button searchBtn = Theme.button("Search", Theme.Kind.PRIMARY);
            searchBtn.setOnAction(e -> search());
            input.setOnAction(e -> search());

            HBox row = new HBox(10, input, searchBtn);
            row.setAlignment(Pos.CENTER_LEFT);

            results.setCellFactory(lv -> new ListCell<Employee>() {
                @Override
                protected void updateItem(Employee item, boolean empty) {
                    super.updateItem(item, empty);
                    setText(empty || item == null ? null
                            : item.getFullName() + "   ·   " + item.getEmployeeId()
                            + "   ·   " + item.getDepartment());
                }
            });
            results.getSelectionModel().selectedItemProperty().addListener((o, a, b) -> {
                if (b != null) {
                    setMessage("Selected: " + b.getFullName() + " (" + b.getEmployeeId() + ")", false);
                    onSelected.accept(b);
                }
            });
            showResults(false);

            setMessage("", false);
            getChildren().addAll(row, message, results);
            setSpacing(8);
        }

        private void setMessage(String text, boolean error) {
            message.setText(text);
            message.setStyle(Theme.FONT + "-fx-font-size: 11px; -fx-text-fill: "
                    + (error ? Theme.ERROR : Theme.MUTED) + ";");
        }

        private void showResults(boolean show) {
            results.setVisible(show);
            results.setManaged(show);
        }

        private void search() {
            String q = input.getText().trim();
            if (q.isEmpty()) {
                showResults(false);
                setMessage("Enter an Employee ID or Full Name to search.", true);
                return;
            }
            List<Employee> found = repo.search(q);
            if (found.isEmpty()) {
                showResults(false);
                setMessage("No matching employee found for \"" + q + "\".", true);
            } else if (found.size() == 1) {
                showResults(false);
                setMessage("1 employee found.", false);
                onSelected.accept(found.get(0));
            } else {
                results.getItems().setAll(found);
                results.setPrefHeight(Math.min(found.size(), 5) * 34 + 4);
                showResults(true);
                setMessage(found.size() + " employees found. Select one:", false);
            }
        }

        void reset() {
            input.clear();
            results.getItems().clear();
            showResults(false);
            setMessage("", false);
        }
    }

    static class AddPage extends ScrollPane {
        private final UserRepository repo;
        private final EmployeeForm form = new EmployeeForm();

        AddPage(UserRepository repo, Runnable back) {
            this.repo = repo;

            Label note = Theme.label("Fields marked * are required.", 12, Theme.MUTED, false);
            note.setWrapText(true);

            Button save = Theme.button("Save", Theme.Kind.PRIMARY);
            Button clear = Theme.button("Clear Form", Theme.Kind.SECONDARY);
            Button cancel = Theme.button("Cancel", Theme.Kind.SECONDARY);
            save.setOnAction(e -> save());
            clear.setOnAction(e -> form.clear());
            cancel.setOnAction(e -> back.run());

            Theme.setupScrollPage(this, new VBox(
                    Theme.pageHeader("Add User", "Register a new employee in PayNexa.", back),
                    note, form, Theme.buttonRow(save, clear, cancel)));
        }

        void reset() {
            form.clear();
            form.employeeId.setPromptText("e.g. " + repo.suggestNextId());
            setVvalue(0);
        }

        private void save() {
            List<String> errors = form.validate(repo, null);
            if (!errors.isEmpty()) {
                form.showErrors(errors);
                return;
            }
            form.hideErrors();

            Employee emp = form.build();
            Window w = getScene().getWindow();
            if (!UserDialogs.confirm(w, "Confirm new employee",
                    "Save this employee?\n\n" + emp.summary(), "Save")) {
                return;
            }
            try {
                repo.add(emp);
            } catch (IOException ex) {
                UserDialogs.error(w, "Employee was NOT saved", ex.getMessage());
                return;
            }
            UserDialogs.info(w, "Employee saved",
                    emp.getFullName() + " (" + emp.getEmployeeId() + ") was added successfully.");
            reset();
        }
    }

    static class ModifyPage extends ScrollPane {
        private final UserRepository repo;
        private final EmployeeForm form = new EmployeeForm();
        private final SearchPanel search;
        private Employee original;

        ModifyPage(UserRepository repo, Runnable back) {
            this.repo = repo;
            search = new SearchPanel(repo, this::load);

            Button save = Theme.button("Save Changes", Theme.Kind.PRIMARY);
            Button clear = Theme.button("Clear", Theme.Kind.SECONDARY);
            Button cancel = Theme.button("Cancel", Theme.Kind.SECONDARY);
            save.setOnAction(e -> save());
            clear.setOnAction(e -> form.clear());
            cancel.setOnAction(e -> back.run());
            save.disableProperty().bind(form.disableProperty());
            clear.disableProperty().bind(form.disableProperty());

            Theme.setupScrollPage(this, new VBox(
                    Theme.pageHeader("Modify User", "Search for an employee, then update their information.", back),
                    Theme.sectionCard("Employee Search", search),
                    form, Theme.buttonRow(save, clear, cancel)));
            form.setDisable(true);
        }

        void reset() {
            original = null;
            search.reset();
            form.clear();
            form.setDisable(true);
            setVvalue(0);
        }

        private void load(Employee e) {
            original = e;
            form.fill(e);
            form.setDisable(false);
        }

        private void save() {
            if (original == null) return;
            List<String> errors = form.validate(repo, original);
            if (!errors.isEmpty()) {
                form.showErrors(errors);
                return;
            }
            form.hideErrors();

            Employee updated = form.build();
            Window w = getScene().getWindow();
            String diff = original.changesTo(updated);
            if (diff.isEmpty()) {
                UserDialogs.info(w, "No changes", "Nothing was changed, so nothing was saved.");
                return;
            }
            if (!UserDialogs.confirm(w, "Confirm changes",
                    "Save these changes for " + original.getFullName() + "?\n\n" + diff, "Save changes")) {
                return;
            }
            try {
                repo.update(original, updated);
            } catch (IOException ex) {
                UserDialogs.error(w, "Changes were NOT saved", ex.getMessage());
                return;
            }
            UserDialogs.info(w, "Employee updated",
                    updated.getFullName() + " (" + updated.getEmployeeId() + ") was updated successfully.");
            original = updated;
            form.fill(updated);
        }
    }

    static class RemovePage extends ScrollPane {
        private final SearchPanel search;
        private final Label vName = value();
        private final Label vId = value();
        private final Label vDept = value();
        private final Label vPos = value();
        private final Label vEmail = value();
        private final Label vContact = value();
        private final Button removeBtn = Theme.button("Remove Employee", Theme.Kind.DANGER);
        private final UserRepository repo;
        private Employee selected;

        RemovePage(UserRepository repo, Runnable back) {
            this.repo = repo;
            search = new SearchPanel(repo, this::select);

            Label warning = new Label("⚠  Warning: removing an employee deletes their employee "
+ "record from PayNexa. This action cannot be undone.");
            warning.setWrapText(true);
            warning.setMaxWidth(Double.MAX_VALUE);
            warning.setStyle(Theme.FONT + "-fx-font-size: 13px; -fx-font-weight: bold; -fx-text-fill: #8A4B00;"
                    + "-fx-background-color: #FFF3E0; -fx-border-color: #F5C26B; -fx-border-radius: 11;"
                    + "-fx-background-radius: 10; -fx-padding: 12 16;");

            GridPane details = Theme.twoColumnGrid(18, 14);
            details.add(item("Full Name", vName), 0, 0);
            details.add(item("Employee ID", vId), 1, 0);
            details.add(item("Department", vDept), 0, 1);
            details.add(item("Position", vPos), 1, 1);
            details.add(item("Email Address", vEmail), 0, 2);
            details.add(item("Contact Number", vContact), 1, 2);

            Button cancel = Theme.button("Cancel", Theme.Kind.SECONDARY);
            cancel.setOnAction(e -> back.run());
            removeBtn.setOnAction(e -> remove());

            Theme.setupScrollPage(this, new VBox(
                    Theme.pageHeader("Remove User", "Search for an employee and remove their record.", back),
                    warning,
                    Theme.sectionCard("Employee Search", search),
                    Theme.sectionCard("Employee Details", details),
                    Theme.buttonRow(removeBtn, cancel)));
            reset();
        }

        private static Label value() {
            Label l = Theme.label("—", 16, Theme.NAVY, true);
            l.setWrapText(true);
            return l;
        }

        private static VBox item(String title, Label value) {
            return new VBox(5, Theme.label(title, 14, Theme.MUTED, false), value);
        }

        void reset() {
            selected = null;
            search.reset();
            for (Label l : Arrays.asList(vName, vId, vDept, vPos, vEmail, vContact)) l.setText("—");
            removeBtn.setDisable(true);
            setVvalue(0);
        }

        private void select(Employee e) {
            selected = e;
            vName.setText(e.getFullName());
            vId.setText(e.getEmployeeId());
            vDept.setText(e.getDepartment());
            vPos.setText(e.getPosition());
            vEmail.setText(e.getEmail());
            vContact.setText(e.getContact());
            removeBtn.setDisable(false);
        }

        private void remove() {
            if (selected == null) return;
            Window w = getScene().getWindow();
            Employee e = selected;

            String body = "You are about to remove this employee:\n\n"
                    + "Full name:  " + e.getFullName() + "\n"
                    + "Employee ID:  " + e.getEmployeeId() + "\n"
                    + "Department:  " + e.getDepartment() + "\n"
                    + "Position:  " + e.getPosition() + "\n\n"
                    + "Their employee record will be removed from PayNexa.\n"
                    + "This action cannot be undone.";
            if (!UserDialogs.confirm(w, "Remove employee?", body, "Yes, remove")) return;

            try {
                repo.remove(e);
            } catch (IOException ex) {
                UserDialogs.error(w, "Employee was NOT removed", ex.getMessage());
                return;
            }
            UserDialogs.info(w, "Employee removed",
                    e.getFullName() + " (" + e.getEmployeeId() + ") was removed from the system.");
            reset();
        }
    }

    static class UserConfigView extends StackPane {
        private final VBox mainPage;
        private final AddPage addPage;
        private final ModifyPage modifyPage;
        private final RemovePage removePage;
        private final ViewUsersPage viewUsersPage;

        UserConfigView(UserRepository repo) {
            addPage = new AddPage(repo, this::showMain);
            modifyPage = new ModifyPage(repo, this::showMain);
            removePage = new RemovePage(repo, this::showMain);
            viewUsersPage = new ViewUsersPage(repo, this::showMain);

            mainPage = buildMainPage();
            setStyle("-fx-background-color: " + Theme.BG + ";");
            showMain();
        }

        void showMain() { getChildren().setAll(mainPage); }

        void showAdd() { addPage.reset(); getChildren().setAll(addPage); }

        void showModify() { modifyPage.reset(); getChildren().setAll(modifyPage); }

        void showRemove() { removePage.reset(); getChildren().setAll(removePage); }

        void showViewUsers() { viewUsersPage.refresh(); getChildren().setAll(viewUsersPage);
}

        private VBox buildMainPage() {
            HBox banner = Theme.banner(new VBox(8,
                    Theme.label("User Configuration", 24, Theme.NAVY, true),
                    Theme.label("Manage employee accounts and system access for PayNexa.", 13.0, Theme.MUTED, false)));

            HBox cards = new HBox(16,

                    actionCard(Icons.USERS, "View Users",
                                             "View the users within the organization.", this::showViewUsers),
                    actionCard(Icons.USER_PLUS, "Add user",
                            "Add a new employee profile and employment details.", this::showAdd),
                    actionCard(Icons.USER_EDIT, "Modify user",
                            "Update employee details and manage account information.", this::showModify),
                    actionCard(Icons.USER_MINUS, "Remove user",
                            "Remove an employee profile that is no longer needed.", this::showRemove));
            VBox.setMargin(cards, new Insets(28, 0, 0, 0));
            for (Node n : cards.getChildren()) {
                HBox.setHgrow(n, Priority.ALWAYS);
                ((Region) n).setMaxWidth(Double.MAX_VALUE);
                ((Region) n).setPrefWidth(10);
            }

            VBox page = new VBox(18, banner, cards, Theme.spacer(),
                    Theme.label("Only administrators can manage users and system access.", 8.5, Theme.MUTED, false));
            page.setPadding(new Insets(22, 22, 14, 22));
            page.setStyle("-fx-background-color: white;");
            return page;
        }

        private VBox actionCard(String[] icon, String heading, String description, Runnable action) {
            StackPane tile = new StackPane(Icons.stroked(Color.web(Theme.NAVY), 28, 1.8, icon));
            Theme.size(tile, 56, 56);
            tile.setStyle("-fx-background-color: #EEF0F9; -fx-background-radius: 12;");

            Label h = Theme.label(heading, 20, Theme.NAVY, true);
            Label d = Theme.label(description, 13.5, Theme.MUTED, false);
            d.setWrapText(true);

            HBox footer = new HBox(Theme.label(heading, 13, Theme.NAVY, true), Theme.spacer(),
                    Icons.stroked(Color.web(Theme.NAVY), 24, 2.1, Icons.ARROW_RIGHT));
            footer.setAlignment(Pos.CENTER_LEFT);

            VBox card = new VBox(10, tile, h, d, Theme.spacer(), footer);
            VBox.setMargin(h, new Insets(12, 0, 0, 0));
            card.setPadding(new Insets(22));
            card.setPrefHeight(270);
            card.setMinHeight(270);
            card.setStyle(Theme.CARD);
            card.setCursor(Cursor.HAND);
            card.setOnMouseEntered(e -> card.setStyle(Theme.CARD_HOVER));
            card.setOnMouseExited(e -> card.setStyle(Theme.CARD));
            card.setOnMouseClicked(e -> action.run());
            return card;
        }
    }

static class ViewUsersPage extends VBox {

    private final UserRepository repo;

    private final TableView<Employee> table = new TableView<>();

    private final Runnable backAction;

    ViewUsersPage(UserRepository repo, Runnable backAction) {
        this.repo = repo;
        this.backAction = backAction;

        Label heading = Theme.label(
                "View Users", 26, Theme.NAVY, true);

        Label subtitle = Theme.label(
                "View all employee profiles registered in PayNexa.",
                13, Theme.MUTED, false);

        TableColumn<Employee, String> idColumn =
                new TableColumn<>("Employee ID");
        idColumn.setCellValueFactory(data ->
                new javafx.beans.property.ReadOnlyStringWrapper(
                        data.getValue().getEmployeeId()));

        TableColumn<Employee, String> nameColumn =
                new TableColumn<>("Full Name");
        nameColumn.setCellValueFactory(data ->
                new javafx.beans.property.ReadOnlyStringWrapper(
                        data.getValue().getFullName()));

        TableColumn<Employee, String> departmentColumn =
                new TableColumn<>("Department");
        departmentColumn.setCellValueFactory(data ->
                new javafx.beans.property.ReadOnlyStringWrapper(
                        data.getValue().getDepartment()));

        TableColumn<Employee, String> positionColumn =
                new TableColumn<>("Position");
        positionColumn.setCellValueFactory(data ->
                new javafx.beans.property.ReadOnlyStringWrapper(
                        data.getValue().getPosition()));

        TableColumn<Employee, String> emailColumn =
                new TableColumn<>("Email");
        emailColumn.setCellValueFactory(data ->
                new javafx.beans.property.ReadOnlyStringWrapper(
                        data.getValue().getEmail()));

        table.getColumns().addAll(
                idColumn,
                nameColumn,
                departmentColumn,
                positionColumn,
                emailColumn
        );

        table.setColumnResizePolicy(
                TableView.CONSTRAINED_RESIZE_POLICY_FLEX_LAST_COLUMN);

        table.setPrefHeight(450);

        Button refreshButton = Theme.button(
                "Refresh Users", Theme.Kind.PRIMARY);

        Button backButton = Theme.button(
                "Back", Theme.Kind.SECONDARY);

        refreshButton.setOnAction(e -> refresh());
        backButton.setOnAction(e -> backAction.run());

        VBox card = new VBox(
                15,
                Theme.label("Registered Employee Profiles",
                        18, Theme.NAVY, true),
                table,
                Theme.buttonRow(backButton, refreshButton)
        );

        card.setPadding(new Insets(22));
        card.setStyle(Theme.CARD);

        getChildren().addAll(heading, subtitle, card);
        setSpacing(18);
        setPadding(new Insets(28));
        setStyle("-fx-background-color: " + Theme.BG + ";");

        refresh();
    }

    void refresh() {
        table.getItems().setAll(repo.getEmployees());
    }
}
    static class PayrollView extends VBox {

        private final ComboBox<employeeDB.EmployeeRecord> employeeBox = new ComboBox<>();
        private final DatePicker startDate = new DatePicker();
        private final DatePicker endDate = new DatePicker();
        private final TextField basicSalary = new TextField();

        private final VBox allowanceRowsBox = new VBox(8);
        private final VBox deductionRowsBox = new VBox(8);

        private final java.util.List<ItemRow> allowanceRows = new java.util.ArrayList<>();
        private final java.util.List<ItemRow> deductionRows = new java.util.ArrayList<>();

        private final Label totalAllowanceLabel = Theme.label("₱0.00", 15, Theme.NAVY, true);
        private final Label totalDeductionLabel = Theme.label("₱0.00", 15, Theme.ERROR, true);
        private final Label grossValue = Theme.label("₱0.00", 18, Theme.NAVY, true);
        private final Label netValue = Theme.label("₱0.00", 18, Theme.NAVY, true);

        private final TableView<PayrollDB.CategoryExtreme> extremesTable = new TableView<>();
        private final TableView<PayrollDB.PayrollRecord> table = new TableView<>();

        private static class ItemRow {
            final ComboBox<String> nameBox = new ComboBox<>();
            final TextField amountField = new TextField();
            final HBox container;

            ItemRow(java.util.List<String> presets, Runnable onChange, java.util.function.Consumer<ItemRow> onRemove){
                nameBox.getItems().addAll(presets);
                nameBox.setEditable(true);
                nameBox.setPromptText("Item description");
                nameBox.setPrefWidth(240);
                Theme.styleField(nameBox);

                amountField.setPromptText("Amount (₱)");
                amountField.setPrefWidth(150);
                Theme.styleField(amountField);

                Button removeBtn = Theme.button("✕", Theme.Kind.DANGER);
                removeBtn.setStyle(removeBtn.getStyle() + "-fx-padding: 8 12;");

                nameBox.getEditor().textProperty().addListener((o, a, b) -> onChange.run());
                amountField.textProperty().addListener((o, a, b) -> onChange.run());
                removeBtn.setOnAction(e -> onRemove.accept(this));

                container = new HBox(10, nameBox, amountField, removeBtn);
                container.setAlignment(Pos.CENTER_LEFT);
            }
        }

        PayrollView() {
            Label heading = Theme.label("Payroll Management", 26, Theme.NAVY, true);
            Label subtitle = Theme.label(
                "Generate itemized employee payroll and inspect compensation extremes across categories.",
                13, Theme.MUTED, false);

            employeeBox.setItems(FXCollections.observableArrayList(employeeDB.getAllEmployees()));
            employeeBox.setPromptText("Select employee");
            employeeBox.setMaxWidth(Double.MAX_VALUE);
            employeeBox.setConverter(new StringConverter<>() {
                @Override
                public String toString(employeeDB.EmployeeRecord employee) {
                    return employee == null ? "" : employee.fullName() + " (" + employee.employeeId() + ")";
                }

                @Override
                public employeeDB.EmployeeRecord fromString(String text) {
                    return null;
                }
            });

            startDate.setPromptText("Pay period start");
            endDate.setPromptText("Pay period end");
            startDate.setMaxWidth(Double.MAX_VALUE);
            endDate.setMaxWidth(Double.MAX_VALUE);

            basicSalary.setPromptText("Enter basic salary");
            Theme.styleField(basicSalary);
            basicSalary.textProperty().addListener((o, a, b) -> updateTotals());

            GridPane baseForm = Theme.twoColumnGrid(16, 14);
            baseForm.add(field("Employee *", employeeBox), 0, 0, 2, 1);
            baseForm.add(field("Pay Period Start *", startDate), 0, 1);
            baseForm.add(field("Pay Period End *", endDate), 1, 1);
            baseForm.add(field("Basic Salary (₱) *", basicSalary), 0, 2, 2, 1);

            // Dynamic Allowances Section
            Button addAllowanceBtn = Theme.button("+ Add Allowance", Theme.Kind.SECONDARY);
            addAllowanceBtn.setOnAction(e -> addAllowanceRow("", ""));
            VBox allowanceSection = new VBox(10,
                                             new HBox(12, Theme.label("Allowances", 15, Theme.NAVY, true), Theme.spacer(), addAllowanceBtn),
                                             allowanceRowsBox);
            allowanceSection.setPadding(new Insets(14));
            allowanceSection.setStyle("-fx-background-color: #F8F9FD; -fx-background-radius: 8; -fx-border-color: #E3E6EF; -fx-border-radius: 8;");

            // Dynamic Deductions Section
            Button addDeductionBtn = Theme.button("+ Add Deduction", Theme.Kind.SECONDARY);
            addDeductionBtn.setOnAction(e -> addDeductionRow("", ""));
            VBox deductionSection = new VBox(10,
                                             new HBox(12, Theme.label("Deductions", 15, Theme.NAVY, true), Theme.spacer(), addDeductionBtn),
                                             deductionRowsBox);
            deductionSection.setPadding(new Insets(14));
            deductionSection.setStyle("-fx-background-color: #FDF8F8; -fx-background-radius: 8; -fx-border-color: #EFE3E3; -fx-border-radius: 8;");

            HBox totals = new HBox(32,
                                   new VBox(4, Theme.label("Total Allowances", 12, Theme.MUTED, false), totalAllowanceLabel),
                                   new VBox(4, Theme.label("Total Deductions", 12, Theme.MUTED, false), totalDeductionLabel),
                                   new VBox(4, Theme.label("Gross Pay", 12, Theme.MUTED, false), grossValue),
                                   new VBox(4, Theme.label("Net Pay", 12, Theme.MUTED, false), netValue));

            Button generate = Theme.button("Generate Payroll", Theme.Kind.PRIMARY);
            Button clear = Theme.button("Clear Form", Theme.Kind.SECONDARY);
            generate.setOnAction(e -> generatePayroll());
            clear.setOnAction(e -> clearForm());

            VBox formCard = new VBox(16,
                                     Theme.label("Generate Employee Payroll", 18, Theme.NAVY, true),
                                     baseForm,
                                     allowanceSection,
                                     deductionSection,
                                     totals,
                                     Theme.buttonRow(generate, clear));
            formCard.setPadding(new Insets(22));
            formCard.setStyle(Theme.CARD);

            // Compensation Extremes Card
            setupExtremesTable();
            VBox extremesCard = new VBox(12,
                                         Theme.label("Compensation High & Low by Category", 18, Theme.NAVY, true),
                                         Theme.label("Automatically checks the highest and lowest recorded amounts per payroll category.", 12.5, Theme.MUTED, false),
                                         extremesTable);
            extremesCard.setPadding(new Insets(22));
            extremesCard.setStyle(Theme.CARD);

            // Payroll Records Card
            setupTable();
            Button viewItemsBtn = Theme.button("View Item Breakdown", Theme.Kind.SECONDARY);
            Button refreshBtn = Theme.button("Refresh Records", Theme.Kind.PRIMARY);
            Button deleteBtn = Theme.button("Delete Selected", Theme.Kind.DANGER);

            viewItemsBtn.setOnAction(e -> viewSelectedBreakdown());
            refreshBtn.setOnAction(e -> refresh());
            deleteBtn.setOnAction(e -> deleteSelected());

            VBox recordsCard = new VBox(15,
                                        Theme.label("Payroll Records", 18, Theme.NAVY, true),
                                        table,
                                        Theme.buttonRow(viewItemsBtn, refreshBtn, deleteBtn));
            recordsCard.setPadding(new Insets(22));
            recordsCard.setStyle(Theme.CARD);

            VBox content = new VBox(18, heading, subtitle, formCard, extremesCard, recordsCard);
            content.setPadding(new Insets(5));

            ScrollPane scrollPane = new ScrollPane(content);
            scrollPane.setFitToWidth(true);
            scrollPane.setHbarPolicy(ScrollPane.ScrollBarPolicy.NEVER);
            scrollPane.setStyle("-fx-background: " + Theme.BG + "; -fx-background-color: transparent;");

            setSpacing(18);
            setPadding(new Insets(28));
            setStyle("-fx-background-color: " + Theme.BG + ";");
            getChildren().add(scrollPane);
            VBox.setVgrow(scrollPane, Priority.ALWAYS);

            // Start with 1 blank row each
            addAllowanceRow("Transportation Allowance", "");
            addDeductionRow("SSS Contribution", "");
            refresh();
        }

        private void addAllowanceRow(String defaultName, String defaultAmount) {
            java.util.List<String> presets = java.util.List.of(
                "Transportation Allowance", "Meal Allowance", "Rice Subsidy",
                "Clothing Allowance", "Overtime Pay", "Performance Bonus"
            );
            ItemRow row = new ItemRow(presets, this::updateTotals, r -> {
                allowanceRows.remove(r);
                allowanceRowsBox.getChildren().remove(r.container);
                updateTotals();
            });
            row.nameBox.getEditor().setText(defaultName);
            row.amountField.setText(defaultAmount);
            allowanceRows.add(row);
            allowanceRowsBox.getChildren().add(row.container);
        }

        private void addDeductionRow(String defaultName, String defaultAmount) {
            List<String> presets = List.of(
                "SSS Contribution", "PhilHealth", "Pag-IBIG Fund",
                "Withholding Tax", "Late / Undertime", "Cash Advance / Loan"
            );
            ItemRow row = new ItemRow(presets, this::updateTotals, r -> {
                deductionRows.remove(r);
                deductionRowsBox.getChildren().remove(r.container);
                updateTotals();
            });
            row.nameBox.getEditor().setText(defaultName);
            row.amountField.setText(defaultAmount);
            deductionRows.add(row);
            deductionRowsBox.getChildren().add(row.container);
        }
        private static VBox field(String label, Control control) {
            return new VBox(7, Theme.label(label, 13, Theme.NAVY, true), control);
        }
        private void updateTotals() {
            try {
                double basic = parseAmount(basicSalary.getText());
                double totalAllow = sumRows(allowanceRows);
                double totalDeduct = sumRows(deductionRows);
                double gross = basic + totalAllow;
                double net = gross - totalDeduct;
                totalAllowanceLabel.setText(String.format("₱%,.2f", totalAllow));
                totalDeductionLabel.setText(String.format("₱%,.2f", totalDeduct));
                grossValue.setText(String.format("₱%,.2f", gross));
                netValue.setText(String.format("₱%,.2f", net));
            } catch (NumberFormatException ex) {
                totalAllowanceLabel.setText("₱0.00");
                totalDeductionLabel.setText("₱0.00");
                grossValue.setText("₱0.00");
                netValue.setText("₱0.00");
            }
        }
        private double sumRows(java.util.List<ItemRow> rows) {
            double sum = 0;
            for (ItemRow r : rows) {
                sum += parseAmount(r.amountField.getText());
            }
            return sum;
        }
        private double parseAmount(String text) {
            if (text == null || text.isBlank()) return 0;
            double value = Double.parseDouble(text.trim());
            if (!Double.isFinite(value) || value < 0) {
                throw new NumberFormatException();
            }
            return value;
        }
        private void setupExtremesTable() {
            TableColumn<PayrollDB.CategoryExtreme, String> catCol = new TableColumn<>("Payroll Category");
            catCol.setCellValueFactory(d -> new javafx.beans.property.ReadOnlyStringWrapper(d.getValue().category()));
            TableColumn<PayrollDB.CategoryExtreme, String> highCol = new TableColumn<>("Highest Amount");
            highCol.setCellValueFactory(d -> new javafx.beans.property.ReadOnlyStringWrapper(
                String.format("₱%,.2f (%s)", d.getValue().highestAmount(), d.getValue().highestEmployee())));
            TableColumn<PayrollDB.CategoryExtreme, String> lowCol = new TableColumn<>("Lowest Amount");
            lowCol.setCellValueFactory(d -> new javafx.beans.property.ReadOnlyStringWrapper(
                String.format("₱%,.2f (%s)", d.getValue().lowestAmount(), d.getValue().lowestEmployee())));
            extremesTable.getColumns().addAll(catCol, highCol, lowCol);
            extremesTable.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY_FLEX_LAST_COLUMN);
            extremesTable.setPrefHeight(195);
        }
        private void setupTable() {
            TableColumn<PayrollDB.PayrollRecord, String> id = new TableColumn<>("Employee ID");
            id.setCellValueFactory(d -> new javafx.beans.property.ReadOnlyStringWrapper(d.getValue().employeeId()));
            TableColumn<PayrollDB.PayrollRecord, String> name = new TableColumn<>("Employee");
            name.setCellValueFactory(d -> new javafx.beans.property.ReadOnlyStringWrapper(d.getValue().employeeName()));
            TableColumn<PayrollDB.PayrollRecord, String> period = new TableColumn<>("Pay Period");
            period.setCellValueFactory(d -> new javafx.beans.property.ReadOnlyStringWrapper(
                d.getValue().payPeriodStart() + " to " + d.getValue().payPeriodEnd()));
            TableColumn<PayrollDB.PayrollRecord, String> allow = moneyColumn("Allowances", PayrollDB.PayrollRecord::allowances);
            TableColumn<PayrollDB.PayrollRecord, String> deduct = moneyColumn("Deductions", PayrollDB.PayrollRecord::deductions);
            TableColumn<PayrollDB.PayrollRecord, String> gross = moneyColumn("Gross Pay", PayrollDB.PayrollRecord::grossPay);
            TableColumn<PayrollDB.PayrollRecord, String> net = moneyColumn("Net Pay", PayrollDB.PayrollRecord::netPay);
            table.getColumns().addAll(id, name, period, allow, deduct, gross, net);
            table.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY_FLEX_LAST_COLUMN);
            table.setPrefHeight(300);
        }
        private TableColumn<PayrollDB.PayrollRecord, String> moneyColumn(
            String title, java.util.function.ToDoubleFunction<PayrollDB.PayrollRecord> getter) {
            TableColumn<PayrollDB.PayrollRecord, String> column = new TableColumn<>(title);
            column.setCellValueFactory(data -> new javafx.beans.property.ReadOnlyStringWrapper(
                String.format("₱%,.2f", getter.applyAsDouble(data.getValue()))));
            return column;
        }
        void refresh() {
            employeeBox.setItems(FXCollections.observableArrayList(employeeDB.getAllEmployees()));
            table.getItems().setAll(PayrollDB.getAllPayroll());
            extremesTable.getItems().setAll(PayrollDB.getCompensationExtremes());
        }
        private void generatePayroll() {
            employeeDB.EmployeeRecord employee = employeeBox.getValue();
            if (employee == null) {
                UserDialogs.error(getScene().getWindow(), "Missing Employee", "Please select an employee.");
                return;
            }
            if (startDate.getValue() == null || endDate.getValue() == null) {
                UserDialogs.error(getScene().getWindow(), "Missing Pay Period", "Please select both pay period dates.");
                return;
            }
            if (endDate.getValue().isBefore(startDate.getValue())) {
                UserDialogs.error(getScene().getWindow(), "Invalid Pay Period", "The end date cannot be before the start date.");
                return;
            }
            try {
                double basic = parseAmount(basicSalary.getText());
                if (basic <= 0) throw new NumberFormatException();
                java.util.List<PayrollDB.PayrollItem> items = new java.util.ArrayList<>();
                for (ItemRow row : allowanceRows) {
                    double amt = parseAmount(row.amountField.getText());
                    String desc = row.nameBox.getEditor().getText().trim();
                    if (amt > 0) {
                        if (desc.isEmpty()) desc = "General Allowance";
                        items.add(new PayrollDB.PayrollItem(0, 0, "ALLOWANCE", desc, amt));
                    }
                }
                for (ItemRow row : deductionRows) {
                    double amt = parseAmount(row.amountField.getText());
                    String desc = row.nameBox.getEditor().getText().trim();
                    if (amt > 0) {
                        if (desc.isEmpty()) desc = "General Deduction";
                        items.add(new PayrollDB.PayrollItem(0, 0, "DEDUCTION", desc, amt));
                    }
                }
                boolean saved = PayrollDB.addPayrollWithItems(
                    employee.employeeId(),
                    startDate.getValue().toString(),
                    endDate.getValue().toString(),
                    basic,
                    items
                );
                if (!saved) {
                    UserDialogs.error(getScene().getWindow(), "Payroll Not Saved",
                                      "Could not save payroll. Ensure net pay is not negative and no duplicate pay period exists for this employee.");
                    return;
                }
                UserDialogs.info(getScene().getWindow(), "Payroll Generated",
                                 "Itemized payroll for " + employee.fullName() + " was generated successfully.");
                clearForm();
                refresh();
            } catch (NumberFormatException ex) {
                UserDialogs.error(getScene().getWindow(), "Invalid Amount",
                                  "Enter valid positive numbers for basic salary, allowances, and deductions.");
            }
        }
        private void viewSelectedBreakdown() {
            PayrollDB.PayrollRecord selected = table.getSelectionModel().getSelectedItem();
            if (selected == null) {
                UserDialogs.error(getScene().getWindow(), "No Record Selected", "Select a payroll record to view its items.");
                return;
            }
            StringBuilder sb = new StringBuilder();
            sb.append("Employee: ").append(selected.employeeName()).append(" (").append(selected.employeeId()).append(")\n");
            sb.append("Period: ").append(selected.payPeriodStart()).append(" to ").append(selected.payPeriodEnd()).append("\n");
            sb.append(String.format("Basic Salary: ₱%,.2f\n\n", selected.basicSalary()));
            sb.append("--- ALLOWANCES ---\n");
            selected.items().stream().filter(i -> "ALLOWANCE".equals(i.type()))
                .forEach(i -> sb.append(String.format("• %s: ₱%,.2f\n", i.name(), i.amount())));
            sb.append(String.format("Total Allowances: ₱%,.2f\n\n", selected.allowances()));
            sb.append("--- DEDUCTIONS ---\n");
            selected.items().stream().filter(i -> "DEDUCTION".equals(i.type()))
                .forEach(i -> sb.append(String.format("• %s: ₱%,.2f\n", i.name(), i.amount())));
            sb.append(String.format("Total Deductions: ₱%,.2f\n\n", selected.deductions()));
            sb.append(String.format("GROSS PAY: ₱%,.2f\nNET PAY: ₱%,.2f", selected.grossPay(), selected.netPay()));
            UserDialogs.info(getScene().getWindow(), "Payroll Item Breakdown", sb.toString());
        }
        private void deleteSelected() {
            PayrollDB.PayrollRecord selected = table.getSelectionModel().getSelectedItem();
            if (selected == null) {
                UserDialogs.error(getScene().getWindow(), "No Record Selected", "Please select a payroll record first.");
                return;
            }
            boolean confirmed = UserDialogs.confirm(
                getScene().getWindow(),
                "Delete Payroll",
                "Are you sure you want to delete this payroll record and its itemized entries?",
                "Delete");
            if (!confirmed) return;
            PayrollDB.deletePayroll(selected.id());
            refresh();
            UserDialogs.info(getScene().getWindow(), "Payroll Deleted", "The payroll record was deleted successfully.");
        }
        private void clearForm() {
            employeeBox.setValue(null);
            startDate.setValue(null);
            endDate.setValue(null);
            basicSalary.clear();
            allowanceRows.clear();
            allowanceRowsBox.getChildren().clear();
            deductionRows.clear();
            deductionRowsBox.getChildren().clear();
            addAllowanceRow("Transportation Allowance", "");
            addDeductionRow("SSS Contribution", "");
            updateTotals();
        }
    }
}
