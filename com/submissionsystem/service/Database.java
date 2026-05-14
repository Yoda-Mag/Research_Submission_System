package com.submissionsystem.service;

import com.submissionsystem.model.Reviewer;
import com.submissionsystem.model.SubmissionData;
import com.submissionsystem.benchmark.SqlTracker;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

/**
 * MySQL-backed Database via JDBC.
 *
 * BASELINE NOTE:
 *   This is the baseline implementation — it preserves all the design flaws
 *   identified in Task 2 (bloated controller, two-pass filtering, scattered
 *   decisions, etc.). The ONLY change from Task 1 is replacing the in-memory
 *   ArrayLists with real MySQL persistence, so that Task 6's empirical
 *   benchmarking compares the two designs fairly.
 *
 *   No updateReviewerWorkload() method — the baseline's ReviewerManager
 *   mutates Reviewer state directly in memory and never persists it.
 *   This is consistent with the original baseline behaviour.
 */
public class Database {

    private static final String DB_URL  = "jdbc:mysql://localhost:3306/submission_system"
            + "?useSSL=false&serverTimezone=UTC&allowPublicKeyRetrieval=true";
    private static final String DB_USER = "root";
    private static final String DB_PASS = "NewPassword123";

    private Connection connection;

    public Database() {
        try {
            Class.forName("com.mysql.cj.jdbc.Driver");
            connection = DriverManager.getConnection(DB_URL, DB_USER, DB_PASS);
            System.out.println("[Database] Connected to MySQL: submission_system");
            initSchema();
            seedReviewersIfEmpty();
        } catch (ClassNotFoundException e) {
            throw new RuntimeException("[Database] MySQL JDBC driver not found "
                    + "on classpath. Add mysql-connector-j-9.7.0.jar to lib/ folder.", e);
        } catch (SQLException e) {
            throw new RuntimeException("[Database] Failed to initialise MySQL: "
                    + e.getMessage(), e);
        }
    }

    private void initSchema() throws SQLException {
        try (Statement stmt = connection.createStatement()) {
            stmt.execute(
                "CREATE TABLE IF NOT EXISTS submissions (" +
                "  submission_id VARCHAR(64) PRIMARY KEY, " +
                "  title VARCHAR(255) NOT NULL, " +
                "  content TEXT, " +
                "  format VARCHAR(16) NOT NULL, " +
                "  researcher_id VARCHAR(64) NOT NULL, " +
                "  researcher_name VARCHAR(255) NOT NULL, " +
                "  created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP" +
                ")"
            );
            stmt.execute(
                "CREATE TABLE IF NOT EXISTS reviewers (" +
                "  reviewer_id VARCHAR(64) PRIMARY KEY, " +
                "  name VARCHAR(255) NOT NULL, " +
                "  expertise VARCHAR(128), " +
                "  current_workload INT DEFAULT 0" +
                ")"
            );
            stmt.execute(
                "CREATE TABLE IF NOT EXISTS scores (" +
                "  id INT AUTO_INCREMENT PRIMARY KEY, " +
                "  score DOUBLE NOT NULL, " +
                "  recorded_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP" +
                ")"
            );
            System.out.println("[Database] Schema initialised");
        }
    }

    private void seedReviewersIfEmpty() throws SQLException {
        try (Statement stmt = connection.createStatement();
             ResultSet rs = stmt.executeQuery("SELECT COUNT(*) FROM reviewers")) {
            if (rs.next() && rs.getInt(1) == 0) {
                String insert = "INSERT INTO reviewers " +
                        "(reviewer_id, name, expertise, current_workload) VALUES (?, ?, ?, ?)";
                try (PreparedStatement ps = connection.prepareStatement(insert)) {
                    addReviewer(ps, "R001", "Dr. Alice Mthembu",   "Machine Learning",     2);
                    addReviewer(ps, "R002", "Prof. John Dlamini",  "Software Engineering", 1);
                    addReviewer(ps, "R003", "Dr. Sarah Nkosi",     "Data Science",         3);
                    addReviewer(ps, "R004", "Dr. Carlos Ferreira", "Security",             0);
                    addReviewer(ps, "R005", "Prof. Yuki Tanaka",   "Distributed Systems",  1);
                }
                System.out.println("[Database] Reviewer pool seeded (5 reviewers)");
            }
        }
    }

