import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

/**
 * Keeps all data in lists and saves them to text files in the "data" folder,
 * so nothing is lost when the program closes.
 */
public class DataStore {
    private static final Path DATA_DIR = Paths.get("data");
    private static final Path DOCTORS_FILE = DATA_DIR.resolve("doctors.txt");
    private static final Path PATIENTS_FILE = DATA_DIR.resolve("patients.txt");
    private static final Path APPOINTMENTS_FILE = DATA_DIR.resolve("appointments.txt");
    private static final Path ADMINS_FILE = DATA_DIR.resolve("admins.txt");

    public static final String DEFAULT_DOCTOR_PASSWORD = "doc123";

    private final List<Doctor> doctors = new ArrayList<>();
    private final List<Patient> patients = new ArrayList<>();
    private final List<Appointment> appointments = new ArrayList<>();
    private final List<Admin> admins = new ArrayList<>();

    public DataStore() {
        try {
            Files.createDirectories(DATA_DIR);
        } catch (IOException e) {
            System.out.println("Could not create data folder: " + e.getMessage());
        }
        load();
        // First run: create the default admin account (admin / admin123)
        if (admins.isEmpty()) {
            admins.add(new Admin("admin", "admin123"));
            save();
        }
    }

    // ======================= Doctors =======================

    public List<Doctor> getDoctors() { return doctors; }

    public Doctor findDoctor(int id) {
        for (Doctor d : doctors) if (d.getId() == id) return d;
        return null;
    }

    public Doctor loginDoctor(String username, String password) {
        for (Doctor d : doctors) {
            if (d.getUsername().equalsIgnoreCase(username) && d.checkPassword(password)) return d;
        }
        return null;
    }

    /** Admin adds a doctor. The new id is also the username. */
    public Doctor addDoctor(String name, String specialty, double fee, List<String> slots) {
        int id = 1000;
        for (Doctor d : doctors) id = Math.max(id, d.getId() + 1);
        Doctor d = new Doctor(id, String.valueOf(id), DEFAULT_DOCTOR_PASSWORD, name, specialty, fee, slots);
        doctors.add(d);
        save();
        return d;
    }

    /** Updates a doctor. Fails if a removed slot still has an open appointment. */
    public boolean updateDoctor(int id, String name, String specialty, double fee, List<String> slots) {
        Doctor d = findDoctor(id);
        if (d == null || slots.isEmpty()) return false;
        for (String oldSlot : d.getSlots()) {
            if (!slots.contains(oldSlot) && slotHasActiveAppointment(id, oldSlot)) return false;
        }
        d.setName(name);
        d.setSpecialty(specialty);
        d.setFee(fee);
        d.setSlots(slots);
        save();
        return true;
    }

    /** Removes the doctor and cancels that doctor's open appointments. */
    public void removeDoctor(int id) {
        Doctor d = findDoctor(id);
        if (d == null) return;
        doctors.remove(d);
        for (Appointment a : appointments) {
            if (a.getDoctorId() == id && a.isOpen()) a.cancel();
        }
        save();
    }

    public boolean changeDoctorPassword(Doctor d, String oldPass, String newPass) {
        if (!d.checkPassword(oldPass)) return false;
        d.setPassword(newPass);
        save();
        return true;
    }

    public boolean addDoctorSlot(Doctor doctor, String slot) {
        if (slot == null || doctor.getSlots().contains(slot)) return false;
        doctor.addSlot(slot);
        save();
        return true;
    }

    public boolean removeDoctorSlot(Doctor doctor, String slot) {
        if (slotHasActiveAppointment(doctor.getId(), slot)) return false;
        if (!doctor.removeSlot(slot)) return false;
        save();
        return true;
    }

    // ======================= Patients =======================

    public List<Patient> getPatients() { return patients; }

    public Patient findPatient(String username) {
        for (Patient p : patients) if (p.getUsername().equalsIgnoreCase(username)) return p;
        return null;
    }

    public boolean registerPatient(Patient p) {
        if (findPatient(p.getUsername()) != null) return false;
        if (findAdmin(p.getUsername()) != null) return false;
        patients.add(p);
        save();
        return true;
    }

    public Patient loginPatient(String username, String password) {
        Patient p = findPatient(username);
        return (p != null && p.checkPassword(password)) ? p : null;
    }

    public boolean changePatientPassword(Patient p, String oldPass, String newPass) {
        if (!p.checkPassword(oldPass)) return false;
        p.setPassword(newPass);
        save();
        return true;
    }

    /** Removes the patient and cancels their open appointments. */
    public void removePatient(String username) {
        Patient p = findPatient(username);
        if (p == null) return;
        patients.remove(p);
        for (Appointment a : appointments) {
            if (a.getPatientUsername().equalsIgnoreCase(username) && a.isOpen()) a.cancel();
        }
        save();
    }

    // ======================= Admins =======================

    public Admin findAdmin(String username) {
        for (Admin a : admins) if (a.getUsername().equalsIgnoreCase(username)) return a;
        return null;
    }

