import javax.swing.SwingUtilities;

public class Main {
    public static void main(String[] args) {
        UI.applyLookAndFeel();
        DataStore store = new DataStore();
        SwingUtilities.invokeLater(() -> new LoginFrame(store));
    }
}
