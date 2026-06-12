package gui;

import javax.swing.*;
import javax.swing.border.*;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.JTableHeader;
import java.awt.*;
import java.awt.geom.*;

/**
 * UITheme — Central design system for the Quiz Management System GUI.
 * Defines colors, fonts, dimensions, and factory methods for styled components.
 * All GUI classes pull constants from here for visual consistency.
 */
public class UITheme {

    // -----------------------------------------------------------------------
    // Color Palette — Dark Mode
    // -----------------------------------------------------------------------
    public static final Color BG_DARKEST = new Color(10, 14, 27); // deepest background
    public static final Color BG_DARK = new Color(18, 24, 43); // main background
    public static final Color BG_CARD = new Color(25, 33, 57); // card / panel bg
    public static final Color BG_CARD2 = new Color(31, 41, 70); // slightly lighter card
    public static final Color BG_INPUT = new Color(20, 28, 50); // input field bg
    public static final Color BG_TABLE_ROW = new Color(22, 30, 52); // table alt row
    public static final Color BG_TABLE_SEL = new Color(99, 102, 241); // selected row

    public static final Color ACCENT = new Color(99, 102, 241); // indigo-500
    public static final Color ACCENT_LIGHT = new Color(129, 140, 248); // indigo-400
    public static final Color ACCENT_DARK = new Color(67, 56, 202); // indigo-700
    public static final Color ACCENT_GLOW = new Color(99, 102, 241, 60);

    public static final Color SUCCESS = new Color(52, 211, 153); // emerald-400
    public static final Color SUCCESS_BG = new Color(6, 78, 59, 120);
    public static final Color DANGER = new Color(248, 113, 113); // red-400
    public static final Color DANGER_BG = new Color(127, 29, 29, 120);
    public static final Color WARNING = new Color(251, 191, 36); // amber-400
    public static final Color INFO = new Color(56, 189, 248); // sky-400

    public static final Color TEXT_PRIMARY = new Color(241, 245, 249); // slate-100
    public static final Color TEXT_SECONDARY = new Color(148, 163, 184); // slate-400
    public static final Color TEXT_MUTED = new Color(71, 85, 105); // slate-600
    public static final Color BORDER_COLOR = new Color(30, 41, 59); // slate-800
    public static final Color BORDER_LIGHT = new Color(51, 65, 85); // slate-700

    // -----------------------------------------------------------------------
    // Fonts
    // -----------------------------------------------------------------------
    public static final Font FONT_TITLE = new Font("Segoe UI", Font.BOLD, 28);
    public static final Font FONT_SUBTITLE = new Font("Segoe UI", Font.BOLD, 16);
    public static final Font FONT_BODY = new Font("Segoe UI", Font.PLAIN, 14);
    public static final Font FONT_SMALL = new Font("Segoe UI", Font.PLAIN, 12);
    public static final Font FONT_BUTTON = new Font("Segoe UI", Font.BOLD, 13);
    public static final Font FONT_LABEL = new Font("Segoe UI", Font.BOLD, 13);
    public static final Font FONT_INPUT = new Font("Segoe UI", Font.PLAIN, 14);
    public static final Font FONT_TABLE = new Font("Segoe UI", Font.PLAIN, 13);
    public static final Font FONT_HEADER = new Font("Segoe UI", Font.BOLD, 13);
    public static final Font FONT_MONO = new Font("Consolas", Font.PLAIN, 13);

    // -----------------------------------------------------------------------
    // Dimensions
    // -----------------------------------------------------------------------
    public static final int BTN_HEIGHT = 42;
    public static final int INPUT_HEIGHT = 40;
    public static final int RADIUS = 12;

