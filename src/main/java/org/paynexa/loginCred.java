package org.paynexa;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.security.SecureRandom;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.Base64;

public class loginCred {
    public enum updStat {
        SUCCESS,
        INVALID_INPUT,
        INVALID_PASSWORD,
        USER_NOT_FOUND
    }

    
    private static final SecureRandom RANDOM = new SecureRandom();

    
public static void initialize() {
    String sql = """
        CREATE TABLE IF NOT EXISTS users (
            id INTEGER PRIMARY KEY AUTOINCREMENT,
            name TEXT NOT NULL,
            email TEXT NOT NULL,
            username TEXT NOT NULL UNIQUE,
            password_hash TEXT NOT NULL,
            salt TEXT NOT NULL,
            role TEXT NOT NULL DEFAULT 'EMPLOYEE',
            created_at DATETIME DEFAULT CURRENT_TIMESTAMP
        );
        """;

    try (Connection conn = Database.getConnection();
         Statement stmt = conn.createStatement()) {

        stmt.execute(sql);

        // Check whether the existing table already has a role column.
        boolean hasRoleColumn = false;

        try (ResultSet rs = stmt.executeQuery("PRAGMA table_info(users)")) {
            while (rs.next()) {
                if ("role".equalsIgnoreCase(rs.getString("name"))) {
                    hasRoleColumn = true;
                    break;
                }
            }
        }

        // Update existing database without deleting existing accounts.
        if (!hasRoleColumn) {
            stmt.executeUpdate("""
                ALTER TABLE users
                ADD COLUMN role TEXT NOT NULL DEFAULT 'EMPLOYEE'
                """);
        }

        // Check whether employee_id column already exists.
boolean hasEmployeeIdColumn = false;

try (ResultSet rs = stmt.executeQuery("PRAGMA table_info(users)")) {
    while (rs.next()) {
        if ("employee_id".equalsIgnoreCase(rs.getString("name"))) {
            hasEmployeeIdColumn = true;
            break;
        }
    }
}

// Add employee_id to existing databases without deleting accounts.
if (!hasEmployeeIdColumn) {
    stmt.executeUpdate("""
        ALTER TABLE users
        ADD COLUMN employee_id TEXT
        """);
}

// Prevent two login accounts from using the same Employee ID.
stmt.executeUpdate("""
    CREATE UNIQUE INDEX IF NOT EXISTS idx_users_employee_id
    ON users(employee_id)
    WHERE employee_id IS NOT NULL AND employee_id <> ''
    """);

    } catch (SQLException e) {
        throw new RuntimeException("Failed to initialize SQLite database", e);
    }
}


    
public static boolean registerUser(
        String fullName,
        String newMail,
        String username,
        String plainPassword) {

    return registerAccount(
            fullName, newMail, username, plainPassword, "EMPLOYEE"
    );
}

public static boolean registerAdminUser(
        String fullName,
        String newMail,
        String username,
        String plainPassword) {

    return registerAccount(
            fullName, newMail, username, plainPassword, "ADMIN"
    );
}

private static boolean registerAccount(
        String fullName,
        String newMail,
        String username,
        String plainPassword,
        String role) {

    String cleanName = fullName == null ? "" : fullName.trim();
    String cleanMail = newMail == null ? "" : newMail.trim();
    String cleanUser = username == null ? "" : username.trim();
    String password = plainPassword == null ? "" : plainPassword;

    if (cleanName.isEmpty() || cleanMail.isEmpty()
            || cleanUser.isEmpty() || password.isEmpty()) {
        return false;
    }

    byte[] saltBytes = new byte[16];
    RANDOM.nextBytes(saltBytes);

    String salt = Base64.getEncoder().encodeToString(saltBytes);
    String hash = hashPassword(password, salt);

    String sql = """
        INSERT INTO users
        (name, username, email, password_hash, salt, role)
        VALUES (?, ?, ?, ?, ?, ?)
        """;

    try (Connection conn = Database.getConnection();
         PreparedStatement pstmt = conn.prepareStatement(sql)) {

        pstmt.setString(1, cleanName);
        pstmt.setString(2, cleanUser);
        pstmt.setString(3, cleanMail);
        pstmt.setString(4, hash);
        pstmt.setString(5, salt);
        pstmt.setString(6, role);

        pstmt.executeUpdate();
        return true;

    } catch (SQLException e) {
        if (e.getErrorCode() == 19) {
            return false;
        }
        throw new RuntimeException("Error registering account", e);
    }
}

