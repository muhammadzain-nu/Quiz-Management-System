package manager;

import interfaces.Manageable;
import model.QuizResult;
import model.Student;
import model.User;
import util.FileManager;

import java.time.LocalDate;
import java.util.Comparator;
import java.util.List;
import java.util.OptionalDouble;
import java.util.Scanner;

/**
 * ResultManager — Implements Manageable to manage QuizResult CRUD.
 *
 * Demonstrates:
 *   - Polymorphism via Manageable interface
 *   - Analytics: highest score, average score per student, leaderboard
 *   - Delegation to FileManager for persistence
 */
public class ResultManager implements Manageable {

    private final Scanner scanner;

    public ResultManager() {
        this.scanner = new Scanner(System.in);
    }

    // ===================================================================
    //  Manageable interface — interactive console methods
    // ===================================================================

    /**
     * Interactively save a quiz result (used in testing; normally called from QuizEngine).
     */
    @Override
    public void add() {
        System.out.println("\n--- Add Quiz Result ---");
        System.out.print("Student ID   : ");
        int    sid   = readInt();
        System.out.print("Student name : ");
        String name  = scanner.nextLine().trim();
        System.out.print("Score (correct answers): ");
        int    score = readInt();
        System.out.print("Total questions        : ");
        int    total = readInt();

        QuizResult r = new QuizResult(sid, name, score, total, LocalDate.now());
        FileManager.addResult(r);
        System.out.println("✔ Result saved. Percentage: "
            + String.format("%.1f%%", r.getPercentage())
            + " | Grade: " + r.getGrade());
    }

    /**
     * Interactively update an existing result (re-submit).
     */
    @Override
    public void update() {
        System.out.println("\n--- Update Quiz Result ---");
        System.out.print("Student ID   : ");
        int sid = readInt();
        System.out.print("Date (YYYY-MM-DD): ");
        LocalDate date;
        try { date = LocalDate.parse(scanner.nextLine().trim()); }
        catch (Exception e) { System.out.println("✘ Invalid date format."); return; }

        System.out.print("New score    : ");
        int score = readInt();
        System.out.print("Total questions: ");
        int total = readInt();

        User u = FileManager.getUserById(sid);
        String name = (u != null) ? u.getUsername() : "Unknown";

        QuizResult updated = new QuizResult(sid, name, score, total, date);
        boolean ok = FileManager.updateResult(updated);
        System.out.println(ok ? "✔ Result updated." : "✘ Result not found for that student/date.");
    }

    /**
     * Interactively delete a result by student ID + date.
     */
    @Override
    public void delete() {
        System.out.println("\n--- Delete Quiz Result ---");
        System.out.print("Student ID       : ");
        int sid = readInt();
        System.out.print("Date (YYYY-MM-DD): ");
        LocalDate date;
        try { date = LocalDate.parse(scanner.nextLine().trim()); }
        catch (Exception e) { System.out.println("✘ Invalid date format."); return; }

        boolean ok = FileManager.deleteResult(sid, date);
        System.out.println(ok ? "✔ Result deleted." : "✘ Result not found.");
    }

    /**
     * Print all results (admin view — full leaderboard).
     */
    @Override
    public void viewAll() {
        List<QuizResult> all = FileManager.readAllResults();
        if (all.isEmpty()) {
            System.out.println("  (No results found.)");
            return;
        }
        System.out.println("\n--- All Quiz Results (" + all.size() + ") ---");
        System.out.printf("  %-5s %-15s %-7s %-8s %-8s %-6s%n",
            "SID", "Name", "Score", "Total", "Pct%", "Grade");
        System.out.println("  " + "─".repeat(55));
        all.stream()
            .sorted(Comparator.comparingDouble(QuizResult::getPercentage).reversed())
            .forEach(r -> System.out.printf("  %-5d %-15s %-7s %-8s %-8s %-6s%n",
                r.getStudentId(), r.getStudentName(),
                r.getScore(), r.getTotalQuestions(),
                String.format("%.1f%%", r.getPercentage()),
                r.getGrade()));
    }

