package view;

import util.NavigationManager;
import javax.swing.JOptionPane;
import javax.swing.JFrame;

public abstract class BaseDashboard extends javax.swing.JFrame {

    protected String username = "";

    public BaseDashboard(String username) {
        this.username = username;
    }

    protected void handleLogout() {
        int a = JOptionPane.showConfirmDialog(null, "Do you want to Logout", "Select", JOptionPane.YES_NO_OPTION);
        if (a == 0) {
            NavigationManager.showLogin(this);
        }
    }

    protected void handleExit() {
        int a = JOptionPane.showConfirmDialog(null, "Do you want to Close Application", "Select", JOptionPane.YES_NO_OPTION);
        if (a == 0) {
            System.exit(0);
        }
    }
}