    public static boolean registerEmployeeAccount(
        String employeeId,
        String username,
        String plainPassword) {

    String cleanEmployeeId = employeeId == null
            ? "" : employeeId.trim().toUpperCase();

    String cleanUsername = username == null
            ? "" : username.trim();

    String password = plainPassword == null
            ? "" : plainPassword;

    if (cleanEmployeeId.isEmpty()
            || cleanUsername.isEmpty()
            || password.length() < 6) {
        return false;
    }

    String findEmployeeSql = """
        SELECT full_name, email_address
        FROM employees
        WHERE employee_id = ?
        """;

    String insertUserSql = """
        INSERT INTO users
        (name, email, username, password_hash, salt, role, employee_id)
        VALUES (?, ?, ?, ?, ?, 'EMPLOYEE', ?)
        """;

    byte[] saltBytes = new byte[16];
    RANDOM.nextBytes(saltBytes);

    String salt = Base64.getEncoder().encodeToString(saltBytes);
    String hash = hashPassword(password, salt);

    try (Connection conn = Database.getConnection()) {

        conn.setAutoCommit(false);

        try {
            String fullName;
            String email;

            // Verify that Admin already created this employee.
            try (PreparedStatement findStmt =
                    conn.prepareStatement(findEmployeeSql)) {

                findStmt.setString(1, cleanEmployeeId);

                try (ResultSet rs = findStmt.executeQuery()) {

                    if (!rs.next()) {
                        conn.rollback();
                        return false;
                    }

                    fullName = rs.getString("full_name");
                    email = rs.getString("email_address");
                }
            }

            // Create the login account and link it to that Employee ID.
            try (PreparedStatement insertStmt =
                    conn.prepareStatement(insertUserSql)) {

                insertStmt.setString(1, fullName);
                insertStmt.setString(2, email);
                insertStmt.setString(3, cleanUsername);
                insertStmt.setString(4, hash);
                insertStmt.setString(5, salt);
                insertStmt.setString(6, cleanEmployeeId);

                insertStmt.executeUpdate();
            }

            conn.commit();
            return true;

        } catch (SQLException e) {
            conn.rollback();

            if (e.getErrorCode() == 19) {
                return false;
            }

            throw e;

        } finally {
            conn.setAutoCommit(true);
        }

    } catch (SQLException e) {
        throw new RuntimeException(
                "Error registering employee account", e);
    }
}

    public static boolean authenticateUser(String username, String plainPassword) {
        String selectSql = "SELECT password_hash, salt FROM users WHERE username = ?";
        try (Connection conn = Database.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(selectSql)) {
            pstmt.setString(1, username.trim());
            try (ResultSet rs = pstmt.executeQuery()) {
                if (!rs.next()) {
                    return false;
                }
                String storedHash = rs.getString("password_hash");
                String salt = rs.getString("salt");
                String candidateHash = hashPassword(plainPassword, salt);
                return MessageDigest.isEqual(
                    storedHash.getBytes(StandardCharsets.UTF_8),
                    candidateHash.getBytes(StandardCharsets.UTF_8)
                );
            }
        } catch (SQLException e) {
            throw new RuntimeException("Error authenticating user", e);
        }
    }

    private static String hashPassword(String plainPassword, String salt) {
        try {
            MessageDigest md = MessageDigest.getInstance("SHA-256");
            md.update(salt.getBytes(StandardCharsets.UTF_8));
            byte[] hashed = md.digest(plainPassword.getBytes(StandardCharsets.UTF_8));
            return Base64.getEncoder().encodeToString(hashed);
        } catch (NoSuchAlgorithmException e) {
            throw new IllegalStateException("SHA-256 not available", e);
        }
    }

    public static updStat updFullName(String username, String currentPassword, String newFullName) {
        String cleanUsername = username == null ? "" : username.trim();
        String cleanFullName = newFullName == null ? "" : newFullName.trim().replaceAll("\\s+", " ");
        String password = currentPassword == null ? "" : currentPassword;

        if (cleanUsername.isEmpty() || cleanFullName.isEmpty() || password.isEmpty()) {
            return updStat.INVALID_INPUT;
        }

        if (!authenticateUser(cleanUsername, password)) {
            return updStat.INVALID_PASSWORD;
        }

        // 2. Update full_name only for the row matching username
        String updateSql = "UPDATE users SET name = ? WHERE username = ?";
        try (Connection conn = Database.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(updateSql)) {
            pstmt.setString(1, cleanFullName);
            pstmt.setString(2, cleanUsername);
            int rowsAffected = pstmt.executeUpdate();
            return rowsAffected == 1 ? updStat.SUCCESS : updStat.USER_NOT_FOUND;
        } catch (SQLException e) {
            throw new RuntimeException("Error updating full name for username: " + cleanUsername, e);
        }
    }

