package main;

import javax.swing.UIManager;
import view.Login;
//UIManager is the class that manages the choice
public class MedicineShopManagementSystem {

    public static void main(String[] args) {
        // Optional: Nimbus look and feel (this is the block NetBeans put in each view's main)
        try {
            for (UIManager.LookAndFeelInfo info : UIManager.getInstalledLookAndFeels()) {
                if ("Nimbus".equals(info.getName())) {
                    UIManager.setLookAndFeel(info.getClassName());
                    break;
                }
            }
        } catch (Exception e) {
            // keep the default look and feel
        }

        java.awt.EventQueue.invokeLater(() -> new Login().setVisible(true));
    }
}
