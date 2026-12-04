package main;

import dao.ConnectionProvider;
import java.sql.*;

public class DBCheck {
    public static void main(String[] args) throws Exception {
        try (Connection con = ConnectionProvider.getCon();
             Statement st = con.createStatement();
             ResultSet rs = st.executeQuery("SELECT COUNT(*) FROM appuser")) {
            rs.next();
            System.out.println("Connected. Users in appuser: " + rs.getInt(1));
        }
    }
}