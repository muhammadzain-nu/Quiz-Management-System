package model;

/**
 * Concrete subclass representing a Student user.
 * Demonstrates: Inheritance (extends User), Method Overriding (getRole()).
 */
public class Student extends User {

    // Student-specific fields
    private String enrollmentNumber;
    private int    totalQuizzesTaken;
    private double averageScore;

    // --- Constructors ---
    public Student() {
        super();
    }

    public Student(int id, String username, String password) {
        super(id, username, password, "STUDENT");
        this.enrollmentNumber  = "ENR-" + id;
        this.totalQuizzesTaken = 0;
        this.averageScore      = 0.0;
    }

    public Student(int id, String username, String password,
                   String enrollmentNumber, int totalQuizzesTaken, double averageScore) {
        super(id, username, password, "STUDENT");
        this.enrollmentNumber  = enrollmentNumber;
        this.totalQuizzesTaken = totalQuizzesTaken;
        this.averageScore      = averageScore;
    }

    // --- Method Overriding (Polymorphism) ---
    @Override
    public String getRole() {
        return "STUDENT";
    }

    // --- Student-specific getters/setters (Encapsulation) ---
    public String getEnrollmentNumber()                          { return enrollmentNumber; }
    public void   setEnrollmentNumber(String enrollmentNumber)   { this.enrollmentNumber = enrollmentNumber; }

    public int  getTotalQuizzesTaken()                         { return totalQuizzesTaken; }
    public void setTotalQuizzesTaken(int totalQuizzesTaken)    { this.totalQuizzesTaken = totalQuizzesTaken; }

    public double getAverageScore()                      { return averageScore; }
    public void   setAverageScore(double averageScore)   { this.averageScore = averageScore; }

    /** Increment the quiz counter and recalculate average */
    public void recordQuizResult(double scorePercentage) {
        totalQuizzesTaken++;
        // Running average: newAvg = (oldAvg * (n-1) + newScore) / n
        averageScore = ((averageScore * (totalQuizzesTaken - 1)) + scorePercentage) / totalQuizzesTaken;
    }

    @Override
    public String toString() {
        // Format: id|username|password|role|enrollmentNumber|totalQuizzesTaken|averageScore
        return super.toString() + "|" + enrollmentNumber + "|"
             + totalQuizzesTaken + "|" + String.format("%.2f", averageScore);
    }
}
