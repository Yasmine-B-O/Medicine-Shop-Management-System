/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package common;

import java.io.File;
import javax.swing.JOptionPane;
import dao.PharmacyUtils;
import java.awt.Desktop;

/**
 *
 * @author saswat
 */
public class OpenPdf {
    public static void openById(String Id) {
        try {
            // Construct the file path
            String filePath = PharmacyUtils.billPath + Id + ".pdf";
            File file = new File(filePath);

            // Check if the file exists at that exact location on the hard drive
            if (file.exists()) {
                // Use Desktop to open the file
                if (Desktop.isDesktopSupported()) {//checks if the current operating system supports the Desktop API
                    Desktop.getDesktop().open(file);//gets the instance of the Desktop class for the
                    //current environment then open the file
                } else {
                    JOptionPane.showMessageDialog(null, "Desktop operations are not supported on this system.");
                }
            } else {
                JOptionPane.showMessageDialog(null, "File does not exist at: " + file.getAbsolutePath());
            }
        } catch (Exception e) {
            JOptionPane.showMessageDialog(null, "Error opening file: " + e.getMessage());
        }
    }
}
