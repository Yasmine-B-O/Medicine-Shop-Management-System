package view;

import dao.ConnectionProvider;
import javax.swing.JOptionPane;
import java.sql.*;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import dao.UserDAO;
import model.User;
import java.util.Optional;



public class Login extends javax.swing.JFrame {

    public Login() {
        initComponents();
        setLocationRelativeTo(null);
    }


    
    public class MedicineExpiryChecker {

    public static void checkExpiryDates() {
        try {
            // Get the current date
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
    
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {

        jLabel1 = new javax.swing.JLabel();
        jLabel2 = new javax.swing.JLabel();
        jLabel3 = new javax.swing.JLabel();
        txtUsername = new javax.swing.JTextField();
        txtPassword = new javax.swing.JPasswordField();
        jButton1 = new javax.swing.JButton();
        jButton2 = new javax.swing.JButton();
        jLabel4 = new javax.swing.JLabel();

        setDefaultCloseOperation(javax.swing.WindowConstants.EXIT_ON_CLOSE);
        setUndecorated(true);
        getContentPane().setLayout(new org.netbeans.lib.awtextra.AbsoluteLayout());

        jLabel1.setFont(new java.awt.Font("Segoe UI", 1, 36)); // NOI18N
        jLabel1.setForeground(new java.awt.Color(255, 255, 255));
        jLabel1.setText("Login");
        getContentPane().add(jLabel1, new org.netbeans.lib.awtextra.AbsoluteConstraints(880, 240, -1, -1));

        jLabel2.setFont(new java.awt.Font("Segoe UI", 1, 18)); // NOI18N
        jLabel2.setForeground(new java.awt.Color(255, 255, 255));
        jLabel2.setText("Username");
        getContentPane().add(jLabel2, new org.netbeans.lib.awtextra.AbsoluteConstraints(680, 300, -1, -1));

        jLabel3.setFont(new java.awt.Font("Segoe UI", 1, 18)); // NOI18N
        jLabel3.setForeground(new java.awt.Color(255, 255, 255));
        jLabel3.setText("Password");
        getContentPane().add(jLabel3, new org.netbeans.lib.awtextra.AbsoluteConstraints(680, 350, -1, -1));

        txtUsername.setFont(new java.awt.Font("Segoe UI", 1, 18)); // NOI18N
        getContentPane().add(txtUsername, new org.netbeans.lib.awtextra.AbsoluteConstraints(780, 300, 300, -1));

        txtPassword.setFont(new java.awt.Font("Segoe UI", 1, 18)); // NOI18N
        txtPassword.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                txtPasswordActionPerformed(evt);
            }
        });
        getContentPane().add(txtPassword, new org.netbeans.lib.awtextra.AbsoluteConstraints(780, 350, 300, -1));

        jButton1.setFont(new java.awt.Font("Segoe UI", 1, 18)); // NOI18N
        jButton1.setIcon(new javax.swing.ImageIcon(getClass().getResource("/images/login.png"))); // NOI18N
        jButton1.setText("Login");
        jButton1.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                jButton1ActionPerformed(evt);
            }
        });
        getContentPane().add(jButton1, new org.netbeans.lib.awtextra.AbsoluteConstraints(780, 410, -1, -1));

        jButton2.setIcon(new javax.swing.ImageIcon(getClass().getResource("/images/close.png"))); // NOI18N
        jButton2.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                jButton2ActionPerformed(evt);
            }
        });
        getContentPane().add(jButton2, new org.netbeans.lib.awtextra.AbsoluteConstraints(1292, 24, -1, -1));

        jLabel4.setForeground(new java.awt.Color(255, 255, 255));
        jLabel4.setIcon(new javax.swing.ImageIcon(getClass().getResource("/images/login_background.PNG"))); // NOI18N
        getContentPane().add(jLabel4, new org.netbeans.lib.awtextra.AbsoluteConstraints(0, -40, 1366, 768));

        pack();
    }// </editor-fold>//GEN-END:initComponents

    private void jButton1ActionPerformed(java.awt.event.ActionEvent evt) {
        String username = txtUsername.getText().trim();
        String password = new String(txtPassword.getPassword());

        if (username.isEmpty() || password.isEmpty()) {
            JOptionPane.showMessageDialog(null, "Username and password are required.");
            return;
        }

        // --- Admin shortcut (kept for now; Day 7 will seed an Admin user in DB instead) ---
        if ("Admin".equals(username)) {
            if ("admin".equals(password)) {
                setVisible(false);
                new AdminDashboard(username).setVisible(true);   // pass username!
                return;
            }
            JOptionPane.showMessageDialog(null, "Incorrect password for Admin.");
            return;
        }

        try {
            UserDAO dao = new UserDAO();
            Optional<User> maybe = dao.authenticate(username, password, "Pharmacist");
            if (maybe.isEmpty()) {
                JOptionPane.showMessageDialog(null, "Incorrect username or password for Pharmacist.");
                return;
            }
            User u = maybe.get();
            setVisible(false);
            new Pharmacists(u.getUsername()).setVisible(true);

            MedicineExpiryChecker checker = new MedicineExpiryChecker();
            checker.checkExpiryDates();
            checker.checkLowStock();
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(null, "DB error: " + e.getMessage());
        }
    }

    private void txtPasswordActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_txtPasswordActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_txtPasswordActionPerformed

    private void jButton2ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jButton2ActionPerformed
        // TODO add your handling code here:
        int a = JOptionPane.showConfirmDialog(null,"Do you want to close the application","Select",JOptionPane.YES_NO_OPTION);
        if(a==0){
            System.exit(0);
        }
    }//GEN-LAST:event_jButton2ActionPerformed

    /**
     * @param args the command line arguments
     */
    public static void main(String args[]) {
        /* Set the Nimbus look and feel */
        //<editor-fold defaultstate="collapsed" desc=" Look and feel setting code (optional) ">
        /* If Nimbus (introduced in Java SE 6) is not available, stay with the default look and feel.
         * For details see http://download.oracle.com/javase/tutorial/uiswing/lookandfeel/plaf.html 
         */
        try {
            for (javax.swing.UIManager.LookAndFeelInfo info : javax.swing.UIManager.getInstalledLookAndFeels()) {
                if ("Nimbus".equals(info.getName())) {
                    javax.swing.UIManager.setLookAndFeel(info.getClassName());
                    break;
                }
            }
        } catch (ClassNotFoundException ex) {
            java.util.logging.Logger.getLogger(Login.class.getName()).log(java.util.logging.Level.SEVERE, null, ex);
        } catch (InstantiationException ex) {
            java.util.logging.Logger.getLogger(Login.class.getName()).log(java.util.logging.Level.SEVERE, null, ex);
        } catch (IllegalAccessException ex) {
            java.util.logging.Logger.getLogger(Login.class.getName()).log(java.util.logging.Level.SEVERE, null, ex);
        } catch (javax.swing.UnsupportedLookAndFeelException ex) {
            java.util.logging.Logger.getLogger(Login.class.getName()).log(java.util.logging.Level.SEVERE, null, ex);
        }
        //</editor-fold>

        /* Create and display the form */
        java.awt.EventQueue.invokeLater(new Runnable() {
            public void run() {
                new Login().setVisible(true);
            }
        });
    }

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JButton jButton1;
    private javax.swing.JButton jButton2;
    private javax.swing.JLabel jLabel1;
    private javax.swing.JLabel jLabel2;
    private javax.swing.JLabel jLabel3;
    private javax.swing.JLabel jLabel4;
    private javax.swing.JPasswordField txtPassword;
    private javax.swing.JTextField txtUsername;
    // End of variables declaration//GEN-END:variables
}