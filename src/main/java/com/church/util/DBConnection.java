package com.church.util;

import javax.swing.*;
import java.sql.Connection;
import java.sql.DriverManager;

public class DBConnection {

    private static String URL = "jdbc:mysql://localhost:3306/church_db?useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=UTC";
    private static String USER = "";
    private static String PASSWORD = "";
    private static Connection conn;
    public static Connection getConnection() {
        try {
            if (conn != null && !conn.isClosed()) {
                return conn;
            }

            if (USER.isEmpty() || PASSWORD.isEmpty()) {
                USER = JOptionPane.showInputDialog(null,
                        "Enter MySQL username:",
                        "Database Login",
                        JOptionPane.QUESTION_MESSAGE);

                JPasswordField pf = new JPasswordField();
                int okCxl = JOptionPane.showConfirmDialog(null, pf,
                        "Enter MySQL password:",
                        JOptionPane.OK_CANCEL_OPTION);

                if (okCxl != JOptionPane.OK_OPTION) {
                    return null;
                }

                PASSWORD = new String(pf.getPassword());
            }

            Class.forName("com.mysql.cj.jdbc.Driver");

            conn = DriverManager.getConnection(URL, USER, PASSWORD);

            System.out.println("DB connected successfully");

            return conn;

        } catch (Exception e) {
            JOptionPane.showMessageDialog(null,
                    "Connection Error: " + e.getMessage());
            System.exit(0); // STOP THE APPLICATION
            return null;
        }
    }}