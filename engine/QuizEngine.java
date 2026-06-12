package engine;

import exceptions.QuestionNotFoundException;
import manager.QuestionManager;
import manager.ResultManager;
import model.Question;
import model.QuizResult;
import model.Student;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * QuizEngine — Controls the full quiz session flow.
 *
 * Responsibilities:
 *   1. Load questions (random or by category) from QuestionManager
 *   2. Track current question index during the quiz
 *   3. Record the student's selected answer for each question
 *   4. Calculate the final score when the quiz ends
 *   5. Create a QuizResult and pass it to ResultManager for persistence
 *
 * Demonstrates: Composition (uses QuestionManager & ResultManager),
 *               Exception handling (QuestionNotFoundException),
 *               Encapsulation (private state, public API).
 */
public class QuizEngine {

    // -----------------------------------------------------------------------
    // Dependencies (Composition)
    // -----------------------------------------------------------------------
    private final QuestionManager questionManager;
    private final ResultManager   resultManager;

    // -----------------------------------------------------------------------
    // Quiz session state
    // -----------------------------------------------------------------------
    private List<Question>      questions;         // loaded question pool
    private int                 currentIndex;      // pointer to current question
    private Map<Integer, String> studentAnswers;   // questionId → chosen option ("A","B","C","D")
    private Student             currentStudent;    // student playing
    private boolean             quizActive;        // guards against double-start/submit
    private int                 score;             // computed at end

    // -----------------------------------------------------------------------
    // Constructor
    // -----------------------------------------------------------------------
    public QuizEngine(QuestionManager questionManager, ResultManager resultManager) {
        this.questionManager = questionManager;
        this.resultManager   = resultManager;
        this.questions       = new ArrayList<>();
        this.studentAnswers  = new HashMap<>();
        this.quizActive      = false;
        this.currentIndex    = 0;
        this.score           = 0;
    }

    // ===================================================================
    //  Quiz lifecycle methods
    // ===================================================================

    /**
     * Start a new quiz for a student using a random pool of questions.
     *
     * @param student    the student taking the quiz
     * @param numQuestions how many questions to load
     */
    public void startQuiz(Student student, int numQuestions) {
        this.currentStudent  = student;
        this.questions       = questionManager.getRandomQuestions(numQuestions);
        this.studentAnswers  = new HashMap<>();
        this.currentIndex    = 0;
        this.score           = 0;
        this.quizActive      = true;

        System.out.println("╔══════════════════════════════════════════╗");
        System.out.println("║       QUIZ STARTED — Good luck, "
            + padRight(student.getUsername(), 7) + "! ║");
        System.out.println("║  Questions: " + padRight(String.valueOf(questions.size()), 29) + "║");
        System.out.println("╚══════════════════════════════════════════╝");
    }

    /**
     * Start a quiz filtered to a specific category.
     *
     * @param student      the student taking the quiz
     * @param numQuestions how many questions to load
     * @param category     category filter
     */
    public void startQuiz(Student student, int numQuestions, String category) {
        this.currentStudent  = student;
        this.questions       = questionManager.getRandomQuestions(numQuestions, category);
        this.studentAnswers  = new HashMap<>();
        this.currentIndex    = 0;
        this.score           = 0;
        this.quizActive      = true;

        System.out.println("Quiz started — Category: " + category
            + " | Questions: " + questions.size());
    }

    /**
     * Return the current question without advancing the pointer.
     *
     * @throws QuestionNotFoundException if no questions were loaded or index is out of range
     */
    public Question getCurrentQuestion() throws QuestionNotFoundException {
        if (questions.isEmpty()) {
            throw new QuestionNotFoundException("No questions loaded for this quiz.");
        }
        if (currentIndex >= questions.size()) {
            throw new QuestionNotFoundException(
                "All questions have been answered. Call submitQuiz() to finish.");
        }
        return questions.get(currentIndex);
    }