    public Admin loginAdmin(String username, String password) {
        Admin a = findAdmin(username);
        return (a != null && a.checkPassword(password)) ? a : null;
    }

    public boolean changeAdminPassword(Admin a, String oldPass, String newPass) {
        if (!a.checkPassword(oldPass)) return false;
        a.setPassword(newPass);
        save();
        return true;
    }

    // ======================= Appointments =======================

    public List<Appointment> getAppointments() { return appointments; }

    public boolean isSlotTaken(int doctorId, String date, String slot) {
        for (Appointment a : appointments) {
            if (a.occupiesSlot() && a.getDoctorId() == doctorId
                    && a.getDate().equals(date) && a.getSlot().equals(slot)) return true;
        }
        return false;
    }

    /** A patient can't have two open appointments at the same date and time. */
    public boolean patientBusy(String username, String date, String slot) {
        for (Appointment a : appointments) {
            if (a.occupiesSlot() && a.getPatientUsername().equalsIgnoreCase(username)
                    && a.getDate().equals(date) && a.getSlot().equals(slot)) return true;
        }
        return false;
    }

    /** True when an upcoming pending/confirmed visit still uses this daily slot. */
    public boolean slotHasActiveAppointment(int doctorId, String slot) {
        for (Appointment a : appointments) {
            if (a.getDoctorId() == doctorId && a.getSlot().equals(slot) && a.isUpcoming()) return true;
        }
        return false;
    }

    /**
     * Creates a PENDING appointment. Returns an error message,
     * or null when the booking worked.
     */
    public String book(String username, Doctor d, String date, String slot) {
        if (!d.getSlots().contains(slot)) return "This doctor does not have that time slot.";
        if (UI.isPast(date, slot)) return "That date and time has already passed.";
        if (isSlotTaken(d.getId(), date, slot)) return "Sorry, that slot is already booked.";
        if (patientBusy(username, date, slot)) return "You already have another appointment at that time.";
        int id = 1000;
        for (Appointment a : appointments) id = Math.max(id, a.getId() + 1);
        appointments.add(new Appointment(id, username, d.getId(), date, slot, Appointment.PENDING));
        save();
        return null;
    }

    /** The newest appointment in the list (used to show the receipt after booking). */
    public Appointment lastAppointment() {
        return appointments.isEmpty() ? null : appointments.get(appointments.size() - 1);
    }

    public boolean cancelAppointment(Appointment a) {
        if (!a.canBeCancelledByPatient()) return false;
        a.cancel();
        save();
        return true;
    }

    /** Doctor accepts a pending request (not one whose date has passed). */
    public boolean acceptAppointment(Appointment a) {
        if (!a.isPending() || a.isPastDate()) return false;
        a.accept();
        save();
        return true;
    }

    public boolean rejectAppointment(Appointment a) {
        if (!a.isPending()) return false;
        a.reject();
        save();
        return true;
    }

    /** Doctor completes a confirmed visit on or after its date. */
    public boolean completeAppointment(Appointment a) {
        if (!a.isBooked()) return false;
        if (LocalDate.parse(a.getDate()).isAfter(LocalDate.now())) return false;
        a.complete();
        save();
        return true;
    }

    // ======================= Files =======================

    private void load() {
        try {
            if (Files.exists(DOCTORS_FILE))
                for (String line : Files.readAllLines(DOCTORS_FILE))
                    if (!line.trim().isEmpty()) doctors.add(Doctor.fromFileLine(line));
            if (Files.exists(PATIENTS_FILE))
                for (String line : Files.readAllLines(PATIENTS_FILE))
                    if (!line.trim().isEmpty()) patients.add(Patient.fromFileLine(line));
            if (Files.exists(APPOINTMENTS_FILE))
                for (String line : Files.readAllLines(APPOINTMENTS_FILE))
                    if (!line.trim().isEmpty()) appointments.add(Appointment.fromFileLine(line));
            if (Files.exists(ADMINS_FILE))
                for (String line : Files.readAllLines(ADMINS_FILE))
                    if (!line.trim().isEmpty()) admins.add(Admin.fromFileLine(line));
        } catch (IOException | RuntimeException e) {
            System.out.println("Could not read data files: " + e.getMessage());
        }
    }

    public void save() {
        try {
            List<String> lines = new ArrayList<>();
            for (Doctor d : doctors) lines.add(d.toFileLine());
            Files.write(DOCTORS_FILE, lines);

            lines = new ArrayList<>();
            for (Patient p : patients) lines.add(p.toFileLine());
            Files.write(PATIENTS_FILE, lines);

            lines = new ArrayList<>();
            for (Appointment a : appointments) lines.add(a.toFileLine());
            Files.write(APPOINTMENTS_FILE, lines);

            lines = new ArrayList<>();
            for (Admin a : admins) lines.add(a.toFileLine());
            Files.write(ADMINS_FILE, lines);
        } catch (IOException e) {
            System.out.println("Could not save data: " + e.getMessage());
        }
    }
}
