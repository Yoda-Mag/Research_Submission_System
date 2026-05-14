package com.submissionsystem.benchmark;

import java.sql.*;

/**
 * Database reset utility.
 *
 * Wipes all submissions, scores, and resets reviewer workloads to their
 * seed values. Run this between benchmark iterations and between branches
 * so both implementations start from identical conditions.
 *
 * Usage:
 *   java -cp "out;lib\*" com.submissionsystem.benchmark.ResetDb
 */
public class ResetDb {

    private static final String DB_URL  = "jdbc:mysql://localhost:3306/submission_system"
            + "?useSSL=false&serverTimezone=UTC&allowPublicKeyRetrieval=true";
    private static final String DB_USER = "root";
    private static final String DB_PASS = "NewPassword123";

    public static void main(String[] args) {
        try {
            Class.forName("com.mysql.cj.jdbc.Driver");
            try (Connection conn = DriverManager.getConnection(DB_URL, DB_USER, DB_PASS);
                 Statement stmt = conn.createStatement()) {

                System.out.println("[ResetDb] Wiping submissions...");
                stmt.executeUpdate("DELETE FROM submissions");

                System.out.println("[ResetDb] Wiping scores...");
                stmt.executeUpdate("DELETE FROM scores");
                stmt.executeUpdate("ALTER TABLE scores AUTO_INCREMENT = 1");

                System.out.println("[ResetDb] Resetting reviewer workloads to seed values...");
                stmt.executeUpdate(
                    "UPDATE reviewers SET current_workload = CASE " +
                    "  WHEN reviewer_id = 'R001' THEN 2 " +
                    "  WHEN reviewer_id = 'R002' THEN 1 " +
                    "  WHEN reviewer_id = 'R003' THEN 3 " +
                    "  WHEN reviewer_id = 'R004' THEN 0 " +
                    "  WHEN reviewer_id = 'R005' THEN 1 " +
                    "END"
                );

                System.out.println("[ResetDb] Database reset complete.");
            }
        } catch (Exception e) {
            throw new RuntimeException("[ResetDb] Reset failed", e);
        }
    }
}