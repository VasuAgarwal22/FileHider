package views;

import DAO.UserDAO;
import Service.GenerateOTP;
import Service.SendOTPService;
import Service.UserService;
import model.User;
import java.sql.SQLException;
import java.util.Scanner;


public class Welcome {
    public void welcomeScreen() throws SQLException {
        Scanner sc = new Scanner(System.in);
        System.out.println("Welcome to my Application !! ");
        System.out.println("Press 1 to Login");
        System.out.println("Press 2 to signUp");
        System.out.println("Press 0 to exit the application");
        int choice = sc.nextInt();
        switch (choice){
            case 1 -> login();
            case 2 -> signUp();
            case 0 -> System.exit(0);
            default -> System.out.println("Choose again you entered the wrong Choice !! Rukaavat Ke Lie Khed Hain!!");
        }
    }

    private void login() {
     Scanner sc = new Scanner(System.in);
        System.out.println("Enter your email");
     String email = sc.nextLine();
     try {
         if(UserDAO.IsUserExist(email)){
             String GeneratedOtp = GenerateOTP.getOTP();
             SendOTPService.sendOTP(email,GeneratedOtp);
             System.out.println("Enter the Otp");
             String otp = sc.nextLine();
             if(otp.equals(GeneratedOtp)){
                 new UserView(email).home();
                 System.out.println("Welcome!! Congratulations You have Successfully Logged in to our App");
             }else{
                 System.out.println("Wrong Otp Written Please Enter the Correct Otp");
             }
         }else{
             System.out.println("User Not Found!!!");
         }
     }catch (SQLException e){
         e.printStackTrace();
     }
    }


    private void signUp() throws SQLException {
        Scanner sc = new Scanner(System.in);
        System.out.println("Enter Name");
        String name = sc.nextLine();
        System.out.println("Enter your email");
        String email = sc.nextLine();
        String GeneratedOtp = GenerateOTP.getOTP();
        SendOTPService.sendOTP(email,GeneratedOtp);
        System.out.println("Enter the Otp");
        String otp = sc.nextLine();
        if(otp.equals(GeneratedOtp)){
           User user = new User(name,email);
           int response = UserService.saveUser(user);
           switch (response){
               case 0 -> System.out.println("User Registered");
               case 1 -> System.out.println("user already registered");
           }
        }else{
            System.out.println("Wrong Otp Written Please Enter the Correct Otp");
        }
    }
}
