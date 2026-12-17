
import java.time.LocalDate;

public class Appointment {

    public static final String BOOKED = "BOOKED";
    public static final String PENDING = "PENDING";
    public static final String CONFIRMED = "CONFIRMED";
    public static final String REJECTED = "REJECTED";
    public static final String COMPLETED = "COMPLETED";
    public static final String CANCELLED = "CANCELLED";


    private int id;
    private String patientUsername;
    private int doctorId;
    private String date;
    private String slot;
    private String status;

    public Appointment(int id, String patientUsername,
                       int doctorId, String date,
                       String slot, String status) {

        this.id = id;
        this.patientUsername = patientUsername;
        this.doctorId = doctorId;
        this.date = date;
        this.slot = slot;
        this.status = status;
    }


    public int getId() {
        return id;
    }

    public String getPatientUsername() {
        return patientUsername;
    }

    public int getDoctorId() {
        return doctorId;
    }

    public String getDate() {
        return date;
    }

    public String getSlot() {
        return slot;
    }

    public String getStatus() {
        return status;
    }

    // Check appointment status
    public boolean isBooked() {
        return status.equals(BOOKED) || status.equals(CONFIRMED);
    }

    public boolean isPending() {
        return status.equals(PENDING);
    }

    public boolean isCompleted() {
        return status.equals(COMPLETED);
    }

    public boolean isCancelled() {
        return status.equals(CANCELLED);
    }

    public boolean isRejected() {
        return status.equals(REJECTED);
    }

    // Check whether appointment is still active
    public boolean isOpen() {
        return isPending() || isBooked();
    }

    // Check whether appointment date has passed
    public boolean isPastDate() {
        try {
            LocalDate today = LocalDate.now();
            LocalDate appointmentDate = LocalDate.parse(date);

            return appointmentDate.isBefore(today);

        } catch (Exception e) {
            return false;
        }
    }

    // Check upcoming appointment
    public boolean isUpcoming() {
        return isOpen() && !isPastDate();
    }

    public boolean occupiesSlot() {
        return isOpen();
    }

    public boolean canBeCancelledByPatient() {
        return isUpcoming();
    }

    // Show status in simple words
    public String getStatusText() {

        if (isPending()) {
            if (isPastDate()) {
                return "Expired";
            } else {
                return "Pending";
            }
        }

        if (isBooked()) {
            return "Confirmed";
        }

        if (isCompleted()) {
            return "Completed";
        }

        if (isRejected()) {
            return "Rejected";
        }

        return "Cancelled";
    }

    // Change appointment status
    public void cancel() {
        status = CANCELLED;
    }

    public void accept() {
        status = CONFIRMED;
    }

    public void reject() {
        status = REJECTED;
    }

    public void complete() {
        status = COMPLETED;
    }

    // Convert appointment information into a text line
    public String toFileLine() {
        return id + "|" + patientUsername + "|" +
                doctorId + "|" + date + "|" +
                slot + "|" + status;
    }

    // Create appointment from a text line
    public static Appointment fromFileLine(String line) {

        String[] parts = line.split("\\|", -1);

        if (parts.length < 5) {
            return null;
        }

        int id = Integer.parseInt(parts[0]);
        String patient = parts[1];
        int doctorId = Integer.parseInt(parts[2]);
        String date = parts[3];
        String slot = parts[4];

        String status = BOOKED;

        if (parts.length > 5 && !parts[5].isEmpty()) {
            status = parts[5];
        }

        return new Appointment(id, patient, doctorId,
                date, slot, status);
    }
}
