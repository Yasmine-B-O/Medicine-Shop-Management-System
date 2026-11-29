package view;

import dao.MedicineDAO;
import model.Medicine;
import javax.swing.JOptionPane;
import javax.swing.table.DefaultTableModel;
import java.sql.SQLException;
import java.util.List;

public class ViewMedicine extends javax.swing.JFrame {

    public ViewMedicine() {
        initComponents();
        setLocationRelativeTo(null);
    }

    private void initComponents() {
        jTable1 = new javax.swing.JTable();
        javax.swing.JScrollPane scroll = new javax.swing.JScrollPane(jTable1);
        setLayout(new java.awt.BorderLayout());
        add(scroll, java.awt.BorderLayout.CENTER);

        jTable1.setModel(new javax.swing.table.DefaultTableModel(
                new Object [][] {}, new String [] {"ID", "Medicine ID", "Name", "Company", "Quantity", "Price", "Expdate"}
        ));

        setSize(850, 500);
    }

    private void formComponentShown(java.awt.event.ComponentEvent evt) {
        DefaultTableModel model = (DefaultTableModel) jTable1.getModel();
        model.setRowCount(0);
        try {
            List<Medicine> list = new MedicineDAO().findAll();
            for (Medicine m : list) {
                model.addRow(new Object[]{
                        m.getMedicinePk(), m.getUniqueId(), m.getName(),
                        m.getCompanyName(), m.getQuantity(), m.getPrice(), m.getExpDate()
                });
            }
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(null, "DB error: " + e.getMessage());
        }
    }

    private javax.swing.JTable jTable1;
}