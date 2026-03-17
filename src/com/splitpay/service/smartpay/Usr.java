package com.splitpay.service.smartpay;

public class Usr {
    private long id;
    private double amount;

    public Usr(long id, double amount){
        this.id = id;
        this.amount = amount;
    }

    public void setAmount(double amount){
        this.amount = amount;
    }

    public long getId(){
        return id;
    }
    public double getAmount(){
        return amount;
    }
}
