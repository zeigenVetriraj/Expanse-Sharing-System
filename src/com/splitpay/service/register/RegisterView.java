package com.splitpay.service.register;

import com.splitpay.dto.User;
import com.splitpay.utile.InputUtil;

import java.util.Scanner;

public class RegisterView {
    private final RegisterModel registerModel;

    public RegisterView() {
        registerModel = new RegisterModel(this);
    }

    Scanner scanner = InputUtil.getScanner();

    public void initRegister(){
        scanner.nextLine();
        System.out.println("Welcome to registration");
        System.out.println("Enter the name:");
        String name = scanner.nextLine();
        System.out.println("Enter the email");
        String email = scanner.nextLine();
        System.out.println("Enter the password: ");
        String password = scanner.nextLine();

        registerModel.registerUser(name, email, password);
    }

    public void onRegistrationSuccess(User user){
        System.out.println("Registration completed! You'r User id is "+user.getId());
        System.out.println("Deposit Amount :");
        double amount = scanner.nextDouble();
        registerModel.enterAmount(amount, user.getId());
    }
    public void onRegistrationFail(){
        System.out.println("Registration Failed!");
        System.out.println("Do you want to try again? Y/N");
        String option = scanner.next();
        if (option.equals("Y") || option.equals("y")) {
            initRegister();
        }
    }
    public void onSuccessfullAccCreation(){
        System.out.println("Account Successfully created");
    }
    public void onFailedAccCreation(){
        System.out.println("Account Creation failed");
    }
}