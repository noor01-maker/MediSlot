import javax.swing.*;
import java.awt.*;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

/** Doctor dashboard: today's schedule, appointment requests, time slots and profile. */
public class DoctorFrame extends BaseFrame {
    private final Doctor doctor;

    // dashboard
    private final JLabel todayValue = UI.statLabel();
    private final JLabel pendingValue = UI.statLabel();
    private final JLabel upcomingValue = UI.statLabel();
    private final JLabel completedValue = UI.statLabel();
    private final JTable todayTable = UI.table("Time", "Patient", "Phone", "Status");

    // appointments
    private final JComboBox<String> statusFilter = new JComboBox<>(new String[]{
            "All", "Pending", "Confirmed", "Completed", "Cancelled", "Rejected", "Expired"});
    private final JTable apptTable = UI.table("ID", "Patient", "Date", "Time", "Status");
    private List<Appointment> shownAppointments = new ArrayList<>();

    // schedule
    private final DefaultListModel<String> slotModel = new DefaultListModel<>();
    private final JList<String> slotList = new JList<>(slotModel);
    private final JComboBox<String> newSlotBox = new JComboBox<>(UI.allTimeSlots());

    public DoctorFrame(DataStore store, Doctor doctor) {
        super("Doctor", store, "Dr. " + doctor.getName(), "Doctor  •  " + doctor.getSpecialty());
        this.doctor = doctor;
        addPage("Dashboard", "Your day at a glance", dashboardPage());
        addPage("Appointments", "Accept, reject or complete patient visits", appointmentsPage());
        addPage("My Schedule", "Daily time slots that patients can book", schedulePage());
        addPage("My Profile", "Your account details", profilePage());
        showPage("Dashboard");
        setVisible(true);
    }

    // =============================== Pages ===============================

    private JPanel dashboardPage() {
        JPanel stats = statRow(
                UI.statCard("Today's visits", todayValue, UI.TEAL),
                UI.statCard("New requests", pendingValue, UI.ORANGE),
                UI.statCard("Upcoming", upcomingValue, UI.BLUE),
                UI.statCard("Completed", completedValue, UI.GREEN));
        return pageWith(stats, UI.tableCard("Today's schedule", todayTable));
    }

    private JPanel appointmentsPage() {
        UI.styleInput(statusFilter);
        statusFilter.setPreferredSize(new Dimension(150, 36));
        statusFilter.addActionListener(e -> refreshAppointments());

        JButton accept = UI.successButton("Accept");
        JButton reject = UI.dangerButton("Reject");
        JButton complete = UI.button("Mark Completed");
        JButton details = UI.secondaryButton("Patient Details");
        accept.addActionListener(e -> accept());
        reject.addActionListener(e -> reject());
        complete.addActionListener(e -> complete());
        details.addActionListener(e -> showDetails());

        JPanel card = UI.tableCard("My appointments", apptTable);
        card.add(UI.buttonRow(accept, reject, complete, details), BorderLayout.SOUTH);
        return pageWith(UI.buttonRow(UI.label("Show:"), statusFilter), card);
    }

