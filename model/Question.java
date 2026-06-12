package model;

/**
 * Represents a quiz question.
 * Demonstrates: Encapsulation (private fields, getters/setters), toString() override.
 */
public class Question {

    // Encapsulated fields
    private int    id;
    private String questionText;
    private String optionA;
    private String optionB;
    private String optionC;
    private String optionD;
    private String correctOption; // "A", "B", "C", or "D"
    private String category;
    private String difficulty;    // "Easy", "Medium", "Hard"

    // --- Constructors ---
    public Question() {}

    public Question(int id, String questionText,
                    String optionA, String optionB, String optionC, String optionD,
                    String correctOption, String category, String difficulty) {
        this.id            = id;
        this.questionText  = questionText;
        this.optionA       = optionA;
        this.optionB       = optionB;
        this.optionC       = optionC;
        this.optionD       = optionD;
        this.correctOption = correctOption;
        this.category      = category;
        this.difficulty    = difficulty;
    }

    // --- Getters and Setters (Encapsulation) ---
    public int    getId()                          { return id; }
    public void   setId(int id)                    { this.id = id; }

    public String getQuestionText()                      { return questionText; }
    public void   setQuestionText(String questionText)   { this.questionText = questionText; }

    public String getOptionA()                  { return optionA; }
    public void   setOptionA(String optionA)    { this.optionA = optionA; }

    public String getOptionB()                  { return optionB; }
    public void   setOptionB(String optionB)    { this.optionB = optionB; }

    public String getOptionC()                  { return optionC; }
    public void   setOptionC(String optionC)    { this.optionC = optionC; }

    public String getOptionD()                  { return optionD; }
    public void   setOptionD(String optionD)    { this.optionD = optionD; }

    public String getCorrectOption()                       { return correctOption; }
    public void   setCorrectOption(String correctOption)   { this.correctOption = correctOption; }

    public String getCategory()                  { return category; }
    public void   setCategory(String category)   { this.category = category; }

    public String getDifficulty()                    { return difficulty; }
    public void   setDifficulty(String difficulty)   { this.difficulty = difficulty; }

    // --- Pipe-delimited serialization for file storage ---
    @Override
    public String toString() {
        return id + "|" + questionText + "|" + optionA + "|" + optionB + "|"
             + optionC + "|" + optionD + "|" + correctOption + "|" + category + "|" + difficulty;
    }

    /** Human-readable display format (used when printing quiz question to console/GUI) */
    public String toDisplayString() {
        return "[Q" + id + "] (" + difficulty + " | " + category + ")\n"
             + questionText + "\n"
             + "  A) " + optionA + "\n"
             + "  B) " + optionB + "\n"
             + "  C) " + optionC + "\n"
             + "  D) " + optionD + "\n"
             + "  Correct: " + correctOption;
    }
}
