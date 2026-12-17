
import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.LinkedHashMap;
import java.util.Locale;
import java.util.Map;

/*
 * Base class of PatientFrame, DoctorFrame and AdminFrame.
 * It creates the common sidebar, header and page layout.
 */
public abstract class BaseFrame extends JFrame {

    protected final DataStore store;

    private final CardLayout cards = new CardLayout();
    private final JPanel content = new JPanel(cards);
    private final JPanel navPanel = new JPanel();

    private final Map<String, JButton> navButtons = new LinkedHashMap<>();
    private final Map<String, String> subtitles = new LinkedHashMap<>();

    private final JLabel pageTitle = new JLabel();
    private final JLabel pageSubtitle = UI.mutedLabel("");
    private final JLabel userNameLabel = new JLabel();


    // Constructor
    public BaseFrame(String title, DataStore store, String userName, String role) {

        this.store = store;

        UI.setupWindow(this);

        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setLayout(new BorderLayout());

        add(buildSidebar(userName, role), BorderLayout.WEST);
        add(buildMain(), BorderLayout.CENTER);

        setSize(1240, 760);
        setMinimumSize(new Dimension(1050, 640));
        setLocationRelativeTo(null);
    }


    // Child classes will refresh their data using this method
    protected abstract void refreshAll();


    // Add a new page and its navigation button
    protected void addPage(String name, String subtitle, JComponent page) {

        JPanel holder = new JPanel(new BorderLayout());

        holder.setBackground(UI.PAGE);
        holder.setBorder(new EmptyBorder(20, 24, 24, 24));

        holder.add(page, BorderLayout.CENTER);

        content.add(holder, name);

        subtitles.put(name, subtitle);

        JButton b = navButton(name);

        b.addActionListener(e -> showPage(name));

        navButtons.put(name, b);

        navPanel.add(b);
        navPanel.add(Box.createVerticalStrut(4));
    }


    // Show a selected page
    protected void showPage(String name) {

        for (Map.Entry<String, JButton> e : navButtons.entrySet()) {

            if (e.getKey().equals(name)) {
                setSelected(e.getValue(), true);
            } else {
                setSelected(e.getValue(), false);
            }
        }

        pageTitle.setText(name);
        pageSubtitle.setText(subtitles.get(name));

        cards.show(content, name);

        refreshAll();
    }


    // Update user name
    protected void setUserName(String name) {

        userNameLabel.setText(name);
    }


    // Logout method
    protected void logout() {

        if (UI.confirm(this, "Are you sure you want to log out?")) {

            dispose();

            new LoginFrame(store);
        }
    }


