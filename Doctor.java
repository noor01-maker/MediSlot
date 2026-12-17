import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

public class Doctor {
    private int id;
    private String username;   // same as the id, e.g. "1000"
    private String password;
    private String name;
    private String specialty;
    private double fee;
    private List<String> slots; // daily time slots, e.g. "10:00 AM"

    public Doctor(int id, String username, String password, String name, String specialty, double fee, List<String> slots) {
        this.id = id;
        this.username = username;
        this.password = password;
        this.name = name;
        this.specialty = specialty;
        this.fee = fee;
        setSlots(slots);
    }

    public int getId() { return id; }
    public String getUsername() { return username; }
    public String getName() { return name; }
    public String getSpecialty() { return specialty; }
    public double getFee() { return fee; }
    public List<String> getSlots() { return slots; }

    public void setName(String name) { this.name = name; }
    public void setSpecialty(String specialty) { this.specialty = specialty; }
    public void setFee(double fee) { this.fee = fee; }
    public void setPassword(String password) { this.password = password; }

    /** Slots are always kept sorted by time. */
    public void setSlots(List<String> newSlots) {
        slots = new ArrayList<>(newSlots);
        UI.sortSlots(slots);
    }

    public void addSlot(String slot) {
        slots.add(slot);
        UI.sortSlots(slots);
    }

    public boolean removeSlot(String slot) {
        return slots.remove(slot);
    }

    public boolean checkPassword(String input) {
        return password.equals(input);
    }

    // File format: id|username|password|name|specialty|fee|slot1,slot2,slot3
    public String toFileLine() {
        return id + "|" + username + "|" + password + "|" + name + "|" + specialty + "|" + fee + "|"
                + String.join(",", slots);
    }

    public static Doctor fromFileLine(String line) {
        String[] p = line.split("\\|", -1);
        if (p.length == 5) { // very old format: id|name|specialty|fee|slots
            int id = Integer.parseInt(p[0]);
            List<String> slots = p[4].isEmpty() ? new ArrayList<>() : Arrays.asList(p[4].split(","));
            return new Doctor(id, String.valueOf(id), "doc123", p[1], p[2], Double.parseDouble(p[3]), slots);
        }
        List<String> slots = p[6].isEmpty() ? new ArrayList<>() : Arrays.asList(p[6].split(","));
        return new Doctor(Integer.parseInt(p[0]), p[1], p[2], p[3], p[4], Double.parseDouble(p[5]), slots);
    }

    @Override
    public String toString() {
        return "Dr. " + name + " (" + specialty + ")";
    }
}
