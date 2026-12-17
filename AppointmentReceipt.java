
import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.awt.print.PrinterException;
import java.io.File;
import java.io.FileWriter;
import java.io.IOException;
import java.text.SimpleDateFormat;
import java.util.Date;

public class AppointmentReceipt extends JDialog
{

    private JTextArea receiptArea;

    public AppointmentReceipt(Frame owner, Appointment a,
                              Patient patient, Doctor doctor) {

        super(owner, true);

        UI.setupWindow(this);
        setDefaultCloseOperation(DISPOSE_ON_CLOSE);

        // Receipt text area
        receiptArea = new JTextArea();
        receiptArea.setEditable(false);
        receiptArea.setFont(new Font("Monospaced", Font.PLAIN, 13));

        receiptArea.setText(buildText(a, patient, doctor));

        receiptArea.setMargin(new Insets(14, 16, 14, 16));
        receiptArea.setCaretPosition(0);

        JScrollPane scroll = new JScrollPane(receiptArea);
        scroll.setPreferredSize(new Dimension(470, 440));


        JButton print = UI.button("Print");
        JButton save = UI.secondaryButton("Save as Text");
        JButton close = UI.secondaryButton("Close");

        print.addActionListener(e -> print());
        save.addActionListener(e -> save());
        close.addActionListener(e -> dispose());

        // Main panel
        JPanel root = new JPanel(new BorderLayout(0, 12));
        root.setBackground(Color.WHITE);
        root.setBorder(new EmptyBorder(14, 14, 14, 14));

        root.add(scroll, BorderLayout.CENTER);
        root.add(UI.buttonRow(print, save, close), BorderLayout.SOUTH);

        setContentPane(root);

        pack();
        setLocationRelativeTo(owner);
    }

    private String buildText(Appointment a, Patient patient,
                             Doctor doctor) {

        String patientName;

        if (patient != null) {
            patientName = patient.getName();
        } else {
            patientName = a.getPatientUsername();
        }

        String issued = new SimpleDateFormat("yyyy-MM-dd HH:mm")
                .format(new Date());

        String doctorName = "-";
        String specialty = "-";
        String fee = "-";

        if (doctor != null) {
            doctorName = "Dr. " + doctor.getName();
            specialty = doctor.getSpecialty();
            fee = (int) doctor.getFee() + " BDT";
        }

        String receipt = "";

        receipt += "===============================================\n";
        receipt += "                    MediSlot\n";
        receipt += "        Book your doctor, skip the wait.\n";
        receipt += "              APPOINTMENT RECEIPT\n";
        receipt += "===============================================\n\n";

        receipt += "  Issued on     : " + issued + "\n";
        receipt += "------------------------------------------------\n";

        receipt += "  Appointment ID: " + a.getId() + "\n";
        receipt += "  Status        : " + a.getStatusText() + "\n";
        receipt += "------------------------------------------------\n";

        receipt += "  Patient       : " + patientName + "\n";
        receipt += "  Username      : " + a.getPatientUsername() + "\n";
        receipt += "------------------------------------------------\n";

        receipt += "  Doctor        : " + doctorName + "\n";
        receipt += "  Specialty     : " + specialty + "\n";
        receipt += "  Fee           : " + fee + "\n";
        receipt += "------------------------------------------------\n";

        receipt += "  Date          : " + a.getDate() + "\n";
        receipt += "  Time          : " + a.getSlot() + "\n";

        receipt += "===============================================\n\n";

        receipt += "  Please arrive 10 minutes early and show\n";
        receipt += "  this receipt at the reception desk.\n\n";

        receipt += "  Thank you for choosing MediSlot.\n";

        return receipt;
    }

    // Print receipt
    private void print() {

        try {
            boolean result = receiptArea.print();

            if (result) {
                UI.info(this, "Receipt sent to the printer.");
            }

        } catch (PrinterException ex) {
            UI.error(this, "Could not print: " + ex.getMessage());
        }
    }

    // Save receipt
    private void save() {

        JFileChooser chooser = new JFileChooser();

        chooser.setSelectedFile(
                new File("appointment_receipt.txt")
        );

        int result = chooser.showSaveDialog(this);

        if (result != JFileChooser.APPROVE_OPTION) {
            return;
        }

        File file = chooser.getSelectedFile();

        try {
            FileWriter writer = new FileWriter(file);

            writer.write(receiptArea.getText());

            writer.close();

            UI.info(this, "Receipt saved to:\n" + file.getAbsolutePath());

        } catch (IOException ex) {
            UI.error(this, "Could not save the file: " + ex.getMessage());
        }
    }

    // Show receipt
    public static void showReceipt(Frame owner, Appointment a,
                                   Patient patient, Doctor doctor) {

        AppointmentReceipt receipt =
                new AppointmentReceipt(owner, a, patient, doctor);

        receipt.setVisible(true);
    }
}
