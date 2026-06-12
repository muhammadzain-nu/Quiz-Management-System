package model;

import java.time.LocalDate;

/**
 * Represents the result of a student's quiz attempt.
 * Demonstrates: Encapsulation, calculatePercentage() method.
 */
public class QuizResult {

    // Encapsulated fields
    private int       studentId;
    private String    studentName;
    private int       score;          // number of correct answers
    private int       totalQuestions;
    private LocalDate date;
    private double    percentage;

    // --- Constructors ---
    public QuizResult() {}

    public QuizResult(int studentId, String studentName, int score, int totalQuestions, LocalDate date) {
        this.studentId      = studentId;
        this.studentName    = studentName;
        this.score          = score;
        this.totalQuestions = totalQuestions;
        this.date           = date;
        this.percentage     = calculatePercentage();
    }

    // --- Business method ---
    /**
     * Calculates the percentage score.
     * @return percentage value (0.0 – 100.0)
     */
    public double calculatePercentage() {
        if (totalQuestions == 0) return 0.0;
        return ((double) score / totalQuestions) * 100.0;
    }

    /** Returns a letter grade based on percentage */
    public String getGrade() {
        if (percentage >= 90) return "A+";
        if (percentage >= 80) return "A";
        if (percentage >= 70) return "B";
        if (percentage >= 60) return "C";
        if (percentage >= 50) return "D";
        return "F";
    }

    // --- Getters and Setters (Encapsulation) ---
    public int    getStudentId()                       { return studentId; }
    public void   setStudentId(int studentId)          { this.studentId = studentId; }

    public String getStudentName()                         { return studentName; }
    public void   setStudentName(String studentName)       { this.studentName = studentName; }

    public int    getScore()                { return score; }
    public void   setScore(int score)       { this.score = score; }

    public int    getTotalQuestions()                      { return totalQuestions; }
    public void   setTotalQuestions(int totalQuestions)    { this.totalQuestions = totalQuestions; }

    public LocalDate getDate()                { return date; }
    public void      setDate(LocalDate date)  { this.date = date; }

    public double getPercentage()                    { return percentage; }
    public void   setPercentage(double percentage)   { this.percentage = percentage; }

    // --- Pipe-delimited serialization for file storage ---
    @Override
    public String toString() {
        return studentId + "|" + studentName + "|" + score + "|"
             + totalQuestions + "|" + date.toString() + "|"
             + String.format("%.2f", percentage);
    }

    /** Human-readable summary */
    public String toDisplayString() {
        return "Student: " + studentName + " (ID: " + studentId + ")\n"
             + "Score  : " + score + "/" + totalQuestions
             + " (" + String.format("%.1f", percentage) + "%) — Grade: " + getGrade() + "\n"
             + "Date   : " + date;
    }
}
