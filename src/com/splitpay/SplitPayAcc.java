package com.splitpay;

import com.splitpay.dto.User;
import com.splitpay.service.login.LoginView;
import com.splitpay.service.register.RegisterView;
import com.splitpay.utile.InputUtil;

import java.util.Scanner;

public class SplitPayAcc {
    static LoginView loginView = new LoginView();
    static RegisterView registerView = new RegisterView();
    static Scanner sc;

    public static void main(String[] args) throws Exception {
        init();
    }
    public static void init(){
        System.out.println("---Welcome to SplitPay 1.0.0---");
        sc = InputUtil.getScanner();
        int choice = 0;
        while(true){
            System.out.println("Select the Options: ");
            System.out.println("1. Select User");
            System.out.println("2. Register User");
            System.out.println("3. Exit User");
            choice = sc.nextInt();

            if(choice==1){
                login();
            }
            else if(choice==2) {
                registerView.initRegister();
            }else if(choice==3)break;
            else System.out.println("Invalid Input try again");
        }
    }
    private static void login(){
        System.out.println("Enter the Login type:");
        System.out.println("1. Login with Id");
        System.out.println("2. Login with Name");
        int choice = sc.nextInt();
        if(choice==1)loginView.initLogin();
        else if(choice==2)loginView.initLoginName();
        else System.out.println("Invalid Data");
    }
}
