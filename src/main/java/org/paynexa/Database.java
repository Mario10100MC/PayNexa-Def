
package org.paynexa;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.sql.Statement;

public final class Database {

    private static final Path DB_FILE =
            Path.of(System.getProperty("user.dir"), "paynexa.db")
                    .toAbsolutePath();

    private static final String DB_URL =
            "jdbc:sqlite:" + DB_FILE;

    private Database() {
        // Prevent creating unnecessary Database objects.
    }

    public static Connection getConnection() throws SQLException {

        try {
            Files.createDirectories(DB_FILE.getParent());
        } catch (IOException e) {
            throw new SQLException(
                    "Could not create database directory.", e);
        }

        Connection connection =
                DriverManager.getConnection(DB_URL);

        try (Statement statement = connection.createStatement()) {
            statement.execute("PRAGMA foreign_keys = ON");
            return connection;

        } catch (SQLException e) {
            try {
                connection.close();
            } catch (SQLException closeError) {
                e.addSuppressed(closeError);
            }

            throw e;
        }
    }

    public static String getDatabasePath() {
        return DB_FILE.toString();
    }
}
