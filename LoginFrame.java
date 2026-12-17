import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;

/**
 * Login screen. Left side shows the brand, right side shows
 * the sign-in form or the "create patient account" form.
 */
public class LoginFrame extends JFrame {
    private final DataStore store;

    private final CardLayout formCards = new CardLayout();
    private final JPanel formArea = new JPanel(formCards);

    // sign-in form
    private String role = "Patient";
    private final UI.RoundButton[] roleTabs = new UI.RoundButton[3];
    private final JTextField userField = new JTextField();
    private final JPasswordField passField = new JPasswordField();
    private final JLabel userLabel = UI.label("Username");
    private final JPanel registerLink = new JPanel(new FlowLayout(FlowLayout.CENTER, 4, 0));

    // register form
    private final JTextField regName = new JTextField();
    private final JTextField regUser = new JTextField();
    private final JTextField regPhone = new JTextField();
    private final JPasswordField regPass = new JPasswordField();
    private final JPasswordField regPass2 = new JPasswordField();

    public LoginFrame(DataStore store) {
        this.store = store;
        UI.setupWindow(this);
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setLayout(new GridLayout(1, 2));
        add(brandPanel());

        formArea.setBackground(Color.WHITE);
        formArea.add(centered(signInForm()), "login");
        formArea.add(centered(registerForm()), "register");
        add(formArea);

        selectRole("Patient");
        setSize(1000, 640);
        setMinimumSize(new Dimension(900, 600));
        setLocationRelativeTo(null);
        setVisible(true);
    }

    // ---------------- Left: brand ----------------

    private JPanel brandPanel() {
        JPanel p = new JPanel(new GridBagLayout()) {
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g;
                g2.setPaint(new GradientPaint(0, 0, UI.NAVY, getWidth(), getHeight(), UI.TEAL_DARK));
                g2.fillRect(0, 0, getWidth(), getHeight());
            }
        };
        JPanel box = new JPanel();
        box.setOpaque(false);
        box.setLayout(new BoxLayout(box, BoxLayout.Y_AXIS));

