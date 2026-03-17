package com.splitpay.service.register;


import com.splitpay.dao.AccountDAO;
import com.splitpay.dao.UserDAO;
import com.splitpay.dto.User;

public class RegisterModel {
    private final RegisterView registerView;

    public RegisterModel(RegisterView registerView){
        this.registerView = registerView;
    }

    public void registerUser(String name, String email, String password){
        User user = new User(name, email, password);

        if(UserDAO.getInstance().createUser(user)){
            registerView.onRegistrationSuccess(user);
        }else{
            registerView.onRegistrationFail();
        }
    }
    public void enterAmount(double amount, long userID){
        AccountDAO dao = AccountDAO.getInstance();
        if(dao.addAmount(amount, userID, true)){
            registerView.onSuccessfullAccCreation();
        }else{
            registerView.onFailedAccCreation();
        }
    }
}
