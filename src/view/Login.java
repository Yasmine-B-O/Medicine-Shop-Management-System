package view;

import dao.DAOFactory;
import model.Role;
import model.User;
import model.Medicine;
import service.ExpiryService;
import util.PasswordHasher;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import javax.swing.JOptionPane;
import util.NavigationManager;


public class Login extends javax.swing.JFrame {

    public Login() {
        initComponents();
        setLocationRelativeTo(null);
    }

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

        try {
            Optional<User> maybe = DAOFactory.getUserDAO().findByUsername(username);
            if (!maybe.isPresent() || !PasswordHasher.verify(password, maybe.get().getPassword())) {
                JOptionPane.showMessageDialog(null, "Incorrect username or password.");
                return;
            }

            User u = maybe.get();
            NavigationManager.setCurrentUser(u.getUsername());
            if (Role.ADMIN.equals(u.getUserRole())) {
                NavigationManager.showAdminDashboard(this);
            } else {
                NavigationManager.showPharmacistDashboard(this);
                showStockAlerts();
            }
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(null, "Could not reach the database: " + e.getMessage());
        }
    }


    /** Shows expiry and low-stock warnings to a pharmacist right after login. */
    private void showStockAlerts() {
        try {
            List<Medicine> all = DAOFactory.getMedicineDAO().findAll();
            LocalDate today = LocalDate.now();
            StringBuilder msg = new StringBuilder();
            appendSection(msg, "Already expired", ExpiryService.expired(all, today), false);
            appendSection(msg, "Expiring within " + ExpiryService.EXPIRY_WARNING_DAYS + " days",
                    ExpiryService.expiringSoon(all, today, ExpiryService.EXPIRY_WARNING_DAYS), false);
            appendSection(msg, "Low stock (below " + ExpiryService.LOW_STOCK_THRESHOLD + ")",
                    ExpiryService.lowStock(all, ExpiryService.LOW_STOCK_THRESHOLD), true);
            int invalid = ExpiryService.invalidExpiry(all).size();
            if (invalid > 0) {
                msg.append("\n").append(invalid).append(" medicine(s) have a missing or invalid expiry date.\n");
            }
            if (msg.length() > 0) {
                JOptionPane.showMessageDialog(null, msg.toString(), "Stock alerts", JOptionPane.WARNING_MESSAGE);
            }
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(null, "Could not check stock alerts: " + e.getMessage());
        }
    }

    private void appendSection(StringBuilder msg, String title, List<Medicine> medicines, boolean showQuantity) {
        if (medicines.isEmpty()) return;
        msg.append(title).append(":\n");
        for (Medicine m : medicines) {
            msg.append("  - ").append(m.getName());
            msg.append(showQuantity ? " (stock: " + m.getQuantity() + ")" : " (expires " + m.getExpDate() + ")");
            msg.append("\n");
        }
        msg.append("\n");
    }

    private void txtPasswordActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_txtPasswordActionPerformed

    }

    private void jButton2ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jButton2ActionPerformed

        int a = JOptionPane.showConfirmDialog(null,"Do you want to close the application","Select",JOptionPane.YES_NO_OPTION);
        if(a==0){
            System.exit(0);
        }
    }



    private javax.swing.JButton jButton1;
    private javax.swing.JButton jButton2;
    private javax.swing.JLabel jLabel1;
    private javax.swing.JLabel jLabel2;
    private javax.swing.JLabel jLabel3;
    private javax.swing.JLabel jLabel4;
    private javax.swing.JPasswordField txtPassword;
    private javax.swing.JTextField txtUsername;
}