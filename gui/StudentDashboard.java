package gui;

import engine.QuizEngine;
import manager.QuestionManager;
import manager.ResultManager;
import model.*;
import util.FileManager;

import javax.swing.*;
import javax.swing.border.*;
import javax.swing.table.*;
import java.awt.*;
import java.awt.event.*;
import java.util.List;

/**
 * StudentDashboard — Home screen for logged-in students.
 * Shows profile stats, Start Quiz button, and quiz history table.
 */
public class StudentDashboard extends JFrame {

    private Student student;
    private final QuestionManager questionManager = new QuestionManager();
    private final ResultManager resultManager = new ResultManager();

    // History table
    private JTable historyTable;
    private DefaultTableModel historyModel;

    // Profile labels (updated after quiz)
    private JLabel quizzesTakenLbl, avgScoreLbl, bestScoreLbl;

    public StudentDashboard(Student student) {
        this.student = student;
        setTitle("Student Dashboard — " + student.getUsername());
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setSize(900, 680);
        setMinimumSize(new Dimension(760, 560));
        setLocationRelativeTo(null);
        initUI();
    }

    private void initUI() {
        JPanel root = new JPanel(new BorderLayout(0, 0));
        root.setBackground(UITheme.BG_DARK);
        setContentPane(root);

        root.add(buildTopBar(), BorderLayout.NORTH);
        root.add(buildContent(), BorderLayout.CENTER);
    }

