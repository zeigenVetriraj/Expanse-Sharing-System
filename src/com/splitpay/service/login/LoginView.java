package com.splitpay.service.login;

import com.splitpay.dto.Account;
import com.splitpay.service.dashbord.DashbordView;
import com.splitpay.utile.InputUtil;

import java.util.Scanner;

public class LoginView {

    private final LoginModel loginModel;

    public LoginView(){
        loginModel = new LoginModel(this);
    }

    Scanner scanner = InputUtil.getScanner();
    public void initLogin() {
        // view logic
        System.out.println("Please enter user ID");
        long userID = scanner.nextLong();
        System.out.println("Enter password");
        String userPassword = scanner.next();

        loginModel.validateCridincials(userID, userPassword);
    }
    public void initLoginName(){
        scanner.nextLine();
        System.out.println("Please enter user Name:");
        String userName = scanner.nextLine();
        System.out.println("Enter password:");
        String userPassword = scanner.next();

        loginModel.validateNameCridincials(userName, userPassword);
    }
    public void onLoginFail(){
        System.out.println("invalid username or password");
        System.out.println("Do you want to try again? Y/N");
        String option = scanner.next();
        if (option.equals("Y") || option.equals("y")) {
            initLogin();
        }
    }
    public void onLoginFailName(){
        System.out.println("invalid username or password");
        System.out.println("Do you want to try again? Y/N");
        String option = scanner.next();
        if (option.equals("Y") || option.equals("y")) {
            initLoginName();
        }
    }
    public void onSucessLogin(Account account){
        System.out.println("Login Successful!");
        new DashbordView().dashbordInit(account);
    }
}
