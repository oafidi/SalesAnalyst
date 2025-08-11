package dao;

import java.io.IOException;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

public class LoginAdmin
{
	
    public LoginAdmin() {
		super();
	}

	public boolean login(String username, String password) throws ClassNotFoundException, SQLException, IOException 
	{
        Connection connect = Database.connectDB();
        String sql = "SELECT * FROM admin WHERE username = ? AND password = ?";
            PreparedStatement prepare = connect.prepareStatement(sql);
            prepare.setString(1, username);
            prepare.setString(2, password);
            ResultSet result = prepare.executeQuery();
            if (result.next())
                return true;
            else
            	return false;
    }
}