    // -----------------------------------------------------------------------
    // Top bar
    // -----------------------------------------------------------------------
    private JPanel buildTopBar() {
        JPanel bar = new JPanel(new BorderLayout());
        bar.setBackground(UITheme.BG_DARKEST);
        bar.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(0, 0, 2, 0, UITheme.SUCCESS),
                BorderFactory.createEmptyBorder(14, 22, 14, 22)));

        JPanel left = new JPanel(new FlowLayout(FlowLayout.LEFT, 12, 0));
        left.setOpaque(false);
        JLabel icon = new JLabel("🎓");
        icon.setFont(new Font("Segoe UI Emoji", Font.PLAIN, 26));
        JLabel title = new JLabel("QuizMaster  ·  Student Portal");
        title.setFont(new Font("Segoe UI", Font.BOLD, 18));
        title.setForeground(UITheme.TEXT_PRIMARY);
        left.add(icon);
        left.add(title);

        JPanel right = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        right.setOpaque(false);
        JLabel greeting = new JLabel("Welcome, " + student.getUsername() + "  |  " + student.getEnrollmentNumber());
        greeting.setFont(UITheme.FONT_BODY);
        greeting.setForeground(UITheme.TEXT_SECONDARY);
        JButton logout = UITheme.ghostButton("Logout");
        logout.setPreferredSize(new Dimension(90, 34));
        logout.addActionListener(e -> {
            dispose();
            new LoginFrame().setVisible(true);
        });
        right.add(greeting);
        right.add(logout);

        bar.add(left, BorderLayout.WEST);
        bar.add(right, BorderLayout.EAST);
        return bar;
    }

    // -----------------------------------------------------------------------
    // Main content — split into left profile + right history
    // -----------------------------------------------------------------------
    private JPanel buildContent() {
        JPanel content = new JPanel(new BorderLayout(18, 0));
        content.setBackground(UITheme.BG_DARK);
        content.setBorder(BorderFactory.createEmptyBorder(18, 18, 18, 18));

        content.add(buildLeftPanel(), BorderLayout.WEST);
        content.add(buildRightPanel(), BorderLayout.CENTER);

        return content;
    }

    // Left — profile card + Start Quiz button
    private JPanel buildLeftPanel() {
        JPanel left = new JPanel() {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(UITheme.BG_CARD);
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 18, 18);
                g2.dispose();
            }
        };
        left.setPreferredSize(new Dimension(270, 0));
        left.setLayout(new BoxLayout(left, BoxLayout.Y_AXIS));
        left.setOpaque(false);
        left.setBorder(BorderFactory.createEmptyBorder(28, 22, 28, 22));

        // Avatar
        JLabel avatar = new JLabel("👤", SwingConstants.CENTER);
        avatar.setFont(new Font("Segoe UI Emoji", Font.PLAIN, 64));
        avatar.setAlignmentX(Component.CENTER_ALIGNMENT);

        JLabel nameLbl = new JLabel(student.getUsername(), SwingConstants.CENTER);
        nameLbl.setFont(new Font("Segoe UI", Font.BOLD, 20));
        nameLbl.setForeground(UITheme.TEXT_PRIMARY);
        nameLbl.setAlignmentX(Component.CENTER_ALIGNMENT);

        JLabel roleLbl = new JLabel("Student  •  " + student.getEnrollmentNumber(), SwingConstants.CENTER);
        roleLbl.setFont(UITheme.FONT_SMALL);
        roleLbl.setForeground(UITheme.SUCCESS);
        roleLbl.setAlignmentX(Component.CENTER_ALIGNMENT);

        left.add(avatar);
        left.add(Box.createVerticalStrut(8));
        left.add(nameLbl);
        left.add(Box.createVerticalStrut(4));
        left.add(roleLbl);
        left.add(Box.createVerticalStrut(28));

        // Stat rows
        left.add(buildStatRow(" Best Score",
                resultManager.getHighestScoreByStudent(student.getId()) != null
                        ? String.format("%.1f%%",
                                resultManager.getHighestScoreByStudent(student.getId()).getPercentage())
                        : "—"));
        left.add(Box.createVerticalStrut(10));

        // Live-update labels
        quizzesTakenLbl = buildStatRow(" Quizzes Taken", String.valueOf(student.getTotalQuizzesTaken()));
        left.add(quizzesTakenLbl);
        left.add(Box.createVerticalStrut(10));
        avgScoreLbl = buildStatRow("Avg Score", String.format("%.1f%%", student.getAverageScore()));
        left.add(avgScoreLbl);
        left.add(Box.createVerticalStrut(36));

        // Start Quiz button
        JButton startBtn = UITheme.primaryButton("Start New Quiz");
        startBtn.setFont(new Font("Segoe UI", Font.BOLD, 14));
        startBtn.setPreferredSize(new Dimension(220, 48));
        startBtn.setMaximumSize(new Dimension(Integer.MAX_VALUE, 48));
        startBtn.setAlignmentX(Component.CENTER_ALIGNMENT);
        startBtn.addActionListener(e -> openQuizOptions());
        left.add(startBtn);

        return left;
    }

    private JLabel buildStatRow(String label, String value) {
        JLabel l = new JLabel("<html><span style='color:#94a3b8'>" + label + ":</span>  "
                + "<b style='color:#f1f5f9'>" + value + "</b></html>");
        l.setFont(UITheme.FONT_BODY);
        l.setForeground(UITheme.TEXT_SECONDARY);
        l.setAlignmentX(Component.LEFT_ALIGNMENT);
        return l;
    }

    // Right — quiz history table
    private JPanel buildRightPanel() {
        JPanel right = new JPanel(new BorderLayout(0, 14));
        right.setBackground(UITheme.BG_DARK);

        JLabel title = UITheme.subtitleLabel("My Quiz History");
        right.add(title, BorderLayout.NORTH);

        String[] cols = { "Date", "Score", "Out of", "Percentage", "Grade" };
        historyModel = new DefaultTableModel(cols, 0) {
            @Override
            public boolean isCellEditable(int r, int c) {
                return false;
            }
        };
        historyTable = new JTable(historyModel);
        UITheme.styleTable(historyTable);
        historyTable.setAutoCreateRowSorter(true);
        historyTable.getColumnModel().getColumn(0).setPreferredWidth(130);
        historyTable.getColumnModel().getColumn(1).setPreferredWidth(70);
        historyTable.getColumnModel().getColumn(2).setPreferredWidth(70);
        historyTable.getColumnModel().getColumn(3).setPreferredWidth(100);
        historyTable.getColumnModel().getColumn(4).setPreferredWidth(70);

        // Grade color
        DefaultTableCellRenderer gr = new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(
                    JTable t, Object val, boolean sel, boolean focus, int r, int c) {
                JLabel l = (JLabel) super.getTableCellRendererComponent(t, val, sel, focus, r, c);
                if (!sel)
                    l.setForeground(gradeColor(val == null ? "" : val.toString()));
                return l;
            }
        };
        historyTable.getColumnModel().getColumn(4).setCellRenderer(gr);

        right.add(UITheme.styledScrollPane(historyTable), BorderLayout.CENTER);

        refreshHistory();
        return right;
    }

    // -----------------------------------------------------------------------
    // Open quiz options dialog
    // -----------------------------------------------------------------------
    private void openQuizOptions() {
        int qCount = questionManager.getQuestionCount();
        if (qCount == 0) {
            UITheme.showError(this, "No questions available. Please ask your administrator to add questions.",
                    "No Questions");
            return;
        }

        // Options dialog
        JPanel dlgPanel = new JPanel(new GridBagLayout());
        dlgPanel.setBackground(UITheme.BG_CARD);
        dlgPanel.setBorder(BorderFactory.createEmptyBorder(8, 8, 8, 8));
        GridBagConstraints gc = new GridBagConstraints();
        gc.gridx = 0;
        gc.fill = GridBagConstraints.HORIZONTAL;
        gc.weightx = 1;

        gc.gridy = 0;
        gc.insets = new Insets(0, 0, 10, 0);
        dlgPanel.add(UITheme.formLabel("Number of Questions (1–" + qCount + "):"), gc);

        JSpinner numSpinner = new JSpinner(new SpinnerNumberModel(
                Math.min(5, qCount), 1, qCount, 1));
        numSpinner.setFont(UITheme.FONT_BODY);
        numSpinner.setBackground(UITheme.BG_INPUT);
        gc.gridy = 1;
        gc.insets = new Insets(0, 0, 18, 0);
        dlgPanel.add(numSpinner, gc);

        gc.gridy = 2;
        gc.insets = new Insets(0, 0, 10, 0);
        dlgPanel.add(UITheme.formLabel("Category (optional):"), gc);

        List<String> cats = questionManager.getAllCategories();
        cats.add(0, "— Any Category —");
        JComboBox<String> catCombo = UITheme.styledComboBox(cats.toArray(new String[0]));
        gc.gridy = 3;
        gc.insets = new Insets(0, 0, 0, 0);
        dlgPanel.add(catCombo, gc);

        int res = JOptionPane.showConfirmDialog(this, dlgPanel,
                "Configure Quiz", JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);

        if (res != JOptionPane.OK_OPTION)
            return;

        int numQ = (int) numSpinner.getValue();
        String cat = (String) catCombo.getSelectedItem();
        if (cat != null && cat.startsWith("—"))
            cat = null;

        // Launch QuizFrame
        QuizEngine engine = new QuizEngine(questionManager, resultManager);
        if (cat != null && !cat.isEmpty()) {
            engine.startQuiz(student, numQ, cat);
        } else {
            engine.startQuiz(student, numQ);
        }

        if (engine.getTotalQuestions() == 0) {
            UITheme.showError(this, "No questions found for the selected options.", "No Questions");
            return;
        }

        setVisible(false);
        new QuizFrame(this, student, engine).setVisible(true);
    }

    // -----------------------------------------------------------------------
    // Refresh after quiz
    // -----------------------------------------------------------------------
    public void refreshAfterQuiz() {
        // Reload student from file to get updated stats
        User u = new manager.UserManager().getUserById(student.getId());
        if (u instanceof Student s)
            this.student = s;

        refreshHistory();

        // Update stat labels
        quizzesTakenLbl.setText("<html><span style='color:#94a3b8'>Quizzes Taken:</span>  "
                + "<b style='color:#f1f5f9'>" + student.getTotalQuizzesTaken() + "</b></html>");
        avgScoreLbl.setText("<html><span style='color:#94a3b8'>Avg Score:</span>  "
                + "<b style='color:#f1f5f9'>" + String.format("%.1f%%", student.getAverageScore()) + "</b></html>");

        setVisible(true);
    }

    private void refreshHistory() {
        historyModel.setRowCount(0);
        List<QuizResult> results = resultManager.getResultsByStudent(student.getId());
        results.sort((a, b) -> b.getDate().compareTo(a.getDate())); // newest first
        for (QuizResult r : results) {
            historyModel.addRow(new Object[] {
                    r.getDate(), r.getScore(), r.getTotalQuestions(),
                    String.format("%.1f%%", r.getPercentage()), r.getGrade()
            });
        }
    }

    private Color gradeColor(String g) {
        return switch (g) {
            case "A+", "A" -> UITheme.SUCCESS;
            case "B" -> UITheme.ACCENT_LIGHT;
            case "C" -> UITheme.WARNING;
            default -> UITheme.DANGER;
        };
    }
}
