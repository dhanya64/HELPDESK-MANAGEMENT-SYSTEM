package com.technova.helpdesk.util;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

/**
 * Creates or refreshes the three documented demonstration accounts in MySQL.
 */
public final class DemoAccountSeeder {

    private static final DemoAccount[] ACCOUNTS = {
            new DemoAccount("TechNova Demo Employee", "customer.demo@technova.com", "Customer@123", "EMPLOYEE"),
            new DemoAccount("TechNova Demo Engineer", "engineer.demo@technova.com", "Engineer@123", "ENGINEER"),
            new DemoAccount("TechNova Demo Administrator", "admin.demo@technova.com", "Admin@123", "ADMIN")
    };

    private static final String UPSERT_ACCOUNT =
            "INSERT INTO users (name, email, password, role, is_active) VALUES (?, ?, ?, ?, TRUE) AS incoming "
                    + "ON DUPLICATE KEY UPDATE name = incoming.name, password = incoming.password, "
                    + "role = incoming.role, is_active = TRUE";

    private static final String SELECT_ACCOUNT =
            "SELECT password, role, is_active FROM users WHERE email = ?";

    private DemoAccountSeeder() {
    }

    /**
     * Inserts each demo account, or resets that account's credentials and role if it already exists.
     *
     * @throws IllegalStateException if the database operation or verification fails
     */
    public static void seed() {
        try (Connection connection = DBConnection.getConnection()) {
            boolean previousAutoCommit = connection.getAutoCommit();
            connection.setAutoCommit(false);

            try (PreparedStatement upsert = connection.prepareStatement(UPSERT_ACCOUNT);
                 PreparedStatement select = connection.prepareStatement(SELECT_ACCOUNT)) {
                for (DemoAccount account : ACCOUNTS) {
                    upsert.setString(1, account.name());
                    upsert.setString(2, account.email());
                    upsert.setString(3, PasswordUtil.hashPassword(account.password()));
                    upsert.setString(4, account.role());
                    upsert.executeUpdate();

                    select.setString(1, account.email());
                    try (ResultSet result = select.executeQuery()) {
                        if (!result.next()
                                || !account.role().equals(result.getString("role"))
                                || !result.getBoolean("is_active")
                                || !PasswordUtil.verifyPassword(account.password(), result.getString("password"))) {
                            throw new IllegalStateException(
                                    "Demo account verification failed for " + account.email() + ".");
                        }
                    }
                }
                connection.commit();
            } catch (SQLException | RuntimeException e) {
                connection.rollback();
                throw e;
            } finally {
                connection.setAutoCommit(previousAutoCommit);
            }
        } catch (SQLException e) {
            throw new IllegalStateException(
                    "Could not seed demo accounts in technova_helpdesk. Check MySQL and db.properties/DB_PASSWORD.", e);
        }
    }

    public static void main(String[] args) {
        seed();
        System.out.println("Demo accounts seeded and verified in technova_helpdesk.");
    }

    private record DemoAccount(String name, String email, String password, String role) {
    }
}
