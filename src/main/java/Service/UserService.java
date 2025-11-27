package Service;
import DAO.UserDAO;
import model.User;
import java.sql.SQLException;


public class UserService {
    public static Integer saveUser(User user) throws SQLException {
        try {
            if(UserDAO.IsUserExist(user.getEmail())){
                return 0;
            }else{
               return UserDAO.SaveUser(user);
            }
        }catch (SQLException e){
            e.printStackTrace();
        }
        return null;
    }
}
