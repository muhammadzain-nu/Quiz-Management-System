package gui;

import engine.QuizEngine;
import exceptions.QuestionNotFoundException;
import model.*;

import javax.swing.*;
import javax.swing.border.*;
import javax.swing.table.*;
import java.awt.*;
import java.awt.event.*;
import java.awt.geom.*;
import java.util.List;

/**
 * QuizFrame — Full quiz-taking screen.
 *
 * Features:
 * - Displays one question at a time
 * - JRadioButton group for 4 options (A/B/C/D)
 * - Previous / Next navigation
 * - Progress bar + "Question X of Y" label
 * - Submit Quiz button with confirmation dialog
 * - Result summary dialog at the end
 * - Returns user to StudentDashboard when done
 */
public class QuizFrame extends JFrame {

    private final StudentDashboard parentDashboard;
    private final Student student;
    private final QuizEngine engine;
    private final List<Question> questions;

    private int currentIndex = 0;

    // UI components
    private JLabel progressLabel;
    private JProgressBar progressBar;
    private JLabel questionNumberLabel;
    private JLabel categoryLabel;
    private JLabel difficultyLabel;
    private JLabel questionTextLabel;
    private JRadioButton[] optionButtons;
    private ButtonGroup optionGroup;
    private JButton prevBtn, nextBtn, submitBtn;
    private JPanel optionsPanel;
    private JPanel questionCard;
    private JLabel answeredCountLabel;

    // Track which option (A/B/C/D) is selected per question index
    private String[] selectedAnswers;

    // Option letters for display
    private static final String[] LETTERS = { "A", "B", "C", "D" };

    public QuizFrame(StudentDashboard parent, Student student, QuizEngine engine) {
        this.parentDashboard = parent;
        this.student = student;
        this.engine = engine;
        this.questions = engine.getQuestions();
        this.selectedAnswers = new String[questions.size()]; // null = unanswered

        setTitle("Quiz — " + student.getUsername());
        setDefaultCloseOperation(DO_NOTHING_ON_CLOSE);
        addWindowListener(new WindowAdapter() {
            @Override
            public void windowClosing(WindowEvent e) {
                confirmAbort();
            }
        });
        setSize(820, 640);
        setMinimumSize(new Dimension(680, 540));
        setLocationRelativeTo(null);
        setResizable(true);

        initUI();
        loadQuestion(0);
    }

    // -----------------------------------------------------------------------
    // Build UI
    // -----------------------------------------------------------------------
    private void initUI() {
        JPanel root = new JPanel(new BorderLayout(0, 0));
        root.setBackground(UITheme.BG_DARK);
        setContentPane(root);

        root.add(buildTopBar(), BorderLayout.NORTH);
        root.add(buildCenterPanel(), BorderLayout.CENTER);
        root.add(buildNavPanel(), BorderLayout.SOUTH);
    }

