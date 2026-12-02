
package org.paynexa;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

public class employeeDB {

    public record EmployeeRecord(
        int id,
        String username,
        String fullName,
        String employeeId,
        int age,
        String dateOfBirth,
        String gender,
        String contactNumber,
        String emailAddress,
        String homeAddress,
        String department,
        String position,
        String dateHired
    ) {}

    public static void initialize() {
        String sql = """
            CREATE TABLE IF NOT EXISTS employees (
                id INTEGER PRIMARY KEY AUTOINCREMENT,
                username TEXT UNIQUE,
                full_name TEXT NOT NULL,
                employee_id TEXT NOT NULL UNIQUE,
                age INTEGER NOT NULL CHECK (age >= 18 AND age <= 100),
                date_of_birth TEXT NOT NULL,
                gender TEXT NOT NULL,
                contact_number TEXT NOT NULL,
                email_address TEXT NOT NULL UNIQUE,
                home_address TEXT NOT NULL,
                department TEXT NOT NULL,
                position TEXT NOT NULL,
                date_hired TEXT NOT NULL,
                updated_at DATETIME DEFAULT CURRENT_TIMESTAMP
            );
            """;

        try (Connection conn = Database.getConnection();
             Statement stmt = conn.createStatement()) {
            stmt.execute(sql);
        } catch (SQLException e) {
            throw new RuntimeException("Failed to initialize employees database", e);
        }
    }

    public static boolean addEmployee(EmployeeRecord emp) {
        String sql = """
            INSERT INTO employees (
                username, full_name, employee_id, age, date_of_birth,
                gender, contact_number, email_address, home_address,
                department, position, date_hired
            ) VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?);
            """;

        try (Connection conn = Database.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            bindEmployeeParams(pstmt, emp);
            pstmt.executeUpdate();
            return true;

        } catch (SQLException e) {
            if (e.getErrorCode() == 19) {
                return false;
            }
            throw new RuntimeException("Error inserting employee", e);
        }
    }

    private static void bindEmployeeParams(
            PreparedStatement pstmt,
            EmployeeRecord emp
    ) throws SQLException {

        pstmt.setString(1, emp.username());
        pstmt.setString(2, emp.fullName().trim());
        pstmt.setString(3, emp.employeeId().trim().toUpperCase());
        pstmt.setInt(4, emp.age());
        pstmt.setString(5, emp.dateOfBirth().trim());
        pstmt.setString(6, emp.gender().trim());
        pstmt.setString(7, emp.contactNumber().trim());
        pstmt.setString(8, emp.emailAddress().trim().toLowerCase());
        pstmt.setString(9, emp.homeAddress().trim());
        pstmt.setString(10, emp.department().trim());
        pstmt.setString(11, emp.position().trim());
        pstmt.setString(12, emp.dateHired().trim());
    }

    public static boolean updateEmployeeByCode(EmployeeRecord emp) {
        return updateEmployeeByCode(emp, emp.employeeId());
    }

    public static boolean updateEmployeeByCode(
            EmployeeRecord emp,
            String originalEmployeeId) {

        if (emp == null || originalEmployeeId == null
                || originalEmployeeId.isBlank()) {
            return false;
        }

        String sql = """
            UPDATE employees SET
                full_name = ?,
                employee_id = ?,
                age = ?,
                date_of_birth = ?,
                gender = ?,
                contact_number = ?,
                email_address = ?,
                home_address = ?,
                department = ?,
                position = ?,
                date_hired = ?,
                updated_at = CURRENT_TIMESTAMP
            WHERE employee_id = ?;
            """;

        try (Connection conn = Database.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setString(1, emp.fullName().trim());
            pstmt.setString(2, emp.employeeId().trim().toUpperCase());
            pstmt.setInt(3, emp.age());
            pstmt.setString(4, emp.dateOfBirth().trim());
            pstmt.setString(5, emp.gender().trim());
            pstmt.setString(6, emp.contactNumber().trim());
            pstmt.setString(7, emp.emailAddress().trim().toLowerCase());
            pstmt.setString(8, emp.homeAddress().trim());
            pstmt.setString(9, emp.department().trim());
            pstmt.setString(10, emp.position().trim());
            pstmt.setString(11, emp.dateHired().trim());
            pstmt.setString(12, originalEmployeeId.trim());

            return pstmt.executeUpdate() == 1;

        } catch (SQLException e) {
            if (e.getErrorCode() == 19) {
                return false;
            }
            throw new RuntimeException("Error updating employee", e);
        }
    }

