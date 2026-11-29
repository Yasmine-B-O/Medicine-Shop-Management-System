package dao;
import java.sql.*;
public class ConnectionProvider {
    public static Connection getCon() throws SQLException {
        try {
            Class.forName("com.mysql.cj.jdbc.Driver");

            return DriverManager.getConnection(
                    "jdbc:mysql://localhost:3306/pharmacy_test?useSSL=false",
                    "root",
                    "Ritaj20061984"
            );

        } catch (ClassNotFoundException e) {
            throw new SQLException("MySQL Driver not found", e);
        }
    }
}