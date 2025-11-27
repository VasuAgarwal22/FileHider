package DAO;

import db.MyConnection;
import model.User;

import javax.xml.transform.Result;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;


public class UserDAO {
    public static boolean IsUserExist(String email) throws SQLException {
        Connection connection = MyConnection.getConnection();
        PreparedStatement ps = connection.prepareStatement("select email from Users");
        ResultSet result = ps.executeQuery();
        while (result.next()){
            String e = result.getString(1);
            if(e.equals(email)){
                return true;
            }
        }
        return false;
    }

   public static int SaveUser(User user) throws SQLException{
        Connection connection = MyConnection.getConnection();
       PreparedStatement ps = connection.prepareStatement("INSERT INTO Users (name, email) VALUES (?, ?)");
       ps.setString(1, user.getName());
        ps.setString(2, user.getEmail());
        return ps.executeUpdate();
   }
}
