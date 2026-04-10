package com.church;
//C:\Users\relis\Desktop\members.csv

import com.church.dao.MemberDAO;
import com.church.model.Member;

import javax.swing.*;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.io.File;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.List;

public class MainAppGUI extends JFrame{

    boolean hasError = false; // Track if there is any invalid input
    private JFrame frame;
    private JTable memberTable;
    private final MemberDAO memberDAO;

    public MainAppGUI() {
        memberDAO = new MemberDAO();
        initialize();
    }

    private void initialize() {
        frame = new JFrame("Church of God of Prophecy");
        frame.setBounds(100, 100, 900, 500);
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        frame.getContentPane().setBackground(new Color(220, 230, 250));

        JPanel panel = new JPanel();
        panel.setLayout(new BorderLayout());
        panel.setOpaque(false);

        frame.getContentPane().add(panel);

        // Top Buttons
        JPanel buttonPanel = new JPanel();
        buttonPanel.setOpaque(false);

        panel.add(buttonPanel, BorderLayout.NORTH);

        JButton btnAdd = new JButton("Add Member");
        JButton btnImport = new JButton("Import");
        JButton btnUpdate = new JButton("Update Member");
        JButton btnDelete = new JButton("Delete Member");
        JButton btnTotalTithing = new JButton("Total Tithing");
        JButton deleteAll = new JButton("Delete All");

        buttonPanel.add(btnAdd);
        buttonPanel.add(btnImport);
        buttonPanel.add(btnUpdate);
        buttonPanel.add(btnDelete);
        buttonPanel.add(btnTotalTithing);
        buttonPanel.add(deleteAll);

        // Table for members
        memberTable = new JTable();

        JScrollPane scrollPane = new JScrollPane(memberTable);

        panel.add(scrollPane, BorderLayout.CENTER);

        refreshTable();

        // Button actions
        btnAdd.addActionListener(e -> addMemberDialog()); // You can replace null with a GUI form

        btnImport.addActionListener(e -> {
            JFileChooser fileChooser = new JFileChooser();
            fileChooser.setDialogTitle("Select SQL dump file");
            int result = fileChooser.showOpenDialog(frame);

            if (result == JFileChooser.APPROVE_OPTION) {
                File selectedFile = fileChooser.getSelectedFile();

                try {
                    memberDAO.importCSV(selectedFile);
                    JOptionPane.showMessageDialog(frame, "Import completed successfully!");
                    refreshTable();
                } catch (Exception ex) {
                    ex.printStackTrace();
                    JOptionPane.showMessageDialog(frame, "Import failed: " + ex.getMessage());
                }
            }
        });

        btnUpdate.addActionListener(e -> updateMember());
        btnDelete.addActionListener(e -> deleteMember());
        btnTotalTithing.addActionListener(e -> showTotalTithing());

        deleteAll.addActionListener(e -> {
            memberDAO.deleteAllMembersGUI();
            refreshTable();
        });
        frame.setVisible(true);
    }

