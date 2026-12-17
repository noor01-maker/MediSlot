import javax.swing.*;
import java.awt.*;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;

/** Admin dashboard: statistics, doctors, patients, appointments and reports. */
public class AdminFrame extends BaseFrame {
    private final Admin admin;

    // dashboard
    private final JLabel patientCount = UI.statLabel();
    private final JLabel doctorCount = UI.statLabel();
    private final JLabel apptCount = UI.statLabel();
    private final JLabel upcomingCount = UI.statLabel();
    private final BarChart statusChart = new BarChart();
    private final BarChart specialtyChart = new BarChart();

    // doctors
    private final JTable doctorTable = UI.table("ID", "Name", "Specialty", "Fee", "Slots");
    private final JTextField nameField = new JTextField();
    private final JTextField specField = new JTextField();
    private final JTextField feeField = new JTextField();
    private final JTextField slotsField = new JTextField();

    // patients
    private final JTextField patientSearch = new JTextField(18);
    private final JTable patientTable = UI.table("Name", "Username", "Phone", "Appointments");
    private List<Patient> shownPatients = new ArrayList<>();

    // appointments
    private final JTextField apptSearch = new JTextField(14);
    private final JComboBox<String> statusBox = new JComboBox<>(new String[]{
            "All", "Pending", "Confirmed", "Completed", "Cancelled", "Rejected", "Expired"});
    private final JTable apptTable = UI.table("ID", "Patient", "Doctor", "Specialty", "Date", "Time", "Status");
    private List<Appointment> shownAppointments = new ArrayList<>();

    // reports
    private final JTable deptTable = UI.table("Department", "Doctors", "Appointments", "Completed");

    public AdminFrame(DataStore store, Admin admin) {
        super("Admin", store, admin.getUsername(), "Administrator");
        this.admin = admin;
        addPage("Dashboard", "Hospital overview and statistics", dashboardPage());
        addPage("Doctors", "Add, edit or remove doctors", doctorsPage());
        addPage("Patients", "Registered patient accounts", patientsPage());
        addPage("Appointments", "Search all appointments", appointmentsPage());
        addPage("Reports", "Department summary", reportsPage());
        addPage("Settings", "Admin account", settingsPage());
        showPage("Dashboard");
        setVisible(true);
    }

    // =============================== Pages ===============================

    private JPanel dashboardPage() {
        JPanel stats = statRow(
                UI.statCard("Patients", patientCount, UI.TEAL),
                UI.statCard("Doctors", doctorCount, UI.BLUE),
                UI.statCard("Appointments", apptCount, UI.ORANGE),
                UI.statCard("Upcoming", upcomingCount, UI.GREEN));

        JPanel charts = new JPanel(new GridLayout(1, 2, 16, 0));
        charts.setOpaque(false);
        charts.add(UI.card("Appointments by status", statusChart));
        charts.add(UI.card("Most booked specialties", specialtyChart));
        return pageWith(stats, charts);
    }

