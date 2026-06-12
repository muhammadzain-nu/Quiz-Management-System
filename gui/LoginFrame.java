package gui;

import exceptions.InvalidLoginException;
import manager.UserManager;
import model.*;

import javax.swing.*;
import javax.swing.border.*;
import java.awt.*;
import java.awt.event.*;
import java.awt.geom.*;

/**
 * LoginFrame — The application entry point.
 * Dark-themed login screen with username/password fields and animated accent
 * panel.
 * Routes to AdminDashboard or StudentDashboard based on role.
 * Catches InvalidLoginException and shows JOptionPane error.
 */
public class LoginFrame extends JFrame {

    private final UserManager userManager = new UserManager();

    private JTextField usernameField;
    private JPasswordField passwordField;
    private JButton loginButton;
    private JButton registerButton;

    public LoginFrame() {
        setTitle("Quiz Management System — Login");
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setSize(920, 600);
        setMinimumSize(new Dimension(760, 520));
        setLocationRelativeTo(null);
        setResizable(true);

        initUI();
    }

    private void initUI() {
        // Root panel — split left accent / right form
        JPanel root = new JPanel(new GridLayout(1, 2)) {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                g.setColor(UITheme.BG_DARK);
                g.fillRect(0, 0, getWidth(), getHeight());
            }
        };
        root.setOpaque(true);
        root.setBackground(UITheme.BG_DARK);