    // -----------------------------------------------------------------------
    // Setup — call once from Main
    // -----------------------------------------------------------------------
    public static void applyGlobalDefaults() {
        UIManager.put("OptionPane.background", BG_CARD);
        UIManager.put("Panel.background", BG_CARD);
        UIManager.put("OptionPane.messageForeground", TEXT_PRIMARY);
        UIManager.put("Button.background", ACCENT);
        UIManager.put("Button.foreground", Color.BLACK);
        UIManager.put("TextField.background", BG_INPUT);
        UIManager.put("TextField.foreground", TEXT_PRIMARY);
        UIManager.put("TextField.caretForeground", ACCENT_LIGHT);
        UIManager.put("PasswordField.background", BG_INPUT);
        UIManager.put("PasswordField.foreground", TEXT_PRIMARY);
        UIManager.put("PasswordField.caretForeground", ACCENT_LIGHT);
        UIManager.put("ComboBox.background", BG_INPUT);
        UIManager.put("ComboBox.foreground", TEXT_PRIMARY);
        UIManager.put("Table.background", BG_TABLE_ROW);
        UIManager.put("Table.foreground", TEXT_PRIMARY);
        UIManager.put("Table.selectionBackground", BG_TABLE_SEL);
        UIManager.put("Table.selectionForeground", Color.WHITE);
        UIManager.put("TableHeader.background", BG_CARD2);
        UIManager.put("TableHeader.foreground", ACCENT_LIGHT);
        UIManager.put("ScrollPane.background", BG_DARK);
        UIManager.put("Viewport.background", BG_DARK);
        UIManager.put("TabbedPane.background", BG_CARD);
        UIManager.put("TabbedPane.foreground", new Color(17, 24, 39));
        UIManager.put("TabbedPane.selected", BG_CARD2);
        UIManager.put("TabbedPane.contentAreaColor", BG_CARD);
        UIManager.put("TabbedPane.selectedForeground", new Color(17, 24, 39));
        UIManager.put("Label.foreground", TEXT_PRIMARY);
        UIManager.put("RadioButton.background", BG_CARD);
        UIManager.put("RadioButton.foreground", TEXT_PRIMARY);
        UIManager.put("CheckBox.background", BG_CARD);
        UIManager.put("CheckBox.foreground", TEXT_PRIMARY);
        UIManager.put("ToolTip.background", BG_CARD2);
        UIManager.put("ToolTip.foreground", TEXT_PRIMARY);
        UIManager.put("Dialog.background", BG_DARK);
    }

    // -----------------------------------------------------------------------
    // Factory — Buttons
    // -----------------------------------------------------------------------
    /** Primary filled button (accent color). */
    public static JButton primaryButton(String text) {
        return new RoundedButton(text, ACCENT, ACCENT_DARK, Color.WHITE);
    }

    /** Danger/delete button (red). */
    public static JButton dangerButton(String text) {
        return new RoundedButton(text, DANGER, new Color(185, 28, 28), Color.WHITE);
    }

    /** Success/confirm button (green). */
    public static JButton successButton(String text) {
        return new RoundedButton(text, SUCCESS, new Color(4, 120, 87), new Color(6, 78, 59));
    }

    /** Ghost/secondary button (bordered). */
    public static JButton ghostButton(String text) {
        return new RoundedButton(text, BG_CARD2, BG_CARD, TEXT_PRIMARY);
    }

    // -----------------------------------------------------------------------
    // Factory — Text Fields
    // -----------------------------------------------------------------------
    public static JTextField styledTextField(String placeholder) {
        JTextField f = new JTextField(20);
        f.setBackground(BG_INPUT);
        f.setForeground(TEXT_PRIMARY);
        f.setCaretColor(ACCENT_LIGHT);
        f.setFont(FONT_INPUT);
        f.setBorder(new RoundedBorder(8, BORDER_LIGHT));
        f.setPreferredSize(new Dimension(240, INPUT_HEIGHT));
        return f;
    }

    public static JPasswordField styledPasswordField() {
        JPasswordField f = new JPasswordField(20);
        f.setBackground(BG_INPUT);
        f.setForeground(TEXT_PRIMARY);
        f.setCaretColor(ACCENT_LIGHT);
        f.setFont(FONT_INPUT);
        f.setBorder(new RoundedBorder(8, BORDER_LIGHT));
        f.setPreferredSize(new Dimension(240, INPUT_HEIGHT));
        return f;
    }

    public static JTextArea styledTextArea() {
        JTextArea ta = new JTextArea(3, 20);
        ta.setBackground(BG_INPUT);
        ta.setForeground(TEXT_PRIMARY);
        ta.setCaretColor(ACCENT_LIGHT);
        ta.setFont(FONT_INPUT);
        ta.setLineWrap(true);
        ta.setWrapStyleWord(true);
        ta.setBorder(BorderFactory.createCompoundBorder(
                new RoundedBorder(8, BORDER_LIGHT),
                BorderFactory.createEmptyBorder(6, 8, 6, 8)));
        return ta;
    }

    // -----------------------------------------------------------------------
    // Factory — Labels
    // -----------------------------------------------------------------------
    public static JLabel titleLabel(String text) {
        JLabel l = new JLabel(text);
        l.setFont(FONT_TITLE);
        l.setForeground(TEXT_PRIMARY);
        return l;
    }

