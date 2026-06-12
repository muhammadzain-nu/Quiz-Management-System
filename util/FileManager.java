package util;

import model.*;

import java.io.*;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

/**
 * FileManager — Utility class for all file I/O operations.
 *
 * Demonstrates: File handling with java.io (BufferedReader / BufferedWriter).
 * Handles CRUD (Create, Read, Update, Delete) for three data files:
 *   - data/users.txt       (Admin and Student records)
 *   - data/questions.txt   (Question records)
 *   - data/results.txt     (QuizResult records)
 *
 * File format uses pipe '|' as a delimiter.
 */
public class FileManager {

    // -----------------------------------------------------------------------
    // File paths (relative to the project root)
    // -----------------------------------------------------------------------
    private static final String DATA_DIR       = "data";
    private static final String USERS_FILE     = DATA_DIR + File.separator + "users.txt";
    private static final String QUESTIONS_FILE = DATA_DIR + File.separator + "questions.txt";
    private static final String RESULTS_FILE   = DATA_DIR + File.separator + "results.txt";

    // -----------------------------------------------------------------------
    // Static initialiser — ensure the data directory and files exist
    // -----------------------------------------------------------------------
    static {
        new File(DATA_DIR).mkdirs();
        createFileIfMissing(USERS_FILE);
        createFileIfMissing(QUESTIONS_FILE);
        createFileIfMissing(RESULTS_FILE);
    }

    private static void createFileIfMissing(String path) {
        try {
            File f = new File(path);
            if (!f.exists()) f.createNewFile();
        } catch (IOException e) {
            System.err.println("Could not initialise file: " + path + " — " + e.getMessage());
        }
    }

    // =======================================================================
    //  USERS  (users.txt)
    //  Format: id|username|password|role[|extra fields...]
    //   Admin  : id|username|password|ADMIN|department
    //   Student: id|username|password|STUDENT|enrollmentNumber|totalQuizzesTaken|averageScore
    // =======================================================================

    /** Read all users from users.txt and return them as User objects (Admin or Student). */
    public static List<User> readAllUsers() {
        List<User> users = new ArrayList<>();
        try (BufferedReader br = new BufferedReader(new FileReader(USERS_FILE))) {
            String line;
            while ((line = br.readLine()) != null) {
                line = line.trim();
                if (line.isEmpty()) continue;
                User u = parseUser(line);
                if (u != null) users.add(u);
            }
        } catch (IOException e) {
            System.err.println("Error reading users: " + e.getMessage());
        }
        return users;
    }

    private static User parseUser(String line) {
        String[] p = line.split("\\|", -1);
        if (p.length < 4) return null;
        try {
            int    id       = Integer.parseInt(p[0].trim());
            String username = p[1].trim();
            String password = p[2].trim();
            String role     = p[3].trim();

            if ("ADMIN".equalsIgnoreCase(role)) {
                String dept = p.length > 4 ? p[4].trim() : "Administration";
                return new Admin(id, username, password, dept);

            } else if ("STUDENT".equalsIgnoreCase(role)) {
                String enrollmentNo      = p.length > 4 ? p[4].trim() : "ENR-" + id;
                int    totalQuizzesTaken = p.length > 5 ? Integer.parseInt(p[5].trim()) : 0;
                double averageScore      = p.length > 6 ? Double.parseDouble(p[6].trim()) : 0.0;
                return new Student(id, username, password, enrollmentNo, totalQuizzesTaken, averageScore);
            }
        } catch (NumberFormatException e) {
            System.err.println("Malformed user record: " + line);
        }
        return null;
    }

    /** Overwrite users.txt with the given list. */
    private static void writeAllUsers(List<User> users) {
        try (BufferedWriter bw = new BufferedWriter(new FileWriter(USERS_FILE, false))) {
            for (User u : users) {
                bw.write(u.toString());
                bw.newLine();
            }
        } catch (IOException e) {
            System.err.println("Error writing users: " + e.getMessage());
        }
    }

    /** CREATE — append a new user. Returns false if username already exists. */
    public static boolean addUser(User user) {
        List<User> existing = readAllUsers();
        for (User u : existing) {
            if (u.getUsername().equalsIgnoreCase(user.getUsername())) return false;
        }
        existing.add(user);
        writeAllUsers(existing);
        return true;
    }

