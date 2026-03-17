package com.splitpay.service.splitingservice.splitingdashbord;

import com.splitpay.dto.Account;
import com.splitpay.dto.ShareGroup;
import com.splitpay.utile.InputUtil;

import java.util.ArrayList;
import java.util.List;
import java.util.Scanner;

public class SplittingAmountView {
    private final SplittingAmountModel model;
    private Scanner scan;

    public SplittingAmountView(){
        model = new SplittingAmountModel(this);
        scan = InputUtil.getScanner();
    }

    public void init(Account account, double amount){

        while(true) {
            System.out.println("---------------------");
            System.out.println("1. Search User Group");
            System.out.println("2. Create New Group");
            System.out.println("3. Exit");
            System.out.println("---------------------");

            int choice = scan.nextInt();

            if(choice==1){
                model.getGroupIds(account.getUserId(), amount);
            }
            else if(choice==2){
                createGroup(account, amount);
            }else if(choice==3){
                break;
            }
            else{
                System.out.println("Invalid choice");
            }
        }
    }

    public void createGroup(Account account, double amount){
        String method;
        outer:
        while(true) {
            System.out.println("Select the splitting Method : ");
            System.out.println("1. Split evenly");
            System.out.println("2. Split by percentages");
            System.out.println("3. Split by amounts");
            System.out.println("4. Split by shares");
            System.out.println("5. Go back");
            int choice = scan.nextInt();

            switch (choice){
                case 1:
                    method = "Equal";
                    break outer;
                case 2:
                    method = "Percentage";
                    break outer;
                case 3:
                    method = "Manual";
                    break outer;
                case 4:
                    method = "Share";
                    break outer;
                case 5:
                    return;
                default:
                    System.out.println("Enter the valid input");
            }
        }
        ShareGroup group = new ShareGroup(account.getUserId(), amount, method);
        model.createGroup(group);
    }
    public void enterGroupMembers(ShareGroup group){
        System.out.println("How meny members do you want to add");
        int count = scan.nextInt();
        List<Long> list = new ArrayList<>();
        list.add(group.getCreatedBy());
        for(int i=0; i<count; i++){
            System.out.println("Enter the id : ");
            Long id = scan.nextLong();
            while(list.contains(id)){
                System.out.println("User Aldredy exist : ");
                id = scan.nextLong();
            }
            if(model.checkId(id)){
                list.add(id);
            }
        }
        model.createGroupMembers(list, group);
    }
    public void getIds(List<Long> list, Long userId, double amount){
        while(true){
            System.out.println("Enter the Group Id:");
            long groupId = scan.nextLong();
            if(list.contains(groupId)){
                model.getMembers(groupId, userId, amount);
                break;
            }else{
                System.out.println("Invalid Group id!");
            }
        }
    }
}