    public static JLabel subtitleLabel(String text) {
        JLabel l = new JLabel(text);
        l.setFont(FONT_SUBTITLE);
        l.setForeground(ACCENT_LIGHT);
        return l;
    }

    public static JLabel bodyLabel(String text) {
        JLabel l = new JLabel(text);
        l.setFont(FONT_BODY);
        l.setForeground(TEXT_SECONDARY);
        return l;
    }

    public static JLabel formLabel(String text) {
        JLabel l = new JLabel(text);
        l.setFont(FONT_LABEL);
        l.setForeground(TEXT_SECONDARY);
        return l;
    }

    // -----------------------------------------------------------------------
    // Factory — ComboBox
    // -----------------------------------------------------------------------
    public static JComboBox<String> styledComboBox(String[] items) {
        JComboBox<String> cb = new JComboBox<>(items);
        cb.setBackground(BG_INPUT);
        cb.setForeground(TEXT_PRIMARY);
        cb.setFont(FONT_INPUT);
        cb.setPreferredSize(new Dimension(240, INPUT_HEIGHT));
        cb.setBorder(new RoundedBorder(8, BORDER_LIGHT));
        return cb;
    }

    // -----------------------------------------------------------------------
    // Factory — Table
    // -----------------------------------------------------------------------
    public static void styleTable(JTable table) {
        table.setBackground(BG_TABLE_ROW);
        table.setForeground(TEXT_PRIMARY);
        table.setSelectionBackground(BG_TABLE_SEL);
        table.setSelectionForeground(Color.WHITE);
        table.setFont(FONT_TABLE);
        table.setRowHeight(38);
        table.setShowGrid(false);
        table.setIntercellSpacing(new Dimension(0, 2));
        table.setFillsViewportHeight(true);
        table.setGridColor(BORDER_COLOR);

        JTableHeader header = table.getTableHeader();
        header.setBackground(BG_CARD2);
        header.setForeground(ACCENT_LIGHT);
        header.setFont(FONT_HEADER);
        header.setBorder(BorderFactory.createMatteBorder(0, 0, 2, 0, ACCENT));
        header.setPreferredSize(new Dimension(0, 44));

        // Alternating row renderer
        DefaultTableCellRenderer renderer = new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable t, Object value,
                    boolean isSelected, boolean hasFocus, int row, int col) {
                super.getTableCellRendererComponent(t, value, isSelected, hasFocus, row, col);
                if (!isSelected) {
                    setBackground(row % 2 == 0 ? BG_TABLE_ROW : BG_CARD);
                }
                setBorder(BorderFactory.createEmptyBorder(0, 10, 0, 10));
                return this;
            }
        };
        renderer.setHorizontalAlignment(SwingConstants.LEFT);
        for (int i = 0; i < table.getColumnCount(); i++) {
            table.getColumnModel().getColumn(i).setCellRenderer(renderer);
        }
    }

    public static JScrollPane styledScrollPane(Component view) {
        JScrollPane sp = new JScrollPane(view);
        sp.setBackground(BG_DARK);
        sp.getViewport().setBackground(BG_DARK);
        sp.setBorder(new RoundedBorder(10, BORDER_COLOR));
        sp.getVerticalScrollBar().setBackground(BG_CARD);
        sp.getVerticalScrollBar().setUnitIncrement(16);
        return sp;
    }

    // -----------------------------------------------------------------------
    // Factory — Stat card panel
    // -----------------------------------------------------------------------
    public static JPanel statCard(String label, String value, Color accentColor) {
        return statCard(label, new JLabel(value, SwingConstants.CENTER), accentColor);
    }

    public static JPanel statCard(String label, JLabel valLbl, Color accentColor) {
        JPanel card = new JPanel(new BorderLayout(0, 6)) {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(BG_CARD2);
                g2.fill(new RoundRectangle2D.Double(0, 0, getWidth(), getHeight(), 16, 16));
                g2.setColor(accentColor);
                g2.setStroke(new BasicStroke(2));
                g2.draw(new RoundRectangle2D.Double(1, 1, getWidth() - 2, getHeight() - 2, 16, 16));
                g2.dispose();
            }
        };
        card.setOpaque(false);
        card.setBorder(BorderFactory.createEmptyBorder(18, 22, 18, 22));

        valLbl.setFont(new Font("Segoe UI", Font.BOLD, 26));
        valLbl.setForeground(accentColor);
        valLbl.setHorizontalAlignment(SwingConstants.CENTER);

        JLabel lbl = new JLabel(label, SwingConstants.CENTER);
        lbl.setFont(FONT_SMALL);
        lbl.setForeground(TEXT_SECONDARY);

        card.add(valLbl, BorderLayout.CENTER);
        card.add(lbl, BorderLayout.SOUTH);
        return card;
    }

    // -----------------------------------------------------------------------
    // Inner class — Rounded JButton
    // -----------------------------------------------------------------------
    public static class RoundedButton extends JButton {
        private final Color normalBg, hoverBg, fg;
        private boolean hovered = false;

        public RoundedButton(String text, Color normalBg, Color hoverBg, Color fg) {
            super(text);
            this.normalBg = normalBg;
            this.hoverBg = hoverBg;
            this.fg = fg;
            setContentAreaFilled(false);
            setFocusPainted(false);
            setBorderPainted(false);
            setOpaque(false);
            setFont(FONT_BUTTON);
            setForeground(fg);
            setPreferredSize(new Dimension(120, BTN_HEIGHT));
            setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
            addMouseListener(new java.awt.event.MouseAdapter() {
                @Override
                public void mouseEntered(java.awt.event.MouseEvent e) {
                    hovered = true;
                    repaint();
                }

                @Override
                public void mouseExited(java.awt.event.MouseEvent e) {
                    hovered = false;
                    repaint();
                }
            });
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);

            Color bg = hovered ? hoverBg : normalBg;
            if (getModel().isPressed()) {
                bg = bg.darker();
            }
            g2.setColor(bg);
            g2.fill(new RoundRectangle2D.Double(0, 0, getWidth(), getHeight(), RADIUS, RADIUS));

            // Draw focus border if focused
            if (isFocusOwner()) {
                g2.setColor(ACCENT_LIGHT);
                g2.setStroke(new BasicStroke(1.5f));
                g2.draw(new RoundRectangle2D.Double(1, 1, getWidth() - 2, getHeight() - 2, RADIUS, RADIUS));
            }

            // Draw text manually to prevent L&F / OS theme overrides
            String txt = getText();
            if (txt != null && !txt.isEmpty()) {
                g2.setColor(fg);
                g2.setFont(getFont());
                FontMetrics fm = g2.getFontMetrics();
                Rectangle2D r = fm.getStringBounds(txt, g2);
                int x = (getWidth() - (int) r.getWidth()) / 2;
                int y = (getHeight() - (int) r.getHeight()) / 2 + fm.getAscent();
                g2.drawString(txt, x, y);
            }

            g2.dispose();
        }
    }

    // -----------------------------------------------------------------------
    // Inner class — Rounded Border
    // -----------------------------------------------------------------------
    public static class RoundedBorder extends AbstractBorder {
        private final int radius;
        private final Color color;

        public RoundedBorder(int radius, Color color) {
            this.radius = radius;
            this.color = color;
        }

        @Override
        public void paintBorder(Component c, Graphics g, int x, int y, int w, int h) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setColor(color);
            g2.setStroke(new BasicStroke(1.5f));
            g2.draw(new RoundRectangle2D.Double(x + 1, y + 1, w - 2, h - 2, radius, radius));
            g2.dispose();
        }

        @Override
        public Insets getBorderInsets(Component c) {
            return new Insets(6, 10, 6, 10);
        }

        @Override
        public Insets getBorderInsets(Component c, Insets insets) {
            insets.set(6, 10, 6, 10);
            return insets;
        }
    }

    // -----------------------------------------------------------------------
    // Utility — Dark-styled JOptionPane helpers
    // -----------------------------------------------------------------------
    public static void showError(Component parent, String message, String title) {
        JOptionPane.showMessageDialog(parent, styledMsg(message), title,
                JOptionPane.ERROR_MESSAGE);
    }

    public static void showInfo(Component parent, String message, String title) {
        JOptionPane.showMessageDialog(parent, styledMsg(message), title,
                JOptionPane.INFORMATION_MESSAGE);
    }

    public static boolean showConfirm(Component parent, String message, String title) {
        return JOptionPane.showConfirmDialog(parent, styledMsg(message), title,
                JOptionPane.YES_NO_OPTION, JOptionPane.QUESTION_MESSAGE) == JOptionPane.YES_OPTION;
    }

    private static JLabel styledMsg(String msg) {
        JLabel l = new JLabel("<html><body style='width:300px'>" + msg + "</body></html>");
        l.setFont(FONT_BODY);
        l.setForeground(TEXT_PRIMARY);
        return l;
    }
}