    /**
     * Record the student's answer for the current question and advance the pointer.
     *
     * @param selectedOption "A", "B", "C", or "D"
     * @throws QuestionNotFoundException if quiz is not active or already finished
     */
    public void answerCurrentQuestion(String selectedOption) throws QuestionNotFoundException {
        if (!quizActive) {
            throw new QuestionNotFoundException("No active quiz session.");
        }
        Question current = getCurrentQuestion();
        studentAnswers.put(current.getId(), selectedOption.toUpperCase());
        currentIndex++;
    }

    /**
     * Check whether there is still another question to answer.
     */
    public boolean hasNextQuestion() {
        return quizActive && currentIndex < questions.size();
    }

    /**
     * Return how many questions remain unanswered.
     */
    public int getRemainingCount() {
        return Math.max(0, questions.size() - currentIndex);
    }

    /**
     * Return the current question number (1-based) for display.
     */
    public int getCurrentQuestionNumber() {
        return currentIndex + 1;
    }

    /**
     * Return total questions in this quiz.
     */
    public int getTotalQuestions() {
        return questions.size();
    }

    /**
     * Finish the quiz: calculate the score, persist the result, and return it.
     * Marks the quiz session as inactive.
     *
     * @return the completed QuizResult (also saved to results.txt)
     */
    public QuizResult submitQuiz() {
        quizActive = false;
        score = calculateScore();

        QuizResult result = new QuizResult(
            currentStudent.getId(),
            currentStudent.getUsername(),
            score,
            questions.size(),
            LocalDate.now()
        );

        resultManager.saveResult(result);
        return result;
    }

    /**
     * Play an entire quiz interactively via the console.
     * This is a convenience method for the console menu (Prompt 2).
     *
     * @param student      the student taking the quiz
     * @param numQuestions number of questions
     */
    public QuizResult runConsoleQuiz(Student student, int numQuestions,
                                      java.util.Scanner scanner) {
        startQuiz(student, numQuestions);

        if (questions.isEmpty()) {
            System.out.println("✘ No questions available. Please ask admin to add questions.");
            return null;
        }

        while (hasNextQuestion()) {
            try {
                Question q = getCurrentQuestion();
                System.out.println("\nQuestion " + getCurrentQuestionNumber()
                    + " of " + getTotalQuestions());
                System.out.println(q.toDisplayString());
                System.out.print("\nYour answer (A/B/C/D): ");
                String ans = scanner.nextLine().trim().toUpperCase();

                if (!ans.matches("[ABCD]")) {
                    System.out.println("  Invalid input — please enter A, B, C, or D.");
                    continue; // ask same question again
                }
                answerCurrentQuestion(ans);
            } catch (QuestionNotFoundException e) {
                System.out.println("✘ " + e.getMessage());
                break;
            }
        }

        QuizResult result = submitQuiz();
        System.out.println("\n" + "═".repeat(50));
        System.out.println("  QUIZ COMPLETE!");
        System.out.println(result.toDisplayString());
        System.out.println("═".repeat(50));

        // Print per-question answer review
        System.out.println("\n  --- Answer Review ---");
        for (Question q : questions) {
            String given   = studentAnswers.getOrDefault(q.getId(), "—");
            String correct = q.getCorrectOption();
            boolean right  = correct.equalsIgnoreCase(given);
            System.out.printf("  Q%-3d | Your: %-2s | Correct: %-2s | %s%n",
                q.getId(), given, correct, right ? "✔" : "✘");
        }

        return result;
    }

    // ===================================================================
    //  Private helpers
    // ===================================================================

    /** Compare each recorded answer to the correct option and sum up the score. */
    private int calculateScore() {
        int count = 0;
        for (Question q : questions) {
            String given   = studentAnswers.get(q.getId());
            String correct = q.getCorrectOption();
            if (given != null && given.equalsIgnoreCase(correct)) count++;
        }
        return count;
    }

    private static String padRight(String s, int n) {
        return String.format("%-" + n + "s", s);
    }

    // ===================================================================
    //  Getters (for GUI layer)
    // ===================================================================
    public List<Question> getQuestions()              { return questions; }
    public Map<Integer, String> getStudentAnswers()   { return studentAnswers; }
    public int getScore()                             { return score; }
    public Student getCurrentStudent()                { return currentStudent; }
    public boolean isQuizActive()                     { return quizActive; }
}
