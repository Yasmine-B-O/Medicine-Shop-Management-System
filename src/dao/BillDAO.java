package dao;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;


public class BillDAO {
    public List<Object[]> getAllBills() throws SQLException {
        List<Object[]> bills = new ArrayList<>();
        String sql = "SELECT billId, billDate, totalPaid, generatedBy FROM bill";
        try (Connection con = ConnectionProvider.getCon();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                bills.add(new Object[]{
                        rs.getString("billId"), rs.getString("billDate"),
                        rs.getString("totalPaid"), rs.getString("generatedBy")
                });
            }
        }
        return bills;
    }
}
