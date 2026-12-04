package dao;

import model.User;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class UserDAO {

    public void insert(User u) throws SQLException {
        String sql = "INSERT INTO appuser " +
                "(userRole, name, dob, mobileNumber, email, username, password, address) " +
                "VALUES (?,?,?,?,?,?,?,?)";
        try (Connection con = ConnectionProvider.getCon();
             PreparedStatement ps = con.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {

            ps.setString(1, u.getUserRole());
            ps.setString(2, u.getName());
            ps.setString(3, u.getDob());
            ps.setString(4, u.getMobileNumber());
            ps.setString(5, u.getEmail());
            ps.setString(6, u.getUsername());
            ps.setString(7, u.getPassword());
            ps.setString(8, u.getAddress());
            ps.executeUpdate();

            try (ResultSet keys = ps.getGeneratedKeys()) {
                if (keys.next()) u.setAppuserId(keys.getInt(1));
            }
        }
    }

    public Optional<User> findByUsername(String username) throws SQLException {
        String sql = "SELECT appuser_pk, userRole, name, dob, mobileNumber, email, username, password, address FROM appuser WHERE username = ?";
        try (Connection con = ConnectionProvider.getCon();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, username);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? Optional.of(map(rs)) : Optional.empty();
            }
        }
    }

    public boolean usernameExists(String username) throws SQLException {
        String sql = "SELECT 1 FROM appuser WHERE username = ? LIMIT 1";
        try (Connection con = ConnectionProvider.getCon();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, username);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next();
            }
        }
    }



    public List<User> findAll() throws SQLException {
        String sql = "SELECT appuser_pk, userRole, name, dob, mobileNumber, email, username, address FROM appuser ORDER BY name";
        List<User> users = new ArrayList<>();
        try (Connection con = ConnectionProvider.getCon();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) users.add(map(rs, false));
        }
        return users;
    }

    public boolean update(User u) throws SQLException {
        String sql = "UPDATE appuser SET userRole=?, name=?, dob=?, mobileNumber=?, email=?, address=? " +
                "WHERE username=?";
        try (Connection con = ConnectionProvider.getCon();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, u.getUserRole());
            ps.setString(2, u.getName());
            ps.setString(3, u.getDob());
            ps.setString(4, u.getMobileNumber());
            ps.setString(5, u.getEmail());
            ps.setString(6, u.getAddress());
            ps.setString(7, u.getUsername());
            return ps.executeUpdate() == 1;
        }
    }
    public boolean deleteById(int id) throws SQLException {
        String sql = "DELETE FROM appuser WHERE appuser_pk = ?";
        try (Connection con = ConnectionProvider.getCon();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, id);
            return ps.executeUpdate() == 1;
        }
    }

    private User map(ResultSet rs) throws SQLException {
        return map(rs, true);
    }
    public boolean updateProfile(User u) throws SQLException {
        String sql = "UPDATE appuser SET name=?, mobileNumber=?, email=?, address=? WHERE username=?";
        try (Connection con = ConnectionProvider.getCon();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, u.getName());
            ps.setString(2, u.getMobileNumber());
            ps.setString(3, u.getEmail());
            ps.setString(4, u.getAddress());
            ps.setString(5, u.getUsername());
            return ps.executeUpdate() == 1;
        }
    }
    private User map(ResultSet rs, boolean withPassword) throws SQLException {
        User u = new User();
        u.setAppuserId(rs.getInt("appuser_pk"));
        u.setUserRole(rs.getString("userRole"));
        u.setName(rs.getString("name"));
        u.setDob(rs.getString("dob"));
        u.setMobileNumber(rs.getString("mobileNumber"));
        u.setEmail(rs.getString("email"));
        u.setUsername(rs.getString("username"));
        if (withPassword) u.setPassword(rs.getString("password"));
        u.setAddress(rs.getString("address"));
        return u;
    }
}