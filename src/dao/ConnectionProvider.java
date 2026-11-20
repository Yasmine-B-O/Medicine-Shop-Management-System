
package dao;
import java.sql.*;


public class ConnectionProvider {
    public static Connection getCon(){//this methode is designed to return an object of type java.sql.connection
        try{
            //loading the MySQL JDBC Driver into memory
            Class.forName("com.mysql.cj.jdbc.Driver");

            Connection con = DriverManager.getConnection("jdbc:mysql://localhost:3306/pharmacy?useSSL=false","root","Saswat@hanuman1234");
            return con;
        }
        catch(Exception e){
            System.out.println(e);
            return null;
        }
    }
}
