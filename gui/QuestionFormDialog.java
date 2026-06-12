package gui;

import exceptions.QuestionNotFoundException;
import manager.QuestionManager;
import model.Question;

import javax.swing.*;
import javax.swing.border.*;
import java.awt.*;
import java.awt.event.*;

/**
 * QuestionFormDialog — Add or Edit a question.
 * Opens as a modal JDialog with fields for all Question properties.
 * Passes null 'question' to add a new one, or a Question object to edit.
 */
public class QuestionFormDialog extends JDialog {

    private final QuestionManager questionManager;
    private final Question editTarget; // null = new question

    private JTextArea questionField;
    private JTextField optAField, optBField, optCField, optDField;
    private JComboBox<String> correctCombo, categoryCombo, difficultyCombo;

    private static final String[] CORRECT_OPTIONS = { "A", "B", "C", "D" };
    private static final String[] DIFFICULTIES = { "Easy", "Medium", "Hard" };
    private static final String[] CATEGORIES = {
            "Java", "OOP Concepts", "Data Structures", "Algorithms", "Java I/O",
            "Databases", "Networking", "Operating Systems", "Mathematics", "Other"
    };

    public QuestionFormDialog(JFrame parent, Question question, QuestionManager qm) {
        super(parent, question == null ? "Add New Question" : "Edit Question", true);
        this.editTarget = question;
        this.questionManager = qm;
        initUI();
        if (editTarget != null)
            populateFields();
        pack();
        setLocationRelativeTo(parent);
        setResizable(true);
        setMinimumSize(new Dimension(580, 640));
    }

    private void initUI() {
        JPanel root = new JPanel(new BorderLayout(0, 0));
        root.setBackground(UITheme.BG_CARD);
        setContentPane(root);

        // Header
        JPanel header = buildHeader();
        root.add(header, BorderLayout.NORTH);

        // Scrollable form
        JPanel form = buildForm();
        JScrollPane scroll = new JScrollPane(form);
        scroll.setBackground(UITheme.BG_CARD);
        scroll.getViewport().setBackground(UITheme.BG_CARD);
        scroll.setBorder(BorderFactory.createEmptyBorder());
        scroll.getVerticalScrollBar().setUnitIncrement(16);
        root.add(scroll, BorderLayout.CENTER);

        // Footer buttons
        root.add(buildFooter(), BorderLayout.SOUTH);
    }

