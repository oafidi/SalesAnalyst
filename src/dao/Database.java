package dao;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public class Database
{
    static {
        try 
        {
            Class.forName("com.mysql.cj.jdbc.Driver");
            System.out.println("MySQL JDBC Driver registered");
        } 
        catch (ClassNotFoundException e)
        {
            System.out.println("Driver not found");
            e.printStackTrace();
        }
    }
    
    public static Connection connectDB() throws SQLException {
        return DriverManager.getConnection("jdbc:mysql://localhost/mystore", "root", "");
    }
}