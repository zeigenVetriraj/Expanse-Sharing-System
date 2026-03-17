package com.splitpay.dto;

public class Account {
    private long userId;
    private double amount;

    public Account(long userId, double amount){
        this.userId = userId;
        this.amount = amount;
    }

   public long getUserId(){
        return  userId;
   }
   public double getAmount(){
        return amount;
   }
   public boolean deposit(double amount){
        if(amount <= 0)return false;
        this.amount += amount;
        return true;
   }
   public boolean withdraw(double amount){
        if(amount>this.amount || amount<=0.00){
            System.out.println("Invalid Withdraw request!");
            return false;
        }

        this.amount -= amount;
        return true;
   }
}
