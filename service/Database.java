package com.submissionsystem.service;

import com.submissionsystem.model.Reviewer;
import com.submissionsystem.model.SubmissionData;

import java.util.ArrayList;
import java.util.List;

/**
 * Represents the Database lifeline in the sequence diagram.
 *
 * Trace:
 *   SubmissionController -> Database : saveSubmission(data)
 *   SubmissionController <- Database : confirmation
 *   Database -> ReviewerManager : fetchReviewers()    (via ReviewerManager)
 *   Database <- ReviewerManager : reviewerList
 *   Database -> ReviewerManager : saveScore(score)    (inner loop)
 */
public class Database {

    // Simulated in-memory storage
    private final List<SubmissionData> submissions = new ArrayList<>();
    private final List<Reviewer>       reviewerPool = new ArrayList<>();
    private final List<Double>         scores       = new ArrayList<>();

    public Database() {
        // Pre-populate reviewer pool to simulate database state
        reviewerPool.add(new Reviewer("R001", "Dr. Alice Mthembu",   "Machine Learning",   2));
        reviewerPool.add(new Reviewer("R002", "Prof. John Dlamini",   "Software Engineering", 1));
        reviewerPool.add(new Reviewer("R003", "Dr. Sarah Nkosi",      "Data Science",       3));
        reviewerPool.add(new Reviewer("R004", "Dr. Carlos Ferreira",  "Security",           0));
        reviewerPool.add(new Reviewer("R005", "Prof. Yuki Tanaka",    "Distributed Systems",1));
    }

    /**
     * Persists the submission.
     * Trace: SubmissionController -> Database : saveSubmission(data)
     *        SubmissionController <- Database : confirmation
     *
     * @return confirmation message
     */
    public String saveSubmission(SubmissionData data) {
        System.out.println("[Database] Saving submission: " + data.getSubmissionId());
        submissions.add(data);
        String confirmation = "SAVED:" + data.getSubmissionId();
        System.out.println("[Database] Confirmation: " + confirmation);
        return confirmation;
    }

    /**
     * Returns all reviewers available in the database.
     * Trace: Database -> ReviewerManager : fetchReviewers()
     *        Database <- ReviewerManager : reviewerList
     *
     * This method is called BY the ReviewerManager; here it simply
     * exposes the reviewer data.
     */
    public List<Reviewer> fetchReviewers() {
        System.out.println("[Database] Fetching reviewer list (" + reviewerPool.size() + " reviewers)");
        return new ArrayList<>(reviewerPool);
    }

    /**
     * Persists a score submitted for a reviewer evaluation.
     * Trace: Database <- Reviewer : saveScore(score)   [inner loop, each reviewer]
     */
    public void saveScore(double score) {
        System.out.println("[Database] Saving score: " + score);
        scores.add(score);
    }

    public List<SubmissionData> getSubmissions() { return submissions; }
    public List<Double>         getScores()      { return scores; }
}
