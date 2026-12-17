import javax.swing.*;
import java.awt.*;
import java.util.ArrayList;
import java.util.List;
import java.util.TreeSet;

/** Patient dashboard: overview, booking, my appointments and profile. */
public class PatientFrame extends BaseFrame {
    private final Patient patient;

    // dashboard
    private final JLabel totalValue = UI.statLabel();
    private final JLabel upcomingValue = UI.statLabel();
    private final JLabel completedValue = UI.statLabel();
    private final JLabel cancelledValue = UI.statLabel();
    private final JTable nextTable = UI.table("Doctor", "Specialty", "Date", "Time", "Status");

    // booking
    private final JTextField searchField = new JTextField(14);
    private final JComboBox<String> specialtyBox = new JComboBox<>();
    private final JTable doctorTable = UI.table("Doctor", "Specialty", "Fee (BDT)", "Daily slots");
    private final JTable slotTable = UI.table("Time", "Status");
    private final JSpinner dateSpinner = UI.dateSpinner();
    private final JLabel selectedDoctorLabel = UI.mutedLabel("Select a doctor from the list.");
    private List<Doctor> shownDoctors = new ArrayList<>();
    private boolean loadingCombo = false;

    // my appointments
    private final JTable upcomingTable = UI.table("ID", "Doctor", "Specialty", "Date", "Time", "Status");
    private final JTable historyTable = UI.table("ID", "Doctor", "Specialty", "Date", "Time", "Status");
    private List<Appointment> upcomingList = new ArrayList<>();
    private List<Appointment> historyList = new ArrayList<>();

    // profile
    private final JTextField nameField = new JTextField();
    private final JTextField userField = new JTextField();
    private final JTextField phoneField = new JTextField();

    public PatientFrame(DataStore store, Patient patient) {
        super("Patient", store, patient.getName(), "Patient");
        this.patient = patient;
        addPage("Dashboard", "Your appointments at a glance", dashboardPage());
        addPage("Book Appointment", "Find a doctor and pick a free time slot", bookPage());
        addPage("My Appointments", "See, cancel or print your appointments", appointmentsPage());
        addPage("My Profile", "Update your details and password", profilePage());
        showPage("Dashboard");
        setVisible(true);
    }

    // =============================== Pages ===============================

    private JPanel dashboardPage() {
        JPanel stats = statRow(
                UI.statCard("Total appointments", totalValue, UI.TEAL),
                UI.statCard("Upcoming", upcomingValue, UI.BLUE),
                UI.statCard("Completed", completedValue, UI.GREEN),
                UI.statCard("Cancelled / Rejected", cancelledValue, UI.RED));

        JButton bookNow = UI.button("+  Book New Appointment");
        bookNow.addActionListener(e -> showPage("Book Appointment"));

        JPanel top = new JPanel(new BorderLayout(0, 16));
        top.setOpaque(false);
        top.add(stats, BorderLayout.CENTER);
        top.add(UI.buttonRow(bookNow), BorderLayout.SOUTH);
        return pageWith(top, UI.tableCard("Your upcoming appointments", nextTable));
    }

