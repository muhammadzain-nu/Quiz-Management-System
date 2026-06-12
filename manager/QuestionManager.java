package manager;

import exceptions.QuestionNotFoundException;
import interfaces.Manageable;
import model.Question;
import util.FileManager;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Scanner;
import java.util.stream.Collectors;

/**
 * QuestionManager — Implements Manageable to manage Question CRUD.
 *
 * Demonstrates:
 *   - Polymorphism via Manageable interface
 *   - Delegation to FileManager for persistence
 *   - Custom exception: QuestionNotFoundException
 */
public class QuestionManager implements Manageable {

    private final Scanner scanner;

    public QuestionManager() {
        this.scanner = new Scanner(System.in);
    }

    // ===================================================================
    //  Manageable interface implementation (interactive console methods)
    // ===================================================================

    /**
     * Interactively prompts the admin to enter a new question and persists it.
     */
    @Override
    public void add() {
        System.out.println("\n--- Add New Question ---");
        int id = FileManager.getNextQuestionId();

        System.out.print("Question text      : ");
        String text = scanner.nextLine().trim();

        System.out.print("Option A           : ");
        String a = scanner.nextLine().trim();
        System.out.print("Option B           : ");
        String b = scanner.nextLine().trim();
        System.out.print("Option C           : ");
        String c = scanner.nextLine().trim();
        System.out.print("Option D           : ");
        String d = scanner.nextLine().trim();

        System.out.print("Correct option (A/B/C/D): ");
        String correct = scanner.nextLine().trim().toUpperCase();

        System.out.print("Category           : ");
        String category = scanner.nextLine().trim();

        System.out.print("Difficulty (Easy/Medium/Hard): ");
        String difficulty = scanner.nextLine().trim();

        Question q = new Question(id, text, a, b, c, d, correct, category, difficulty);
        FileManager.addQuestion(q);
        System.out.println("✔ Question added with ID: " + id);
    }

    /**
     * Interactively prompts the admin to update an existing question.
     */
    @Override
    public void update() {
        System.out.println("\n--- Update Question ---");
        System.out.print("Enter question ID to update: ");
        int id = readInt();

        try {
            Question q = getQuestionByIdOrThrow(id);
            System.out.println("Current: " + q.toDisplayString());
            System.out.println("Enter new values (press Enter to keep current):");

            System.out.print("Question text [" + q.getQuestionText() + "]: ");
            String t = scanner.nextLine().trim();
            if (!t.isEmpty()) q.setQuestionText(t);

            System.out.print("Option A [" + q.getOptionA() + "]: ");
            String a = scanner.nextLine().trim();
            if (!a.isEmpty()) q.setOptionA(a);

            System.out.print("Option B [" + q.getOptionB() + "]: ");
            String b = scanner.nextLine().trim();
            if (!b.isEmpty()) q.setOptionB(b);

            System.out.print("Option C [" + q.getOptionC() + "]: ");
            String c = scanner.nextLine().trim();
            if (!c.isEmpty()) q.setOptionC(c);

            System.out.print("Option D [" + q.getOptionD() + "]: ");
            String d = scanner.nextLine().trim();
            if (!d.isEmpty()) q.setOptionD(d);

            System.out.print("Correct option [" + q.getCorrectOption() + "]: ");
            String cor = scanner.nextLine().trim().toUpperCase();
            if (!cor.isEmpty()) q.setCorrectOption(cor);

            System.out.print("Category [" + q.getCategory() + "]: ");
            String cat = scanner.nextLine().trim();
            if (!cat.isEmpty()) q.setCategory(cat);

            System.out.print("Difficulty [" + q.getDifficulty() + "]: ");
            String diff = scanner.nextLine().trim();
            if (!diff.isEmpty()) q.setDifficulty(diff);

            FileManager.updateQuestion(q);
            System.out.println("✔ Question " + id + " updated.");

        } catch (QuestionNotFoundException e) {
            System.out.println("✘ " + e.getMessage());
        }
    }

    /**
     * Interactively prompts the admin to delete a question by ID.
     */
    @Override
    public void delete() {
        System.out.println("\n--- Delete Question ---");
        System.out.print("Enter question ID to delete: ");
        int id = readInt();
        try {
            getQuestionByIdOrThrow(id); // verify it exists first
            boolean ok = FileManager.deleteQuestion(id);
            System.out.println(ok ? "✔ Question " + id + " deleted." : "✘ Delete failed.");
        } catch (QuestionNotFoundException e) {
            System.out.println("✘ " + e.getMessage());
        }
    }

    /**
     * Prints all questions stored in questions.txt.
     */
    @Override
    public void viewAll() {
        List<Question> all = FileManager.readAllQuestions();
        if (all.isEmpty()) {
            System.out.println("  (No questions found.)");
            return;
        }
        System.out.println("\n--- All Questions (" + all.size() + ") ---");
        for (Question q : all) {
            System.out.println(q.toDisplayString());
            System.out.println("  ─────────────────────────────────────");
        }
    }

    // ===================================================================
    //  Programmatic (non-interactive) API — used by QuizEngine & GUI
    // ===================================================================

    /** Add a question programmatically (no console prompts). */
    public void addQuestion(Question q) {
        FileManager.addQuestion(q);
    }

    /** Retrieve a question by ID, throwing QuestionNotFoundException if missing. */
    public Question getQuestionByIdOrThrow(int id) throws QuestionNotFoundException {
        Question q = FileManager.getQuestionById(id);
        if (q == null) throw new QuestionNotFoundException(id);
        return q;
    }

    /** Return all questions in the data store. */
    public List<Question> getAllQuestions() {
        return FileManager.readAllQuestions();
    }

    /**
     * Return questions filtered by category (case-insensitive).
     * Returns all questions if category is null or empty.
     */
    public List<Question> getQuestionsByCategory(String category) {
        if (category == null || category.isBlank()) return getAllQuestions();
        return FileManager.getQuestionsByCategory(category);
    }

    /**
     * Return questions filtered by difficulty (case-insensitive).
     */
    public List<Question> getQuestionsByDifficulty(String difficulty) {
        return getAllQuestions().stream()
            .filter(q -> q.getDifficulty().equalsIgnoreCase(difficulty))
            .collect(Collectors.toList());
    }

    /**
     * Return {@code count} randomly selected questions.
     * If fewer questions exist than requested, returns all of them.
     */
    public List<Question> getRandomQuestions(int count) {
        List<Question> all = new ArrayList<>(getAllQuestions());
        Collections.shuffle(all);
        return all.subList(0, Math.min(count, all.size()));
    }

    /**
     * Return {@code count} randomly selected questions from a specific category.
     */
    public List<Question> getRandomQuestions(int count, String category) {
        List<Question> pool = new ArrayList<>(getQuestionsByCategory(category));
        Collections.shuffle(pool);
        return pool.subList(0, Math.min(count, pool.size()));
    }

    /** Return a distinct list of all categories present in the question bank. */
    public List<String> getAllCategories() {
        return getAllQuestions().stream()
            .map(Question::getCategory)
            .distinct()
            .sorted()
            .collect(Collectors.toList());
    }

    /** Return total number of questions. */
    public int getQuestionCount() {
        return getAllQuestions().size();
    }

    // ===================================================================
    //  Private helpers
    // ===================================================================
    private int readInt() {
        try { return Integer.parseInt(scanner.nextLine().trim()); }
        catch (NumberFormatException e) { return -1; }
    }
}