        root.add(buildAccentPanel());
        root.add(buildFormPanel());
        setContentPane(root);
    }

    // -----------------------------------------------------------------------
    // Left — decorative accent panel with gradient and branding
    // -----------------------------------------------------------------------
    private JPanel buildAccentPanel() {
        JPanel panel = new JPanel(new GridBagLayout()) {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                // Gradient background
                GradientPaint gp = new GradientPaint(
                        0, 0, new Color(49, 46, 129),
                        getWidth(), getHeight(), new Color(17, 24, 39));
                g2.setPaint(gp);
                g2.fillRect(0, 0, getWidth(), getHeight());
                // Decorative circles
                g2.setColor(new Color(99, 102, 241, 40));
                g2.fillOval(-80, -80, 360, 360);
                g2.setColor(new Color(129, 140, 248, 25));
                g2.fillOval(getWidth() - 200, getHeight() - 200, 380, 380);
                g2.dispose();
            }
        };
        panel.setOpaque(false);

        GridBagConstraints gc = new GridBagConstraints();
        gc.gridx = 0;
        gc.gridy = 0;
        gc.insets = new Insets(0, 40, 12, 40);
        gc.anchor = GridBagConstraints.CENTER;

        // Icon / logo area
        JLabel iconLbl = new JLabel("📚", SwingConstants.CENTER);
        iconLbl.setFont(new Font("Segoe UI Emoji", Font.PLAIN, 64));
        gc.gridy = 0;
        panel.add(iconLbl, gc);

        JLabel title = new JLabel("QuizMaster", SwingConstants.CENTER);
        title.setFont(new Font("Segoe UI", Font.BOLD, 32));
        title.setForeground(Color.WHITE);
        gc.gridy = 1;
        panel.add(title, gc);

        JLabel sub = new JLabel("<html><center>Intelligent Quiz<br>Management System</center></html>",
                SwingConstants.CENTER);
        sub.setFont(new Font("Segoe UI", Font.PLAIN, 15));
        sub.setForeground(new Color(196, 196, 255));
        gc.gridy = 2;
        gc.insets = new Insets(8, 40, 0, 40);
        panel.add(sub, gc);

        // Feature bullets
        String[] features = { "-  Manage Questions & Quizzes",
                "-  Student Progress Tracking",
                "-  Real-time Analytics" };
        gc.insets = new Insets(28, 50, 4, 40);
        for (String f : features) {
            JLabel fl = new JLabel(f);
            fl.setFont(new Font("Segoe UI", Font.PLAIN, 13));
            fl.setForeground(new Color(165, 180, 252));
            gc.gridy++;
            panel.add(fl, gc);
            gc.insets = new Insets(4, 50, 4, 40);
        }

        return panel;
    }

    // -----------------------------------------------------------------------
    // Right — login form
    // -----------------------------------------------------------------------
    private JPanel buildFormPanel() {
        JPanel outer = new JPanel(new GridBagLayout());
        outer.setBackground(UITheme.BG_CARD);

        JPanel card = new JPanel() {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(UITheme.BG_CARD);
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 20, 20);
                g2.dispose();
            }
        };
        card.setLayout(new GridBagLayout());
        card.setOpaque(false);
        card.setBorder(BorderFactory.createEmptyBorder(44, 50, 44, 50));

        GridBagConstraints gc = new GridBagConstraints();
        gc.gridx = 0;
        gc.fill = GridBagConstraints.HORIZONTAL;
        gc.insets = new Insets(0, 0, 0, 0);

        // Header
        JLabel welcome = new JLabel("Welcome back");
        welcome.setFont(new Font("Segoe UI", Font.BOLD, 26));
        welcome.setForeground(UITheme.TEXT_PRIMARY);
        gc.gridy = 0;
        gc.insets = new Insets(0, 0, 4, 0);
        card.add(welcome, gc);

        JLabel sub = UITheme.bodyLabel("Sign in to your account to continue");
        gc.gridy = 1;
        gc.insets = new Insets(0, 0, 36, 0);
        card.add(sub, gc);

        // Username
        gc.gridy = 2;
        gc.insets = new Insets(0, 0, 6, 0);
        card.add(UITheme.formLabel("Username"), gc);

        usernameField = UITheme.styledTextField("Enter username");
        usernameField.setPreferredSize(new Dimension(320, UITheme.INPUT_HEIGHT));
        gc.gridy = 3;
        gc.insets = new Insets(0, 0, 18, 0);
        card.add(usernameField, gc);

        // Password
        gc.gridy = 4;
        gc.insets = new Insets(0, 0, 6, 0);
        card.add(UITheme.formLabel("Password"), gc);

        passwordField = UITheme.styledPasswordField();
        passwordField.setPreferredSize(new Dimension(320, UITheme.INPUT_HEIGHT));
        gc.gridy = 5;
        gc.insets = new Insets(0, 0, 28, 0);
        card.add(passwordField, gc);

        // Login button
        loginButton = UITheme.primaryButton("Sign In");
        loginButton.setPreferredSize(new Dimension(320, UITheme.BTN_HEIGHT));
        gc.gridy = 6;
        gc.insets = new Insets(0, 0, 12, 0);
        card.add(loginButton, gc);

        // Register link
        JPanel regRow = new JPanel(new FlowLayout(FlowLayout.CENTER, 4, 0));
        regRow.setOpaque(false);
        JLabel noAcct = UITheme.bodyLabel("New student?");
        registerButton = new JButton("Register here");
        registerButton.setFont(new Font("Segoe UI", Font.BOLD, 13));
        registerButton.setForeground(UITheme.ACCENT_LIGHT);
        registerButton.setContentAreaFilled(false);
        registerButton.setBorderPainted(false);
        registerButton.setFocusPainted(false);
        registerButton.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        regRow.add(noAcct);
        regRow.add(registerButton);
        gc.gridy = 7;
        gc.insets = new Insets(0, 0, 0, 0);
        card.add(regRow, gc);

        outer.add(card, new GridBagConstraints());

        // Wire actions
        loginButton.addActionListener(e -> performLogin());
        registerButton.addActionListener(e -> openRegister());
        // Allow Enter key to login
        KeyAdapter enterLogin = new KeyAdapter() {
            @Override
            public void keyPressed(KeyEvent e) {
                if (e.getKeyCode() == KeyEvent.VK_ENTER)
                    performLogin();
            }
        };
        usernameField.addKeyListener(enterLogin);
        passwordField.addKeyListener(enterLogin);

        return outer;
    }

    // -----------------------------------------------------------------------
    // Actions
    // -----------------------------------------------------------------------
    private void performLogin() {
        String username = usernameField.getText().trim();
        String password = new String(passwordField.getPassword()).trim();

        if (username.isEmpty() || password.isEmpty()) {
            UITheme.showError(this, "Please enter both username and password.", "Validation Error");
            return;
        }

        loginButton.setEnabled(false);
        loginButton.setText("Signing in…");

        SwingWorker<User, Void> worker = new SwingWorker<>() {
            @Override
            protected User doInBackground() throws Exception {
                return userManager.login(username, password); // throws InvalidLoginException
            }

            @Override
            protected void done() {
                loginButton.setEnabled(true);
                loginButton.setText("Sign In");
                try {
                    User user = get();
                    dispose();
                    if (user instanceof Admin admin) {
                        new AdminDashboard(admin).setVisible(true);
                    } else if (user instanceof Student student) {
                        new StudentDashboard(student).setVisible(true);
                    }
                } catch (java.util.concurrent.ExecutionException ex) {
                    Throwable cause = ex.getCause();
                    if (cause instanceof InvalidLoginException ile) {
                        UITheme.showError(LoginFrame.this,
                                "<b>Login failed:</b> " + ile.getMessage(), "Authentication Error");
                        passwordField.setText("");
                        passwordField.requestFocus();
                    } else {
                        UITheme.showError(LoginFrame.this,
                                "An unexpected error occurred: " + cause.getMessage(), "Error");
                    }
                } catch (Exception ex) {
                    UITheme.showError(LoginFrame.this, "Unexpected error: " + ex.getMessage(), "Error");
                }
            }
        };
        worker.execute();
    }

    private void openRegister() {
        new RegisterFrame(this, userManager).setVisible(true);
    }
}
