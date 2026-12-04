package dao;

import model.Medicine;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class MedicineDAO {

    public void insert(Medicine m) throws SQLException {
        String sql = "INSERT INTO medicine (uniqueID, name, companyName, quantity, price, expdate) VALUES (?,?,?,?,?,?)";
        try (Connection con = ConnectionProvider.getCon();
             PreparedStatement ps = con.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {

            ps.setString(1, m.getUniqueId());
            ps.setString(2, m.getName());
            ps.setString(3, m.getCompanyName());
            ps.setLong(4, m.getQuantity());
            ps.setLong(5, m.getPrice());
            ps.setString(6, m.getExpDate());
            ps.executeUpdate();

            try (ResultSet keys = ps.getGeneratedKeys()) {
                if (keys.next()) m.setMedicinePk(keys.getInt(1));
            }
        }
    }

    public Optional<Medicine> findByUniqueId(String uniqueId) throws SQLException {
        String sql = "SELECT medicine_pk, uniqueID, name, companyName, quantity, price, expdate FROM medicine WHERE uniqueID = ?";
        try (Connection con = ConnectionProvider.getCon();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, uniqueId);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? Optional.of(map(rs)) : Optional.empty();
            }
        }
    }

    public void update(Medicine m) throws SQLException {
        String sql = "UPDATE medicine SET name=?, companyName=?, quantity=?, price=? WHERE uniqueID=?";
        try (Connection con = ConnectionProvider.getCon();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, m.getName());
            ps.setString(2, m.getCompanyName());
            ps.setLong(3, m.getQuantity());
            ps.setLong(4, m.getPrice());
            ps.setString(5, m.getUniqueId());
            ps.executeUpdate();
        }
    }

    public List<Medicine> findAll() throws SQLException {
        String sql = "SELECT medicine_pk, uniqueID, name, companyName, quantity, price, expdate FROM medicine ORDER BY name ASC";
        List<Medicine> list = new ArrayList<>();
        try (Connection con = ConnectionProvider.getCon();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) list.add(map(rs));
        }
        return list;
    }

    public List<Medicine> searchByNameOrId(String query) throws SQLException {
        String sql = "SELECT medicine_pk, uniqueID, name, companyName, quantity, price, expdate FROM medicine WHERE name LIKE ? OR uniqueID LIKE ?";
        List<Medicine> list = new ArrayList<>();
        try (Connection con = ConnectionProvider.getCon();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, query + "%");
            ps.setString(2, query + "%");
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) list.add(map(rs));
            }
        }
        return list;
    }

    private Medicine map(ResultSet rs) throws SQLException {
        Medicine m = new Medicine();
        m.setMedicinePk(rs.getInt("medicine_pk"));
        m.setUniqueId(rs.getString("uniqueID"));
        m.setName(rs.getString("name"));
        m.setCompanyName(rs.getString("companyName"));
        m.setQuantity(rs.getLong("quantity"));
        m.setPrice(rs.getLong("price"));
        m.setExpDate(rs.getString("expdate"));
        return m;
    }

}
