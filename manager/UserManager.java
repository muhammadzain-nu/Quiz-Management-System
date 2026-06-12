package manager;

import exceptions.InvalidLoginException;
import interfaces.Manageable;
import model.Admin;
import model.Student;
import model.User;
import util.FileManager;

import java.util.List;
import java.util.Scanner;

/**
 * UserManager — Implements Manageable to manage User CRUD.
 *
 * Demonstrates:
 *   - Polymorphism via Manageable interface
 *   - Custom exception: InvalidLoginException (thrown on bad credentials)
 *   - Delegation to FileManager for persistence
 */
public class UserManager implements Manageable {

    private final Scanner scanner;

    public UserManager() {
        this.scanner = new Scanner(System.in);
    }

    // ===================================================================
    //  Manageable interface — interactive console methods
    // ===================================================================

    /**
     * Interactively register a new student (admin-only operation).
     */
    @Override
    public void add() {
        System.out.println("\n--- Register New Student ---");
        int id = FileManager.getNextUserId();

        System.out.print("Username       : ");
        String username = scanner.nextLine().trim();
        System.out.print("Password       : ");
        String password = scanner.nextLine().trim();

        Student s = new Student(id, username, password);
        boolean ok = FileManager.addUser(s);
        if (ok) System.out.println("✔ Student '" + username + "' registered with ID: " + id);
        else    System.out.println("✘ Username '" + username + "' is already taken.");
    }

    /**
     * Interactively update a user's password.
     */
    @Override
    public void update() {
        System.out.println("\n--- Update User ---");
        System.out.print("Enter user ID to update: ");
        int id = readInt();

        User u = FileManager.getUserById(id);
        if (u == null) {
            System.out.println("✘ No user found with ID: " + id);
            return;
        }
        System.out.println("Found: " + u.getUsername() + " (" + u.getRole() + ")");
        System.out.print("New password (press Enter to keep current): ");
        String newPass = scanner.nextLine().trim();
        if (!newPass.isEmpty()) {
            u.setPassword(newPass);
            FileManager.updateUser(u);
            System.out.println("✔ Password updated for user: " + u.getUsername());
        } else {
            System.out.println("No changes made.");
        }
    }

    /**
     * Interactively delete a user account.
     */
    @Override
    public void delete() {
        System.out.println("\n--- Delete User ---");
        System.out.print("Enter user ID to delete: ");
        int id = readInt();
        boolean ok = FileManager.deleteUser(id);
        if (ok) {
            // Also delete their results
            FileManager.deleteResultsByStudentId(id);
            System.out.println("✔ User ID " + id + " and their results deleted.");
        } else {
            System.out.println("✘ No user found with ID: " + id);
        }
    }

    /**
     * Print all users.
     */
    @Override
    public void viewAll() {
        List<User> all = FileManager.readAllUsers();
        if (all.isEmpty()) {
            System.out.println("  (No users found.)");
            return;
        }
        System.out.println("\n--- All Users (" + all.size() + ") ---");
        System.out.printf("  %-5s %-15s %-10s %-12s%n", "ID", "Username", "Role", "Details");
        System.out.println("  " + "─".repeat(50));
        for (User u : all) {
            String details = "";
            if (u instanceof Student s) {
                details = "Quizzes: " + s.getTotalQuizzesTaken()
                        + " | Avg: " + String.format("%.1f%%", s.getAverageScore());
            } else if (u instanceof Admin a) {
                details = "Dept: " + a.getDepartment();
            }
            System.out.printf("  %-5d %-15s %-10s %-12s%n",
                u.getId(), u.getUsername(), u.getRole(), details);
        }
    }

    // ===================================================================
    //  Programmatic API — used by QuizEngine, GUI, and Main console menu
    // ===================================================================

    /**
     * Authenticate any user (admin or student) against users.txt.
     * Throws InvalidLoginException if credentials are wrong or user not found.
     *
     * @param username entered username
     * @param password entered password
     * @param role     expected role: "ADMIN" or "STUDENT"
     * @return the authenticated User object
     * @throws InvalidLoginException on bad credentials or wrong role
     */
    public User login(String username, String password, String role) throws InvalidLoginException {
        User u = FileManager.getUserByUsername(username);

        if (u == null) {
            throw new InvalidLoginException(
                "No account found with username '" + username + "'.", username);
        }
        if (!u.getPassword().equals(password)) {
            throw new InvalidLoginException(
                "Incorrect password for user '" + username + "'.", username);
        }
        if (!u.getRole().equalsIgnoreCase(role)) {
            throw new InvalidLoginException(
                "User '" + username + "' does not have the '" + role + "' role.", username);
        }
        return u;
    }

    /**
     * Convenience login that auto-detects the role from the stored record.
     * Throws InvalidLoginException on wrong username or password.
     */
    public User login(String username, String password) throws InvalidLoginException {
        User u = FileManager.getUserByUsername(username);
        if (u == null) {
            throw new InvalidLoginException(
                "No account found with username '" + username + "'.", username);
        }
        if (!u.getPassword().equals(password)) {
            throw new InvalidLoginException(
                "Incorrect password for user '" + username + "'.", username);
        }
        return u;
    }

    /** Register a new student programmatically. Returns false if username taken. */
    public boolean registerStudent(String username, String password) {
        int id = FileManager.getNextUserId();
        Student s = new Student(id, username, password);
        return FileManager.addUser(s);
    }

    /** Register a new admin programmatically. Returns false if username taken. */
    public boolean registerAdmin(String username, String password, String department) {
        int id = FileManager.getNextUserId();
        Admin a = new Admin(id, username, password, department);
        return FileManager.addUser(a);
    }

    /** Return all users. */
    public List<User> getAllUsers() {
        return FileManager.readAllUsers();
    }

    /** Update a user record. */
    public boolean updateUser(User u) {
        return FileManager.updateUser(u);
    }

    /** Delete a user and their quiz history. */
    public boolean deleteUser(int id) {
        boolean ok = FileManager.deleteUser(id);
        if (ok) FileManager.deleteResultsByStudentId(id);
        return ok;
    }

    /** Check whether a username is already registered. */
    public boolean usernameExists(String username) {
        return FileManager.getUserByUsername(username) != null;
    }

    /** Return a User by ID (null if not found). */
    public User getUserById(int id) {
        return FileManager.getUserById(id);
    }

    // ===================================================================
    //  Private helpers
    // ===================================================================
    private int readInt() {
        try { return Integer.parseInt(scanner.nextLine().trim()); }
        catch (NumberFormatException e) { return -1; }
    }
}