    public static boolean deleteEmployeeByCode(String employeeId) {
        if (employeeId == null || employeeId.isBlank()) {
            return false;
        }

        String sql = "DELETE FROM employees WHERE employee_id = ?;";

        try (Connection conn = Database.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setString(1, employeeId.trim());
            return pstmt.executeUpdate() == 1;

        } catch (SQLException e) {
            throw new RuntimeException("Error deleting employee", e);
        }
    }

    public static List<EmployeeRecord> getAllEmployees() {
        String sql = """
            SELECT id, username, full_name, employee_id, age,
                   date_of_birth, gender, contact_number, email_address,
                   home_address, department, position, date_hired
            FROM employees
            ORDER BY id DESC;
            """;

        List<EmployeeRecord> list = new ArrayList<>();

        try (Connection conn = Database.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {

            while (rs.next()) {
                list.add(new EmployeeRecord(
                    rs.getInt("id"),
                    rs.getString("username"),
                    rs.getString("full_name"),
                    rs.getString("employee_id"),
                    rs.getInt("age"),
                    rs.getString("date_of_birth"),
                    rs.getString("gender"),
                    rs.getString("contact_number"),
                    rs.getString("email_address"),
                    rs.getString("home_address"),
                    rs.getString("department"),
                    rs.getString("position"),
                    rs.getString("date_hired")
                ));
            }

            return list;

        } catch (SQLException e) {
            throw new RuntimeException("Error loading employees", e);
        }
    }

    public static EmployeeRecord getEmployeeByUsername(String username) {
        if (username == null || username.isBlank()) {
            return null;
        }

        String sql = """
            SELECT
                e.id AS id,
                u.username AS username,
                e.full_name AS full_name,
                e.employee_id AS employee_id,
                e.age AS age,
                e.date_of_birth AS date_of_birth,
                e.gender AS gender,
                e.contact_number AS contact_number,
                e.email_address AS email_address,
                e.home_address AS home_address,
                e.department AS department,
                e.position AS position,
                e.date_hired AS date_hired
            FROM employees e
            INNER JOIN users u
                ON u.employee_id = e.employee_id
            WHERE u.username = ?;
            """;

        try (Connection conn = Database.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setString(1, username.trim());

            try (ResultSet rs = pstmt.executeQuery()) {
                if (!rs.next()) {
                    return null;
                }

                return new EmployeeRecord(
                    rs.getInt("id"),
                    rs.getString("username"),
                    rs.getString("full_name"),
                    rs.getString("employee_id"),
                    rs.getInt("age"),
                    rs.getString("date_of_birth"),
                    rs.getString("gender"),
                    rs.getString("contact_number"),
                    rs.getString("email_address"),
                    rs.getString("home_address"),
                    rs.getString("department"),
                    rs.getString("position"),
                    rs.getString("date_hired")
                );
            }

        } catch (SQLException e) {
            throw new RuntimeException(
                "Error retrieving employee information", e
            );
        }
    }

    public static String generateNextEmployeeId() {
        String sql = """
            SELECT COALESCE(
                MAX(CAST(SUBSTR(employee_id, 5) AS INTEGER)), 0
            ) + 1 AS next_id
            FROM employees
            WHERE employee_id GLOB 'EMP-[0-9]*';
            """;

        try (Connection conn = Database.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {

            int nextId = rs.next() ? rs.getInt("next_id") : 1;
            return String.format("EMP-%04d", nextId);

        } catch (SQLException e) {
            throw new RuntimeException("Error generating Employee ID", e);
        }
    }
}
