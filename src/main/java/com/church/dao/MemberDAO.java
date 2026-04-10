package com.church.dao;
//C:\Users\relis\Desktop\members.csv
//C:\Users\relis\Desktop\membExample1.csv

import com.church.model.Member;

import javax.swing.*;
import java.io.*;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.sql.*;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

import static com.church.util.DBConnection.getConnection;


public class MemberDAO {
    // ➕ Add Member
    // 📋 Get All

    public List<Member> getAllMembers() {
        List<Member> list = new ArrayList<>();
        String sql = "SELECT * FROM members";

        try (Connection conn = getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {

            while (rs.next()) {
                Member m = new Member();
                m.set_member_id(rs.getInt("member_id"));
                m.set_first_name(rs.getString("first_name"));
                m.set_last_name(rs.getString("last_name"));
                m.set_date_of_birth(rs.getString("date_of_birth"));
                m.set_phone_number(rs.getString("phone_number"));
                m.set_email(rs.getString("email_address"));
                m.set_membership_status(rs.getString("membership_status"));
                m.set_tithing_amount(rs.getDouble("tithing_amount"));
                m.set_baptized(rs.getInt("is_baptized") == 1);
                m.set_married(rs.getInt("is_married") == 1);

                list.add(m);
            }

        } catch (Exception e) {
            System.out.println("Fetch error: " + e.getMessage());
        }

        return list;
    }
    public boolean addMember(Member m) {

        String sql = """
        INSERT INTO members
        (first_name, last_name, date_of_birth, phone_number, email_address,
         membership_status, tithing_amount, is_baptized, is_married)
        VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?)
    """;

        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("MM/dd/yyyy");

        try (Connection conn = getConnection()) {

            if (conn == null) {
                System.out.println("Database connection failed.");
                return false;
            }

            try (PreparedStatement stmt = conn.prepareStatement(sql)) {

                stmt.setString(1, m.get_first_name());
                stmt.setString(2, m.get_last_name());

                LocalDate dobDate = LocalDate.parse(m.get_date_of_birth(), formatter);
                stmt.setDate(3, java.sql.Date.valueOf(dobDate));

                stmt.setString(4, m.get_phone_number());
                stmt.setString(5, m.get_email());
                stmt.setString(6, m.get_membership_status());
                stmt.setDouble(7, m.get_tithing_amount());
                stmt.setInt(8, m.is_baptized() ? 1 : 0);
                stmt.setInt(9, m.is_married() ? 1 : 0);

                stmt.executeUpdate();

                return true;
            }

        } catch (SQLException e) {
            if (e.getErrorCode() == 1062) {
                System.out.println("Duplicate (phone/email already exists)");
            } else {
                e.printStackTrace();
            }
            return false;
        }
    }

    // ✏️ Update
    public boolean updateMember(Member member) {
        String sql = """
        UPDATE members
        SET phone_number = ?, email_address = ?, membership_status = ?,
            tithing_amount = ?, is_baptized = ?, is_married = ?
        WHERE member_id = ?
        """;

        try (Connection conn = getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setString(1, member.get_phone_number());
            stmt.setString(2, member.get_email());
            stmt.setString(3, member.get_membership_status());
            stmt.setDouble(4, member.get_tithing_amount());
            stmt.setInt(5, member.is_baptized() ? 1 : 0);
            stmt.setInt(6, member.is_married() ? 1 : 0);
            stmt.setInt(7, member.get_member_id());

            int rows = stmt.executeUpdate();
            return rows > 0;

        } catch (Exception e) {
            System.out.println("Update failed: " + e.getMessage());
            return false;
        }
    }

    // Delete
    public boolean deleteMember(int memberId) {
        String sql = "DELETE FROM members WHERE member_id = ?";

        try (Connection conn = getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, memberId);
            int rows = stmt.executeUpdate();
            return rows > 0;

        } catch (Exception e) {
            System.out.println("Delete failed: " + e.getMessage());
            return false;
        }
    }

