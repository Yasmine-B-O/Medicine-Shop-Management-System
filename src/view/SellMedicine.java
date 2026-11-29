package view;

import dao.ConnectionProvider;
import dao.MedicineDAO;
import model.Medicine;
import service.BillExporter;
import service.CsvExporter;
import service.PdfExporter;

import javax.swing.JOptionPane;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.TableModel;
import java.sql.*;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;
import java.util.Optional;

public class SellMedicine extends javax.swing.JFrame {

    public String numberPattern = "^[0-9]*$";
    private int finalTotalPrice = 0;
    private String billId = "";
    private String username = "";

    public SellMedicine() {
        initComponents();
    }

    public SellMedicine(String tempUsername) {
        initComponents();
        username = tempUsername;
        setLocationRelativeTo(null);
    }

    private void medicineName(String nameOrUniqueId) {
        DefaultTableModel model = (DefaultTableModel) medicineTable.getModel();
        model.setRowCount(0);
        try {
            List<Medicine> list = new MedicineDAO().searchByNameOrId(nameOrUniqueId);
            for (Medicine m : list) {
                model.addRow(new Object[]{m.getUniqueId() + "- " + m.getName()});
            }
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(null, e);
        }
    }

    private void clearMedicineFields(){
        txtUniqueId.setText("");
        txtName.setText("");
        txtCompanyName.setText("");
        txtPricePerUnit.setText("");
        txtNoOfUnits.setText("");
        txtTotalPrice.setText("");
    }

    public String getUniqueID(String prefix){
        return prefix + System.nanoTime();
    }

    private void jButton1ActionPerformed(java.awt.event.ActionEvent evt) {
        dispose(); // Ferme proprement la fenêtre
    }

    private void txtPricePerUnitActionPerformed(java.awt.event.ActionEvent evt) {
        // Non utilisé
    }

    private void formComponentShown(java.awt.event.ComponentEvent evt) {
        medicineName("");
        txtUniqueId.setEditable(false);
        txtName.setEditable(false);
        txtCompanyName.setEditable(false);
        txtPricePerUnit.setEditable(false);
        txtTotalPrice.setEditable(false);
    }

    private void txtSearchKeyReleased(java.awt.event.KeyEvent evt) {
        String search = txtSearch.getText();
        medicineName(search);
    }

    private void medicineTableMouseClicked(java.awt.event.MouseEvent evt) {
        try {
            int index = medicineTable.getSelectedRow();
            TableModel model = medicineTable.getModel();
            String nameOrUniqueId = model.getValueAt(index, 0).toString();
            String[] uniqueId = nameOrUniqueId.split("-", 0);

            if (uniqueId.length >= 2) {
                Optional<Medicine> maybe = new MedicineDAO().findByUniqueId(uniqueId[0].trim());
                if (maybe.isPresent()) {
                    Medicine m = maybe.get();
                    txtUniqueId.setText(m.getUniqueId());
                    txtName.setText(m.getName());
                    txtCompanyName.setText(m.getCompanyName());
                    txtPricePerUnit.setText(String.valueOf(m.getPrice()));
                    txtNoOfUnits.setText("");
                    txtTotalPrice.setText("");
                }
            } else {
                JOptionPane.showMessageDialog(null, "Invalid format for Name or Unique ID!");
            }
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(null, "DB error: " + e.getMessage());
        }
    }

    private void btnAddToCartKeyReleased(java.awt.event.KeyEvent evt) {
        // Non utilisé
    }

    private void txtNoOfUnitsKeyReleased(java.awt.event.KeyEvent evt) {
        String noOfUnits = txtNoOfUnits.getText();
        if(!noOfUnits.equals("")){
            String price = txtPricePerUnit.getText();
            if(!noOfUnits.matches(numberPattern)){
                JOptionPane.showMessageDialog(null,"Number of units field is invalid.");
                return;
            }
            int totalPrice = Integer.parseInt(noOfUnits) * Integer.parseInt(price);
            txtTotalPrice.setText(String.valueOf(totalPrice));
        }
        else{
            txtTotalPrice.setText("");
        }
    }

