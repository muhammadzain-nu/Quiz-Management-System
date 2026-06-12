import gui.LoginFrame;
import gui.UITheme;
import manager.UserManager;
import manager.QuestionManager;
import model.*;
import util.FileManager;

import javax.swing.*;
import java.time.LocalDate;

/**
 * Main.java — Application entry point.
 *
 * Prompt 3: Launches the Swing GUI via SwingUtilities.invokeLater.
 *
 * Seeds demo data on first run (if data files are empty), then opens LoginFrame.
 *
 * Demo credentials:
 *   Admin   : admin / admin123
 *   Student : alice / pass1  |  bob / pass2
 *
 * Compile & Run (from the project root folder):
 *   javac -d out -sourcepath . model\*.java interfaces\*.java exceptions\*.java ^
 *         util\*.java manager\*.java engine\*.java gui\*.java Main.java
 *   java -cp out Main
 */
public class Main {

    private static final UserManager     userManager     = new UserManager();
    private static final QuestionManager questionManager = new QuestionManager();

    public static void main(String[] args) {
        // Seed data before touching Swing (runs on main thread, safe)
        seedDataIfEmpty();

        // Launch GUI on the Event Dispatch Thread
        SwingUtilities.invokeLater(() -> {
            UITheme.applyGlobalDefaults();
            // Use system look & feel as base, then override with our dark theme
            try {
                UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
            } catch (Exception ignored) { /* fall through to Metal LAF */ }
            UITheme.applyGlobalDefaults(); // re-apply after LAF change
            new LoginFrame().setVisible(true);
        });
    }

    // =========================================================================
    //  Seed demo data on first run
    // =========================================================================
    private static void seedDataIfEmpty() {
        boolean noUsers     = FileManager.readAllUsers().isEmpty();
        boolean noQuestions = FileManager.readAllQuestions().isEmpty();

        if (noUsers) {
            userManager.registerAdmin("admin", "admin123", "IT Department");
            userManager.registerStudent("alice", "pass1");
            userManager.registerStudent("bob",   "pass2");
            System.out.println("[SETUP] Demo users seeded.");
        }

        if (noQuestions) {
            addQ("What does OOP stand for?",
                "Object-Oriented Programming","Open Object Platform",
                "Operator Overloading Process","Optional Output Protocol",
                "A","Java","Easy");
            addQ("Which keyword is used for inheritance in Java?",
                "implements","inherits","extends","super",
                "C","Java","Easy");
            addQ("What is the default value of a boolean field in Java?",
                "true","false","null","0",
                "B","Java","Easy");
            addQ("Which of these is NOT a Java access modifier?",
                "private","protected","internal","public",
                "C","Java","Medium");
            addQ("What is encapsulation in OOP?",
                "Hiding implementation behind public interface",
                "Running multiple threads simultaneously",
                "Extending a parent class","Compiling code to bytecode",
                "A","OOP Concepts","Medium");
            addQ("Which interface guarantees add/update/delete/viewAll in this system?",
                "Serializable","Comparable","Manageable","Runnable",
                "C","OOP Concepts","Medium");
            addQ("What exception is thrown on wrong credentials in this system?",
                "LoginException","InvalidLoginException",
                "AuthException","SecurityException",
                "B","OOP Concepts","Hard");
            addQ("Which data structure stores student answers in QuizEngine?",
                "ArrayList","LinkedList","HashMap","TreeSet",
                "C","Data Structures","Medium");
            addQ("What does BufferedReader improve compared to FileReader?",
                "Security","Performance via buffering","File size limit","Encoding",
                "B","Java I/O","Medium");
            addQ("Which class is used for quiz result dates in this project?",
                "java.util.Date","java.sql.Date","java.time.LocalDate","java.time.Instant",
                "C","Java I/O","Hard");

            // Seed a past result for alice
            User alice = FileManager.getUserByUsername("alice");
            if (alice != null) {
                QuizResult past = new QuizResult(
                    alice.getId(), alice.getUsername(), 7, 10, LocalDate.now().minusDays(3));
                FileManager.addResult(past);
                // Update alice's stats
                if (alice instanceof Student s) {
                    s.recordQuizResult(past.getPercentage());
                    FileManager.updateUser(s);
                }
            }
            System.out.println("[SETUP] Demo questions and results seeded.");
        }
    }

    private static void addQ(String text, String a, String b, String c, String d,
                              String correct, String category, String difficulty) {
        int id = FileManager.getNextQuestionId();
        questionManager.addQuestion(new Question(id, text, a, b, c, d, correct, category, difficulty));
    }
}