    // Create the left sidebar
    private JPanel buildSidebar(String userName, String role) {

        JPanel side = new JPanel(new BorderLayout());

        side.setBackground(UI.NAVY);
        side.setPreferredSize(new Dimension(230, 0));
        side.setBorder(new EmptyBorder(20, 14, 18, 14));


        // Brand section
        JPanel brand = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));

        brand.setOpaque(false);

        brand.add(UI.logo(38));

        JLabel name = new JLabel(UI.APP_NAME);

        name.setFont(new Font(UI.FONT_NAME, Font.BOLD, 20));
        name.setForeground(Color.WHITE);

        brand.add(name);


        // User information section
        JPanel user = new JPanel(new GridLayout(2, 1));

        user.setBackground(UI.NAVY_LIGHT);
        user.setBorder(new EmptyBorder(10, 12, 10, 12));

        userNameLabel.setText(userName);
        userNameLabel.setFont(UI.FONT_BOLD);
        userNameLabel.setForeground(Color.WHITE);

        JLabel roleLabel = new JLabel(role);

        roleLabel.setFont(UI.FONT_SMALL);
        roleLabel.setForeground(new Color(0x5E, 0xEA, 0xD4));

        user.add(userNameLabel);
        user.add(roleLabel);


        // Top section of sidebar
        JPanel top = new JPanel();

        top.setOpaque(false);
        top.setLayout(new BoxLayout(top, BoxLayout.Y_AXIS));

        brand.setAlignmentX(LEFT_ALIGNMENT);
        user.setAlignmentX(LEFT_ALIGNMENT);

        user.setMaximumSize(new Dimension(Integer.MAX_VALUE, 56));

        top.add(brand);
        top.add(Box.createVerticalStrut(22));

        top.add(user);
        top.add(Box.createVerticalStrut(22));


        // Menu heading
        JLabel menu = new JLabel("MENU");

        menu.setFont(new Font(UI.FONT_NAME, Font.BOLD, 11));
        menu.setForeground(UI.GRAY);
        menu.setBorder(new EmptyBorder(0, 6, 8, 0));
        menu.setAlignmentX(LEFT_ALIGNMENT);

        top.add(menu);


        // Navigation buttons panel
        navPanel.setOpaque(false);
        navPanel.setLayout(new BoxLayout(navPanel, BoxLayout.Y_AXIS));
        navPanel.setAlignmentX(LEFT_ALIGNMENT);

        top.add(navPanel);


        // Logout button
        JButton logout = navButton("Logout");

        logout.setForeground(new Color(0xFC, 0xA5, 0xA5));

        logout.addActionListener(e -> logout());


        side.add(top, BorderLayout.NORTH);
        side.add(logout, BorderLayout.SOUTH);

        return side;
    }


    // Create the main content area
    private JPanel buildMain() {

        JPanel header = new JPanel(new BorderLayout());

        header.setBackground(Color.WHITE);

        header.setBorder(
                BorderFactory.createCompoundBorder(
                        BorderFactory.createMatteBorder(0, 0, 1, 0, UI.BORDER),
                        new EmptyBorder(14, 24, 14, 24)
                )
        );


        // Page title and subtitle
        pageTitle.setFont(UI.FONT_TITLE);
        pageTitle.setForeground(UI.TEXT);

        JPanel titles = new JPanel(new GridLayout(2, 1));

        titles.setOpaque(false);

        titles.add(pageTitle);
        titles.add(pageSubtitle);

        header.add(titles, BorderLayout.WEST);


        // Show current date
        String today = LocalDate.now().format(
                DateTimeFormatter.ofPattern(
                        "EEEE, d MMMM yyyy",
                        Locale.US
                )
        );

        JLabel date = UI.mutedLabel(today);

        date.setFont(UI.FONT_BODY);

        header.add(date, BorderLayout.EAST);


        // Main content panel
        content.setBackground(UI.PAGE);

        JPanel main = new JPanel(new BorderLayout());

        main.add(header, BorderLayout.NORTH);
        main.add(content, BorderLayout.CENTER);

        return main;
    }


    // Create navigation buttons
    private JButton navButton(String text) {

        JButton b = new JButton(text);

        b.setFont(UI.FONT_BODY);
        b.setForeground(new Color(0xCB, 0xD5, 0xE1));
        b.setBackground(UI.NAVY);

        b.setHorizontalAlignment(SwingConstants.LEFT);

        b.setFocusPainted(false);
        b.setBorderPainted(false);

        b.setOpaque(true);
        b.setContentAreaFilled(true);

        b.setBorder(new EmptyBorder(10, 14, 10, 14));

        b.setMaximumSize(new Dimension(Integer.MAX_VALUE, 42));
        b.setAlignmentX(LEFT_ALIGNMENT);

        b.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));


        // Change button color when mouse enters or exits
        b.addMouseListener(new MouseAdapter() {

            public void mouseEntered(MouseEvent e) {

                if (!b.getBackground().equals(UI.TEAL)) {
                    b.setBackground(UI.NAVY_LIGHT);
                }
            }


            public void mouseExited(MouseEvent e) {

                if (!b.getBackground().equals(UI.TEAL)) {
                    b.setBackground(UI.NAVY);
                }
            }
        });

        return b;
    }


    // Change the design of selected button
    private void setSelected(JButton b, boolean selected) {

        if (selected) {

            b.setBackground(UI.TEAL);
            b.setForeground(Color.WHITE);
            b.setFont(UI.FONT_BOLD);

        } else {

            b.setBackground(UI.NAVY);
            b.setForeground(new Color(0xCB, 0xD5, 0xE1));
            b.setFont(UI.FONT_BODY);
        }
    }


    // Create a page with top and center sections
    protected JPanel pageWith(JComponent top, JComponent center) {

        JPanel p = new JPanel(new BorderLayout(0, 14));

        p.setOpaque(false);

        if (top != null) {
            p.add(top, BorderLayout.NORTH);
        }

        p.add(center, BorderLayout.CENTER);

        return p;
    }


    // Create a row of statistic cards
    protected JPanel statRow(JPanel... cardsInRow) {

        JPanel row = new JPanel(
                new GridLayout(1, cardsInRow.length, 16, 0)
        );

        row.setOpaque(false);

        for (JPanel c : cardsInRow) {
            row.add(c);
        }

        return row;
    }

}