    private void btnAddToCartActionPerformed(java.awt.event.ActionEvent evt) {
        String noOfUnits = txtNoOfUnits.getText();
        String uniqueID = txtUniqueId.getText();

        if (!noOfUnits.equals("") && !uniqueID.equals("")) {
            String name = txtName.getText();
            String companyName = txtCompanyName.getText();
            String pricePerUnit = txtPricePerUnit.getText();
            String totalPrice = txtTotalPrice.getText();
            int checkStock = 0;
            int checkMedicineAlreadyExistInCart = 0;

            try {
                Optional<Medicine> maybe = new MedicineDAO().findByUniqueId(uniqueID);
                if (maybe.isPresent() && maybe.get().getQuantity() >= Integer.parseInt(noOfUnits)) {
                    checkStock = 1;
                } else if (maybe.isPresent()) {
                    JOptionPane.showMessageDialog(null, "Out of stock. Only " + maybe.get().getQuantity() + " left.");
                }
            } catch (SQLException e) {
                JOptionPane.showMessageDialog(null, e);
            }

            if (checkStock == 1) {
                DefaultTableModel dtm = (DefaultTableModel) cartTable.getModel();

                // Check if already in cart
                if (cartTable.getRowCount() != 0) {
                    for (int i = 0; i < cartTable.getRowCount(); i++) {
                        if (dtm.getValueAt(i, 0).toString().equals(uniqueID)) {
                            checkMedicineAlreadyExistInCart = 1;
                            JOptionPane.showMessageDialog(null, "Medicine already exists in cart");
                            break;
                        }
                    }
                }

                // Add to cart
                if (checkMedicineAlreadyExistInCart == 0) {
                    dtm.addRow(new Object[]{uniqueID, name, companyName, pricePerUnit, noOfUnits, totalPrice});
                    finalTotalPrice = finalTotalPrice + Integer.parseInt(totalPrice);
                    lblFinalTotalPrice.setText(String.valueOf(finalTotalPrice));
                    JOptionPane.showMessageDialog(null, "Added Successfully");
                }
                clearMedicineFields();
            }
        } else {
            JOptionPane.showMessageDialog(null, "No. of Units and Medicine ID field are required.");
        }
    }

    private void cartTableMouseClicked(java.awt.event.MouseEvent evt) {
        int index = cartTable.getSelectedRow();
        int a = JOptionPane.showConfirmDialog(null, "Do you want to remove this Medicine", "Select", JOptionPane.YES_NO_OPTION);
        if (a == 0) {
            TableModel model = cartTable.getModel();
            String total = model.getValueAt(index, 5).toString();
            finalTotalPrice = finalTotalPrice - Integer.parseInt(total);
            lblFinalTotalPrice.setText(String.valueOf(finalTotalPrice));
            ((DefaultTableModel) cartTable.getModel()).removeRow(index);
        }
    }

    private void jButton3ActionPerformed(java.awt.event.ActionEvent evt) {
        if (finalTotalPrice != 0) {
            billId = getUniqueID("Bill-");

            String[] paymentOptions = {"Cash", "Credit Card", "Debit Card", "UPI", "Net Banking"};
            String paymentMode = (String) JOptionPane.showInputDialog(null, "Select Payment Mode:", "Payment", JOptionPane.QUESTION_MESSAGE, null, paymentOptions, paymentOptions[0]);
            if(paymentMode == null){
                return;
            }
            String transactionId = "N/A";

            if (!paymentMode.equals("Cash")) {
                transactionId = JOptionPane.showInputDialog("Enter Transaction ID:");
                if (transactionId == null || transactionId.trim().isEmpty()) {
                    JOptionPane.showMessageDialog(null, "Transaction ID required for " + paymentMode);
                    return;
                }
            }

            // TRANSACTION DATABASE
            Connection con = null;
            try {
                con = ConnectionProvider.getCon();
                con.setAutoCommit(false);

                // 1. Update Stock (CORRIGÉ : on utilise PreparedStatement)
                PreparedStatement psUpdate = con.prepareStatement("UPDATE medicine SET quantity = quantity - ? WHERE uniqueID = ?");
                for (int i = 0; i < cartTable.getRowCount(); i++) {
                    psUpdate.setInt(1, Integer.parseInt(cartTable.getValueAt(i, 4).toString()));
                    psUpdate.setString(2, cartTable.getValueAt(i, 0).toString());
                    psUpdate.executeUpdate();
                }

                // 2. Insert Bill
                PreparedStatement psBill = con.prepareStatement("INSERT INTO bill(billId, billDate, totalPaid, generatedBy, paymentMode, transactionId) VALUES (?,?,?,?,?,?)");
                psBill.setString(1, billId);
                psBill.setString(2, new SimpleDateFormat("dd-MM-yyyy").format(new Date()));
                psBill.setInt(3, finalTotalPrice);
                psBill.setString(4, username);
                psBill.setString(5, paymentMode);
                psBill.setString(6, transactionId);
                psBill.executeUpdate();

                con.commit();
            } catch (Exception e) {
                if (con != null) {
                    try {
                        con.rollback();
                        JOptionPane.showMessageDialog(null, "Erreur lors de la vente, tout a été annulé.");
                    } catch (SQLException ex) { }
                }
                return;
            } finally {
                if (con != null) {
                    try { con.setAutoCommit(true); con.close(); } catch (SQLException ex) { }
                }
            }

            // EXPORTATION (Design Pattern Strategy)
            List<BillExporter> exporters = List.of(new PdfExporter(), new CsvExporter());
            for (BillExporter exporter : exporters) {
                exporter.export(billId, finalTotalPrice, username, paymentMode, transactionId, cartTable.getModel());
            }

            dispose();
            new SellMedicine(username).setVisible(true);
        } else {
            JOptionPane.showMessageDialog(null, "Please add some medicine to cart");
        }
    }