    private JPanel buildHeader() {
        JPanel h = new JPanel(new BorderLayout());
        h.setBackground(UITheme.BG_DARKEST);
        h.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(0, 0, 2, 0, UITheme.ACCENT),
                BorderFactory.createEmptyBorder(20, 28, 20, 28)));

        String titleText = editTarget == null ? "Add New Question" : "Edit Question #" + editTarget.getId();
        JLabel title = new JLabel(titleText);
        title.setFont(new Font("Segoe UI", Font.BOLD, 20));
        title.setForeground(UITheme.TEXT_PRIMARY);
        h.add(title, BorderLayout.WEST);
        return h;
    }

    private JPanel buildForm() {
        JPanel form = new JPanel(new GridBagLayout());
        form.setBackground(UITheme.BG_CARD);
        form.setBorder(BorderFactory.createEmptyBorder(24, 28, 16, 28));

        GridBagConstraints gc = new GridBagConstraints();
        gc.gridx = 0;
        gc.fill = GridBagConstraints.HORIZONTAL;
        gc.weightx = 1.0;

        // Question text
        gc.gridy = 0;
        gc.insets = new Insets(0, 0, 6, 0);
        form.add(UITheme.formLabel("Question Text *"), gc);
        questionField = UITheme.styledTextArea();
        questionField.setRows(3);
        JScrollPane qScroll = new JScrollPane(questionField);
        qScroll.setBackground(UITheme.BG_INPUT);
        qScroll.getViewport().setBackground(UITheme.BG_INPUT);
        qScroll.setBorder(new UITheme.RoundedBorder(8, UITheme.BORDER_LIGHT));
        qScroll.setPreferredSize(new Dimension(0, 90));
        gc.gridy = 1;
        gc.insets = new Insets(0, 0, 20, 0);
        form.add(qScroll, gc);

        // Options
        String[] optLabels = { "Option A *", "Option B *", "Option C *", "Option D *" };
        optAField = styledOpt();
        optBField = styledOpt();
        optCField = styledOpt();
        optDField = styledOpt();
        JTextField[] optFields = { optAField, optBField, optCField, optDField };

        for (int i = 0; i < 4; i++) {
            gc.gridy = (i * 2) + 2;
            gc.insets = new Insets(0, 0, 6, 0);
            form.add(UITheme.formLabel(optLabels[i]), gc);
            gc.gridy = (i * 2) + 3;
            gc.insets = new Insets(0, 0, 14, 0);
            form.add(optFields[i], gc);
        }

        // Correct option, category, difficulty
        gc.gridy = 10;
        gc.insets = new Insets(4, 0, 6, 0);
        form.add(UITheme.formLabel("Correct Answer *"), gc);
        correctCombo = UITheme.styledComboBox(CORRECT_OPTIONS);
        gc.gridy = 11;
        gc.insets = new Insets(0, 0, 16, 0);
        form.add(correctCombo, gc);

        gc.gridy = 12;
        gc.insets = new Insets(0, 0, 6, 0);
        form.add(UITheme.formLabel("Category *"), gc);
        categoryCombo = UITheme.styledComboBox(CATEGORIES);
        categoryCombo.setEditable(true);
        gc.gridy = 13;
        gc.insets = new Insets(0, 0, 16, 0);
        form.add(categoryCombo, gc);

        gc.gridy = 14;
        gc.insets = new Insets(0, 0, 6, 0);
        form.add(UITheme.formLabel("Difficulty *"), gc);
        difficultyCombo = UITheme.styledComboBox(DIFFICULTIES);
        gc.gridy = 15;
        gc.insets = new Insets(0, 0, 0, 0);
        form.add(difficultyCombo, gc);

        return form;
    }

    private JTextField styledOpt() {
        JTextField f = UITheme.styledTextField("");
        f.setPreferredSize(new Dimension(0, UITheme.INPUT_HEIGHT));
        return f;
    }

    private JPanel buildFooter() {
        JPanel footer = new JPanel(new FlowLayout(FlowLayout.RIGHT, 12, 14));
        footer.setBackground(UITheme.BG_CARD);
        footer.setBorder(BorderFactory.createMatteBorder(1, 0, 0, 0, UITheme.BORDER_COLOR));
        JButton cancel = UITheme.ghostButton("Cancel");
        JButton save = UITheme.primaryButton(editTarget == null ? "Add Question" : "Save Changes");
        cancel.setPreferredSize(new Dimension(110, UITheme.BTN_HEIGHT));
        save.setPreferredSize(new Dimension(140, UITheme.BTN_HEIGHT));
        footer.add(cancel);
        footer.add(save);
        cancel.addActionListener(e -> dispose());
        save.addActionListener(e -> handleSave());
        return footer;
    }

    private void populateFields() {
        questionField.setText(editTarget.getQuestionText());
        optAField.setText(editTarget.getOptionA());
        optBField.setText(editTarget.getOptionB());
        optCField.setText(editTarget.getOptionC());
        optDField.setText(editTarget.getOptionD());
        correctCombo.setSelectedItem(editTarget.getCorrectOption());
        categoryCombo.setSelectedItem(editTarget.getCategory());
        difficultyCombo.setSelectedItem(editTarget.getDifficulty());
    }

    private void handleSave() {
        String text = questionField.getText().trim();
        String optA = optAField.getText().trim();
        String optB = optBField.getText().trim();
        String optC = optCField.getText().trim();
        String optD = optDField.getText().trim();
        String correct = (String) correctCombo.getSelectedItem();
        String category = (categoryCombo.getSelectedItem() != null)
                ? categoryCombo.getSelectedItem().toString().trim()
                : "";
        String diff = (String) difficultyCombo.getSelectedItem();

        // Validation
        if (text.isEmpty() || optA.isEmpty() || optB.isEmpty() || optC.isEmpty() || optD.isEmpty()) {
            UITheme.showError(this, "All fields are required.", "Validation Error");
            return;
        }
        if (category.isEmpty()) {
            UITheme.showError(this, "Please enter or select a category.", "Validation Error");
            return;
        }

        if (editTarget == null) {
            // ADD new
            int id = util.FileManager.getNextQuestionId();
            Question q = new Question(id, text, optA, optB, optC, optD, correct, category, diff);
            questionManager.addQuestion(q);
            UITheme.showInfo(this, "Question added successfully (ID: " + id + ").", "Added");
        } else {
            // UPDATE
            editTarget.setQuestionText(text);
            editTarget.setOptionA(optA);
            editTarget.setOptionB(optB);
            editTarget.setOptionC(optC);
            editTarget.setOptionD(optD);
            editTarget.setCorrectOption(correct);
            editTarget.setCategory(category);
            editTarget.setDifficulty(diff);
            util.FileManager.updateQuestion(editTarget);
            UITheme.showInfo(this, "Question updated successfully.", "Updated");
        }
        dispose();
    }
}
