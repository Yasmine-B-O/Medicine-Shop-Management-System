package service;

import dao.ConnectionProvider;
import model.CartItem;
import java.sql.*;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;
import java.util.UUID;

public class SalesService {

    public long calculateTotal(List<CartItem> cart) {
        long total = 0;
        for (CartItem item : cart) {
            total += item.getTotalPrice();
        }
        return total;
    }

    public String processSale(List<CartItem> cart, String username, String paymentMode, String transactionId) throws Exception {
        String billId = "Bill-" + UUID.randomUUID().toString().substring(0, 8);
        long finalTotal = calculateTotal(cart);

        try (Connection con = ConnectionProvider.getCon()) {
            con.setAutoCommit(false); // DÉBUT TRANSACTION

            // 1. Mise à jour du stock (avec vérification stricte)
            String updateSql = "UPDATE medicine SET quantity = quantity - ? WHERE uniqueID = ? AND quantity >= ?";
            try (PreparedStatement psUpdate = con.prepareStatement(updateSql)) {
                for (CartItem item : cart) {
                    psUpdate.setInt(1, item.getQuantity());
                    psUpdate.setString(2, item.getMedicine().getUniqueId());
                    psUpdate.setInt(3, item.getQuantity());

                    if (psUpdate.executeUpdate() != 1) {
                        throw new SQLException("Stock insuffisant pour : " + item.getMedicine().getName());
                    }
                }
            }

            // 2. Insertion de la facture
            String billSql = "INSERT INTO bill(billId, billDate, totalPaid, generatedBy, paymentMode, transactionId) VALUES (?,?,?,?,?,?)";
            try (PreparedStatement psBill = con.prepareStatement(billSql)) {
                psBill.setString(1, billId);
                psBill.setString(2, new SimpleDateFormat("dd-MM-yyyy").format(new Date()));
                psBill.setLong(3, finalTotal);
                psBill.setString(4, username);
                psBill.setString(5, paymentMode);
                psBill.setString(6, transactionId);
                psBill.executeUpdate();
            }

            con.commit(); // VALIDATION
            return billId;

        } catch (Exception e) {
            throw new Exception("Vente annulée, aucune modification effectuée : " + e.getMessage());
        }
    }
}