    public static void main(String args[]) {
        try {
            for (javax.swing.UIManager.LookAndFeelInfo info : javax.swing.UIManager.getInstalledLookAndFeels()) {
                if ("Nimbus".equals(info.getName())) {
                    javax.swing.UIManager.setLookAndFeel(info.getClassName());
                    break;
                }
            }
        } catch (Exception ex) {
            java.util.logging.Logger.getLogger(SellMedicine.class.getName()).log(java.util.logging.Level.SEVERE, null, ex);
        }

        java.awt.EventQueue.invokeLater(new Runnable() {
            public void run() {
                new SellMedicine().setVisible(true);
            }
        });
    }
    private void initComponents() {
        jLabel1 = new javax.swing.JLabel();
        jSeparator1 = new javax.swing.JSeparator();
        jButton1 = new javax.swing.JButton();
        jLabel2 = new javax.swing.JLabel();
        txtSearch = new javax.swing.JTextField();
        jScrollPane1 = new javax.swing.JScrollPane();
        medicineTable = new javax.swing.JTable();
        jLabel3 = new javax.swing.JLabel();
        txtUniqueId = new javax.swing.JTextField();
        jLabel4 = new javax.swing.JLabel();
        txtName = new javax.swing.JTextField();
        jLabel5 = new javax.swing.JLabel();
        txtCompanyName = new javax.swing.JTextField();
        jLabel6 = new javax.swing.JLabel();
        txtPricePerUnit = new javax.swing.JTextField();
        jLabel7 = new javax.swing.JLabel();
        txtNoOfUnits = new javax.swing.JTextField();
        jLabel8 = new javax.swing.JLabel();
        txtTotalPrice = new javax.swing.JTextField();
        btnAddToCart = new javax.swing.JButton();
        jScrollPane2 = new javax.swing.JScrollPane();
        cartTable = new javax.swing.JTable();
        jLabel9 = new javax.swing.JLabel();
        lblFinalTotalPrice = new javax.swing.JLabel();
        jButton3 = new javax.swing.JButton();
        jLabel12 = new javax.swing.JLabel();

        setDefaultCloseOperation(javax.swing.WindowConstants.EXIT_ON_CLOSE);
        setUndecorated(true);
        setSize(1366, 768);
        getContentPane().setLayout(null);

        addComponentListener(new java.awt.event.ComponentAdapter() {
            @Override
            public void componentShown(java.awt.event.ComponentEvent evt) {
                formComponentShown(evt);
            }
        });

        jLabel1.setFont(new java.awt.Font("Segoe UI", java.awt.Font.BOLD, 36));
        jLabel1.setForeground(new java.awt.Color(255, 255, 255));
        jLabel1.setText("Sell Medicine");
        getContentPane().add(jLabel1);
        jLabel1.setBounds(625, 6, 224, 48);

        getContentPane().add(jSeparator1);
        jSeparator1.setBounds(0, 60, 1366, 10);

        jButton1.setIcon(new javax.swing.ImageIcon(getClass().getResource("/images/close.png")));
        jButton1.addActionListener(this::jButton1ActionPerformed);
        getContentPane().add(jButton1);
        jButton1.setBounds(1334, 6, 26, 26);

        jLabel2.setFont(new java.awt.Font("Segoe UI", java.awt.Font.BOLD, 14));
        jLabel2.setForeground(new java.awt.Color(255, 255, 255));
        jLabel2.setText("Search");
        getContentPane().add(jLabel2);
        jLabel2.setBounds(260, 70, 47, 20);

        txtSearch.setFont(new java.awt.Font("Segoe UI", java.awt.Font.BOLD, 14));
        txtSearch.addKeyListener(new java.awt.event.KeyAdapter() {
            @Override
            public void keyReleased(java.awt.event.KeyEvent evt) {
                txtSearchKeyReleased(evt);
            }
        });
        getContentPane().add(txtSearch);
        txtSearch.setBounds(130, 110, 300, 26);

        medicineTable.setFont(new java.awt.Font("Segoe UI", java.awt.Font.BOLD, 14));
        medicineTable.setModel(new javax.swing.table.DefaultTableModel(
                new Object[][]{},
                new String[]{"Medicines"}
        ));
        medicineTable.addMouseListener(new java.awt.event.MouseAdapter() {
            @Override
            public void mouseClicked(java.awt.event.MouseEvent evt) {
                medicineTableMouseClicked(evt);
            }
        });
        jScrollPane1.setViewportView(medicineTable);
        getContentPane().add(jScrollPane1);
        jScrollPane1.setBounds(130, 160, 300, 560);

        jLabel3.setFont(new java.awt.Font("Segoe UI", java.awt.Font.BOLD, 14));
        jLabel3.setForeground(new java.awt.Color(255, 255, 255));
        jLabel3.setText("Medicine ID");
        getContentPane().add(jLabel3);
        jLabel3.setBounds(570, 70, 82, 20);

        getContentPane().add(txtUniqueId);
        txtUniqueId.setBounds(570, 110, 300, 22);

        jLabel4.setFont(new java.awt.Font("Segoe UI", java.awt.Font.BOLD, 14));
        jLabel4.setForeground(new java.awt.Color(255, 255, 255));
        jLabel4.setText("Name");
        getContentPane().add(jLabel4);
        jLabel4.setBounds(570, 170, 41, 20);

        txtName.setFont(new java.awt.Font("Segoe UI", java.awt.Font.BOLD, 14));
        getContentPane().add(txtName);
        txtName.setBounds(570, 200, 300, 26);

        jLabel5.setFont(new java.awt.Font("Segoe UI", java.awt.Font.BOLD, 14));
        jLabel5.setForeground(new java.awt.Color(255, 255, 255));
        jLabel5.setText("Company Name");
        getContentPane().add(jLabel5);
        jLabel5.setBounds(570, 280, 108, 20);

        txtCompanyName.setFont(new java.awt.Font("Segoe UI", java.awt.Font.BOLD, 14));
        getContentPane().add(txtCompanyName);
        txtCompanyName.setBounds(570, 320, 300, 26);

        jLabel6.setFont(new java.awt.Font("Segoe UI", java.awt.Font.BOLD, 14));
        jLabel6.setForeground(new java.awt.Color(255, 255, 255));
        jLabel6.setText("Price Per Unit");
        getContentPane().add(jLabel6);
        jLabel6.setBounds(970, 70, 96, 20);

        txtPricePerUnit.setFont(new java.awt.Font("Segoe UI", java.awt.Font.BOLD, 14));
        txtPricePerUnit.addActionListener(this::txtPricePerUnitActionPerformed);
        getContentPane().add(txtPricePerUnit);
        txtPricePerUnit.setBounds(970, 110, 300, 26);

        jLabel7.setFont(new java.awt.Font("Segoe UI", java.awt.Font.BOLD, 14));
        jLabel7.setForeground(new java.awt.Color(255, 255, 255));
        jLabel7.setText("No. Of Units");
        getContentPane().add(jLabel7);
        jLabel7.setBounds(970, 180, 88, 20);

        txtNoOfUnits.setFont(new java.awt.Font("Segoe UI", java.awt.Font.BOLD, 14));
        txtNoOfUnits.addKeyListener(new java.awt.event.KeyAdapter() {
            @Override
            public void keyReleased(java.awt.event.KeyEvent evt) {
                txtNoOfUnitsKeyReleased(evt);
            }
        });
        getContentPane().add(txtNoOfUnits);
        txtNoOfUnits.setBounds(970, 210, 300, 26);

        jLabel8.setFont(new java.awt.Font("Segoe UI", java.awt.Font.BOLD, 14));
        jLabel8.setForeground(new java.awt.Color(255, 255, 255));
        jLabel8.setText("Total Price");
        getContentPane().add(jLabel8);
        jLabel8.setBounds(970, 280, 75, 20);

        txtTotalPrice.setFont(new java.awt.Font("Segoe UI", java.awt.Font.BOLD, 14));
        getContentPane().add(txtTotalPrice);
        txtTotalPrice.setBounds(970, 320, 300, 26);

        btnAddToCart.setFont(new java.awt.Font("Segoe UI", java.awt.Font.BOLD, 14));
        btnAddToCart.setIcon(new javax.swing.ImageIcon(getClass().getResource("/images/add to cart.png")));
        btnAddToCart.setText("Add To Cart");
        btnAddToCart.addActionListener(this::btnAddToCartActionPerformed);
        btnAddToCart.addKeyListener(new java.awt.event.KeyAdapter() {
            @Override
            public void keyReleased(java.awt.event.KeyEvent evt) {
                btnAddToCartKeyReleased(evt);
            }
        });
        getContentPane().add(btnAddToCart);
        btnAddToCart.setBounds(1130, 360, 140, 33);

        cartTable.setModel(new javax.swing.table.DefaultTableModel(
                new Object[][]{},
                new String[]{
                        "Medicine ID", "Name", "Company Name", "Price Per Units", "No.of Units", "Total Price"
                }
        ));
        cartTable.addMouseListener(new java.awt.event.MouseAdapter() {
            @Override
            public void mouseClicked(java.awt.event.MouseEvent evt) {
                cartTableMouseClicked(evt);
            }
        });
        jScrollPane2.setViewportView(cartTable);
        getContentPane().add(jScrollPane2);
        jScrollPane2.setBounds(560, 410, 701, 288);

        jLabel9.setFont(new java.awt.Font("Segoe UI", java.awt.Font.BOLD, 24));
        jLabel9.setForeground(new java.awt.Color(255, 255, 255));
        jLabel9.setText("RS:");
        getContentPane().add(jLabel9);
        jLabel9.setBounds(840, 710, 40, 32);

        lblFinalTotalPrice.setFont(new java.awt.Font("Segoe UI", java.awt.Font.BOLD, 24));
        lblFinalTotalPrice.setForeground(new java.awt.Color(255, 255, 255));
        lblFinalTotalPrice.setText("00");
        getContentPane().add(lblFinalTotalPrice);
        lblFinalTotalPrice.setBounds(880, 710, 120, 32);

        jButton3.setFont(new java.awt.Font("Segoe UI", java.awt.Font.BOLD, 14));
        jButton3.setIcon(new javax.swing.ImageIcon(getClass().getResource("/images/generate bill & print.png")));
        jButton3.setText("Buy & Print");
        jButton3.addActionListener(this::jButton3ActionPerformed);
        getContentPane().add(jButton3);
        jButton3.setBounds(1130, 710, 140, 33);

        jLabel12.setIcon(new javax.swing.ImageIcon(getClass().getResource("/images/adminDashboardBackground.png")));
        getContentPane().add(jLabel12);
        jLabel12.setBounds(10, 0, 1366, 768);

        pack();
    }

