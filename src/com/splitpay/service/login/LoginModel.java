package com.splitpay.service.login;

import com.splitpay.dao.AccountDAO;
import com.splitpay.dao.UserDAO;
import com.splitpay.dto.Account;

public class LoginModel {

    private final LoginView loginView;
    private UserDAO user;

    public LoginModel(LoginView loginView){
        this.loginView = loginView;
        this.user = UserDAO.getInstance();
    }
    public void validateCridincials(long userID, String userPassword) {

        if (user.validateUser(userID, userPassword)) {
            Account account = new Account(userID, AccountDAO.getInstance().checkBalance(userID));
            loginView.onSucessLogin(account);
        } else {
            loginView.onLoginFail();
        }
    }
    public void validateNameCridincials(String userName, String password){
        System.out.println("comming");
        if(user.validateNameUser(userName, password)){
            long userId = user.getId(userName);
            Account account = new Account(userId, AccountDAO.getInstance().checkBalance(userId));
            loginView.onSucessLogin(account);
        }else{
            loginView.onLoginFailName();
        }
    }
}