    private JPanel doctorsPage() {
        doctorTable.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) fillDoctorForm();
        });
        UI.widths(doctorTable, 70, 170, 110, 90, 230);

        JPanel form = UI.form(new String[]{"Name", "Specialty", "Fee (BDT)", "Slots"},
                new JComponent[]{nameField, specField, feeField, slotsField});
        for (JTextField f : new JTextField[]{nameField, specField, feeField, slotsField}) {
            f.setPreferredSize(new Dimension(200, 38));
        }
        slotsField.setToolTipText("Comma separated, for example: 09:00 AM, 10:30 AM, 02:00 PM");

        JButton add = UI.button("Add New");
        JButton save = UI.successButton("Save");
        JButton remove = UI.dangerButton("Remove");
        JButton clear = UI.secondaryButton("Clear");
        add.addActionListener(e -> addDoctor());
        save.addActionListener(e -> saveDoctor());
        remove.addActionListener(e -> removeDoctor());
        clear.addActionListener(e -> clearDoctorForm());

        JPanel buttons = new JPanel(new GridLayout(2, 2, 8, 8));
        buttons.setOpaque(false);
        buttons.add(add);
        buttons.add(save);
        buttons.add(remove);
        buttons.add(clear);

        JPanel top = new JPanel(new BorderLayout(0, 10));
        top.setOpaque(false);
        top.add(UI.mutedLabel("<html>Select a doctor to edit, or fill the form to add one.<br>"
                + "Slots: comma separated, e.g. 09:00 AM, 02:30 PM</html>"), BorderLayout.NORTH);
        top.add(form, BorderLayout.CENTER);
        top.add(buttons, BorderLayout.SOUTH);
        JPanel body = new JPanel(new BorderLayout());
        body.setOpaque(false);
        body.add(top, BorderLayout.NORTH);
        JPanel formCard = UI.card("Doctor details", body);
        formCard.setPreferredSize(new Dimension(360, 0));

        JPanel p = new JPanel(new BorderLayout(16, 0));
        p.setOpaque(false);
        p.add(UI.tableCard("All doctors", doctorTable), BorderLayout.CENTER);
        p.add(formCard, BorderLayout.EAST);
        clearDoctorForm();
        return p;
    }

    private JPanel patientsPage() {
        UI.styleInput(patientSearch);
        patientSearch.getDocument().addDocumentListener(UI.onType(this::refreshPatients));
        JButton view = UI.secondaryButton("View Details");
        JButton remove = UI.dangerButton("Remove Patient");
        view.addActionListener(e -> viewPatient());
        remove.addActionListener(e -> removePatient());

        JPanel card = UI.tableCard("Patients", patientTable);
        card.add(UI.buttonRow(view, remove), BorderLayout.SOUTH);
        return pageWith(UI.buttonRow(UI.label("Search:"), patientSearch), card);
    }

    private JPanel appointmentsPage() {
        UI.styleInput(apptSearch);
        UI.styleInput(statusBox);
        statusBox.setPreferredSize(new Dimension(150, 36));
        apptSearch.setToolTipText("Search by ID, patient, doctor or date (yyyy-MM-dd)");
        apptSearch.getDocument().addDocumentListener(UI.onType(this::refreshAppointments));
        statusBox.addActionListener(e -> refreshAppointments());

        JButton details = UI.secondaryButton("View Details");
        details.addActionListener(e -> viewAppointment());

        JPanel card = UI.tableCard("All appointments", apptTable);
        card.add(UI.buttonRow(details), BorderLayout.SOUTH);
        apptTable.getColumnModel().getColumn(0).setMaxWidth(70);
        return pageWith(UI.buttonRow(UI.label("Search:"), apptSearch, UI.label("   Status:"), statusBox), card);
    }

    private JPanel reportsPage() {
        return pageWith(UI.mutedLabel("Each specialty is treated as a department."),
                UI.tableCard("Departments", deptTable));
    }

    private JPanel settingsPage() {
        JButton password = UI.button("Change Admin Password");
        password.addActionListener(e -> {
            String[] pw = UI.askNewPassword(this);
            if (pw == null) return;
            if (store.changeAdminPassword(admin, pw[0], pw[1])) UI.info(this, "Password changed.");
            else UI.error(this, "Current password is wrong.");
        });
        JPanel body = new JPanel(new BorderLayout(0, 16));
        body.setOpaque(false);
        body.add(UI.label("Signed in as: " + admin.getUsername()), BorderLayout.NORTH);
        body.add(UI.buttonRow(password), BorderLayout.CENTER);

        JPanel card = UI.card("Account", body);
        card.setPreferredSize(new Dimension(420, 150));
        JPanel holder = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 0));
        holder.setOpaque(false);
        holder.add(card);
        return holder;
    }

    // =============================== Refresh ===============================

    @Override
    protected void refreshAll() {
        refreshDashboard();
        refreshDoctors();
        refreshPatients();
        refreshAppointments();
        refreshReports();
    }

    private void refreshDashboard() {
        LinkedHashMap<String, Integer> byStatus = new LinkedHashMap<>();
        for (String s : new String[]{"Pending", "Confirmed", "Completed", "Cancelled", "Rejected", "Expired"}) {
            byStatus.put(s, 0);
        }
        TreeMap<String, Integer> bySpecialty = new TreeMap<>();
        int upcoming = 0;
        for (Appointment a : store.getAppointments()) {
            byStatus.put(a.getStatusText(), byStatus.get(a.getStatusText()) + 1);
            if (a.isUpcoming()) upcoming++;
            Doctor d = store.findDoctor(a.getDoctorId());
            String spec = d != null ? d.getSpecialty() : "(removed)";
            bySpecialty.put(spec, bySpecialty.getOrDefault(spec, 0) + 1);
        }
        patientCount.setText(String.valueOf(store.getPatients().size()));
        doctorCount.setText(String.valueOf(store.getDoctors().size()));
        apptCount.setText(String.valueOf(store.getAppointments().size()));
        upcomingCount.setText(String.valueOf(upcoming));

        statusChart.setData(byStatus, true);
        specialtyChart.setData(bySpecialty, false);
    }

    private void refreshDoctors() {
        UI.model(doctorTable).setRowCount(0);
        for (Doctor d : store.getDoctors()) {
            UI.model(doctorTable).addRow(new Object[]{d.getId(), "Dr. " + d.getName(), d.getSpecialty(),
                    (int) d.getFee(), String.join(", ", d.getSlots())});
        }
    }

    private void refreshPatients() {
        String q = patientSearch.getText().trim().toLowerCase();
        shownPatients = new ArrayList<>();
        UI.model(patientTable).setRowCount(0);
        for (Patient p : store.getPatients()) {
            if (!p.getName().toLowerCase().contains(q) && !p.getUsername().toLowerCase().contains(q)) continue;
            int count = 0;
            for (Appointment a : store.getAppointments()) {
                if (a.getPatientUsername().equalsIgnoreCase(p.getUsername())) count++;
            }
            shownPatients.add(p);
            UI.model(patientTable).addRow(new Object[]{p.getName(), p.getUsername(),
                    p.getPhone().isEmpty() ? "-" : p.getPhone(), count});
        }
    }

    private void refreshAppointments() {
        String q = apptSearch.getText().trim().toLowerCase();
        String status = (String) statusBox.getSelectedItem();
        shownAppointments = new ArrayList<>();
        UI.model(apptTable).setRowCount(0);
        for (Appointment a : store.getAppointments()) {
            Doctor d = store.findDoctor(a.getDoctorId());
            Patient p = store.findPatient(a.getPatientUsername());
            String patientName = p != null ? p.getName() : a.getPatientUsername();
            String doctorName = d != null ? "Dr. " + d.getName() : "(removed)";
            String text = (a.getId() + " " + patientName + " " + doctorName + " " + a.getDate()).toLowerCase();

            if (!text.contains(q)) continue;
            if (!"All".equals(status) && !a.getStatusText().equals(status)) continue;
            shownAppointments.add(a);
            UI.model(apptTable).addRow(new Object[]{a.getId(), patientName, doctorName,
                    d != null ? d.getSpecialty() : "-", a.getDate(), a.getSlot(), a.getStatusText()});
        }
    }

    private void refreshReports() {
        TreeMap<String, int[]> depts = new TreeMap<>(); // {doctors, appointments, completed}
        for (Doctor d : store.getDoctors()) {
            depts.computeIfAbsent(d.getSpecialty(), k -> new int[3])[0]++;
        }
        for (Appointment a : store.getAppointments()) {
            Doctor d = store.findDoctor(a.getDoctorId());
            if (d == null) continue;
            int[] row = depts.get(d.getSpecialty());
            row[1]++;
            if (a.isCompleted()) row[2]++;
        }
        UI.model(deptTable).setRowCount(0);
        for (Map.Entry<String, int[]> e : depts.entrySet()) {
            int[] r = e.getValue();
            UI.model(deptTable).addRow(new Object[]{e.getKey(), r[0], r[1], r[2]});
        }
    }

    // =============================== Doctor actions ===============================

    private Doctor selectedDoctor() {
        int row = doctorTable.getSelectedRow();
        return row < 0 ? null : store.findDoctor((Integer) UI.model(doctorTable).getValueAt(row, 0));
    }

    private void fillDoctorForm() {
        Doctor d = selectedDoctor();
        if (d == null) return;
        nameField.setText(d.getName());
        specField.setText(d.getSpecialty());
        feeField.setText(String.valueOf((int) d.getFee()));
        slotsField.setText(String.join(", ", d.getSlots()));
    }

    private void clearDoctorForm() {
        doctorTable.clearSelection();
        nameField.setText("");
        specField.setText("");
        feeField.setText("");
        slotsField.setText("09:00 AM, 10:00 AM, 11:00 AM");
    }

    /** Checks the form. Returns the slot list, or null if something is wrong. */
    private List<String> readDoctorForm() {
        String name = nameField.getText().trim();
        String spec = specField.getText().trim();
        if (name.isEmpty() || spec.isEmpty()) { UI.error(this, "Name and specialty are required."); return null; }
        if (UI.hasPipe(name, spec)) { UI.error(this, "The '|' character is not allowed."); return null; }
        try {
            if (Double.parseDouble(feeField.getText().trim()) < 0) throw new NumberFormatException();
        } catch (NumberFormatException e) {
            UI.error(this, "Fee must be a positive number.");
            return null;
        }
        List<String> slots = new ArrayList<>();
        for (String s : slotsField.getText().split(",")) {
            if (s.trim().isEmpty()) continue;
            String clean = UI.cleanSlot(s);
            if (clean == null) {
                UI.error(this, "\"" + s.trim() + "\" is not a valid time.\nUse a format like 09:30 AM.");
                return null;
            }
            if (!slots.contains(clean)) slots.add(clean);
        }
        if (slots.isEmpty()) { UI.error(this, "Add at least one time slot."); return null; }
        return slots;
    }

    private void addDoctor() {
        List<String> slots = readDoctorForm();
        if (slots == null) return;
        Doctor d = store.addDoctor(nameField.getText().trim(), specField.getText().trim(),
                Double.parseDouble(feeField.getText().trim()), slots);
        clearDoctorForm();
        refreshAll();
        UI.info(this, "Doctor added!\n\nDoctor ID (login): " + d.getId()
                + "\nFirst password: " + DataStore.DEFAULT_DOCTOR_PASSWORD
                + "\n\nThe doctor can change the password from My Profile.");
    }

    private void saveDoctor() {
        Doctor d = selectedDoctor();
        if (d == null) { UI.error(this, "Select a doctor in the table first."); return; }
        List<String> slots = readDoctorForm();
        if (slots == null) return;
        boolean ok = store.updateDoctor(d.getId(), nameField.getText().trim(), specField.getText().trim(),
                Double.parseDouble(feeField.getText().trim()), slots);
        if (!ok) { UI.error(this, "Can't save: a removed slot still has an upcoming appointment."); return; }
        refreshAll();
        UI.info(this, "Doctor updated.");
    }

    private void removeDoctor() {
        Doctor d = selectedDoctor();
        if (d == null) { UI.error(this, "Select a doctor in the table first."); return; }
        if (!UI.confirm(this, "Remove Dr. " + d.getName() + "?\nTheir open appointments will be cancelled.")) return;
        store.removeDoctor(d.getId());
        clearDoctorForm();
        refreshAll();
    }

    // =============================== Patient / appointment actions ===============================

    private void viewPatient() {
        int row = patientTable.getSelectedRow();
        if (row < 0) { UI.error(this, "Select a patient first."); return; }
        Patient p = shownPatients.get(row);
        UI.info(this, "Name: " + p.getName() + "\nUsername: " + p.getUsername()
                + "\nPhone: " + (p.getPhone().isEmpty() ? "-" : p.getPhone()));
    }

    private void removePatient() {
        int row = patientTable.getSelectedRow();
        if (row < 0) { UI.error(this, "Select a patient first."); return; }
        Patient p = shownPatients.get(row);
        if (!UI.confirm(this, "Remove " + p.getName() + "?\nTheir open appointments will be cancelled.")) return;
        store.removePatient(p.getUsername());
        refreshAll();
    }

    private void viewAppointment() {
        int row = apptTable.getSelectedRow();
        if (row < 0) { UI.error(this, "Select an appointment first."); return; }
        Appointment a = shownAppointments.get(row);
        Doctor d = store.findDoctor(a.getDoctorId());
        Patient p = store.findPatient(a.getPatientUsername());
        UI.info(this, "Appointment ID: " + a.getId() + "\nStatus: " + a.getStatusText()
                + "\nDate: " + a.getDate() + "   Time: " + a.getSlot()
                + "\n\nPatient: " + (p != null ? p.getName() : a.getPatientUsername())
                + "\nPhone: " + (p != null && !p.getPhone().isEmpty() ? p.getPhone() : "-")
                + "\n\nDoctor: " + (d != null ? "Dr. " + d.getName() : "(removed)")
                + "\nSpecialty: " + (d != null ? d.getSpecialty() : "-")
                + "\nFee: " + (d != null ? (int) d.getFee() + " BDT" : "-"));
    }

    // =============================== Simple bar chart ===============================

    /** Horizontal bar chart drawn with plain Java 2D. */
    private static class BarChart extends JPanel {
        private Map<String, Integer> data = new LinkedHashMap<>();
        private boolean statusColors;

        BarChart() {
            setOpaque(false);
            setPreferredSize(new Dimension(300, 220));
        }

        void setData(Map<String, Integer> newData, boolean useStatusColors) {
            // biggest first for specialties, fixed order for statuses
            List<Map.Entry<String, Integer>> list = new ArrayList<>(newData.entrySet());
            if (!useStatusColors) list.sort((a, b) -> b.getValue() - a.getValue());
            data = new LinkedHashMap<>();
            for (int i = 0; i < list.size() && i < 7; i++) data.put(list.get(i).getKey(), list.get(i).getValue());
            statusColors = useStatusColors;
            repaint();
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
            g2.setFont(UI.FONT_SMALL);

            int max = 0;
            for (int v : data.values()) max = Math.max(max, v);
            if (max == 0) {
                g2.setColor(UI.MUTED);
                g2.drawString("No appointments yet.", 4, 20);
                g2.dispose();
                return;
            }

            int labelW = 110, valueW = 40, barH = 20, gap = 12, y = 4;
            int maxBar = getWidth() - labelW - valueW;
            for (Map.Entry<String, Integer> e : data.entrySet()) {
                String label = e.getKey().length() > 15 ? e.getKey().substring(0, 14) + "…" : e.getKey();
                int w = (int) (maxBar * (e.getValue() / (double) max));

                g2.setColor(UI.TEXT);
                g2.drawString(label, 0, y + 15);
                g2.setColor(UI.ROW_ALT);
                g2.fillRoundRect(labelW, y, maxBar, barH, 10, 10);
                g2.setColor(statusColors ? UI.statusColor(e.getKey()) : UI.TEAL);
                if (w > 0) g2.fillRoundRect(labelW, y, Math.max(w, 10), barH, 10, 10);
                g2.setColor(UI.TEXT);
                g2.drawString(String.valueOf(e.getValue()), labelW + maxBar + 8, y + 15);
                y += barH + gap;
            }
            g2.dispose();
        }
    }
}