    // ===================================================================
    //  Programmatic API — used by QuizEngine, GUI, and Main console menu
    // ===================================================================

    /** Save a result programmatically (called from QuizEngine). */
    public void saveResult(QuizResult result) {
        FileManager.addResult(result);
        // Optionally update the Student's running average
        User u = FileManager.getUserById(result.getStudentId());
        if (u instanceof Student s) {
            s.recordQuizResult(result.getPercentage());
            FileManager.updateUser(s);
        }
    }

    /** Get all results for a specific student (quiz history). */
    public List<QuizResult> getResultsByStudent(int studentId) {
        return FileManager.getResultsByStudentId(studentId);
    }

    /** Get all results across all students (admin overview). */
    public List<QuizResult> getAllResults() {
        return FileManager.readAllResults();
    }

    /**
     * Get the highest scoring result across all students.
     * Returns null if no results exist.
     */
    public QuizResult getHighestScore() {
        return FileManager.readAllResults().stream()
            .max(Comparator.comparingDouble(QuizResult::getPercentage))
            .orElse(null);
    }

    /**
     * Get the highest scoring result for a specific student.
     * Returns null if student has no results.
     */
    public QuizResult getHighestScoreByStudent(int studentId) {
        return FileManager.getResultsByStudentId(studentId).stream()
            .max(Comparator.comparingDouble(QuizResult::getPercentage))
            .orElse(null);
    }

    /**
     * Calculate the average percentage score across all quiz attempts.
     * Returns 0.0 if no results exist.
     */
    public double getOverallAverageScore() {
        OptionalDouble avg = FileManager.readAllResults().stream()
            .mapToDouble(QuizResult::getPercentage)
            .average();
        return avg.orElse(0.0);
    }

    /**
     * Calculate the average score (overall).
     */
    public double getAverageScore() {
        return getOverallAverageScore();
    }

    /**
     * Get the top percentage score across all quiz results.
     */
    public double getTopScore() {
        QuizResult top = getHighestScore();
        return (top != null) ? top.getPercentage() : 0.0;
    }

    /**
     * Calculate the average percentage for a specific student.
     * Returns 0.0 if no results.
     */
    public double getAverageScoreByStudent(int studentId) {
        OptionalDouble avg = FileManager.getResultsByStudentId(studentId).stream()
            .mapToDouble(QuizResult::getPercentage)
            .average();
        return avg.orElse(0.0);
    }

    /**
     * Print a student's quiz history to the console.
     */
    public void printStudentHistory(int studentId) {
        List<QuizResult> results = getResultsByStudent(studentId);
        if (results.isEmpty()) {
            System.out.println("  (No quiz history found.)");
            return;
        }
        System.out.println("\n--- Quiz History (Student ID: " + studentId + ") ---");
        System.out.printf("  %-12s %-7s %-8s %-8s %-6s%n",
            "Date", "Score", "Total", "Pct%", "Grade");
        System.out.println("  " + "─".repeat(48));
        results.stream()
            .sorted(Comparator.comparing(QuizResult::getDate).reversed())
            .forEach(r -> System.out.printf("  %-12s %-7s %-8s %-8s %-6s%n",
                r.getDate(), r.getScore(), r.getTotalQuestions(),
                String.format("%.1f%%", r.getPercentage()), r.getGrade()));

        System.out.printf("%n  Best score  : %.1f%%%n", getAverageScoreByStudent(studentId));
        QuizResult best = getHighestScoreByStudent(studentId);
        if (best != null) {
            System.out.printf("  Highest     : %d/%d (%.1f%%) on %s%n",
                best.getScore(), best.getTotalQuestions(),
                best.getPercentage(), best.getDate());
        }
    }

    // ===================================================================
    //  Private helpers
    // ===================================================================
    private int readInt() {
        try { return Integer.parseInt(scanner.nextLine().trim()); }
        catch (NumberFormatException e) { return -1; }
    }
}
