package db;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
public class MyConnection {
   public static Connection connection =null;
   public static Connection getConnection(){
       try {
           Class.forName("com.mysql.cj.jdbc.Driver");
           String url = "jdbc:mysql://localhost:3306/FILE";
           String user = "root";
           String password = "16102005@Vasu";
           connection = DriverManager.getConnection(url,user,password);
           System.out.println("Connection succesfull to mySql");
       }catch (ClassNotFoundException  | SQLException e){
           e.printStackTrace();
       }
       return connection;
   }

   public static void CloseConnection(){
       if(connection!=null){
           try {
               connection.close();
           }catch (SQLException e){
               e.printStackTrace();
           }
       }
   }
   public static void main(String[]args){
       getConnection();
       CloseConnection();

   }
}

