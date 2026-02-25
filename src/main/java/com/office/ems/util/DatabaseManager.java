package com.office.ems.util;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;

public final class DatabaseManager {
    private static final String DB_URL = "jdbc:sqlite:/Users/sampanna/Documents/office-ems-fresh/office_ems_fresh.db";

    private static volatile boolean initialized = false;
    private static volatile Exception initError;

    private DatabaseManager() {
    }

    public static Connection getConnection() throws SQLException {
        ensureInitialized();
        if (initError != null) {
            throw new SQLException("Database initialization failed: " + initError.getMessage(), initError);
        }
        return DriverManager.getConnection(DB_URL);
    }

    private static synchronized void ensureInitialized() {
        if (initialized || initError != null) {
            return;
        }

        String users = """
                CREATE TABLE IF NOT EXISTS user_accounts (
                    id INTEGER PRIMARY KEY AUTOINCREMENT,
                    full_name TEXT NOT NULL,
                    email TEXT NOT NULL UNIQUE,
                    password_hash TEXT NOT NULL,
                    dob TEXT NOT NULL,
                    emp_id TEXT NOT NULL UNIQUE,
                    address TEXT NOT NULL,
                    role TEXT NOT NULL,
                    role_name TEXT NOT NULL,
                    created_at TEXT DEFAULT CURRENT_TIMESTAMP
                )
                """;

        String signinLogs = """
                CREATE TABLE IF NOT EXISTS signin_logs (
                    id INTEGER PRIMARY KEY AUTOINCREMENT,
                    emp_id TEXT NOT NULL,
                    full_name TEXT NOT NULL,
                    signin_time TEXT DEFAULT CURRENT_TIMESTAMP
                )
                """;

        String employees = """
                CREATE TABLE IF NOT EXISTS employee_records (
                    id INTEGER PRIMARY KEY AUTOINCREMENT,
                    emp_id TEXT NOT NULL UNIQUE,
                    name TEXT NOT NULL,
                    role_name TEXT NOT NULL,
                    dob TEXT NOT NULL,
                    salary REAL NOT NULL,
                    address TEXT NOT NULL,
                    project_handled TEXT NOT NULL,
                    updated_at TEXT DEFAULT CURRENT_TIMESTAMP
                )
                """;

        try {
            Class.forName("org.sqlite.JDBC");
            try (Connection connection = DriverManager.getConnection(DB_URL);
                 Statement statement = connection.createStatement()) {
                statement.execute(users);
                statement.execute(signinLogs);
                statement.execute(employees);
                migrateLegacyColumns(connection);
            }
            initialized = true;
        } catch (ClassNotFoundException | SQLException e) {
            initError = e;
        }
    }

    private static void migrateLegacyColumns(Connection connection) throws SQLException {
        ensureColumn(connection, "user_accounts", "role", "TEXT");
        ensureColumn(connection, "user_accounts", "role_name", "TEXT");
        ensureColumn(connection, "employee_records", "role_name", "TEXT");

        if (hasColumn(connection, "user_accounts", "role")) {
            try (Statement st = connection.createStatement()) {
                st.executeUpdate("UPDATE user_accounts SET role_name = role WHERE (role_name IS NULL OR role_name = '')");
                st.executeUpdate("UPDATE user_accounts SET role = role_name WHERE (role IS NULL OR role = '')");
            }
        }

        if (hasColumn(connection, "employee_records", "role")) {
            try (Statement st = connection.createStatement()) {
                st.executeUpdate("UPDATE employee_records SET role_name = role WHERE (role_name IS NULL OR role_name = '')");
            }
        }
    }

    private static void ensureColumn(Connection connection, String table, String column, String type) throws SQLException {
        if (hasColumn(connection, table, column)) {
            return;
        }
        try (Statement st = connection.createStatement()) {
            st.execute("ALTER TABLE " + table + " ADD COLUMN " + column + " " + type);
        }
    }

    private static boolean hasColumn(Connection connection, String table, String column) throws SQLException {
        try (Statement st = connection.createStatement();
             ResultSet rs = st.executeQuery("PRAGMA table_info(" + table + ")")) {
            while (rs.next()) {
                if (column.equalsIgnoreCase(rs.getString("name"))) {
                    return true;
                }
            }
            return false;
        }
    }
}