    //Display tithing
    public double displayTotalTithing() {
        double total = 0;
        String sql = "SELECT SUM(tithing_amount) FROM members";

        try (Connection conn = getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {

            if (rs.next()) {
                total = rs.getDouble(1); // Sum from database
            }

        } catch (SQLException e) {
            System.out.println("Error calculating total tithing: " + e.getMessage());
        }

        return total;
    }
    // Import CSV
    public void importCSV(File file) {
        int success = 0;
        int failed = 0;

        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("MM/dd/yyyy");
        Set<String> existingMembers = new HashSet<>();

        try (BufferedReader br = new BufferedReader(new FileReader(file))) {
            String line;
            boolean first = true;

            while ((line = br.readLine()) != null) {
                if (first) {
                    first = false; // skip header
                    continue;
                }

                try {
                    String[] data = line.split(",");

                    // Skip rows that do not have exactly 10 columns
                    if (data.length != 10) {
                        System.out.println("Skipped row due to invalid number of columns: " + data.length + " -> " + line);
                        failed++;
                        continue;
                    }

                    Member m = new Member();
                    m.set_first_name(data[1].trim());
                    m.set_last_name(data[2].trim());

                    try {
                        m.set_date_of_birth(String.valueOf(LocalDate.parse(data[3].trim(), formatter)));
                    } catch (Exception e) {
                        System.out.println("Skipped row due to invalid date: " + data[3]);
                        failed++;
                        continue;
                    }

                    m.set_phone_number(data[4].trim());
                    m.set_email(data[5].trim());
                    m.set_membership_status(data[6].trim());

                    try {
                        m.set_tithing_amount(Double.parseDouble(data[7].trim()));
                    } catch (NumberFormatException e) {
                        System.out.println("Skipped row due to invalid tithing: " + data[7]);
                        failed++;
                        continue;
                    }

                    // Validate booleans
                    if (!data[8].equalsIgnoreCase("true") && !data[8].equalsIgnoreCase("false")) {
                        System.out.println("Skipped row due to invalid baptized: " + data[8]);
                        failed++;
                        continue;
                    }
                    m.set_baptized(Boolean.parseBoolean(data[8].trim()));

                    if (!data[9].equalsIgnoreCase("true") && !data[9].equalsIgnoreCase("false")) {
                        System.out.println("Skipped row due to invalid married: " + data[9]);
                        failed++;
                        continue;
                    }
                    m.set_married(Boolean.parseBoolean(data[9].trim()));

                    // Check duplicates
                    String key = m.get_phone_number() + "|" + m.get_email();
                    if (!existingMembers.contains(key) && !memberExists(m.get_phone_number(), m.get_email())) {
                        if (insertMember(m)) {
                            success++;
                            existingMembers.add(key);
                        } else {
                            failed++;
                            System.out.println("Failed to insert: " + m.get_first_name());
                        }
                    } else {
                        failed++;
                        System.out.println("Skipped duplicate: " + m.get_first_name() + " " + m.get_last_name());
                    }

                } catch (Exception e) {
                    failed++;
                    System.out.println("Skipped invalid row: " + line);
                }
            }

            System.out.println("Imported: " + success);
            System.out.println("Failed/Skipped: " + failed);

        } catch (IOException e) {
            System.out.println("Import failed: " + e.getMessage());
            e.printStackTrace();
        }
    }

    public boolean insertMember(Member m) {
        String sql = """
        INSERT INTO members
        (first_name, last_name, date_of_birth, phone_number, email_address, membership_status, tithing_amount, is_baptized, is_married)
        VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?)
    """;

        try (Connection conn = getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            if (conn == null) {
                System.out.println("Database connection failed.");
                return false;
            }

            stmt.setString(1, m.get_first_name());
            stmt.setString(2, m.get_last_name());
            stmt.setString(3, m.get_date_of_birth());
            stmt.setString(4, m.get_phone_number());
            stmt.setString(5, m.get_email());
            stmt.setString(6, m.get_membership_status());
            stmt.setDouble(7, m.get_tithing_amount());
            stmt.setBoolean(8, m.is_baptized());
            stmt.setBoolean(9, m.is_married());

            stmt.executeUpdate();
            return true;

        } catch (SQLException e) {
            System.out.println("Insert failed: " + e.getMessage());
            return false;
        }
    }

    //Existence of member
    private boolean memberExists(String phone, String email) {
        String sql = "SELECT COUNT(*) FROM members WHERE phone_number = ? OR email_address = ?";

        try (Connection conn = getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setString(1, phone);
            stmt.setString(2, email);

            ResultSet rs = stmt.executeQuery();
            if (rs.next()) {
                return rs.getInt(1) > 0;
            }

        } catch (Exception e) {
            System.out.println("Error checking member: " + e.getMessage());
        }

        return false;
    }

    //Display member
    public void displayAllMembers() {
        List<Member> members = getAllMembers();

        if (members.isEmpty()) {
            System.out.println("No members found in the database.");
            return;
        }

        System.out.println("----- Members List -----");
        int displayId = 1;
        for (Member m : members) {
            System.out.printf(
                    "%d - %s %s - %s - %s - %s - %s - %.2f - %s - %s%n",
                    displayId++,            // display counter
                    m.get_first_name(),
                    m.get_last_name(),
                    m.get_date_of_birth(),
                    m.get_phone_number(),
                    m.get_email(),
                    m.get_membership_status(),  // added missing %s for status
                    m.get_tithing_amount(),
                    m.is_baptized() ? "Yes" : "No",
                    m.is_married() ? "Yes" : "No"
            );
        }
    }

    //Delete member
    public void deleteAllMembersGUI() {
        int confirm = JOptionPane.showConfirmDialog(
                null,
                "Do you want to delete ALL members?",
                "Confirm Delete",
                JOptionPane.YES_NO_OPTION
        );

        if (confirm != JOptionPane.YES_OPTION) {
            JOptionPane.showMessageDialog(null, "Operation cancelled.");
            return;
        }

        String deleteSql = "DELETE FROM members";
        String resetAutoIncrementSql = "ALTER TABLE members AUTO_INCREMENT = 1";

        try (Connection conn = getConnection();
             Statement stmt = conn.createStatement()) {

            if (conn == null) {
                JOptionPane.showMessageDialog(null, "Database connection failed.");
                return;
            }

            int rowsDeleted = stmt.executeUpdate(deleteSql);
            stmt.executeUpdate(resetAutoIncrementSql);

            JOptionPane.showMessageDialog(null, "All members deleted successfully! Rows affected: " + rowsDeleted);

        } catch (SQLException e) {
            JOptionPane.showMessageDialog(null, "Failed to delete all members: " + e.getMessage());
        }
    }
}