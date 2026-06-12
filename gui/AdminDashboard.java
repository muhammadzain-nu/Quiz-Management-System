package gui;

import manager.QuestionManager;
import manager.ResultManager;
import manager.UserManager;
import model.*;
import util.FileManager;

import javax.swing.*;
import javax.swing.border.*;
import javax.swing.table.*;
import java.awt.*;
import java.awt.event.*;
import java.text.DecimalFormat;
import java.util.List;

/**
 * AdminDashboard — Main window for administrators.
 * Uses JTabbedPane with three tabs:
 * 1. Manage Questions — JTable with Add / Edit / Delete
 * 2. View Results — JTable of all quiz history + stats
 * 3. Manage Users — JTable of students with delete option
 */
public class AdminDashboard extends JFrame {

    private final Admin admin;
    private final QuestionManager questionManager = new QuestionManager();
    private final ResultManager resultManager = new ResultManager();
    private final UserManager userManager = new UserManager();

    // Questions tab
    private JTable questionsTable;
    private DefaultTableModel questionsModel;

    // Results tab
    private JTable resultsTable;
    private DefaultTableModel resultsModel;
    private JLabel avgLabel, topLabel, totalLabel;

    // Users tab
    private JTable usersTable;
    private DefaultTableModel usersModel;

    public AdminDashboard(Admin admin) {
        this.admin = admin;
        setTitle("Admin Dashboard — " + admin.getUsername());
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setSize(1100, 720);
        setMinimumSize(new Dimension(900, 600));
        setLocationRelativeTo(null);
        initUI();
    }

    private void initUI() {
        JPanel root = new JPanel(new BorderLayout(0, 0));
        root.setBackground(UITheme.BG_DARK);
        setContentPane(root);

        root.add(buildTopBar(), BorderLayout.NORTH);

        JTabbedPane tabs = buildTabbedPane();
        JPanel center = new JPanel(new BorderLayout());
        center.setBackground(UITheme.BG_DARK);
        center.setBorder(BorderFactory.createEmptyBorder(0, 18, 18, 18));
        center.add(tabs, BorderLayout.CENTER);
        root.add(center, BorderLayout.CENTER);
    }

