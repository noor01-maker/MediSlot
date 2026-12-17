import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.JTableHeader;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.geom.Ellipse2D;
import java.awt.geom.Path2D;
import java.time.LocalDate;
import java.time.LocalTime;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.util.*;
import java.util.List;

public class UI {

    // App name
    public static final String APP_NAME = "MediSlot";
    public static final String TAGLINE  = "Book your doctor, skip the wait.";

    // Colours
    public static final Color NAVY       = new Color(0x0F, 0x2A, 0x3F); // sidebar
    public static final Color NAVY_LIGHT = new Color(0x1B, 0x3D, 0x57); // sidebar hover
    public static final Color TEAL       = new Color(0x0E, 0x9F, 0x9A); // main accent
    public static final Color TEAL_DARK  = new Color(0x0A, 0x7C, 0x78);
    public static final Color TEAL_SOFT  = new Color(0xE0, 0xF5, 0xF4);
    public static final Color PAGE       = new Color(0xF3, 0xF6, 0xFA); // page background
    public static final Color WHITE      = Color.WHITE;
    public static final Color TEXT       = new Color(0x1E, 0x29, 0x3B);
    public static final Color MUTED      = new Color(0x64, 0x74, 0x8B);
    public static final Color BORDER     = new Color(0xE2, 0xE8, 0xF0);
    public static final Color ROW_ALT    = new Color(0xF8, 0xFA, 0xFC);
    public static final Color SELECT     = new Color(0xCC, 0xF0, 0xEE);

    public static final Color BLUE   = new Color(0x3B, 0x82, 0xF6);
    public static final Color GREEN  = new Color(0x16, 0xA3, 0x4A);
    public static final Color ORANGE = new Color(0xF5, 0x9E, 0x0B);
    public static final Color RED    = new Color(0xDC, 0x26, 0x26);
    public static final Color GRAY   = new Color(0x94, 0xA3, 0xB8);

    // Fonts
    public static final String FONT_NAME = "Segoe UI";
    public static final Font FONT_BODY   = new Font(FONT_NAME, Font.PLAIN, 14);
    public static final Font FONT_BOLD   = new Font(FONT_NAME, Font.BOLD, 14);
    public static final Font FONT_SMALL  = new Font(FONT_NAME, Font.PLAIN, 12);
    public static final Font FONT_TITLE  = new Font(FONT_NAME, Font.BOLD, 24);
    public static final Font FONT_HEADER = new Font(FONT_NAME, Font.BOLD, 16);

    public static void applyLookAndFeel() {
        try {
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
        } catch (Exception ignored) {
        }
        UIManager.put("OptionPane.messageFont", FONT_BODY);
        UIManager.put("OptionPane.buttonFont", FONT_BODY);
    }


    //  Buttons

    /** A flat button with rounded corners and a hover effect. */
    public static class RoundButton extends JButton {
        private Color base;
        private boolean hover = false;

        public RoundButton(String text, Color base, Color textColor) {
            super(text);
            this.base = base;
            setForeground(textColor);
            setFont(FONT_BOLD);
            setFocusPainted(false);
            setContentAreaFilled(false);
            setBorderPainted(false);
            setOpaque(false);
            setBorder(new EmptyBorder(9, 18, 9, 18));
            setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
            addMouseListener(new MouseAdapter() {
                public void mouseEntered(MouseEvent e) { hover = true; repaint(); }
                public void mouseExited(MouseEvent e) { hover = false; repaint(); }
            });
        }