    public static boolean updateUsername(String currentUsername, String currentPassword, String newUsername) {
        String cleanNewUser = newUsername.trim();
        if (cleanNewUser.isEmpty() || !authenticateUser(currentUsername, currentPassword)) {
            return false;
        }
        if (currentUsername.equals(cleanNewUser)) {
            return true;
        }

        String updateSql = "UPDATE users SET username = ? WHERE username = ?";
        try (Connection conn = Database.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(updateSql)) {
            pstmt.setString(1, cleanNewUser);
            pstmt.setString(2, currentUsername);
            return pstmt.executeUpdate() == 1;
        } catch (SQLException e) {
            if (e.getErrorCode() == 19) { // Duplicate username
                return false;
            }
            throw new RuntimeException("Error updating username", e);
        }
    }
    public static updStat updateEmail(String username, String currentPassword, String newMail) {
        String cleanUsername = username == null ? "" : username.trim();
        String cleanNewEmail = newMail == null ? "" : newMail.trim().replaceAll("\\s+", " ");
        String password = currentPassword == null ? "" : currentPassword;

        if (cleanUsername.isEmpty() || cleanNewEmail.isEmpty() || password.isEmpty()) {
            return updStat.INVALID_INPUT;
        }

        if (!authenticateUser(cleanUsername, password)) {
            return updStat.INVALID_PASSWORD;
        }

        // 2. Update full_name only for the row matching username
        String updateSql = "UPDATE users SET email = ? WHERE username = ?";
        try (Connection conn = Database.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(updateSql)) {
            pstmt.setString(1, cleanNewEmail);
            pstmt.setString(2, cleanUsername);
            int rowsAffected = pstmt.executeUpdate();
            return rowsAffected == 1 ? updStat.SUCCESS : updStat.USER_NOT_FOUND;
        } catch (SQLException e) {
            throw new RuntimeException("Error updating email for username: " + cleanUsername, e);
        }
    }

    public static boolean updatePassword(String username, String currentPassword, String newPlainPassword) {
        if (newPlainPassword.length() < 6 || !authenticateUser(username, currentPassword)) {
            return false;
        }

        byte[] saltBytes = new byte[16];
        RANDOM.nextBytes(saltBytes);
        String newSalt = Base64.getEncoder().encodeToString(saltBytes);
        String newHash = hashPassword(newPlainPassword, newSalt);

        String updateSql = "UPDATE users SET password_hash = ?, salt = ? WHERE username = ?";
        try (Connection conn = Database.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(updateSql)) {
            pstmt.setString(1, newHash);
            pstmt.setString(2, newSalt);
            pstmt.setString(3, username);
            return pstmt.executeUpdate() == 1;
        } catch (SQLException e) {
            throw new RuntimeException("Error updating password", e);
        }
    }

    public record UserRecord(int id, String fullName, String username, String role) {}

    public static UserRecord loginUser(String username, String plainPassword) {
        String cleanUser = username == null ? "" : username.trim();
        String password = plainPassword == null ? "" : plainPassword;
        if (cleanUser.isEmpty() || password.isEmpty()) {
            return null;
        }

        String selectSql = """
    SELECT id, name, username, password_hash, salt, role FROM users WHERE username = ? """;
        try (Connection conn = Database.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(selectSql)) {
            pstmt.setString(1, cleanUser);
            try (ResultSet rs = pstmt.executeQuery()) {
                if (!rs.next()) {
                    return null; // Username does not exist
                }

                String storedHash = rs.getString("password_hash");
                String salt = rs.getString("salt");
                String candidateHash = hashPassword(password, salt);

                boolean matches = MessageDigest.isEqual(
                    storedHash.getBytes(StandardCharsets.UTF_8),
                    candidateHash.getBytes(StandardCharsets.UTF_8)
                );
                if (!matches) {
                    return null; // Wrong password
                }

                return new UserRecord(
                    rs.getInt("id"),
                    rs.getString("name"),
                    rs.getString("username"),
                    rs.getString("role")
                );
            }
        } catch (SQLException e) {
            throw new RuntimeException("Error logging in user", e);
        }
    }
    
}