    // -----------------------------------------------------------------------
    // Top bar
    // -----------------------------------------------------------------------
    private JPanel buildTopBar() {
        JPanel bar = new JPanel(new BorderLayout());
        bar.setBackground(UITheme.BG_DARKEST);
        bar.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(0, 0, 2, 0, UITheme.ACCENT),
                BorderFactory.createEmptyBorder(14, 22, 14, 22)));

        JPanel left = new JPanel(new FlowLayout(FlowLayout.LEFT, 12, 0));
        left.setOpaque(false);
        JLabel icon = new JLabel("📚");
        icon.setFont(new Font("Segoe UI Emoji", Font.PLAIN, 26));
        JLabel title = new JLabel("QuizMaster  ·  Admin Portal");
        title.setFont(new Font("Segoe UI", Font.BOLD, 18));
        title.setForeground(UITheme.TEXT_PRIMARY);
        left.add(icon);
        left.add(title);

        JPanel right = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        right.setOpaque(false);
        JLabel greeting = new JLabel("Hello, " + admin.getUsername());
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
    // Tabbed Pane
    // -----------------------------------------------------------------------
    private JTabbedPane buildTabbedPane() {
        JTabbedPane tabs = new JTabbedPane(JTabbedPane.TOP);
        tabs.setBackground(UITheme.BG_DARK);
        tabs.setForeground(Color.BLACK); // <-- changed to dark black
        tabs.setFont(UITheme.FONT_SUBTITLE);
        tabs.setBorder(BorderFactory.createEmptyBorder());

        tabs.addTab("    Manage Questions  ", buildQuestionsTab());
        tabs.addTab("    View Results      ", buildResultsTab());
        tabs.addTab("    Manage Users      ", buildUsersTab());

        tabs.addChangeListener(e -> {
            switch (tabs.getSelectedIndex()) {
                case 0 -> refreshQuestions();
                case 1 -> refreshResults();
                case 2 -> refreshUsers();
            }
        });

        return tabs;
    }

    // ===================================================================
    // TAB 1 — Manage Questions
    // ===================================================================
    private JPanel buildQuestionsTab() {
        JPanel panel = new JPanel(new BorderLayout(0, 14));
        panel.setBackground(UITheme.BG_CARD);
        panel.setBorder(BorderFactory.createEmptyBorder(18, 18, 18, 18));

        // Toolbar
        JPanel toolbar = new JPanel(new BorderLayout());
        toolbar.setOpaque(false);

        JPanel searchRow = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
        searchRow.setOpaque(false);
        JLabel countLbl = new JLabel("Question Bank");
        countLbl.setFont(UITheme.FONT_SUBTITLE);
        countLbl.setForeground(UITheme.TEXT_PRIMARY);
        searchRow.add(countLbl);

        JPanel btnRow = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        btnRow.setOpaque(false);

        JButton addBtn = UITheme.primaryButton("Add Question");
        JButton editBtn = UITheme.ghostButton("Edit");
        JButton delBtn = UITheme.dangerButton("Delete");
        addBtn.setPreferredSize(new Dimension(160, UITheme.BTN_HEIGHT));
        editBtn.setPreferredSize(new Dimension(110, UITheme.BTN_HEIGHT));
        delBtn.setPreferredSize(new Dimension(110, UITheme.BTN_HEIGHT));
        btnRow.add(addBtn);
        btnRow.add(editBtn);
        btnRow.add(delBtn);

        toolbar.add(searchRow, BorderLayout.WEST);
        toolbar.add(btnRow, BorderLayout.EAST);
        panel.add(toolbar, BorderLayout.NORTH);

        // Table
        String[] cols = { "ID", "Question", "Correct", "Category", "Difficulty" };
        questionsModel = new DefaultTableModel(cols, 0) {
            @Override
            public boolean isCellEditable(int r, int c) {
                return false;
            }
        };
        questionsTable = new JTable(questionsModel);
        UITheme.styleTable(questionsTable);
        questionsTable.getColumnModel().getColumn(0).setPreferredWidth(40);
        questionsTable.getColumnModel().getColumn(1).setPreferredWidth(380);
        questionsTable.getColumnModel().getColumn(2).setPreferredWidth(60);
        questionsTable.getColumnModel().getColumn(3).setPreferredWidth(140);
        questionsTable.getColumnModel().getColumn(4).setPreferredWidth(80);
        questionsTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);

        // Difficulty badge renderer
        DefaultTableCellRenderer diffRenderer = new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(
                    JTable t, Object val, boolean sel, boolean focus, int row, int col) {
                JLabel l = (JLabel) super.getTableCellRendererComponent(t, val, sel, focus, row, col);
                if (!sel) {
                    String d = val == null ? "" : val.toString();
                    l.setForeground(switch (d) {
                        case "Easy" -> UITheme.SUCCESS;
                        case "Medium" -> UITheme.WARNING;
                        case "Hard" -> UITheme.DANGER;
                        default -> UITheme.TEXT_SECONDARY;
                    });
                }
                return l;
            }
        };
        questionsTable.getColumnModel().getColumn(4).setCellRenderer(diffRenderer);

        panel.add(UITheme.styledScrollPane(questionsTable), BorderLayout.CENTER);

        // Actions
        addBtn.addActionListener(e -> {
            QuestionFormDialog dlg = new QuestionFormDialog(this, null, questionManager);
            dlg.setVisible(true);
            refreshQuestions();
        });
        editBtn.addActionListener(e -> {
            int row = questionsTable.getSelectedRow();
            if (row < 0) {
                UITheme.showError(this, "Please select a question to edit.", "No Selection");
                return;
            }
            int qId = (int) questionsModel.getValueAt(row, 0);
            Question q = FileManager.getQuestionById(qId);
            QuestionFormDialog dlg = new QuestionFormDialog(this, q, questionManager);
            dlg.setVisible(true);
            refreshQuestions();
        });
        delBtn.addActionListener(e -> {
            int row = questionsTable.getSelectedRow();
            if (row < 0) {
                UITheme.showError(this, "Please select a question to delete.", "No Selection");
                return;
            }
            int qId = (int) questionsModel.getValueAt(row, 0);
            if (UITheme.showConfirm(this, "Delete question ID " + qId + "?", "Confirm Delete")) {
                FileManager.deleteQuestion(qId);
                refreshQuestions();
            }
        });
        // Double-click to edit
        questionsTable.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                if (e.getClickCount() == 2)
                    editBtn.doClick();
            }
        });

        refreshQuestions();
        return panel;
    }

    private void refreshQuestions() {
        questionsModel.setRowCount(0);
        for (Question q : questionManager.getAllQuestions()) {
            questionsModel.addRow(new Object[] {
                    q.getId(), q.getQuestionText(), q.getCorrectOption(),
                    q.getCategory(), q.getDifficulty()
            });
        }
    }

    // ===================================================================
    // TAB 2 — View Results
    // ===================================================================
    private JPanel buildResultsTab() {
        JPanel panel = new JPanel(new BorderLayout(0, 14));
        panel.setBackground(UITheme.BG_CARD);
        panel.setBorder(BorderFactory.createEmptyBorder(18, 18, 18, 18));

        // Stats row
        JPanel statsRow = new JPanel(new GridLayout(1, 3, 16, 0));
        statsRow.setOpaque(false);
        totalLabel = new JLabel(String.valueOf(resultManager.getAllResults().size()), SwingConstants.CENTER);
        avgLabel = new JLabel(String.format("%.1f%%", resultManager.getAverageScore()), SwingConstants.CENTER);
        topLabel = new JLabel(String.format("%.1f%%", resultManager.getTopScore()), SwingConstants.CENTER);
        statsRow.add(UITheme.statCard("Total Attempts", totalLabel, UITheme.ACCENT));
        statsRow.add(UITheme.statCard("Overall Average", avgLabel, UITheme.SUCCESS));
        statsRow.add(UITheme.statCard("Top Score", topLabel, UITheme.WARNING));

        panel.add(statsRow, BorderLayout.NORTH);

        // Table
        String[] cols = { "Student ID", "Student", "Score", "Total", "Percentage", "Grade", "Date" };
        resultsModel = new DefaultTableModel(cols, 0) {
            @Override
            public boolean isCellEditable(int r, int c) {
                return false;
            }
        };
        resultsTable = new JTable(resultsModel);
        UITheme.styleTable(resultsTable);
        resultsTable.setAutoCreateRowSorter(true);
        resultsTable.getColumnModel().getColumn(0).setPreferredWidth(80);
        resultsTable.getColumnModel().getColumn(1).setPreferredWidth(140);
        resultsTable.getColumnModel().getColumn(2).setPreferredWidth(60);
        resultsTable.getColumnModel().getColumn(3).setPreferredWidth(60);
        resultsTable.getColumnModel().getColumn(4).setPreferredWidth(90);
        resultsTable.getColumnModel().getColumn(5).setPreferredWidth(60);
        resultsTable.getColumnModel().getColumn(6).setPreferredWidth(110);

        // Grade color renderer
        DefaultTableCellRenderer gradeRenderer = new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(
                    JTable t, Object val, boolean sel, boolean focus, int row, int col) {
                JLabel l = (JLabel) super.getTableCellRendererComponent(t, val, sel, focus, row, col);
                if (!sel) {
                    String g = val == null ? "" : val.toString();
                    l.setForeground(switch (g) {
                        case "A+", "A" -> UITheme.SUCCESS;
                        case "B" -> UITheme.ACCENT_LIGHT;
                        case "C" -> UITheme.WARNING;
                        default -> UITheme.DANGER;
                    });
                }
                return l;
            }
        };
        resultsTable.getColumnModel().getColumn(5).setCellRenderer(gradeRenderer);

        panel.add(UITheme.styledScrollPane(resultsTable), BorderLayout.CENTER);

        refreshResults();
        return panel;
    }

    private void refreshResults() {
        resultsModel.setRowCount(0);
        List<QuizResult> all = resultManager.getAllResults();
        for (QuizResult r : all) {
            resultsModel.addRow(new Object[] {
                    r.getStudentId(), r.getStudentName(), r.getScore(), r.getTotalQuestions(),
                    String.format("%.1f%%", r.getPercentage()), r.getGrade(), r.getDate()
            });
        }
        // Update stat labels inside stat cards
        totalLabel.setText(String.valueOf(all.size()));
        avgLabel.setText(String.format("%.1f%%", resultManager.getAverageScore()));
        topLabel.setText(String.format("%.1f%%", resultManager.getTopScore()));
    }

    // ===================================================================
    // TAB 3 — Manage Users
    // ===================================================================
    private JPanel buildUsersTab() {
        JPanel panel = new JPanel(new BorderLayout(0, 14));
        panel.setBackground(UITheme.BG_CARD);
        panel.setBorder(BorderFactory.createEmptyBorder(18, 18, 18, 18));

        JPanel toolbar = new JPanel(new BorderLayout());
        toolbar.setOpaque(false);
        JLabel title = UITheme.subtitleLabel("Registered Users");
        JButton delBtn = UITheme.dangerButton("Delete User");
        delBtn.setPreferredSize(new Dimension(140, UITheme.BTN_HEIGHT));
        toolbar.add(title, BorderLayout.WEST);
        toolbar.add(delBtn, BorderLayout.EAST);
        panel.add(toolbar, BorderLayout.NORTH);

        // Table
        String[] cols = { "ID", "Username", "Role", "Enrollment No", "Quizzes", "Avg Score" };
        usersModel = new DefaultTableModel(cols, 0) {
            @Override
            public boolean isCellEditable(int r, int c) {
                return false;
            }
        };
        usersTable = new JTable(usersModel);
        UITheme.styleTable(usersTable);
        usersTable.getColumnModel().getColumn(0).setPreferredWidth(40);
        usersTable.getColumnModel().getColumn(1).setPreferredWidth(150);
        usersTable.getColumnModel().getColumn(2).setPreferredWidth(80);
        usersTable.getColumnModel().getColumn(3).setPreferredWidth(130);
        usersTable.getColumnModel().getColumn(4).setPreferredWidth(70);
        usersTable.getColumnModel().getColumn(5).setPreferredWidth(90);
        usersTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);

        panel.add(UITheme.styledScrollPane(usersTable), BorderLayout.CENTER);

        delBtn.addActionListener(e -> {
            int row = usersTable.getSelectedRow();
            if (row < 0) {
                UITheme.showError(this, "Please select a user to delete.", "No Selection");
                return;
            }
            int uid = (int) usersModel.getValueAt(row, 0);
            String uname = (String) usersModel.getValueAt(row, 1);
            if ("ADMIN".equals(usersModel.getValueAt(row, 2))) {
                UITheme.showError(this, "Cannot delete admin accounts.", "Restricted");
                return;
            }
            if (UITheme.showConfirm(this, "Delete user <b>" + uname + "</b> and all their quiz history?",
                    "Confirm Delete")) {
                userManager.deleteUser(uid);
                refreshUsers();
            }
        });

        refreshUsers();
        return panel;
    }

    private void refreshUsers() {
        usersModel.setRowCount(0);
        for (User u : userManager.getAllUsers()) {
            if (u instanceof Student s) {
                usersModel.addRow(new Object[] {
                        s.getId(), s.getUsername(), s.getRole(),
                        s.getEnrollmentNumber(), s.getTotalQuizzesTaken(),
                        String.format("%.1f%%", s.getAverageScore())
                });
            } else if (u instanceof Admin a) {
                usersModel.addRow(new Object[] {
                        a.getId(), a.getUsername(), a.getRole(), a.getDepartment(), "—", "—"
                });
            }
        }
    }
}
