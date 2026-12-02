
package org.paynexa;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDate;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;

public class AttendanceDB {

    private static final DateTimeFormatter TIME_FORMAT =
            DateTimeFormatter.ofPattern("HH:mm:ss");

    public record AttendanceRecord(
            int id,
            String employeeId,
            String employeeName,
            String date,
            String timeIn,
            String timeOut,
            String status
    ) {}

    public static void initialize() {
        String sql = """
            CREATE TABLE IF NOT EXISTS attendance (
                id INTEGER PRIMARY KEY AUTOINCREMENT,
                employee_id TEXT NOT NULL,
                attendance_date TEXT NOT NULL,
                time_in TEXT,
                time_out TEXT,
                status TEXT DEFAULT 'Present',
                UNIQUE(employee_id, attendance_date)
            );
            """;

        try (Connection conn = Database.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.executeUpdate();

        } catch (SQLException e) {
            throw new RuntimeException(
                    "Failed to initialize attendance database", e
            );
        }
    }

    // EMPLOYEE TIME IN
    public static boolean timeIn(String employeeId) {

        String sql = """
            INSERT OR IGNORE INTO attendance
                (employee_id, attendance_date, time_in, status)
            VALUES (?, ?, ?, 'Present');
            """;

        try (Connection conn = Database.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setString(1, employeeId);
            pstmt.setString(2, LocalDate.now().toString());
            pstmt.setString(3,
                    LocalTime.now().format(TIME_FORMAT));

            return pstmt.executeUpdate() == 1;

        } catch (SQLException e) {
            throw new RuntimeException("Error recording time in", e);
        }
    }

    // EMPLOYEE TIME OUT
    public static boolean timeOut(String employeeId) {

        String sql = """
            UPDATE attendance
            SET time_out = ?
            WHERE employee_id = ?
              AND attendance_date = ?
              AND time_out IS NULL;
            """;

        try (Connection conn = Database.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setString(1,
                    LocalTime.now().format(TIME_FORMAT));
            pstmt.setString(2, employeeId);
            pstmt.setString(3, LocalDate.now().toString());

            return pstmt.executeUpdate() == 1;

        } catch (SQLException e) {
            throw new RuntimeException("Error recording time out", e);
        }
    }

    // GET LOGGED-IN EMPLOYEE ATTENDANCE
    public static List<AttendanceRecord> getEmployeeAttendance(
            String employeeId) {

        String sql = """
            SELECT a.id, a.employee_id, e.full_name,
                   a.attendance_date, a.time_in,
                   a.time_out, a.status
            FROM attendance a
            LEFT JOIN employees e
                ON a.employee_id = e.employee_id
            WHERE a.employee_id = ?
            ORDER BY a.attendance_date DESC;
            """;

        List<AttendanceRecord> records = new ArrayList<>();

        try (Connection conn = Database.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setString(1, employeeId);

            try (ResultSet rs = pstmt.executeQuery()) {
                while (rs.next()) {
                    records.add(new AttendanceRecord(
                            rs.getInt("id"),
                            rs.getString("employee_id"),
                            rs.getString("full_name"),
                            rs.getString("attendance_date"),
                            rs.getString("time_in"),
                            rs.getString("time_out"),
                            rs.getString("status")
                    ));
                }
            }

            return records;

        } catch (SQLException e) {
            throw new RuntimeException(
                    "Error retrieving employee attendance", e
            );
        }
    }

    // ADMIN: GET ALL EMPLOYEE ATTENDANCE
    public static List<AttendanceRecord> getAllAttendance() {

        String sql = """
            SELECT a.id, a.employee_id, e.full_name,
                   a.attendance_date, a.time_in,
                   a.time_out, a.status
            FROM attendance a
            LEFT JOIN employees e
                ON a.employee_id = e.employee_id
            ORDER BY a.attendance_date DESC, a.time_in DESC;
            """;

        List<AttendanceRecord> records = new ArrayList<>();

        try (Connection conn = Database.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql);
             ResultSet rs = pstmt.executeQuery()) {

            while (rs.next()) {
                records.add(new AttendanceRecord(
                        rs.getInt("id"),
                        rs.getString("employee_id"),
                        rs.getString("full_name"),
                        rs.getString("attendance_date"),
                        rs.getString("time_in"),
                        rs.getString("time_out"),
                        rs.getString("status")
                ));
            }

            return records;

        } catch (SQLException e) {
            throw new RuntimeException(
                    "Error retrieving all attendance records", e
            );
        }
    }

    // ADMIN: UPDATE ATTENDANCE RECORD
    public static boolean updateAttendance(
            int id,
            String date,
            String timeIn,
            String timeOut,
            String status) {

        String sql = """
            UPDATE attendance
            SET attendance_date = ?,
                time_in = ?,
                time_out = ?,
                status = ?
            WHERE id = ?;
            """;

        try (Connection conn = Database.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setString(1, date);
            pstmt.setString(2, timeIn);
            pstmt.setString(3, timeOut);
            pstmt.setString(4, status);
            pstmt.setInt(5, id);

            return pstmt.executeUpdate() == 1;

        } catch (SQLException e) {
            throw new RuntimeException("Error updating attendance", e);
        }
    }

    // ADMIN: DELETE ATTENDANCE RECORD
    public static boolean deleteAttendance(int id) {

        String sql = "DELETE FROM attendance WHERE id = ?;";

        try (Connection conn = Database.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setInt(1, id);

            return pstmt.executeUpdate() == 1;

        } catch (SQLException e) {
            throw new RuntimeException("Error deleting attendance", e);
        }
    }

    // ADMIN: ADD MANUAL ATTENDANCE RECORD
    public static boolean addAttendance(
            String employeeId,
            String date,
            String timeIn,
            String timeOut,
            String status) {

        String sql = """
            INSERT INTO attendance
                (employee_id, attendance_date, time_in, time_out, status)
            VALUES (?, ?, ?, ?, ?);
            """;

        try (Connection conn = Database.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setString(1, employeeId);
            pstmt.setString(2, date);
            pstmt.setString(3, timeIn);
            pstmt.setString(4, timeOut);
            pstmt.setString(5, status);

            return pstmt.executeUpdate() == 1;

        } catch (SQLException e) {
            throw new RuntimeException(
                    "Error adding manual attendance", e);
        }
    }
}
