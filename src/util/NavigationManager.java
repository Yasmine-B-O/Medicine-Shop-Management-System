package util;

import view.*;
import javax.swing.JFrame;

public class NavigationManager {

    private static String currentUser = "";

    public static void setCurrentUser(String username) {
        currentUser = username;
    }

    public static String getCurrentUser() {
        return currentUser;
    }


    public static void showLogin(JFrame currentWindow) {
        if (currentWindow != null) currentWindow.dispose();
        new Login().setVisible(true);
    }

    public static void showAdminDashboard(JFrame currentWindow) {
        if (currentWindow != null) currentWindow.dispose();
        new AdminDashboard(currentUser).setVisible(true);
    }

    public static void showPharmacistDashboard(JFrame currentWindow) {
        if (currentWindow != null) currentWindow.dispose();
        new Pharmacists(currentUser).setVisible(true);
    }

    // --- Navigation secondaire (ne ferme pas le dashboard) ---

    public static void showAddUsers() { new AddUsers().setVisible(true); }
    public static void showViewUsers() { new ViewUser(currentUser).setVisible(true); }
    public static void showUpdateUsers() { new UpdateUser().setVisible(true); }
    public static void showProfile() { new Profile(currentUser).setVisible(true); }

    public static void showAddMedicine() { new AddMedicine().setVisible(true); }
    public static void showViewMedicine() { new ViewMedicine().setVisible(true); }
    public static void showUpdateMedicine() { new UpdateMedicine().setVisible(true); }
    public static void showSellMedicine() { new SellMedicine(currentUser).setVisible(true); }
    public static void showViewBill() { new ViewBill().setVisible(true); }
}