        JPanel logo = UI.logo(90);
        logo.setAlignmentX(LEFT_ALIGNMENT);
        box.add(logo);
        box.add(Box.createVerticalStrut(18));
        box.add(whiteText(UI.APP_NAME, 38, Font.BOLD));
        box.add(whiteText(UI.TAGLINE, 16, Font.PLAIN));
        box.add(Box.createVerticalStrut(34));
        box.add(whiteText("•   Book doctor appointments in seconds", 14, Font.PLAIN));
        box.add(Box.createVerticalStrut(10));
        box.add(whiteText("•   Doctors manage their own schedule", 14, Font.PLAIN));
        box.add(Box.createVerticalStrut(10));
        box.add(whiteText("•   Admin sees reports and statistics", 14, Font.PLAIN));
        p.add(box);
        return p;
    }

    private JLabel whiteText(String text, int size, int style) {
        JLabel l = new JLabel(text);
        l.setFont(new Font(UI.FONT_NAME, style, size));
        l.setForeground(Color.WHITE);
        l.setAlignmentX(LEFT_ALIGNMENT);
        return l;
    }

    // ---------------- Right: sign in ----------------

    private JPanel signInForm() {
        JPanel f = column();
        f.add(title("Welcome back"));
        f.add(UI.mutedLabel("Choose your role and sign in to continue."));
        f.add(Box.createVerticalStrut(22));

        // role tabs
        JPanel tabs = new JPanel(new GridLayout(1, 3, 8, 0));
        tabs.setOpaque(false);
        String[] roles = {"Patient", "Doctor", "Admin"};
        for (int i = 0; i < roles.length; i++) {
            final String r = roles[i];
            roleTabs[i] = new UI.RoundButton(r, Color.WHITE, UI.TEXT);
            roleTabs[i].addActionListener(e -> selectRole(r));
            tabs.add(roleTabs[i]);
        }
        f.add(full(tabs, 40));
        f.add(Box.createVerticalStrut(20));

        f.add(userLabel);
        f.add(Box.createVerticalStrut(6));
        UI.styleInput(userField);
        f.add(full(userField, 42));
        f.add(Box.createVerticalStrut(14));

        f.add(UI.label("Password"));
        f.add(Box.createVerticalStrut(6));
        UI.styleInput(passField);
        f.add(full(passField, 42));
        f.add(Box.createVerticalStrut(24));

        JButton signIn = UI.button("Sign In");
        signIn.addActionListener(e -> doLogin());
        passField.addActionListener(e -> doLogin());
        userField.addActionListener(e -> passField.requestFocus());
        f.add(full(signIn, 44));
        f.add(Box.createVerticalStrut(16));

        registerLink.setOpaque(false);
        registerLink.add(UI.mutedLabel("New patient?"));
        JButton create = linkButton("Create an account");
        create.addActionListener(e -> {
            clearRegisterForm();
            formCards.show(formArea, "register");
        });
        registerLink.add(create);
        f.add(full(registerLink, 26));
        return f;
    }

    private void selectRole(String r) {
        role = r;
        String[] roles = {"Patient", "Doctor", "Admin"};
        for (int i = 0; i < roles.length; i++) {
            boolean on = roles[i].equals(r);
            roleTabs[i].setBaseColor(on ? UI.TEAL : Color.WHITE);
            roleTabs[i].setForeground(on ? Color.WHITE : UI.TEXT);
        }
        if (r.equals("Patient")) userLabel.setText("Username");
        else if (r.equals("Doctor")) userLabel.setText("Doctor ID");
        else userLabel.setText("Admin username");
        registerLink.setVisible(r.equals("Patient"));
        userField.requestFocus();
    }

    private void doLogin() {
        String user = userField.getText().trim();
        String pass = new String(passField.getPassword());
        if (user.isEmpty() || pass.isEmpty()) {
            UI.error(this, "Please enter your username and password.");
            return;
        }
        if (role.equals("Patient")) {
            Patient p = store.loginPatient(user, pass);
            if (p == null) { UI.error(this, "Wrong patient username or password."); return; }
            dispose();
            new PatientFrame(store, p);
        } else if (role.equals("Doctor")) {
            Doctor d = store.loginDoctor(user, pass);
            if (d == null) { UI.error(this, "Wrong Doctor ID or password."); return; }
            dispose();
            new DoctorFrame(store, d);
        } else {
            Admin a = store.loginAdmin(user, pass);
            if (a == null) { UI.error(this, "Wrong admin username or password."); return; }
            dispose();
            new AdminFrame(store, a);
        }
    }

    // ---------------- Right: register ----------------

    private JPanel registerForm() {
        JPanel f = column();
        f.add(title("Create account"));
        f.add(UI.mutedLabel("Register as a new patient."));
        f.add(Box.createVerticalStrut(18));

        JPanel form = UI.form(
                new String[]{"Full name", "Username", "Phone", "Password", "Confirm"},
                new JComponent[]{regName, regUser, regPhone, regPass, regPass2});
        form.setAlignmentX(LEFT_ALIGNMENT);
        f.add(form);
        f.add(Box.createVerticalStrut(18));

        JButton create = UI.button("Create Account");
        create.addActionListener(e -> doRegister());
        f.add(full(create, 44));
        f.add(Box.createVerticalStrut(12));

        JButton back = linkButton("← Back to sign in");
        back.setAlignmentX(LEFT_ALIGNMENT);
        back.addActionListener(e -> formCards.show(formArea, "login"));
        f.add(back);
        return f;
    }

    private void doRegister() {
        String name = regName.getText().trim();
        String user = regUser.getText().trim();
        String phone = regPhone.getText().trim();
        String pass = new String(regPass.getPassword());

        if (name.isEmpty() || user.isEmpty()) { UI.error(this, "Name and username are required."); return; }
        if (!user.matches("[A-Za-z][A-Za-z0-9_]{2,19}")) {
            UI.error(this, "Username must start with a letter and have 3-20 letters, numbers or _.");
            return;
        }
        if (!phone.isEmpty() && !phone.matches("\\+?[0-9]{6,15}")) {
            UI.error(this, "Phone number should contain digits only (6-15 digits).");
            return;
        }
        if (pass.length() < 4) { UI.error(this, "Password must have at least 4 characters."); return; }
        if (!pass.equals(new String(regPass2.getPassword()))) { UI.error(this, "Passwords do not match."); return; }
        if (UI.hasPipe(name, pass)) { UI.error(this, "The '|' character is not allowed."); return; }
        if (!store.registerPatient(new Patient(user, pass, name, phone))) {
            UI.error(this, "That username is already taken.");
            return;
        }
        UI.info(this, "Account created! You can sign in now.");
        formCards.show(formArea, "login");
        selectRole("Patient");
        userField.setText(user);
        passField.setText("");
        passField.requestFocus();
    }

    private void clearRegisterForm() {
        for (JTextField t : new JTextField[]{regName, regUser, regPhone, regPass, regPass2}) t.setText("");
    }

    // ---------------- small helpers ----------------

    private JPanel column() {
        JPanel p = new JPanel();
        p.setOpaque(false);
        p.setLayout(new BoxLayout(p, BoxLayout.Y_AXIS));
        p.setPreferredSize(new Dimension(380, 480));
        return p;
    }

    private JPanel centered(JPanel inner) {
        JPanel p = new JPanel(new GridBagLayout());
        p.setBackground(Color.WHITE);
        p.setBorder(new EmptyBorder(20, 40, 20, 40));
        p.add(inner);
        return p;
    }

    private JLabel title(String text) {
        JLabel l = new JLabel(text);
        l.setFont(new Font(UI.FONT_NAME, Font.BOLD, 28));
        l.setForeground(UI.TEXT);
        l.setAlignmentX(LEFT_ALIGNMENT);
        return l;
    }

    /** Makes a component stretch to full width with a fixed height. */
    private JComponent full(JComponent c, int height) {
        c.setAlignmentX(LEFT_ALIGNMENT);
        c.setMaximumSize(new Dimension(Integer.MAX_VALUE, height));
        c.setPreferredSize(new Dimension(380, height));
        return c;
    }

    private JButton linkButton(String text) {
        JButton b = new JButton(text);
        b.setFont(UI.FONT_BOLD);
        b.setForeground(UI.TEAL);
        b.setContentAreaFilled(false);
        b.setBorderPainted(false);
        b.setFocusPainted(false);
        b.setBorder(new EmptyBorder(0, 0, 0, 8));
        b.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        return b;
    }
}