    /** READ — find a user by ID. Returns null if not found. */
    public static User getUserById(int id) {
        for (User u : readAllUsers()) {
            if (u.getId() == id) return u;
        }
        return null;
    }

    /** READ — find a user by username (case-insensitive). Returns null if not found. */
    public static User getUserByUsername(String username) {
        for (User u : readAllUsers()) {
            if (u.getUsername().equalsIgnoreCase(username)) return u;
        }
        return null;
    }

    /** UPDATE — replace the record matching user.getId(). Returns false if not found. */
    public static boolean updateUser(User updatedUser) {
        List<User> users = readAllUsers();
        boolean found = false;
        for (int i = 0; i < users.size(); i++) {
            if (users.get(i).getId() == updatedUser.getId()) {
                users.set(i, updatedUser);
                found = true;
                break;
            }
        }
        if (found) writeAllUsers(users);
        return found;
    }

    /** DELETE — remove the user with the given ID. Returns false if not found. */
    public static boolean deleteUser(int id) {
        List<User> users = readAllUsers();
        boolean removed = users.removeIf(u -> u.getId() == id);
        if (removed) writeAllUsers(users);
        return removed;
    }

    /** Utility — generate the next available user ID. */
    public static int getNextUserId() {
        return readAllUsers().stream().mapToInt(User::getId).max().orElse(0) + 1;
    }

    // =======================================================================
    //  QUESTIONS  (questions.txt)
    //  Format: id|questionText|optA|optB|optC|optD|correctOption|category|difficulty
    // =======================================================================

    /** Read all questions from questions.txt. */
    public static List<Question> readAllQuestions() {
        List<Question> questions = new ArrayList<>();
        try (BufferedReader br = new BufferedReader(new FileReader(QUESTIONS_FILE))) {
            String line;
            while ((line = br.readLine()) != null) {
                line = line.trim();
                if (line.isEmpty()) continue;
                Question q = parseQuestion(line);
                if (q != null) questions.add(q);
            }
        } catch (IOException e) {
            System.err.println("Error reading questions: " + e.getMessage());
        }
        return questions;
    }

    private static Question parseQuestion(String line) {
        String[] p = line.split("\\|", -1);
        if (p.length < 9) return null;
        try {
            return new Question(
                Integer.parseInt(p[0].trim()),
                p[1].trim(), p[2].trim(), p[3].trim(),
                p[4].trim(), p[5].trim(),
                p[6].trim(), p[7].trim(), p[8].trim()
            );
        } catch (NumberFormatException e) {
            System.err.println("Malformed question record: " + line);
            return null;
        }
    }

    private static void writeAllQuestions(List<Question> questions) {
        try (BufferedWriter bw = new BufferedWriter(new FileWriter(QUESTIONS_FILE, false))) {
            for (Question q : questions) {
                bw.write(q.toString());
                bw.newLine();
            }
        } catch (IOException e) {
            System.err.println("Error writing questions: " + e.getMessage());
        }
    }

    /** CREATE — add a new question. */
    public static void addQuestion(Question question) {
        List<Question> questions = readAllQuestions();
        questions.add(question);
        writeAllQuestions(questions);
    }

    /** READ — get a question by its ID. */
    public static Question getQuestionById(int id) {
        for (Question q : readAllQuestions()) {
            if (q.getId() == id) return q;
        }
        return null;
    }

    /** READ — get questions by category (case-insensitive). */
    public static List<Question> getQuestionsByCategory(String category) {
        List<Question> result = new ArrayList<>();
        for (Question q : readAllQuestions()) {
            if (q.getCategory().equalsIgnoreCase(category)) result.add(q);
        }
        return result;
    }

    /** UPDATE — replace the record matching question.getId(). */
    public static boolean updateQuestion(Question updatedQuestion) {
        List<Question> questions = readAllQuestions();
        boolean found = false;
        for (int i = 0; i < questions.size(); i++) {
            if (questions.get(i).getId() == updatedQuestion.getId()) {
                questions.set(i, updatedQuestion);
                found = true;
                break;
            }
        }
        if (found) writeAllQuestions(questions);
        return found;
    }

    /** DELETE — remove a question by ID. */
    public static boolean deleteQuestion(int id) {
        List<Question> questions = readAllQuestions();
        boolean removed = questions.removeIf(q -> q.getId() == id);
        if (removed) writeAllQuestions(questions);
        return removed;
    }