    private JPanel bookPage() {
        // filters
        UI.styleInput(searchField);
        UI.styleInput(specialtyBox);
        specialtyBox.setPreferredSize(new Dimension(180, 36));
        searchField.getDocument().addDocumentListener(UI.onType(this::showDoctors));
        specialtyBox.addActionListener(e -> { if (!loadingCombo) showDoctors(); });
        searchField.setPreferredSize(new Dimension(170, 36));
        JPanel filters = UI.buttonRow(UI.label("Search:"), searchField,
                UI.label("  Specialty:"), specialtyBox);

        doctorTable.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) refreshSlots();
        });
        UI.widths(doctorTable, 170, 110, 95, 230);
        JPanel doctorsBody = new JPanel(new BorderLayout(0, 12));
        doctorsBody.setOpaque(false);
        doctorsBody.add(filters, BorderLayout.NORTH);
        doctorsBody.add(UI.scroll(doctorTable), BorderLayout.CENTER);
        JPanel doctorsCard = UI.card("1.  Choose a doctor", doctorsBody);

        // date + slots
        dateSpinner.addChangeListener(e -> refreshSlots());
        JButton book = UI.button("Book Selected Slot");
        book.addActionListener(e -> book());

        JPanel slotTop = new JPanel(new BorderLayout(0, 8));
        slotTop.setOpaque(false);
        slotTop.add(selectedDoctorLabel, BorderLayout.NORTH);
        slotTop.add(UI.buttonRow(UI.label("Date:"), dateSpinner), BorderLayout.CENTER);

        JScrollPane slotScroll = UI.scroll(slotTable);
        JPanel slotBody = new JPanel(new BorderLayout(0, 10));
        slotBody.setOpaque(false);
        slotBody.add(slotTop, BorderLayout.NORTH);
        slotBody.add(slotScroll, BorderLayout.CENTER);
        slotBody.add(book, BorderLayout.SOUTH);
        JPanel slotCard = UI.card("2.  Pick date and time", slotBody);
        slotCard.setPreferredSize(new Dimension(330, 0));

        JPanel p = new JPanel(new BorderLayout(16, 0));
        p.setOpaque(false);
        p.add(doctorsCard, BorderLayout.CENTER);
        p.add(slotCard, BorderLayout.EAST);
        return p;
    }

    private JPanel appointmentsPage() {
        JButton cancel = UI.dangerButton("Cancel Appointment");
        JButton receipt = UI.secondaryButton("View / Print Receipt");
        cancel.addActionListener(e -> cancelSelected());
        receipt.addActionListener(e -> showReceipt(upcomingTable, upcomingList));

        JPanel upcoming = UI.tableCard("Upcoming (pending and confirmed)", upcomingTable);
        upcoming.add(UI.buttonRow(cancel, receipt), BorderLayout.SOUTH);

        JButton oldReceipt = UI.secondaryButton("View Receipt");
        oldReceipt.addActionListener(e -> showReceipt(historyTable, historyList));
        JPanel history = UI.tableCard("History (completed, cancelled, rejected, expired)", historyTable);
        history.add(UI.buttonRow(oldReceipt), BorderLayout.SOUTH);

        JPanel p = new JPanel(new GridLayout(2, 1, 0, 16));
        p.setOpaque(false);
        p.add(upcoming);
        p.add(history);
        return p;
    }

    private JPanel profilePage() {
        userField.setEditable(false);
        JPanel form = UI.form(new String[]{"Full name", "Username", "Phone"},
                new JComponent[]{nameField, userField, phoneField});

        JButton save = UI.button("Save Changes");
        JButton password = UI.secondaryButton("Change Password");
        save.addActionListener(e -> saveProfile());
        password.addActionListener(e -> {
            String[] pw = UI.askNewPassword(this);
            if (pw == null) return;
            if (store.changePatientPassword(patient, pw[0], pw[1])) UI.info(this, "Password changed.");
            else UI.error(this, "Current password is wrong.");
        });

        JPanel body = new JPanel(new BorderLayout(0, 16));
        body.setOpaque(false);
        body.add(form, BorderLayout.CENTER);
        body.add(UI.buttonRow(save, password), BorderLayout.SOUTH);

        JPanel holder = new JPanel(new BorderLayout());
        holder.setOpaque(false);
        JPanel card = UI.card("Personal information", body);
        card.setPreferredSize(new Dimension(520, 300));
        holder.add(card, BorderLayout.WEST);
        return pageWith(null, wrapTop(holder));
    }

    // =============================== Refresh ===============================

    @Override
    protected void refreshAll() {
        refreshSpecialties();
        showDoctors();
        refreshAppointments();
        nameField.setText(patient.getName());
        userField.setText(patient.getUsername());
        phoneField.setText(patient.getPhone());
    }

    private void refreshSpecialties() {
        loadingCombo = true;
        Object old = specialtyBox.getSelectedItem();
        TreeSet<String> specs = new TreeSet<>();
        for (Doctor d : store.getDoctors()) specs.add(d.getSpecialty());
        specialtyBox.removeAllItems();
        specialtyBox.addItem("All");
        for (String s : specs) specialtyBox.addItem(s);
        specialtyBox.setSelectedItem(old != null && specs.contains(old) ? old : "All");
        loadingCombo = false;
    }

    private void showDoctors() {
        String spec = (String) specialtyBox.getSelectedItem();
        String search = searchField.getText().trim().toLowerCase();
        shownDoctors = new ArrayList<>();
        UI.model(doctorTable).setRowCount(0);
        for (Doctor d : store.getDoctors()) {
            boolean specOk = spec == null || spec.equals("All") || d.getSpecialty().equals(spec);
            boolean nameOk = d.getName().toLowerCase().contains(search)
                    || d.getSpecialty().toLowerCase().contains(search);
            if (specOk && nameOk) {
                shownDoctors.add(d);
                UI.model(doctorTable).addRow(new Object[]{
                        "Dr. " + d.getName(), d.getSpecialty(), (int) d.getFee(), String.join(", ", d.getSlots())});
            }
        }
        refreshSlots();
    }

    private Doctor selectedDoctor() {
        int row = doctorTable.getSelectedRow();
        return row >= 0 && row < shownDoctors.size() ? shownDoctors.get(row) : null;
    }

    private void refreshSlots() {
        UI.model(slotTable).setRowCount(0);
        Doctor d = selectedDoctor();
        if (d == null) {
            selectedDoctorLabel.setText("Select a doctor from the list.");
            return;
        }
        selectedDoctorLabel.setText("Dr. " + d.getName() + "  •  Fee " + (int) d.getFee() + " BDT");
        String date = UI.toLocalDate(dateSpinner).toString();
        for (String slot : d.getSlots()) {
            String status = "Available";
            if (UI.isPast(date, slot)) status = "Passed";
            else if (store.isSlotTaken(d.getId(), date, slot)) status = "Booked";
            UI.model(slotTable).addRow(new Object[]{slot, status});
        }
    }

    private void refreshAppointments() {
        upcomingList = new ArrayList<>();
        historyList = new ArrayList<>();
        UI.model(upcomingTable).setRowCount(0);
        UI.model(historyTable).setRowCount(0);
        UI.model(nextTable).setRowCount(0);
        int total = 0, completed = 0, cancelled = 0;

        for (Appointment a : store.getAppointments()) {
            if (!a.getPatientUsername().equalsIgnoreCase(patient.getUsername())) continue;
            total++;
            Doctor d = store.findDoctor(a.getDoctorId());
            String doctorName = d != null ? "Dr. " + d.getName() : "(removed)";
            String specialty = d != null ? d.getSpecialty() : "-";
            Object[] row = {a.getId(), doctorName, specialty, a.getDate(), a.getSlot(), a.getStatusText()};

            if (a.isUpcoming()) {
                upcomingList.add(a);
                UI.model(upcomingTable).addRow(row);
                UI.model(nextTable).addRow(new Object[]{doctorName, specialty, a.getDate(), a.getSlot(), a.getStatusText()});
            } else {
                historyList.add(a);
                UI.model(historyTable).addRow(row);
                if (a.isCompleted()) completed++;
                if (a.isCancelled() || a.isRejected()) cancelled++;
            }
        }
        totalValue.setText(String.valueOf(total));
        upcomingValue.setText(String.valueOf(upcomingList.size()));
        completedValue.setText(String.valueOf(completed));
        cancelledValue.setText(String.valueOf(cancelled));
    }

    // =============================== Actions ===============================

    private void book() {
        Doctor d = selectedDoctor();
        int row = slotTable.getSelectedRow();
        if (d == null) { UI.error(this, "Please select a doctor first."); return; }
        if (row < 0) { UI.error(this, "Please select a time slot."); return; }

        String date = UI.toLocalDate(dateSpinner).toString();
        String slot = (String) slotTable.getValueAt(row, 0);
        if (!UI.confirm(this, "Book Dr. " + d.getName() + " on " + date + " at " + slot
                + "?\nFee: " + (int) d.getFee() + " BDT")) return;

        String error = store.book(patient.getUsername(), d, date, slot);
        if (error != null) {
            UI.error(this, error);
            refreshSlots();
            return;
        }
        Appointment a = store.lastAppointment();
        refreshAll();
        if (UI.confirm(this, "Appointment request sent! (ID " + a.getId() + ")\n"
                + "The doctor will confirm it soon.\n\nDo you want to see the receipt?")) {
            AppointmentReceipt.showReceipt(this, a, patient, d);
        }
    }

    private void cancelSelected() {
        int row = upcomingTable.getSelectedRow();
        if (row < 0) { UI.error(this, "Select an upcoming appointment first."); return; }
        Appointment a = upcomingList.get(row);
        if (!UI.confirm(this, "Cancel appointment " + a.getId() + "?")) return;
        if (store.cancelAppointment(a)) UI.info(this, "Appointment cancelled.");
        else UI.error(this, "This appointment can no longer be cancelled.");
        refreshAll();
    }

    private void showReceipt(JTable table, List<Appointment> list) {
        int row = table.getSelectedRow();
        if (row < 0) { UI.error(this, "Select an appointment first."); return; }
        Appointment a = list.get(row);
        AppointmentReceipt.showReceipt(this, a, patient, store.findDoctor(a.getDoctorId()));
    }

    private void saveProfile() {
        String name = nameField.getText().trim();
        String phone = phoneField.getText().trim();
        if (name.isEmpty()) { UI.error(this, "Name cannot be empty."); return; }
        if (!phone.isEmpty() && !phone.matches("\\+?[0-9]{6,15}")) {
            UI.error(this, "Phone number should contain digits only (6-15 digits).");
            return;
        }
        if (UI.hasPipe(name)) { UI.error(this, "The '|' character is not allowed."); return; }
        patient.setName(name);
        patient.setPhone(phone);
        store.save();
        setUserName(name);
        UI.info(this, "Profile updated.");
    }

    // =============================== Helpers ===============================

    private JPanel wrapTop(JComponent c) {
        JPanel p = new JPanel(new BorderLayout());
        p.setOpaque(false);
        p.add(c, BorderLayout.NORTH);
        return p;
    }
}