    // Variables declaration
    private javax.swing.JButton btnAddToCart;
    private javax.swing.JTable cartTable;
    private javax.swing.JButton jButton1;
    private javax.swing.JButton jButton3;
    private javax.swing.JLabel jLabel1;
    private javax.swing.JLabel jLabel12;
    private javax.swing.JLabel jLabel2;
    private javax.swing.JLabel jLabel3;
    private javax.swing.JLabel jLabel4;
    private javax.swing.JLabel jLabel5;
    private javax.swing.JLabel jLabel6;
    private javax.swing.JLabel jLabel7;
    private javax.swing.JLabel jLabel8;
    private javax.swing.JLabel jLabel9;
    private javax.swing.JScrollPane jScrollPane1;
    private javax.swing.JScrollPane jScrollPane2;
    private javax.swing.JSeparator jSeparator1;
    private javax.swing.JLabel lblFinalTotalPrice;
    private javax.swing.JTable medicineTable;
    private javax.swing.JTextField txtCompanyName;
    private javax.swing.JTextField txtName;
    private javax.swing.JTextField txtNoOfUnits;
    private javax.swing.JTextField txtPricePerUnit;
    private javax.swing.JTextField txtSearch;
    private javax.swing.JTextField txtTotalPrice;
    private javax.swing.JTextField txtUniqueId;
}