    private void refreshTable() {
        List<Member> members = memberDAO.getAllMembers();

        String[] columns = {"No.", "First Name", "Last Name", "Phone", "Email", "Baptized", "Married", "Status", "Tithing"};
        DefaultTableModel model = new DefaultTableModel(columns, 0);

        int counter = 1; // Start numbering from 1
        for (Member mem : members) {
            model.addRow(new Object[]{
                    counter++, // running number
                    mem.get_first_name(),
                    mem.get_last_name(),
                    mem.get_phone_number(),
                    mem.get_email(),
                    mem.is_baptized() ? "Yes" : "No",
                    mem.is_married() ? "Yes" : "No",
                    mem.get_membership_status(),
                    mem.get_tithing_amount()
            });
        }

        memberTable.setModel(model);

        // Set custom renderer for alternating row colors
        memberTable.setDefaultRenderer(Object.class, new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable table, Object value,
                                                           boolean isSelected, boolean hasFocus,
                                                           int row, int column) {

                Component c = super.getTableCellRendererComponent(
                        table, value, isSelected, hasFocus, row, column);

                if (!isSelected) {
                    if (row % 2 == 0) {
                        c.setBackground(new Color(220, 230, 250)); // light gray
                    } else {
                        c.setBackground(Color.WHITE); // white
                    }
                } else {
                    c.setBackground(table.getSelectionBackground());
                }

                return c;
            }
        });
    }
    private void updateMember() {
        int selectedRow = memberTable.getSelectedRow();
        if (selectedRow == -1) {
            JOptionPane.showMessageDialog(frame, "Please select a member from the table to update.");
            return;
        }

        int id = (int) memberTable.getValueAt(selectedRow, 0);
        Member toUpdate = null;

        // Fetch from DAO instead of CSV
        List<Member> members = memberDAO.getAllMembers();
        for (Member m : members) {
            if (m.get_member_id() == id) {
                toUpdate = m;
                break;
            }
        }

        if (toUpdate != null) {
            toUpdate.set_phone_number(JOptionPane.showInputDialog(frame, "New Phone:", toUpdate.get_phone_number()));
            toUpdate.set_email(JOptionPane.showInputDialog(frame, "New Email:", toUpdate.get_email()));
            toUpdate.set_membership_status(JOptionPane.showInputDialog(frame, "New Status:", toUpdate.get_membership_status()));
            try {
                toUpdate.set_tithing_amount(Double.parseDouble(JOptionPane.showInputDialog(frame, "New Tithing:", toUpdate.get_tithing_amount())));
            } catch (NumberFormatException ex) {
                JOptionPane.showMessageDialog(frame, "Invalid tithing amount. Update cancelled.");
                return;
            }

            boolean updated = memberDAO.updateMember(toUpdate); // ✅ Pass the member object directly
            if (updated) {
                refreshTable();
                JOptionPane.showMessageDialog(frame, "Member updated successfully.");
            } else {
                JOptionPane.showMessageDialog(frame, "Update failed.");
            }
        }
    }

    private void deleteMember() {
        int selectedRow = memberTable.getSelectedRow();
        if (selectedRow == -1) {
            JOptionPane.showMessageDialog(frame, "Please select a member from the table to delete.");
            return;
        }

        int id = (int) memberTable.getValueAt(selectedRow, 0);
        String name = memberTable.getValueAt(selectedRow, 1) + " " + memberTable.getValueAt(selectedRow, 2);

        int confirm = JOptionPane.showConfirmDialog(
                frame,
                "Are you sure you want to delete member: " + name + " (ID: " + id + ")?",
                "Confirm Deletion",
                JOptionPane.YES_NO_OPTION,
                JOptionPane.WARNING_MESSAGE
        );

        if (confirm != JOptionPane.YES_OPTION) return;

        boolean deleted = memberDAO.deleteMember(id); // ✅ Pass ID directly
        if (deleted) {
            refreshTable();
            JOptionPane.showMessageDialog(frame, "Member deleted successfully.");
        } else {
            JOptionPane.showMessageDialog(frame, "Member deletion failed.");
        }
    }
    private void showTotalTithing() {
        double total = memberDAO.displayTotalTithing();
        JOptionPane.showMessageDialog(frame, "Total Tithing Received: $" + total);
    }

    public static void main(String[] args) {
        System.out.println("1 START");

        SwingUtilities.invokeLater(() -> {
            new SplashScreen();
        });
    }

    private void addMemberDialog() {
        JTextField firstField = new JTextField();
        JTextField lastField = new JTextField();
        JTextField dobField = new JTextField();
        JTextField emailField = new JTextField();
        JTextField statusField = new JTextField();
        JTextField phoneField = new JTextField();
        JTextField tithingField = new JTextField();

        JLabel firstError = new JLabel("Not valid name");
        firstError.setForeground(Color.RED);
        firstError.setVisible(false);

        JLabel lastError = new JLabel("Not a valid DOB");
        lastError.setForeground(Color.RED);
        lastError.setVisible(false);

        JLabel dobLabel = new JLabel("Not a valid Date of Birth");
        dobLabel.setForeground(Color.RED);
        dobLabel.setVisible(false);

        JLabel emailLabel = new JLabel("Not a valid Email address");
        emailLabel.setForeground(Color.RED);
        emailLabel.setVisible(false);

        JLabel statusLabel = new JLabel("Status must be Active or Inactive");
        statusLabel.setForeground(Color.RED);
        statusLabel.setVisible(false);

        JLabel phoneLabel = new JLabel("Not a valid Phone number");
        phoneLabel.setForeground(Color.RED);
        phoneLabel.setVisible(false);

        JLabel tithingLabel = new JLabel("Not a valid number");
        tithingLabel.setForeground(Color.RED);
        tithingLabel.setVisible(false);

        javax.swing.event.DocumentListener validator = new javax.swing.event.DocumentListener() {

            private boolean validateFields() {
                hasError = false; // ✅ RESET before validating

                String first = firstField.getText().trim();
                String last = lastField.getText().trim();
                String dob = dobField.getText().trim();
                String email = emailField.getText().trim();
                String status = statusField.getText().trim();
                String phone = phoneField.getText().trim();
                String tithing = tithingField.getText().trim();

                // First Name
                if (!first.matches("[a-zA-Z]+") && !first.isEmpty()) {
                    firstError.setVisible(true);
                    hasError = true;
                } else {
                    firstError.setVisible(false);
                }

                // Last Name
                if (!last.matches("[a-zA-Z]+") && !last.isEmpty()) {
                    lastError.setVisible(true);
                    hasError = true;
                } else {
                    lastError.setVisible(false);
                }

                // DOB
                boolean dobInvalid = false;
                try {
                    DateTimeFormatter formatter = DateTimeFormatter.ofPattern("MM/dd/yyyy");
                    LocalDate inputDate = LocalDate.parse(dob, formatter);
                    if (inputDate.isAfter(LocalDate.now()))
                        dobInvalid = true;
                } catch (DateTimeParseException e) {
                    dobInvalid = true;
                }
                dobLabel.setVisible(dobInvalid);
                if (dobInvalid)
                    hasError = true;

                if (dob.isEmpty()) dobLabel.setVisible(false);

                // Email
                if (!email.isEmpty() && !email.matches("^[^@\\s]+@[^@\\s]+\\.[^@\\s]+$")) {
                    emailLabel.setVisible(true);
                    hasError = true;
                } else {
                    emailLabel.setVisible(false);
                }

                // Status
                if (!status.isEmpty() && !(status.equalsIgnoreCase("active") || status.equalsIgnoreCase("inactive"))) {
                    statusLabel.setVisible(true);
                    hasError = true;
                } else {
                    statusLabel.setVisible(false);
                }

                // Phone
                if (!phone.isEmpty() && !phone.matches("\\d{10}")) {
                    phoneLabel.setVisible(true);
                    hasError = true;
                } else {
                    phoneLabel.setVisible(false);
                }

                // Tithing
                if (!tithing.isEmpty() && !tithing.matches("\\d+(\\.\\d{1,2})?")) {
                    tithingLabel.setVisible(true);
                    hasError = true;
                } else {
                    tithingLabel.setVisible(false);
                }

                return !hasError; // Return true if everything is valid
            }

            public void insertUpdate(javax.swing.event.DocumentEvent e) { validateFields(); }
            public void removeUpdate(javax.swing.event.DocumentEvent e) { validateFields(); }
            public void changedUpdate(javax.swing.event.DocumentEvent e) { validateFields(); }
        };

        firstField.getDocument().addDocumentListener(validator);
        lastField.getDocument().addDocumentListener(validator);
        dobField.getDocument().addDocumentListener(validator);
        emailField.getDocument().addDocumentListener(validator);
        statusField.getDocument().addDocumentListener(validator);
        phoneField.getDocument().addDocumentListener(validator);
        tithingField.getDocument().addDocumentListener(validator);

        JCheckBox baptizedBox = new JCheckBox();
        JCheckBox marriedBox = new JCheckBox();

        Object[] message = {
                "First Name:", firstField,
                firstError,
                "Last Name:", lastField,
                lastError,
                "DOB (MM/DD/YYYY):", dobField,
                dobLabel,
                "Phone:", phoneField,
                phoneLabel,
                "Email:", emailField,
                emailLabel,
                "Status:", statusField,
                statusLabel,
                "Tithing Amount:", tithingField,
                tithingLabel,
                "Baptized:", baptizedBox,
                "Married:", marriedBox
        };

        JOptionPane optionPane = new JOptionPane(message, JOptionPane.PLAIN_MESSAGE, JOptionPane.OK_CANCEL_OPTION);
        JDialog dialog = optionPane.createDialog("Add Member");
        dialog.setVisible(true);

        Object selectedValue = optionPane.getValue();

        if (selectedValue != null && (int) selectedValue == JOptionPane.OK_OPTION) {
            try {
                if (hasError) {
                    JOptionPane.showMessageDialog(this,
                            "Please fix all invalid fields before adding the member.",
                            "Input Error",
                            JOptionPane.ERROR_MESSAGE);
                    return;
                }

                Member m = new Member(
                        firstField.getText().trim(),
                        lastField.getText().trim(),
                        dobField.getText().trim(),
                        phoneField.getText().trim(),
                        emailField.getText().trim(),
                        statusField.getText().trim(),
                        Double.parseDouble(tithingField.getText().trim()),
                        baptizedBox.isSelected(),
                        marriedBox.isSelected()
                );

                boolean added = memberDAO.addMember(m); // Pass the Member object directly
                if (added) {
                    JOptionPane.showMessageDialog(this, "Member added successfully!");
                    refreshTable();
                } else {
                    JOptionPane.showMessageDialog(this, "Failed to add member. Duplicate or DB error.");
                }

            } catch (Exception ex) {
                JOptionPane.showMessageDialog(this,"Invalid input: "+ex.getMessage());
            }
        }
    }
}