    private JPanel schedulePage() {
        slotList.setFont(UI.FONT_BODY);
        slotList.setFixedCellHeight(36);
        slotList.setSelectionBackground(UI.SELECT);
        slotList.setSelectionForeground(UI.TEXT);
        slotList.setCellRenderer(new DefaultListCellRenderer() {
            public Component getListCellRendererComponent(JList<?> list, Object value, int index,
                                                          boolean selected, boolean focus) {
                super.getListCellRendererComponent(list, value, index, selected, false);
                setBorder(BorderFactory.createEmptyBorder(0, 14, 0, 14));
                return this;
            }
        });
        JScrollPane scroll = new JScrollPane(slotList);
        scroll.setBorder(BorderFactory.createLineBorder(UI.BORDER));

        UI.styleInput(newSlotBox);
        newSlotBox.setPreferredSize(new Dimension(130, 36));
        JButton add = UI.button("Add Slot");
        JButton remove = UI.dangerButton("Remove Selected");
        add.addActionListener(e -> addSlot());
        remove.addActionListener(e -> removeSlot());

        JPanel south = new JPanel(new BorderLayout(0, 8));
        south.setOpaque(false);
        south.add(UI.buttonRow(UI.label("New slot:"), newSlotBox, add, remove), BorderLayout.NORTH);
        south.add(UI.mutedLabel("A slot can't be removed while an upcoming appointment uses it."), BorderLayout.SOUTH);

        JPanel body = new JPanel(new BorderLayout(0, 12));
        body.setOpaque(false);
        body.add(scroll, BorderLayout.CENTER);
        body.add(south, BorderLayout.SOUTH);

        JPanel card = UI.card("My daily time slots", body);
        card.setPreferredSize(new Dimension(560, 0));
        JPanel holder = new JPanel(new BorderLayout());
        holder.setOpaque(false);
        holder.add(card, BorderLayout.WEST);
        return holder;
    }

    private JPanel profilePage() {
        JPanel info = new JPanel(new GridLayout(0, 2, 12, 14));
        info.setOpaque(false);
        addInfo(info, "Doctor ID (login)", doctor.getUsername());
        addInfo(info, "Name", "Dr. " + doctor.getName());
        addInfo(info, "Specialty", doctor.getSpecialty());
        addInfo(info, "Consultation fee", (int) doctor.getFee() + " BDT");

        JButton password = UI.button("Change Password");
        password.addActionListener(e -> {
            String[] pw = UI.askNewPassword(this);
            if (pw == null) return;
            if (store.changeDoctorPassword(doctor, pw[0], pw[1])) UI.info(this, "Password changed.");
            else UI.error(this, "Current password is wrong.");
        });

        JPanel body = new JPanel(new BorderLayout(0, 20));
        body.setOpaque(false);
        body.add(info, BorderLayout.CENTER);
        body.add(UI.buttonRow(password), BorderLayout.SOUTH);
        body.add(UI.mutedLabel("Name, specialty and fee are managed by the admin."), BorderLayout.NORTH);

        JPanel card = UI.card("Profile", body);
        card.setPreferredSize(new Dimension(520, 300));
        JPanel holder = new JPanel(new BorderLayout());
        holder.setOpaque(false);
        holder.add(card, BorderLayout.WEST);
        JPanel top = new JPanel(new BorderLayout());
        top.setOpaque(false);
        top.add(holder, BorderLayout.NORTH);
        return top;
    }

    private void addInfo(JPanel panel, String title, String value) {
        JLabel t = UI.label(title);
        t.setForeground(UI.MUTED);
        JLabel v = UI.label(value);
        v.setFont(UI.FONT_BOLD);
        panel.add(t);
        panel.add(v);
    }

    // =============================== Refresh ===============================

    @Override
    protected void refreshAll() {
        refreshAppointments();
        refreshDashboard();
        slotModel.clear();
        for (String s : doctor.getSlots()) slotModel.addElement(s);
    }

    private void refreshDashboard() {
        String today = LocalDate.now().toString();
        int todayCount = 0, pending = 0, upcoming = 0, completed = 0;
        List<Appointment> todays = new ArrayList<>();
        for (Appointment a : store.getAppointments()) {
            if (a.getDoctorId() != doctor.getId()) continue;
            if (a.isPending() && !a.isPastDate()) pending++;
            if (a.isUpcoming()) upcoming++;
            if (a.isCompleted()) completed++;
            if (a.getDate().equals(today) && (a.isOpen() || a.isCompleted())) {
                todayCount++;
                todays.add(a);
            }
        }
        todays.sort((x, y) -> compareTime(x.getSlot(), y.getSlot()));
        UI.model(todayTable).setRowCount(0);
        for (Appointment a : todays) {
            Patient p = store.findPatient(a.getPatientUsername());
            UI.model(todayTable).addRow(new Object[]{a.getSlot(),
                    p != null ? p.getName() : a.getPatientUsername(),
                    p != null && !p.getPhone().isEmpty() ? p.getPhone() : "-",
                    a.getStatusText()});
        }
        todayValue.setText(String.valueOf(todayCount));
        pendingValue.setText(String.valueOf(pending));
        upcomingValue.setText(String.valueOf(upcoming));
        completedValue.setText(String.valueOf(completed));
    }

