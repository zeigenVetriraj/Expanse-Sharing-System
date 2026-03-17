package com.splitpay.service.dashbord;

import com.splitpay.dto.Account;
import com.splitpay.service.splitingservice.splitingdashbord.SplittingAmountView;
import com.splitpay.utile.InputUtil;

import javax.accessibility.AccessibleComponent;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Scanner;

public class DashbordView {
    private final DashbordModel model;
    private Scanner scan;
    private SplittingAmountView splitingAmountView;

    public DashbordView(){
        model = new DashbordModel(this);
        splitingAmountView = new SplittingAmountView();
    }

    public void dashbordInit(Account account){
        scan = InputUtil.getScanner();
        int choice = 0;
        outer:
        while(true){
            System.out.println("1. Check Balance");
            System.out.println("2. Deposit Amount");
            System.out.println("3. Pay Amount");
            System.out.println("4. Group Options");
            System.out.println("5. Exit");

            choice = scan.nextInt();

            switch (choice){
                case 1:
                    checkBalance(account);
                    break;
                case 2:
                    depositAmount(account);
                    break;
                case 3:
                    payAmount(account);
                    break;
                case 4:
                    createGroup(account);
                case 5:
                    break outer;
                default:
                    System.out.println("Invalid input");
            }
        }
    }

    public void createGroup(Account account){
        System.out.println("What do you want to do:");

        System.out.println("1. Create new Group");
        System.out.println("2. Search Group");
        System.out.println("3. Settle Due Amount");
        int choice = scan.nextInt();
        if(choice==1){
            createNewGroup(account.getUserId());
        } else if(choice==2){
            searchGroup(account.getUserId());
        }else if(choice==3){
            owingAmount(account);
        } else{
            System.out.println("Invalid Input!");
        }

    }
    public void createNewGroup(long userId){
        model.createNewGroup(userId);
    }
    public List<Long> getUserIds(){
        List<Long> list = new ArrayList<>();

        while(true){
            scan.nextLine();
            System.out.println("Enter y to insert the User in this Group: ");
            String res = scan.nextLine();
            if(res.equalsIgnoreCase("y")){
                System.out.println("Enter the user Id:");
                Long id = scan.nextLong();
                if(model.containsId(id)){
                    list.add(id);
                }else{
                    System.out.println("Unknown User!");
                }
            }else{
                break;
            }
        }
        System.out.println(list);
        return list;
    }
    public void searchGroup(Long userId){
        model.searchGoup(userId);
    }
    public void checkBalance(Account account){
        System.out.println("The Account Balance is "+account.getAmount()+" Rs");
    }
    private void depositAmount(Account account){
        System.out.println("Enter the amount : ");
        double amount = scan.nextDouble();
        if(model.depositAmount(amount, account)){
            System.out.println("Amount successfully deposited");
        }else{
            System.out.println("Amount did not deposit");
        }
    }
    private void payAmount(Account account){
        System.out.println("Enter the amount for the payment : ");
        double amount = scan.nextDouble();
        if(model.payAmount(amount, account)){
            System.out.println("Do you want to split the bill!");
            System.out.println("Enter 'y' for splitting the bill : ");
            scan.nextLine();
            if(scan.nextLine().equalsIgnoreCase("y")){
                splitingAmountView.init(account, amount);
            }
        }
    }
    public void payAmount(Long userId, Long groupId, List<Long> userIds){
        System.out.println("Enter the amount for the payment:");
        double amount = scan.nextDouble();
        Account account = model.getAccount(userId);

        if(model.payAmount(amount, account)){
            model.changeTotalAmount(groupId, amount, userId);
            System.out.println("Amount payed Sucessfully");
        }else{
            System.out.println("Amount did not be payed");
        }
        scan.nextLine();
        System.out.println("Enter y if you want to change the splitting method");
        String choice = scan.nextLine();
        String paymentMethod = "Equal";
        if(choice.equalsIgnoreCase("y")){
            paymentMethod = getPaymentMethod();
            model.changePayment(groupId, paymentMethod);
        }
        model.splitPay(userIds, paymentMethod, amount, groupId, userId);
    }
    private String getPaymentMethod(){
        String method="Equal";
        outer:
        while(true) {
            System.out.println("Select the splitting Method : ");
            System.out.println("1. Split evenly");
            System.out.println("2. Split by percentages");
            System.out.println("3. Split by amounts");
            System.out.println("4. Split by shares");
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
                default:
                    System.out.println("Enter the valid input");
            }
        }
        return method;
    }
    private void owingAmount(Account account){
        System.out.println("Expense Details");
        while(true){
            System.out.println("1. Owed by you");
            System.out.println("2. Owed to you");
            System.out.println("3. Exit");
            int choice = scan.nextInt();

            if(choice==1){
                dueAmount(account);
            }else if(choice==2){
                getDueAmount(account);
            }else if(choice==3){
                break;
            }else{
                System.out.println("Invalid Data");
            }
        }
    }
    private void getDueAmount(Account account){
        model.displayOwedAmount(account.getUserId());
    }
    private void dueAmount(Account account){
        Map<Long, Double> map = model.getDueAmount(account);
        if(map.isEmpty()){
            System.out.println("You don't have due Amount!");
            return;
        }
        System.out.println("Do You Want to pay the Amount!");
        System.out.println("Press y to pay the amount");
        scan.nextLine();
        String choice = scan.nextLine();
        if(choice.equalsIgnoreCase("y")){
            while(true){
                System.out.println("Enter the Expanse Id you want to pay :");
                Long expanseId = scan.nextLong();
                if(map.containsKey(expanseId)){
                    if(account.withdraw(map.get(expanseId))){
                        model.convertToPayed(expanseId);
                        break;
                    }
                }else{
                    System.out.println("Invalid Expanse Id");
                }
            }
        }
    }
    public Long getGroupId(){
        System.out.println("Enter the Group Id:");
        return scan.nextLong();
    }
    public void getSelectOptions(long groupId, long userId, List<Long> userList){
        outer:
        while(true) {
            System.out.println("Options With a Group : ");
            System.out.println("1. Add Member to this group");
            System.out.println("2. Split with group members");
            System.out.println("3. Pay with full Group");
            System.out.println("4. Exit");
            int choice = scan.nextInt();

            switch (choice){
                case 1:
                    addNewMember(groupId);
                    break;
                case 2:
                    addSeprateMembers(userId, groupId, userList);
                    break;
                case 3:
                    payAmount(userId, groupId, userList);
                    break;
                case 4:
                    break outer;
                default:
                    System.out.println("Enter the valid input");
            }
        }
    }
    public void addNewMember(long groupId){
        System.out.println("Enter the user Id:");
        model.addNewMember(groupId, scan.nextLong());
    }
    public void addSeprateMembers(long userID,long groupId, List<Long> userList){
        System.out.println("Enter the members you want to add:");
        List<Long> newUserList = new ArrayList<>();
        while(true){
            scan.nextLine();
            System.out.println("Enter y to add Member:");
            String choice = scan.nextLine();
            if(newUserList.size()>=userList.size())break;
            if(choice.equalsIgnoreCase("y")){
                System.out.println("Enter the Member : ");
                long userId = scan.nextLong();
                if(userList.contains(userId)){
                    if(newUserList.contains(userId)){
                        System.out.println("Already Added");
                    }else{
                        newUserList.add(userId);
                    }
                }else{
                    System.out.println("Unknown user "+userId);
                }
            }else{
                break;
            }
        }
        payAmount(userID, groupId, newUserList);
    }

    public String getMessage(){
        System.out.println("Enter the Message:");
        return scan.nextLine();
    }
}