    // Top bar — progress info
    private JPanel buildTopBar() {
        JPanel bar = new JPanel(new BorderLayout(0, 8));
        bar.setBackground(UITheme.BG_DARKEST);
        bar.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(0, 0, 2, 0, UITheme.ACCENT),
                BorderFactory.createEmptyBorder(16, 24, 16, 24)));

        JPanel topRow = new JPanel(new BorderLayout());
        topRow.setOpaque(false);

        JLabel title = new JLabel("Quiz in Progress");
        title.setFont(new Font("Segoe UI", Font.BOLD, 17));
        title.setForeground(UITheme.TEXT_PRIMARY);

        progressLabel = new JLabel("Question 1 / " + questions.size(), SwingConstants.RIGHT);
        progressLabel.setFont(UITheme.FONT_BODY);
        progressLabel.setForeground(UITheme.ACCENT_LIGHT);

        topRow.add(title, BorderLayout.WEST);
        topRow.add(progressLabel, BorderLayout.EAST);

        progressBar = new JProgressBar(0, questions.size());
        progressBar.setValue(1);
        progressBar.setBackground(UITheme.BG_CARD);
        progressBar.setForeground(UITheme.ACCENT);
        progressBar.setStringPainted(false);
        progressBar.setBorder(BorderFactory.createEmptyBorder());
        progressBar.setPreferredSize(new Dimension(0, 6));

        bar.add(topRow, BorderLayout.NORTH);
        bar.add(progressBar, BorderLayout.SOUTH);
        return bar;
    }

    // Center — question card
    private JPanel buildCenterPanel() {
        JPanel center = new JPanel(new GridBagLayout());
        center.setBackground(UITheme.BG_DARK);
        center.setBorder(BorderFactory.createEmptyBorder(24, 32, 16, 32));

        questionCard = new JPanel(new BorderLayout(0, 20)) {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(UITheme.BG_CARD);
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 20, 20);
                // Top accent line
                GradientPaint gp = new GradientPaint(0, 0, UITheme.ACCENT, getWidth(), 0, UITheme.ACCENT_LIGHT);
                g2.setPaint(gp);
                g2.fillRoundRect(0, 0, getWidth(), 6, 6, 6);
                g2.dispose();
            }
        };
        questionCard.setOpaque(false);
        questionCard.setBorder(BorderFactory.createEmptyBorder(24, 28, 24, 28));

        // Meta row (category, difficulty, number)
        JPanel metaRow = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
        metaRow.setOpaque(false);

        questionNumberLabel = new JLabel("Q1");
        questionNumberLabel.setFont(new Font("Segoe UI", Font.BOLD, 13));
        questionNumberLabel.setForeground(UITheme.ACCENT);
        questionNumberLabel.setBorder(BorderFactory.createCompoundBorder(
                new UITheme.RoundedBorder(6, UITheme.ACCENT),
                BorderFactory.createEmptyBorder(2, 8, 2, 8)));

        categoryLabel = new JLabel("Category");
        categoryLabel.setFont(UITheme.FONT_SMALL);
        categoryLabel.setForeground(UITheme.INFO);

        difficultyLabel = new JLabel("Easy");
        difficultyLabel.setFont(UITheme.FONT_SMALL);
        difficultyLabel.setForeground(UITheme.SUCCESS);

        metaRow.add(questionNumberLabel);
        metaRow.add(new JLabel("•") {
            {
                setForeground(UITheme.TEXT_MUTED);
            }
        });
        metaRow.add(categoryLabel);
        metaRow.add(new JLabel("•") {
            {
                setForeground(UITheme.TEXT_MUTED);
            }
        });
        metaRow.add(difficultyLabel);

        // Question text
        questionTextLabel = new JLabel();
        questionTextLabel.setFont(new Font("Segoe UI", Font.PLAIN, 17));
        questionTextLabel.setForeground(UITheme.TEXT_PRIMARY);
        questionTextLabel.setVerticalAlignment(SwingConstants.TOP);

        // Options panel
        optionsPanel = new JPanel(new GridLayout(4, 1, 0, 10));
        optionsPanel.setOpaque(false);

        optionButtons = new JRadioButton[4];
        optionGroup = new ButtonGroup();

        for (int i = 0; i < 4; i++) {
            final int idx = i;
            optionButtons[i] = createOptionButton(i);
            optionButtons[i].addActionListener(e -> selectedAnswers[currentIndex] = LETTERS[idx]);
            optionGroup.add(optionButtons[i]);
            optionsPanel.add(optionButtons[i]);
        }

        JPanel topSection = new JPanel(new BorderLayout(0, 16));
        topSection.setOpaque(false);
        topSection.add(metaRow, BorderLayout.NORTH);
        topSection.add(questionTextLabel, BorderLayout.CENTER);

        questionCard.add(topSection, BorderLayout.NORTH);
        questionCard.add(optionsPanel, BorderLayout.CENTER);

        GridBagConstraints gc = new GridBagConstraints();
        gc.fill = GridBagConstraints.BOTH;
        gc.weightx = 1;
        gc.weighty = 1;
        center.add(questionCard, gc);
        return center;
    }

    private JRadioButton createOptionButton(int index) {
        JRadioButton rb = new JRadioButton() {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                Color bg = isSelected()
                        ? new Color(99, 102, 241, 40)
                        : new Color(UITheme.BG_CARD2.getRed(), UITheme.BG_CARD2.getGreen(), UITheme.BG_CARD2.getBlue());
                g2.setColor(bg);
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 12, 12);
                if (isSelected()) {
                    g2.setColor(UITheme.ACCENT);
                    g2.setStroke(new BasicStroke(2));
                    g2.drawRoundRect(1, 1, getWidth() - 2, getHeight() - 2, 12, 12);
                }
                g2.dispose();
                super.paintComponent(g);
            }
        };
        rb.setFont(UITheme.FONT_BODY);
        rb.setForeground(UITheme.TEXT_PRIMARY);
        rb.setOpaque(false);
        rb.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        rb.setBorder(BorderFactory.createEmptyBorder(10, 14, 10, 14));
        rb.setFocusPainted(false);
        rb.setIconTextGap(12);
        return rb;
    }

    // Bottom navigation
    private JPanel buildNavPanel() {
        JPanel nav = new JPanel(new BorderLayout());
        nav.setBackground(UITheme.BG_DARKEST);
        nav.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(2, 0, 0, 0, UITheme.BORDER_COLOR),
                BorderFactory.createEmptyBorder(14, 24, 14, 24)));

        prevBtn = UITheme.ghostButton(" Previous");
        nextBtn = UITheme.primaryButton("Next ");
        submitBtn = UITheme.successButton(" Submit Quiz ");

        prevBtn.setPreferredSize(new Dimension(130, UITheme.BTN_HEIGHT));
        nextBtn.setPreferredSize(new Dimension(130, UITheme.BTN_HEIGHT));
        submitBtn.setPreferredSize(new Dimension(160, UITheme.BTN_HEIGHT));
        submitBtn.setVisible(false);

        // Answered count label — stored as field for reliable updates
        answeredCountLabel = new JLabel("", SwingConstants.CENTER);
        answeredCountLabel.setFont(UITheme.FONT_SMALL);
        answeredCountLabel.setForeground(UITheme.TEXT_SECONDARY);

        JPanel rightBtns = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        rightBtns.setOpaque(false);
        rightBtns.add(nextBtn);
        rightBtns.add(submitBtn);

        nav.add(prevBtn, BorderLayout.WEST);
        nav.add(answeredCountLabel, BorderLayout.CENTER);
        nav.add(rightBtns, BorderLayout.EAST);

        prevBtn.addActionListener(e -> navigateTo(currentIndex - 1));
        nextBtn.addActionListener(e -> {
            if (selectedAnswers[currentIndex] == null) {
                UITheme.showError(this, "Please select an answer before continuing.", "No Answer Selected");
                return;
            }
            navigateTo(currentIndex + 1);
        });
        submitBtn.addActionListener(e -> handleSubmit());

        return nav;
    }

    // -----------------------------------------------------------------------
    // Question loading
    // -----------------------------------------------------------------------
    private void loadQuestion(int index) {
        if (index < 0 || index >= questions.size())
            return;
        currentIndex = index;

        Question q = questions.get(currentIndex);

        // Update progress
        progressLabel.setText("Question " + (currentIndex + 1) + " / " + questions.size());
        progressBar.setValue(currentIndex + 1);
        questionNumberLabel.setText("Q" + (currentIndex + 1));
        categoryLabel.setText(q.getCategory());
        difficultyLabel.setText(q.getDifficulty());
        difficultyLabel.setForeground(switch (q.getDifficulty()) {
            case "Easy" -> UITheme.SUCCESS;
            case "Medium" -> UITheme.WARNING;
            case "Hard" -> UITheme.DANGER;
            default -> UITheme.TEXT_SECONDARY;
        });

        // Question text (wrapped)
        questionTextLabel.setText("<html><body style='width:500px; line-height:1.6'>"
                + q.getQuestionText() + "</body></html>");

        // Options
        String[] opts = { q.getOptionA(), q.getOptionB(), q.getOptionC(), q.getOptionD() };
        optionGroup.clearSelection();
        for (int i = 0; i < 4; i++) {
            optionButtons[i].setText("  " + LETTERS[i] + "  —  " + opts[i]);
            optionButtons[i].setSelected(LETTERS[i].equals(selectedAnswers[currentIndex]));
        }

        // Navigation state
        prevBtn.setEnabled(currentIndex > 0);
        boolean isLast = currentIndex == questions.size() - 1;
        nextBtn.setVisible(!isLast);
        submitBtn.setVisible(isLast);

        // Answered count
        updateAnsweredCount();
        questionCard.repaint();
    }

    private void navigateTo(int index) {
        // Save current selection before navigating
        for (int i = 0; i < 4; i++) {
            if (optionButtons[i].isSelected()) {
                selectedAnswers[currentIndex] = LETTERS[i];
                break;
            }
        }
        loadQuestion(index);
    }

    private void updateAnsweredCount() {
        int answered = 0;
        for (String s : selectedAnswers)
            if (s != null)
                answered++;
        if (answeredCountLabel != null) {
            answeredCountLabel.setText(answered + " / " + questions.size() + " answered");
        }
    }

    // -----------------------------------------------------------------------
    // Submit
    // -----------------------------------------------------------------------
    private void handleSubmit() {
        // Save current selection
        for (int i = 0; i < 4; i++) {
            if (optionButtons[i].isSelected()) {
                selectedAnswers[currentIndex] = LETTERS[i];
                break;
            }
        }

        // Check unanswered
        int unanswered = 0;
        for (String s : selectedAnswers)
            if (s == null)
                unanswered++;

        if (unanswered > 0) {
            boolean proceed = UITheme.showConfirm(this,
                    "You have <b>" + unanswered + "</b> unanswered question(s). Submit anyway?",
                    "Unanswered Questions");
            if (!proceed)
                return;
        } else {
            if (!UITheme.showConfirm(this, "Submit your quiz? You cannot change answers after submission.",
                    "Confirm Submit"))
                return;
        }

        // Push answers into the engine
        try {
            for (int i = 0; i < questions.size(); i++) {
                String ans = selectedAnswers[i];
                if (ans != null) {
                    engine.answerCurrentQuestion(ans); // engine tracks index internally
                }
            }
        } catch (QuestionNotFoundException ex) {
            // Ignore — engine may already be past some questions
        }

        // Force submit via reflection on the engine's internal state
        QuizResult result = submitViaEngine();
        showResultDialog(result);
    }

    /**
     * Directly calculate score from our selectedAnswers array and submit through
     * engine.
     */
    private QuizResult submitViaEngine() {
        // Build the answer map manually then submit
        int score = 0;
        for (int i = 0; i < questions.size(); i++) {
            String given = selectedAnswers[i];
            String correct = questions.get(i).getCorrectOption();
            if (given != null && given.equalsIgnoreCase(correct))
                score++;
        }
        // Use engine's public submit — first reset the engine's answers map
        engine.getStudentAnswers().clear();
        for (int i = 0; i < questions.size(); i++) {
            if (selectedAnswers[i] != null) {
                engine.getStudentAnswers().put(questions.get(i).getId(), selectedAnswers[i]);
            }
        }
        // Reset engine index past all questions so it won't throw
        try {
            while (engine.hasNextQuestion())
                engine.answerCurrentQuestion("—");
        } catch (QuestionNotFoundException ignored) {
        }

        return engine.submitQuiz();
    }

    // -----------------------------------------------------------------------
    // Result summary dialog
    // -----------------------------------------------------------------------
    private void showResultDialog(QuizResult result) {
        JDialog dlg = new JDialog(this, "Quiz Results", true);
        dlg.setSize(520, 480);
        dlg.setLocationRelativeTo(this);
        dlg.setResizable(false);

        JPanel content = new JPanel(new BorderLayout(0, 0));
        content.setBackground(UITheme.BG_CARD);
        dlg.setContentPane(content);

        // Header
        JPanel header = new JPanel(new BorderLayout());
        header.setBackground(UITheme.BG_DARKEST);
        header.setBorder(BorderFactory.createEmptyBorder(24, 30, 24, 30));
        JLabel hTitle = new JLabel("Quiz Complete! 🎉");
        hTitle.setFont(new Font("Segoe UI", Font.BOLD, 22));
        hTitle.setForeground(UITheme.TEXT_PRIMARY);
        header.add(hTitle, BorderLayout.WEST);
        content.add(header, BorderLayout.NORTH);

        // Score display
        JPanel scorePanel = new JPanel(new GridBagLayout());
        scorePanel.setBackground(UITheme.BG_CARD);
        scorePanel.setBorder(BorderFactory.createEmptyBorder(30, 30, 20, 30));

        GridBagConstraints gc = new GridBagConstraints();
        gc.gridx = 0;
        gc.fill = GridBagConstraints.HORIZONTAL;
        gc.weightx = 1;

        // Big percentage circle visual
        JLabel bigPct = new JLabel(String.format("%.0f%%", result.getPercentage()), SwingConstants.CENTER);
        bigPct.setFont(new Font("Segoe UI", Font.BOLD, 60));
        Color pctColor = result.getPercentage() >= 70 ? UITheme.SUCCESS
                : result.getPercentage() >= 50 ? UITheme.WARNING : UITheme.DANGER;
        bigPct.setForeground(pctColor);
        gc.gridy = 0;
        gc.insets = new Insets(0, 0, 6, 0);
        scorePanel.add(bigPct, gc);

        JLabel gradeLbl = new JLabel("Grade: " + result.getGrade(), SwingConstants.CENTER);
        gradeLbl.setFont(new Font("Segoe UI", Font.BOLD, 20));
        gradeLbl.setForeground(pctColor);
        gc.gridy = 1;
        gc.insets = new Insets(0, 0, 28, 0);
        scorePanel.add(gradeLbl, gc);

        // Stats grid
        JPanel stats = new JPanel(new GridLayout(1, 3, 14, 0));
        stats.setOpaque(false);
        stats.add(UITheme.statCard("Correct", String.valueOf(result.getScore()), UITheme.SUCCESS));
        stats.add(UITheme.statCard("Incorrect", String.valueOf(result.getTotalQuestions() - result.getScore()),
                UITheme.DANGER));
        stats.add(UITheme.statCard("Total", String.valueOf(result.getTotalQuestions()), UITheme.ACCENT));
        gc.gridy = 2;
        gc.insets = new Insets(0, 0, 20, 0);
        scorePanel.add(stats, gc);

        // Date
        JLabel dateLbl = new JLabel("Date: " + result.getDate(), SwingConstants.CENTER);
        dateLbl.setFont(UITheme.FONT_SMALL);
        dateLbl.setForeground(UITheme.TEXT_MUTED);
        gc.gridy = 3;
        gc.insets = new Insets(0, 0, 0, 0);
        scorePanel.add(dateLbl, gc);

        content.add(scorePanel, BorderLayout.CENTER);

        // Buttons
        JPanel btnPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 14, 18));
        btnPanel.setBackground(UITheme.BG_CARD);
        btnPanel.setBorder(BorderFactory.createMatteBorder(1, 0, 0, 0, UITheme.BORDER_COLOR));

        JButton reviewBtn = UITheme.ghostButton("Review Answers");
        reviewBtn.setPreferredSize(new Dimension(150, UITheme.BTN_HEIGHT));
        JButton doneBtn = UITheme.primaryButton("Back to Dashboard");
        doneBtn.setPreferredSize(new Dimension(170, UITheme.BTN_HEIGHT));

        reviewBtn.addActionListener(e -> {
            dlg.dispose();
            showAnswerReview();
        });
        doneBtn.addActionListener(e -> {
            dlg.dispose();
            dispose(); // close QuizFrame
            parentDashboard.refreshAfterQuiz();
        });

        btnPanel.add(reviewBtn);
        btnPanel.add(doneBtn);
        content.add(btnPanel, BorderLayout.SOUTH);

        dlg.setVisible(true);
    }

    // -----------------------------------------------------------------------
    // Answer Review Dialog
    // -----------------------------------------------------------------------
    private void showAnswerReview() {
        JDialog dlg = new JDialog(this, "Answer Review", true);
        dlg.setSize(660, 520);
        dlg.setLocationRelativeTo(this);

        JPanel root = new JPanel(new BorderLayout());
        root.setBackground(UITheme.BG_CARD);
        dlg.setContentPane(root);

        // Table
        String[] cols = { "#", "Question", "Your Answer", "Correct", "Result" };
        DefaultTableModel model = new DefaultTableModel(cols, 0) {
            @Override
            public boolean isCellEditable(int r, int c) {
                return false;
            }
        };

        for (int i = 0; i < questions.size(); i++) {
            Question q = questions.get(i);
            String given = selectedAnswers[i] != null ? selectedAnswers[i] : "—";
            String correct = q.getCorrectOption();
            boolean right = given.equalsIgnoreCase(correct);
            model.addRow(new Object[] { i + 1, truncate(q.getQuestionText(), 55), given, correct,
                    right ? " Correct" : " Wrong" });
        }

        JTable table = new JTable(model);
        UITheme.styleTable(table);
        table.getColumnModel().getColumn(0).setPreferredWidth(30);
        table.getColumnModel().getColumn(1).setPreferredWidth(320);
        table.getColumnModel().getColumn(2).setPreferredWidth(80);
        table.getColumnModel().getColumn(3).setPreferredWidth(80);
        table.getColumnModel().getColumn(4).setPreferredWidth(90);

        // Result color renderer
        DefaultTableCellRenderer resultRenderer = new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(
                    JTable t, Object val, boolean sel, boolean focus, int row, int col) {
                JLabel l = (JLabel) super.getTableCellRendererComponent(t, val, sel, focus, row, col);
                if (!sel)
                    l.setForeground(val.toString().contains("Correct") ? UITheme.SUCCESS : UITheme.DANGER);
                return l;
            }
        };
        table.getColumnModel().getColumn(4).setCellRenderer(resultRenderer);

        root.add(UITheme.styledScrollPane(table), BorderLayout.CENTER);

        JPanel footer = new JPanel(new FlowLayout(FlowLayout.RIGHT, 14, 12));
        footer.setBackground(UITheme.BG_CARD);
        JButton close = UITheme.primaryButton("Close");
        close.setPreferredSize(new Dimension(110, UITheme.BTN_HEIGHT));
        close.addActionListener(e -> {
            dlg.dispose();
            dispose();
            parentDashboard.refreshAfterQuiz();
        });
        footer.add(close);
        root.add(footer, BorderLayout.SOUTH);

        dlg.setVisible(true);
    }

    // -----------------------------------------------------------------------
    // Abort confirmation
    // -----------------------------------------------------------------------
    private void confirmAbort() {
        if (UITheme.showConfirm(this, "Are you sure you want to quit the quiz? Your progress will be lost.",
                "Quit Quiz")) {
            dispose();
            parentDashboard.setVisible(true);
        }
    }

    private String truncate(String s, int max) {
        return s.length() <= max ? s : s.substring(0, max - 1) + "…";
    }
}
