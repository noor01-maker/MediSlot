
public class Admin
{
    private String username;
    private String password;

    public Admin(String username, String password) {
        this.username = username;
        this.password = password;
    }


    public String getUsername() {
        return username;
    }

    public void setPassword(String password) {
        this.password = password;
    }

    public boolean checkPassword(String input) {

        if (password.equals(input)) {
            return true;
        } else {
            return false;
        }
    }

    // Save admin information in file
    public String toFileLine() {
        return username + "|" + password;
    }

    // Read admin information from file
    public static Admin fromFileLine(String line) {

        String[] data = line.split("\\|", -1);

        String username = data[0];
        String password = data[1];

        Admin admin = new Admin(username, password);

        return admin;
    }
}
