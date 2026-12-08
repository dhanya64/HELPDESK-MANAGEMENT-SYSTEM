package com.technova.helpdesk.util;

import java.io.IOException;
import java.io.InputStream;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.Properties;
import java.util.logging.Level;
import java.util.logging.Logger;

/**
 * Utility class to manage JDBC database connections for the HelpDesk Management System.
 * <p>
 * This class reads connection properties (URL, username, driver, and password)
 * from the {@code db.properties} configuration file located in the application classpath.
 * It also supports optional environment variable overrides (e.g., {@code DB_PASSWORD})
 * to prevent committing sensitive credentials to source control.
 * </p>
 *
 * <p>Organization: TechNova Solutions Pvt. Ltd.</p>
 */
public class DBConnection {

    private static final Logger LOGGER = Logger.getLogger(DBConnection.class.getName());
    private static final String CONFIG_FILE = "db.properties";

    private static String url;
    private static String username;
    private static String password;
    private static String driverClassName;

    // Static block to initialize driver and load database properties once
    static {
        loadConfiguration();
    }

    // Private constructor to prevent instantiation of utility class
    private DBConnection() {
    }

    /**
     * Loads database configuration settings from db.properties and loads the JDBC driver.
     */
    private static void loadConfiguration() {
        Properties properties = new Properties();

        try (InputStream input = DBConnection.class.getClassLoader().getResourceAsStream(CONFIG_FILE)) {
            if (input != null) {
                properties.load(input);
            } else {
                LOGGER.log(Level.WARNING, "Configuration file ''{0}'' not found on classpath. Falling back to default settings.", CONFIG_FILE);
            }
        } catch (IOException e) {
            LOGGER.log(Level.SEVERE, "Failed to read database configuration file: " + CONFIG_FILE, e);
        }

        // Read configured properties with fallback defaults
        driverClassName = properties.getProperty("db.driver", "com.mysql.cj.jdbc.Driver");
        url = properties.getProperty("db.url", "jdbc:mysql://localhost:3306/technova_helpdesk?useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=UTC&characterEncoding=UTF-8");
        username = properties.getProperty("db.username", "root");

        // Password resolution priority:
        // 1. System property (-Ddb.password=...)
        // 2. Environment variable (DB_PASSWORD)
        // 3. Value configured in db.properties
        String sysPropPassword = System.getProperty("db.password");
        String envPassword = System.getenv("DB_PASSWORD");
        String filePassword = properties.getProperty("db.password", "");

        if (sysPropPassword != null && !sysPropPassword.trim().isEmpty()) {
            password = sysPropPassword;
        } else if (envPassword != null && !envPassword.trim().isEmpty()) {
            password = envPassword;
        } else {
            password = filePassword;
        }

        // Register the JDBC Driver class
        try {
            Class.forName(driverClassName);
            LOGGER.info("MySQL JDBC Driver registered successfully: " + driverClassName);
        } catch (ClassNotFoundException e) {
            LOGGER.log(Level.SEVERE, "MySQL JDBC Driver not found: " + driverClassName, e);
        }
    }

    /**
     * Establishes and returns a new {@link java.sql.Connection} to the database.
     * <p>
     * Callers are responsible for closing this connection (preferably using try-with-resources)
     * when operations are finished to avoid connection leaks.
     * </p>
     *
     * @return an active {@link Connection} instance
     * @throws SQLException if a database access error occurs
     */
    public static Connection getConnection() throws SQLException {
        try {
            return DriverManager.getConnection(url, username, password);
        } catch (SQLException e) {
            LOGGER.log(Level.SEVERE, "Failed to obtain database connection to: " + url + " as user: " + username, e);
            throw e;
        }
    }

    /**
     * Tests whether a connection to the database can be successfully established.
     *
     * @return {@code true} if connection succeeds; {@code false} otherwise
     */
    public static boolean testConnection() {
        try (Connection conn = getConnection()) {
            return conn != null && !conn.isClosed();
        } catch (SQLException e) {
            LOGGER.log(Level.WARNING, "Connection test failed: " + e.getMessage());
            return false;
        }
    }

    /**
     * Safely closes a {@link Connection} without throwing checked exceptions.
     *
     * @param connection the connection to close
     */
    public static void closeConnection(Connection connection) {
        if (connection != null) {
            try {
                connection.close();
            } catch (SQLException e) {
                LOGGER.log(Level.WARNING, "Error closing database connection: " + e.getMessage());
            }
        }
    }

    /**
     * Safely closes a {@link Statement} without throwing checked exceptions.
     *
     * @param statement the statement to close
     */
    public static void closeStatement(Statement statement) {
        if (statement != null) {
            try {
                statement.close();
            } catch (SQLException e) {
                LOGGER.log(Level.WARNING, "Error closing SQL statement: " + e.getMessage());
            }
        }
    }

    /**
     * Safely closes a {@link ResultSet} without throwing checked exceptions.
     *
     * @param resultSet the result set to close
     */
    public static void closeResultSet(ResultSet resultSet) {
        if (resultSet != null) {
            try {
                resultSet.close();
            } catch (SQLException e) {
                LOGGER.log(Level.WARNING, "Error closing SQL ResultSet: " + e.getMessage());
            }
        }
    }

    /**
     * Simple runner method to test database connectivity from the command line.
     *
     * @param args optional command line arguments
     */
    public static void main(String[] args) {
        System.out.println("Testing TechNova HelpDesk database connection...");
        System.out.println("Target Database: technova_helpdesk");
        System.out.println("Host: localhost:3306");
        System.out.println("Username: " + username);

        if (testConnection()) {
            System.out.println("SUCCESS: Database connection established successfully!");
        } else {
            System.out.println("FAILURE: Unable to connect to MySQL database.");
            System.out.println("Please check that MySQL Server is running and ensure credentials in db.properties or DB_PASSWORD are set.");
        }
    }
}
