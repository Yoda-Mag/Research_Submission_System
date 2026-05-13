package com.submissionsystem;
import com.submissionsystem.controller.SubmissionController;
import com.submissionsystem.model.Researcher;
import com.submissionsystem.model.SubmissionData;
import com.submissionsystem.service.*;
import com.submissionsystem.ui.UI;
public class Main {
    public static void main(String[] args) {
        System.out.println("=============================================================");
        System.out.println(" COS730 Assignment 2 - Task 1: Baseline Implementation");
        System.out.println("=============================================================\n");

        NotificationService notificationService = new NotificationService();
        Database            database            = new Database();
        EvaluationManager   evaluationManager   = new EvaluationManager(database, notificationService);
        Validator           validator           = new Validator();
        ReviewerManager     reviewerManager     = new ReviewerManager(database);
        SubmissionController controller         = new SubmissionController(validator, database, reviewerManager, evaluationManager, notificationService);
        UI ui = new UI(controller);

        System.out.println("-------------------------------------------------------------");
        System.out.println("SCENARIO 1: Valid submission");
        System.out.println("-------------------------------------------------------------");
        Researcher r1 = new Researcher("U001", "Dr. Thabo Mokoena", "thabo@up.ac.za");
        r1.submitResearchOutput(new SubmissionData("SUB-2026-001",
            "Deep Learning Approaches for Code Smell Detection",
            "This paper presents a novel approach using transformer models...",
            "PDF", r1), ui);

        System.out.println("\n-------------------------------------------------------------");
        System.out.println("SCENARIO 2: Invalid — missing content");
        System.out.println("-------------------------------------------------------------");
        Researcher r2 = new Researcher("U002", "Ms. Lerato Sithole", "lerato@up.ac.za");
        r2.submitResearchOutput(new SubmissionData("SUB-2026-002",
            "Quantum Computing in Database Optimisation",
            "", "PDF", r2), ui);

        System.out.println("\n-------------------------------------------------------------");
        System.out.println("SCENARIO 3: Invalid — unsupported format");
        System.out.println("-------------------------------------------------------------");
        Researcher r3 = new Researcher("U003", "Mr. Sipho Zulu", "sipho@up.ac.za");
        r3.submitResearchOutput(new SubmissionData("SUB-2026-003",
            "Blockchain in Healthcare Data Management",
            "This paper examines distributed ledger technology...",
            "PAGES", r3), ui);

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
    }
}