    private void refreshAppointments() {
        String filter = (String) statusFilter.getSelectedItem();
        shownAppointments = new ArrayList<>();
        for (Appointment a : store.getAppointments()) {
            if (a.getDoctorId() != doctor.getId()) continue;
            if (!"All".equals(filter) && !a.getStatusText().equals(filter)) continue;
            shownAppointments.add(a);
        }
        // newest date first, then by time
        shownAppointments.sort((x, y) -> {
            int c = y.getDate().compareTo(x.getDate());
            return c != 0 ? c : compareTime(x.getSlot(), y.getSlot());
        });
        UI.model(apptTable).setRowCount(0);
        for (Appointment a : shownAppointments) {
            Patient p = store.findPatient(a.getPatientUsername());
            UI.model(apptTable).addRow(new Object[]{a.getId(),
                    p != null ? p.getName() : a.getPatientUsername(),
                    a.getDate(), a.getSlot(), a.getStatusText()});
        }
    }

    private int compareTime(String a, String b) {
        java.time.LocalTime ta = UI.parseTime(a), tb = UI.parseTime(b);
        if (ta == null || tb == null) return a.compareTo(b);
        return ta.compareTo(tb);
    }

    // =============================== Actions ===============================

    private Appointment selected() {
        int row = apptTable.getSelectedRow();
        if (row < 0) {
            UI.error(this, "Select an appointment first.");
            return null;
        }
        return shownAppointments.get(row);
    }

    private void accept() {
        Appointment a = selected();
        if (a == null) return;
        if (store.acceptAppointment(a)) UI.info(this, "Appointment " + a.getId() + " confirmed.");
        else UI.error(this, "Only a pending request with a future date can be accepted.");
        refreshAll();
    }

    private void reject() {
        Appointment a = selected();
        if (a == null) return;
        if (!a.isPending()) { UI.error(this, "Only a pending request can be rejected."); return; }
        if (!UI.confirm(this, "Reject appointment " + a.getId() + "?")) return;
        store.rejectAppointment(a);
        refreshAll();
    }

    private void complete() {
        Appointment a = selected();
        if (a == null) return;
        if (store.completeAppointment(a)) UI.info(this, "Appointment " + a.getId() + " marked as completed.");
        else UI.error(this, "Only a confirmed appointment can be completed, and only on or after its date.");
        refreshAll();
    }

    private void showDetails() {
        Appointment a = selected();
        if (a == null) return;
        Patient p = store.findPatient(a.getPatientUsername());
        UI.info(this, "Appointment ID: " + a.getId()
                + "\nPatient: " + (p != null ? p.getName() : "(removed)")
                + "\nUsername: " + a.getPatientUsername()
                + "\nPhone: " + (p != null && !p.getPhone().isEmpty() ? p.getPhone() : "-")
                + "\nDate: " + a.getDate() + "   Time: " + a.getSlot()
                + "\nStatus: " + a.getStatusText());
    }

    private void addSlot() {
        String slot = (String) newSlotBox.getSelectedItem();
        if (store.addDoctorSlot(doctor, slot)) refreshAll();
        else UI.error(this, slot + " is already in your schedule.");
    }

    private void removeSlot() {
        String slot = slotList.getSelectedValue();
        if (slot == null) { UI.error(this, "Select a slot first."); return; }
        if (doctor.getSlots().size() == 1) { UI.error(this, "You must keep at least one slot."); return; }
        if (store.removeDoctorSlot(doctor, slot)) refreshAll();
        else UI.error(this, "This slot has an upcoming appointment, so it can't be removed.");
    }
}