    /** Utility — next available question ID. */
    public static int getNextQuestionId() {
        return readAllQuestions().stream().mapToInt(Question::getId).max().orElse(0) + 1;
    }

    // =======================================================================
    //  RESULTS  (results.txt)
    //  Format: studentId|studentName|score|totalQuestions|date|percentage
    // =======================================================================

    /** Read all results from results.txt. */
    public static List<QuizResult> readAllResults() {
        List<QuizResult> results = new ArrayList<>();
        try (BufferedReader br = new BufferedReader(new FileReader(RESULTS_FILE))) {
            String line;
            while ((line = br.readLine()) != null) {
                line = line.trim();
                if (line.isEmpty()) continue;
                QuizResult r = parseResult(line);
                if (r != null) results.add(r);
            }
        } catch (IOException e) {
            System.err.println("Error reading results: " + e.getMessage());
        }
        return results;
    }

    private static QuizResult parseResult(String line) {
        String[] p = line.split("\\|", -1);
        if (p.length < 6) return null;
        try {
            int       studentId      = Integer.parseInt(p[0].trim());
            String    studentName    = p[1].trim();
            int       score          = Integer.parseInt(p[2].trim());
            int       totalQuestions = Integer.parseInt(p[3].trim());
            LocalDate date           = LocalDate.parse(p[4].trim());
            // percentage is recalculated, not stored separately on reconstruct
            return new QuizResult(studentId, studentName, score, totalQuestions, date);
        } catch (Exception e) {
            System.err.println("Malformed result record: " + line);
            return null;
        }
    }

    private static void writeAllResults(List<QuizResult> results) {
        try (BufferedWriter bw = new BufferedWriter(new FileWriter(RESULTS_FILE, false))) {
            for (QuizResult r : results) {
                bw.write(r.toString());
                bw.newLine();
            }
        } catch (IOException e) {
            System.err.println("Error writing results: " + e.getMessage());
        }
    }

    /** CREATE — append a new quiz result. */
    public static void addResult(QuizResult result) {
        List<QuizResult> results = readAllResults();
        results.add(result);
        writeAllResults(results);
    }

    /** READ — get all results for a specific student. */
    public static List<QuizResult> getResultsByStudentId(int studentId) {
        List<QuizResult> studentResults = new ArrayList<>();
        for (QuizResult r : readAllResults()) {
            if (r.getStudentId() == studentId) studentResults.add(r);
        }
        return studentResults;
    }

    /**
     * UPDATE — update a result record. Results are identified by studentId + date
     * (a student can only take one quiz per day in this simplified model).
     */
    public static boolean updateResult(QuizResult updatedResult) {
        List<QuizResult> results = readAllResults();
        boolean found = false;
        for (int i = 0; i < results.size(); i++) {
            QuizResult r = results.get(i);
            if (r.getStudentId() == updatedResult.getStudentId()
                    && r.getDate().equals(updatedResult.getDate())) {
                results.set(i, updatedResult);
                found = true;
                break;
            }
        }
        if (found) writeAllResults(results);
        return found;
    }

    /** DELETE — remove all results for a student (e.g., when deleting student account). */
    public static boolean deleteResultsByStudentId(int studentId) {
        List<QuizResult> results = readAllResults();
        boolean removed = results.removeIf(r -> r.getStudentId() == studentId);
        if (removed) writeAllResults(results);
        return removed;
    }

    /** DELETE — remove a single result by studentId + date. */
    public static boolean deleteResult(int studentId, LocalDate date) {
        List<QuizResult> results = readAllResults();
        boolean removed = results.removeIf(r ->
            r.getStudentId() == studentId && r.getDate().equals(date));
        if (removed) writeAllResults(results);
        return removed;
    }

    // =======================================================================
    //  UTILITY — clear all data files (useful for testing)
    // =======================================================================
    public static void clearAllFiles() {
        clearFile(USERS_FILE);
        clearFile(QUESTIONS_FILE);
        clearFile(RESULTS_FILE);
    }

    private static void clearFile(String path) {
        try (BufferedWriter bw = new BufferedWriter(new FileWriter(path, false))) {
            // write nothing — effectively clears the file
        } catch (IOException e) {
            System.err.println("Error clearing file " + path + ": " + e.getMessage());
        }
    }
}
