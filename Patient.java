public class Patient {
    private String username;
    private String password;
    private String name;
    private String phone;

    public Patient(String username, String password, String name, String phone) {
        this.username = username;
        this.password = password;
        this.name = name;
        this.phone = phone;
    }

    public String getUsername() { return username; }
    public String getName() { return name; }
    public String getPhone() { return phone == null ? "" : phone; }

    public void setName(String name) { this.name = name; }
    public void setPhone(String phone) { this.phone = phone; }
    public void setPassword(String password) { this.password = password; }

    public boolean checkPassword(String input) {
        return password.equals(input);
    }

    // File format: username|password|name|phone
    public String toFileLine() {
        return username + "|" + password + "|" + name + "|" + getPhone();
    }

    public static Patient fromFileLine(String line) {
        String[] p = line.split("\\|", -1);
        String phone = p.length > 3 ? p[3] : "";
        return new Patient(p[0], p[1], p[2], phone);
    }
}
