package com.splitpay.dto;


public class ShareGroup {
    private long groupId;
    private long createdBy;
    private double amount;
    private String splittingMethod;

    public ShareGroup(long createdBy, double amount, String splittingMethod) {
        this.createdBy = createdBy;
        this.amount = amount;
        this.splittingMethod = splittingMethod;
    }

    public void setGroupId(Long id){
        this.groupId = id;
    }
    public void setSplittingMethod(String splittingMethod){
        this.splittingMethod = splittingMethod;
    }
    public String getSplittingMethod(){
        return splittingMethod;
    }
    public long getGroupId() { return groupId; }
    public long getCreatedBy() { return createdBy;}
    public double getDueAmount(){return amount;}

    public void printStatus(){
        System.out.println("---------");
        System.out.println("Group Id : "+groupId);
        System.out.println("Created By : "+createdBy);
        System.out.println("Amount : "+amount);
        System.out.println("Users:");
        System.out.println("---------");
    }
}

