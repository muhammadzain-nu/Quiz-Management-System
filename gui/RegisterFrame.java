package gui;

import manager.UserManager;

import javax.swing.*;
import javax.swing.border.*;
import java.awt.*;
import java.awt.geom.*;

/**
 * RegisterFrame — Modal dialog for new student self-registration.
 * Validates input and persists via UserManager.
 */
public class RegisterFrame extends JDialog {

    private final UserManager userManager;
    private final LoginFrame parent;

    private JTextField usernameField;
    private JPasswordField passwordField;
    private JPasswordField confirmField;

    public RegisterFrame(LoginFrame parent, UserManager userManager) {
        super(parent, "Create Student Account", true);
        this.parent = parent;
        this.userManager = userManager;
        initUI();
        pack();
        setLocationRelativeTo(parent);
        setResizable(false);
    }

    private void initUI() {
        JPanel root = new JPanel(new BorderLayout());
        root.setBackground(UITheme.BG_CARD);
        root.setBorder(BorderFactory.createEmptyBorder(0, 0, 0, 0));

        // Header band
        JPanel header = new JPanel(new BorderLayout());
        header.setBackground(UITheme.BG_DARKEST);
        header.setBorder(BorderFactory.createEmptyBorder(28, 36, 28, 36));
        JLabel title = new JLabel("Create Account");
        title.setFont(new Font("Segoe UI", Font.BOLD, 22));
        title.setForeground(UITheme.TEXT_PRIMARY);
        JLabel sub = UITheme.bodyLabel("Register as a new student");
        JPanel hText = new JPanel(new GridLayout(2, 1, 0, 4));
        hText.setOpaque(false);
        hText.add(title);
        hText.add(sub);
        header.add(hText, BorderLayout.CENTER);

        JLabel icon = new JLabel("👤", SwingConstants.RIGHT);
        icon.setFont(new Font("Segoe UI Emoji", Font.PLAIN, 40));
        header.add(icon, BorderLayout.EAST);

        root.add(header, BorderLayout.NORTH);

        // Form
        JPanel form = new JPanel(new GridBagLayout());
        form.setBackground(UITheme.BG_CARD);
        form.setBorder(BorderFactory.createEmptyBorder(32, 40, 24, 40));

        GridBagConstraints gc = new GridBagConstraints();
        gc.gridx = 0;
        gc.fill = GridBagConstraints.HORIZONTAL;
        gc.weightx = 1.0;

        gc.gridy = 0;
        gc.insets = new Insets(0, 0, 6, 0);
        form.add(UITheme.formLabel("Username"), gc);

        usernameField = UITheme.styledTextField("Choose a username");
        usernameField.setPreferredSize(new Dimension(340, UITheme.INPUT_HEIGHT));
        gc.gridy = 1;
        gc.insets = new Insets(0, 0, 20, 0);
        form.add(usernameField, gc);

        gc.gridy = 2;
        gc.insets = new Insets(0, 0, 6, 0);
        form.add(UITheme.formLabel("Password"), gc);

        passwordField = UITheme.styledPasswordField();
        passwordField.setPreferredSize(new Dimension(340, UITheme.INPUT_HEIGHT));
        gc.gridy = 3;
        gc.insets = new Insets(0, 0, 20, 0);
        form.add(passwordField, gc);

        gc.gridy = 4;
        gc.insets = new Insets(0, 0, 6, 0);
        form.add(UITheme.formLabel("Confirm Password"), gc);

        confirmField = UITheme.styledPasswordField();
        confirmField.setPreferredSize(new Dimension(340, UITheme.INPUT_HEIGHT));
        gc.gridy = 5;
        gc.insets = new Insets(0, 0, 32, 0);
        form.add(confirmField, gc);

        // Buttons row
        JPanel btns = new JPanel(new GridLayout(1, 2, 14, 0));
        btns.setOpaque(false);
        JButton cancel = UITheme.ghostButton("Cancel");
        JButton submit = UITheme.primaryButton("Register");
        submit.setPreferredSize(new Dimension(0, UITheme.BTN_HEIGHT));
        cancel.setPreferredSize(new Dimension(0, UITheme.BTN_HEIGHT));
        btns.add(cancel);
        btns.add(submit);
        gc.gridy = 6;
        gc.insets = new Insets(0, 0, 0, 0);
        form.add(btns, gc);

        root.add(form, BorderLayout.CENTER);
        setContentPane(root);
        getContentPane().setBackground(UITheme.BG_CARD);

        // Actions
        cancel.addActionListener(e -> dispose());
        submit.addActionListener(e -> handleRegister());
        confirmField.addActionListener(e -> handleRegister());
    }

    private void handleRegister() {
        String username = usernameField.getText().trim();
        String password = new String(passwordField.getPassword()).trim();
        String confirm = new String(confirmField.getPassword()).trim();

        // --- Validation ---
        if (username.isEmpty() || password.isEmpty() || confirm.isEmpty()) {
            UITheme.showError(this, "All fields are required.", "Validation Error");
            return;
        }
        if (username.length() < 3) {
            UITheme.showError(this, "Username must be at least 3 characters.", "Validation Error");
            usernameField.requestFocus();
            return;
        }
        if (password.length() < 4) {
            UITheme.showError(this, "Password must be at least 4 characters.", "Validation Error");
            passwordField.requestFocus();
            return;
        }
        if (!password.equals(confirm)) {
            UITheme.showError(this, "Passwords do not match.", "Validation Error");
            confirmField.setText("");
            confirmField.requestFocus();
            return;
        }
        if (userManager.usernameExists(username)) {
            UITheme.showError(this,
                    "Username <b>" + username + "</b> is already taken. Please choose another.",
                    "Username Taken");
            usernameField.selectAll();
            usernameField.requestFocus();
            return;
        }

        // --- Register ---
        boolean ok = userManager.registerStudent(username, password);
        if (ok) {
            UITheme.showInfo(this,
                    "Account created! You can now log in as <b>" + username + "</b>.",
                    "Registration Successful");
            dispose();
        } else {
            UITheme.showError(this, "Registration failed. Please try again.", "Error");
        }
    }
}