        public void setBaseColor(Color c) { base = c; repaint(); }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            Color fill = hover ? base.darker() : base;
            if (base.equals(WHITE)) fill = hover ? PAGE : WHITE;
            g2.setColor(fill);
            g2.fillRoundRect(0, 0, getWidth(), getHeight(), 12, 12);
            if (base.equals(WHITE)) {
                g2.setColor(BORDER);
                g2.drawRoundRect(0, 0, getWidth() - 1, getHeight() - 1, 12, 12);
            }
            g2.dispose();
            super.paintComponent(g);
        }
    }

    public static JButton button(String text)          { return new RoundButton(text, TEAL, WHITE); }
    public static JButton dangerButton(String text)    { return new RoundButton(text, RED, WHITE); }
    public static JButton successButton(String text)   { return new RoundButton(text, GREEN, WHITE); }
    public static JButton secondaryButton(String text) { return new RoundButton(text, WHITE, TEXT); }

    /** A row of buttons, lined up on the left. */
    public static JPanel buttonRow(JComponent... items) {
        JPanel row = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        row.setOpaque(false);
        for (JComponent c : items) row.add(c);
        return row;
    }

    // =====================================================================
    //  Cards & labels
    // =====================================================================

    /** A white panel with rounded corners and a thin border. */
    public static class Card extends JPanel {
        public Card(LayoutManager layout) {
            super(layout);
            setOpaque(false);
            setBorder(new EmptyBorder(16, 18, 16, 18));
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setColor(WHITE);
            g2.fillRoundRect(0, 0, getWidth() - 1, getHeight() - 1, 18, 18);
            g2.setColor(BORDER);
            g2.drawRoundRect(0, 0, getWidth() - 1, getHeight() - 1, 18, 18);
            g2.dispose();
            super.paintComponent(g);
        }
    }

    /** Card with a small bold title on top. */
    public static JPanel card(String title, JComponent body) {
        Card card = new Card(new BorderLayout(0, 12));
        if (title != null) {
            JLabel t = new JLabel(title);
            t.setFont(FONT_HEADER);
            t.setForeground(TEXT);
            card.add(t, BorderLayout.NORTH);
        }
        card.add(body, BorderLayout.CENTER);
        return card;
    }

    /** Card that holds a table inside a scroll pane. */
    public static JPanel tableCard(String title, JTable table) {
        return card(title, scroll(table));
    }

    /** Big number card for the dashboards. */
    public static JPanel statCard(String title, JLabel value, Color color) {
        Card card = new Card(new BorderLayout(14, 0));
        JPanel dot = new JPanel() {
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(new Color(color.getRed(), color.getGreen(), color.getBlue(), 40));
                g2.fillRoundRect(0, 0, 46, 46, 14, 14);
                g2.setColor(color);
                g2.fillOval(15, 15, 16, 16);
                g2.dispose();
            }
        };
        dot.setOpaque(false);
        dot.setPreferredSize(new Dimension(46, 46));

        JLabel t = new JLabel(title);
        t.setFont(FONT_SMALL);
        t.setForeground(MUTED);
        value.setFont(new Font(FONT_NAME, Font.BOLD, 26));
        value.setForeground(TEXT);

        JPanel text = new JPanel(new GridLayout(2, 1));
        text.setOpaque(false);
        text.add(t);
        text.add(value);

        JPanel left = new JPanel(new GridBagLayout());
        left.setOpaque(false);
        left.add(dot);
        card.add(left, BorderLayout.WEST);
        card.add(text, BorderLayout.CENTER);
        return card;
    }

    public static JLabel statLabel() { return new JLabel("0"); }

    public static JLabel label(String text) {
        JLabel l = new JLabel(text);
        l.setFont(FONT_BODY);
        l.setForeground(TEXT);
        return l;
    }

    public static JLabel mutedLabel(String text) {
        JLabel l = new JLabel(text);
        l.setFont(FONT_SMALL);
        l.setForeground(MUTED);
        return l;
    }

    // =====================================================================
    //  Inputs & forms
    // =====================================================================

    public static void styleInput(JComponent field) {
        field.setFont(FONT_BODY);
        field.setForeground(TEXT);
        field.setBackground(WHITE);
        field.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(BORDER, 1, true),
                new EmptyBorder(7, 10, 7, 10)));
        if (field instanceof JTextField) ((JTextField) field).setCaretColor(TEAL);
        if (field instanceof JComboBox) field.setBorder(BorderFactory.createLineBorder(BORDER, 1, true));
    }

    /** Builds a simple 2-column form: label on the left, field on the right. */
    public static JPanel form(String[] labels, JComponent[] fields) {
        JPanel p = new JPanel(new GridBagLayout());
        p.setOpaque(false);
        GridBagConstraints c = new GridBagConstraints();
        c.insets = new Insets(6, 0, 6, 12);
        c.anchor = GridBagConstraints.WEST;
        for (int i = 0; i < labels.length; i++) {
            c.gridy = i;
            c.gridx = 0;
            c.weightx = 0;
            c.fill = GridBagConstraints.NONE;
            JLabel l = label(labels[i]);
            l.setForeground(MUTED);
            p.add(l, c);

            styleInput(fields[i]);
            fields[i].setPreferredSize(new Dimension(280, 38));
            c.gridx = 1;
            c.weightx = 1;
            c.fill = GridBagConstraints.HORIZONTAL;
            p.add(fields[i], c);
        }
        return p;
    }

    public static JSpinner dateSpinner() {
        JSpinner s = new JSpinner(new SpinnerDateModel(new Date(), null, null, Calendar.DAY_OF_MONTH));
        s.setEditor(new JSpinner.DateEditor(s, "yyyy-MM-dd"));
        styleInput(s);
        s.setPreferredSize(new Dimension(140, 36));
        return s;
    }

    public static LocalDate toLocalDate(JSpinner s) {
        return ((Date) s.getValue()).toInstant().atZone(ZoneId.systemDefault()).toLocalDate();
    }

    // =====================================================================
    //  Tables
    // =====================================================================

    /** Creates a read-only table. A column named "Status" is shown as a coloured pill. */
    public static JTable table(String... columns) {
        DefaultTableModel model = new DefaultTableModel(columns, 0) {
            public boolean isCellEditable(int r, int c) { return false; }
        };
        JTable t = new JTable(model);
        t.setFont(FONT_BODY);
        t.setRowHeight(38);
        t.setShowVerticalLines(false);
        t.setGridColor(BORDER);
        t.setIntercellSpacing(new Dimension(0, 1));
        t.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        t.setFillsViewportHeight(true);
        t.setBackground(WHITE);

        JTableHeader header = t.getTableHeader();
        header.setReorderingAllowed(false);
        header.setPreferredSize(new Dimension(0, 38));
        DefaultTableCellRenderer headRenderer = new DefaultTableCellRenderer() {
            public Component getTableCellRendererComponent(JTable table, Object value, boolean selected,
                                                           boolean focus, int row, int col) {
                super.getTableCellRendererComponent(table, value, false, false, row, col);
                setBackground(PAGE);
                setForeground(MUTED);
                setFont(new Font(FONT_NAME, Font.BOLD, 12));
                setBorder(new EmptyBorder(0, 12, 0, 12));
                return this;
            }
        };
        for (int i = 0; i < columns.length; i++) {
            t.getColumnModel().getColumn(i).setHeaderRenderer(headRenderer);
        }

        // Normal cells: striped rows
        DefaultTableCellRenderer cell = new DefaultTableCellRenderer() {
            public Component getTableCellRendererComponent(JTable table, Object value, boolean selected,
                                                           boolean focus, int row, int col) {
                super.getTableCellRendererComponent(table, value, selected, false, row, col);
                setBackground(selected ? SELECT : (row % 2 == 0 ? WHITE : ROW_ALT));
                setForeground(TEXT);
                setBorder(new EmptyBorder(0, 12, 0, 12));
                return this;
            }
        };
        t.setDefaultRenderer(Object.class, cell);

        // Status column: coloured pill
        for (int i = 0; i < columns.length; i++) {
            if (columns[i].equals("Status")) {
                t.getColumnModel().getColumn(i).setCellRenderer(new StatusRenderer());
            }
        }
        return t;
    }

    public static DefaultTableModel model(JTable t) {
        return (DefaultTableModel) t.getModel();
    }

    /** Sets the preferred width of each column, in order. */
    public static void widths(JTable t, int... w) {
        for (int i = 0; i < w.length; i++) t.getColumnModel().getColumn(i).setPreferredWidth(w[i]);
    }

    /** A table inside a scroll pane with a light border. */
    public static JScrollPane scroll(JComponent c) {
        JScrollPane s = new JScrollPane(c);
        s.setBorder(BorderFactory.createLineBorder(BORDER));
        s.getViewport().setBackground(WHITE);
        return s;
    }

    /** Colour used for each appointment / slot status. */
    public static Color statusColor(String status) {
        if (status == null) return GRAY;
        switch (status) {
            case "Pending":   return ORANGE;
            case "Confirmed": return BLUE;
            case "Completed": return GREEN;
            case "Available": return GREEN;
            case "Rejected":  return RED;
            case "Cancelled": return RED;
            case "Booked":    return RED;
            default:          return GRAY; // Expired, Passed, ...
        }
    }

    /** Draws the status text inside a small rounded pill. */
    private static class StatusRenderer extends JPanel implements javax.swing.table.TableCellRenderer {
        private String text = "";
        private Color color = GRAY;

        private static final Font PILL_FONT = new Font(FONT_NAME, Font.BOLD, 12);

        public Component getTableCellRendererComponent(JTable table, Object value, boolean selected,
                                                       boolean focus, int row, int col) {
            text = value == null ? "" : value.toString();
            color = statusColor(text);
            setBackground(selected ? SELECT : (row % 2 == 0 ? WHITE : ROW_ALT));
            return this;
        }

        protected void paintComponent(Graphics g) {
            super.paintComponent(g);
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
            FontMetrics fm = g2.getFontMetrics(PILL_FONT);
            int w = fm.stringWidth(text) + 22;
            int h = 24;
            int y = (getHeight() - h) / 2;
            g2.setColor(new Color(color.getRed(), color.getGreen(), color.getBlue(), 35));
            g2.fillRoundRect(12, y, w, h, h, h);
            g2.setColor(color.darker());
            g2.setFont(PILL_FONT);
            g2.drawString(text, 23, y + (h + fm.getAscent() - fm.getDescent()) / 2);
            g2.dispose();
        }
    }

    // =====================================================================
    //  Time slots
    // =====================================================================

    private static final DateTimeFormatter SLOT_FORMAT = DateTimeFormatter.ofPattern("hh:mm a", Locale.US);

    /** Every half hour from 07:00 AM to 10:00 PM, used in slot drop-downs. */
    public static String[] allTimeSlots() {
        List<String> list = new ArrayList<>();
        LocalTime t = LocalTime.of(7, 0);
        while (!t.isAfter(LocalTime.of(22, 0))) {
            list.add(t.format(SLOT_FORMAT));
            t = t.plusMinutes(30);
        }
        return list.toArray(new String[0]);
    }

    /** Reads "09:30 AM" style text. Returns null if the text is not a valid time. */
    public static LocalTime parseTime(String slot) {
        if (slot == null) return null;
        try {
            return LocalTime.parse(slot.trim().toUpperCase(), SLOT_FORMAT);
        } catch (Exception e) {
            try { // also accept "9:30 AM"
                return LocalTime.parse(slot.trim().toUpperCase(), DateTimeFormatter.ofPattern("h:mm a", Locale.US));
            } catch (Exception e2) {
                return null;
            }
        }
    }

    /** Turns "9:30 am" into "09:30 AM". Returns null if invalid. */
    public static String cleanSlot(String slot) {
        LocalTime t = parseTime(slot);
        return t == null ? null : t.format(SLOT_FORMAT);
    }

    /** Sorts slots by time (invalid ones go last). */
    public static void sortSlots(List<String> slots) {
        slots.sort((a, b) -> {
            LocalTime ta = parseTime(a), tb = parseTime(b);
            if (ta == null && tb == null) return a.compareTo(b);
            if (ta == null) return 1;
            if (tb == null) return -1;
            return ta.compareTo(tb);
        });
    }

    /** True if the slot on the given date is already in the past. */
    public static boolean isPast(String date, String slot) {
        try {
            LocalDate d = LocalDate.parse(date);
            if (d.isBefore(LocalDate.now())) return true;
            if (d.isAfter(LocalDate.now())) return false;
            LocalTime t = parseTime(slot);
            return t != null && t.isBefore(LocalTime.now());
        } catch (Exception e) {
            return false;
        }
    }

    // =====================================================================
    //  Dialogs
    // =====================================================================

    public static void info(Component parent, String msg) {
        JOptionPane.showMessageDialog(parent, msg, APP_NAME, JOptionPane.INFORMATION_MESSAGE);
    }

    public static void error(Component parent, String msg) {
        JOptionPane.showMessageDialog(parent, msg, APP_NAME, JOptionPane.ERROR_MESSAGE);
    }

    public static boolean confirm(Component parent, String msg) {
        return JOptionPane.showConfirmDialog(parent, msg, "Please confirm",
                JOptionPane.YES_NO_OPTION) == JOptionPane.YES_OPTION;
    }

    /**
     * Shows a "change password" dialog.
     * Returns {oldPassword, newPassword}, or null if cancelled / invalid.
     */
    public static String[] askNewPassword(Component parent) {
        JPasswordField current = new JPasswordField();
        JPasswordField next = new JPasswordField();
        JPasswordField again = new JPasswordField();
        JPanel form = form(new String[]{"Current password", "New password", "Confirm new"},
                new JComponent[]{current, next, again});
        int r = JOptionPane.showConfirmDialog(parent, form, "Change Password",
                JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);
        if (r != JOptionPane.OK_OPTION) return null;
        String oldPass = new String(current.getPassword());
        String newPass = new String(next.getPassword());
        if (newPass.length() < 4) { error(parent, "New password must have at least 4 characters."); return null; }
        if (newPass.contains("|")) { error(parent, "The '|' character is not allowed."); return null; }
        if (!newPass.equals(new String(again.getPassword()))) { error(parent, "New passwords do not match."); return null; }
        return new String[]{oldPass, newPass};
    }

    /** Runs the action every time the user types in a text field. */
    public static javax.swing.event.DocumentListener onType(Runnable action) {
        return new javax.swing.event.DocumentListener() {
            public void insertUpdate(javax.swing.event.DocumentEvent e) { action.run(); }
            public void removeUpdate(javax.swing.event.DocumentEvent e) { action.run(); }
            public void changedUpdate(javax.swing.event.DocumentEvent e) { action.run(); }
        };
    }

    /** True if any of the texts contain '|' (that character breaks our save files). */
    public static boolean hasPipe(String... values) {
        for (String v : values) if (v != null && v.contains("|")) return true;
        return false;
    }

    // =====================================================================
    //  Logo
    // =====================================================================

    /**
     * Removes the Java cup icon and the title text from a window's top bar.
     * The window gets the MediSlot logo as its icon instead.
     */
    public static void setupWindow(Window w) {
        if (w instanceof Frame) ((Frame) w).setTitle("");
        if (w instanceof Dialog) ((Dialog) w).setTitle("");
        w.setIconImage(appIcon());
    }

    /** The logo drawn on a small teal square, used as the window / taskbar icon. */
    public static Image appIcon() {
        int s = 64;
        java.awt.image.BufferedImage img = new java.awt.image.BufferedImage(s, s, java.awt.image.BufferedImage.TYPE_INT_ARGB);
        Graphics2D g2 = img.createGraphics();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2.setColor(TEAL_DARK);
        g2.fillRoundRect(0, 0, s, s, 18, 18);
        JPanel logo = logo(52);
        logo.setSize(52, 52);
        g2.translate(6, 6);
        logo.paint(g2);
        g2.dispose();
        return img;
    }

    /** MediSlot logo: a ring with a medical cross and a small leaf. */
    public static JPanel logo(int size) {
        JPanel p = new JPanel() {
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                int s = Math.min(getWidth(), getHeight());
                float stroke = Math.max(2f, s / 16f);
                int pad = (int) stroke;
                g2.setStroke(new BasicStroke(stroke));
                g2.setColor(new Color(0x5E, 0xEA, 0xD4));
                g2.draw(new Ellipse2D.Double(pad, pad, s - 2 * pad, s - 2 * pad));
                int arm = s / 3, thick = Math.max(3, s / 9);
                int cx = s / 2 - s / 14, cy = s / 2 - s / 14;
                g2.setColor(WHITE);
                g2.fillRoundRect(cx - thick / 2, cy - arm / 2, thick, arm, 3, 3);
                g2.fillRoundRect(cx - arm / 2, cy - thick / 2, arm, thick, 3, 3);
                Path2D leaf = new Path2D.Double();
                leaf.moveTo(s * 0.50, s * 0.78);
                leaf.curveTo(s * 0.58, s * 0.56, s * 0.78, s * 0.54, s * 0.84, s * 0.58);
                leaf.curveTo(s * 0.82, s * 0.76, s * 0.66, s * 0.86, s * 0.50, s * 0.78);
                g2.setColor(new Color(0x5E, 0xEA, 0xD4));
                g2.fill(leaf);
                g2.dispose();
            }
        };
        p.setOpaque(false);
        Dimension d = new Dimension(size, size);
        p.setPreferredSize(d);
        p.setMinimumSize(d);
        p.setMaximumSize(d);
        return p;
    }
}
