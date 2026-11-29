package service;

import dao.ConnectionProvider;

import javax.swing.*;
import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.Statement;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;

public class ExpiryService {
    public static void checkExpiryDates() {
        try {
            LocalDate currentDate = LocalDate.now();

            // Define the expected format (yyyy-MM-dd)
            DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd");

            // Create the connection to the database
            Connection con = ConnectionProvider.getCon();
            Statement st = con.createStatement();

            // Execute the SQL query to fetch all medicines
            ResultSet rs = st.executeQuery("SELECT * FROM medicine");

            StringBuilder expiryAlertMessage = new StringBuilder();
            boolean isExpiryAlert = false;

            while (rs.next()) {
                // Retrieve the expiry date from the result set
                String expDateString = rs.getString("expdate");

                // Check if the expiry date is not null
                if (expDateString != null && !expDateString.isEmpty()) {
                    try {
                        // Parse the expiry date from the string to a LocalDate object
                        LocalDate expiryDate = LocalDate.parse(expDateString, formatter);

                        // Check if the medicine expires within the next 30 days
                        if (expiryDate.isBefore(currentDate.plusDays(30))) {
                            String medicineName = rs.getString("name");
                            expiryAlertMessage.append("Medicine: ").append(medicineName)
                                    .append(" - Expiry Date: ").append(expDateString).append("\n");
                            isExpiryAlert = true;
                        }
                    } catch (Exception e) {
                        // Handle any invalid date formats gracefully (skip invalid dates)
                        System.out.println("Invalid date format: " + expDateString);
                    }
                }
            }

            // Show the alert with medicines expiring soon
            if (isExpiryAlert) {
                JOptionPane.showMessageDialog(null, "The following medicines are expiring soon:\n" + expiryAlertMessage.toString(),
                        "Expiry Alerts", JOptionPane.WARNING_MESSAGE);
            } else {
                JOptionPane.showMessageDialog(null, "No medicines are expiring soon.", "Expiry Check", JOptionPane.INFORMATION_MESSAGE);
            }

            // Close the database connection
            st.close();
            con.close();
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
    public void checkLowStock() {
        try {
            Connection con = ConnectionProvider.getCon();
            Statement st = con.createStatement();
            int threshold = 10; // Low stock threshold
            ResultSet rs = st.executeQuery("SELECT name, quantity FROM medicine WHERE quantity < " + threshold);

            StringBuilder lowStockMedicines = new StringBuilder();
            while (rs.next()) {
                lowStockMedicines.append("Medicine: ").append(rs.getString("name"))
                        .append(", Stock: ").append(rs.getInt("quantity")).append("\n");
            }

            if (lowStockMedicines.length() > 0) {
                JOptionPane.showMessageDialog(null,
                        "Low Stock Alert!\nThe following medicines are low on stock:\n\n" + lowStockMedicines,
                        "Low Stock Alert", JOptionPane.WARNING_MESSAGE);
            }

            rs.close();
            st.close();
            con.close();
        } catch (Exception e) {
            JOptionPane.showMessageDialog(null, "Error checking low stock: " + e.getMessage());
        }
    }
}