    private void addReviewer(PreparedStatement ps, String id, String name,
                             String expertise, int workload) throws SQLException {
        ps.setString(1, id);
        ps.setString(2, name);
        ps.setString(3, expertise);
        ps.setInt(4, workload);
        ps.executeUpdate();
    }

    /**
     * Trace: SubmissionController -> Database : saveSubmission(data)
     *        SubmissionController <- Database : confirmation
     */
    public String saveSubmission(SubmissionData data) {
        String sql = "INSERT INTO submissions " +
                "(submission_id, title, content, format, researcher_id, researcher_name) " +
                "VALUES (?, ?, ?, ?, ?, ?) " +
                "ON DUPLICATE KEY UPDATE title=VALUES(title), content=VALUES(content), " +
                "format=VALUES(format), researcher_id=VALUES(researcher_id), " +
                "researcher_name=VALUES(researcher_name)";
        try (PreparedStatement ps = connection.prepareStatement(sql)) {
            SqlTracker.recordInsert();
            ps.setString(1, data.getSubmissionId());
            ps.setString(2, data.getTitle());
            ps.setString(3, data.getContent());
            ps.setString(4, data.getFormat());
            ps.setString(5, data.getResearcher().getResearcherId());
            ps.setString(6, data.getResearcher().getName());
            ps.executeUpdate();
            String confirmation = "SAVED:" + data.getSubmissionId();
            System.out.println("[Database] " + confirmation);
            return confirmation;
        } catch (SQLException e) {
            throw new RuntimeException("[Database] saveSubmission failed", e);
        }
    }

    /**
     * Trace: Database -> ReviewerManager : fetchReviewers()
     *        Database <- ReviewerManager : reviewerList
     */
    public List<Reviewer> fetchReviewers() {
        List<Reviewer> reviewers = new ArrayList<>();
        String sql = "SELECT reviewer_id, name, expertise, current_workload FROM reviewers";
        try (Statement stmt = connection.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            SqlTracker.recordSelect();
            while (rs.next()) {
                reviewers.add(new Reviewer(
                    rs.getString("reviewer_id"),
                    rs.getString("name"),
                    rs.getString("expertise"),
                    rs.getInt("current_workload")
                ));
            }
            System.out.println("[Database] Fetching reviewer list (" + reviewers.size() + " reviewers)");
            return reviewers;
        } catch (SQLException e) {
            throw new RuntimeException("[Database] fetchReviewers failed", e);
        }
    }

    /**
     * Trace: Database <- Reviewer : saveScore(score)
     */
    public void saveScore(double score) {
        String sql = "INSERT INTO scores (score) VALUES (?)";
        try (PreparedStatement ps = connection.prepareStatement(sql)) {
            SqlTracker.recordInsert();
            ps.setDouble(1, score);
            ps.executeUpdate();
            System.out.println("[Database] Saving score: " + score);
        } catch (SQLException e) {
            throw new RuntimeException("[Database] saveScore failed", e);
        }
    }

    /**
     * Resets reviewer workloads to seed values. Benchmark infrastructure.
     */
    public void resetReviewerWorkloadsForBenchmark() {
        String sql =
            "UPDATE reviewers SET current_workload = CASE " +
            "  WHEN reviewer_id = 'R001' THEN 2 " +
            "  WHEN reviewer_id = 'R002' THEN 1 " +
            "  WHEN reviewer_id = 'R003' THEN 3 " +
            "  WHEN reviewer_id = 'R004' THEN 0 " +
            "  WHEN reviewer_id = 'R005' THEN 1 " +
            "END";
        try (Statement stmt = connection.createStatement()) {
            stmt.executeUpdate(sql);
        } catch (SQLException e) {
            throw new RuntimeException("[Database] resetReviewerWorkloadsForBenchmark failed", e);
        }
    }

    public void close() {
        try {
            if (connection != null && !connection.isClosed()) connection.close();
        } catch (SQLException ignored) { }
    }
}