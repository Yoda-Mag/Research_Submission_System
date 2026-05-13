package com.submissionsystem;

import com.submissionsystem.controller.SubmissionController;
import com.submissionsystem.decision.DecisionTableEvaluator;
import com.submissionsystem.model.Researcher;
import com.submissionsystem.model.SubmissionData;
import com.submissionsystem.persistence.Database;
import com.submissionsystem.service.EvaluationManager;
import com.submissionsystem.service.NotificationService;
import com.submissionsystem.service.ReviewerManager;
import com.submissionsystem.service.Validator;
import com.submissionsystem.ui.UI;

/**
 * Entry point — wires the optimised system.
 *
 * Runs the same 4 scenarios as the baseline for direct comparison in Task 6.
 */
public class Main {

    public static void main(String[] args) {
        System.out.println("=============================================================");
        System.out.println(" COS730 Assignment 2 - Task 5: Optimised Implementation");
        System.out.println(" Intelligent Submission and Review System (MySQL-backed)");
        System.out.println("=============================================================\n");

        Database               database            = new Database();
        Validator              validator           = new Validator();
        ReviewerManager        reviewerManager     = new ReviewerManager(database);
        DecisionTableEvaluator decisionTable       = new DecisionTableEvaluator();
        NotificationService    notificationService = new NotificationService();

        EvaluationManager evaluationManager = new EvaluationManager(
                database, reviewerManager, decisionTable, notificationService);

        SubmissionController controller = new SubmissionController(
                validator, database, evaluationManager, decisionTable, notificationService);

        UI ui = new UI(controller);

        // Scenario 1
        System.out.println("\n-------------------------------------------------------------");
        System.out.println("SCENARIO 1: Valid submission");
        System.out.println("-------------------------------------------------------------");
        Researcher r1 = new Researcher("U001", "Dr. Thabo Mokoena", "thabo@up.ac.za");
        r1.submitResearchOutput(new SubmissionData("SUB-2026-001",
            "Deep Learning Approaches for Code Smell Detection",
            "This paper presents a novel approach using transformer models...",
            "PDF", r1), ui);

        // Scenario 2
        System.out.println("\n-------------------------------------------------------------");
        System.out.println("SCENARIO 2: Invalid — missing content");
        System.out.println("-------------------------------------------------------------");
        Researcher r2 = new Researcher("U002", "Ms. Lerato Sithole", "lerato@up.ac.za");
        r2.submitResearchOutput(new SubmissionData("SUB-2026-002",
            "Quantum Computing in Database Optimisation",
            "", "PDF", r2), ui);

        // Scenario 3
        System.out.println("\n-------------------------------------------------------------");
        System.out.println("SCENARIO 3: Invalid — unsupported format");
        System.out.println("-------------------------------------------------------------");
        Researcher r3 = new Researcher("U003", "Mr. Sipho Zulu", "sipho@up.ac.za");
        r3.submitResearchOutput(new SubmissionData("SUB-2026-003",
            "Blockchain in Healthcare Data Management",
            "This paper examines distributed ledger technology...",
            "PAGES", r3), ui);

        // Scenario 4
        System.out.println("\n-------------------------------------------------------------");
        System.out.println("SCENARIO 4: Second valid submission");
        System.out.println("-------------------------------------------------------------");
        Researcher r4 = new Researcher("U004", "Prof. Nandi Dube", "nandi@up.ac.za");
        r4.submitResearchOutput(new SubmissionData("SUB-2026-004",
            "Formal Verification of Microservices Architectures",
            "We propose a Z-notation based verification framework...",
            "DOCX", r4), ui);

        System.out.println("\n=============================================================");
        System.out.println(" All scenarios completed.");
        System.out.println("=============================================================");

        database.close();
    }
}