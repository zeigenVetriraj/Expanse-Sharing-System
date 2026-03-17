package com.splitpay.service.dashbord;

import com.splitpay.dao.AccountDAO;
import com.splitpay.dao.ExpanseDAO;
import com.splitpay.dao.GroupDAO;
import com.splitpay.dao.UserDAO;
import com.splitpay.dto.Account;
import com.splitpay.dto.ShareGroup;
import com.splitpay.dto.User;
import com.splitpay.service.smartpay.SplitWise;
import com.splitpay.service.splitingservice.*;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

public class DashbordModel {
    private final DashbordView view;
    private AccountDAO account;
    private GroupDAO groupDAO;
    private ExpanseDAO expanseDAO;
    private UserDAO userDAO;
    private AccountDAO accountDAO;

    public DashbordModel(DashbordView view){
        this.view = view;
        account = AccountDAO.getInstance();
        groupDAO = GroupDAO.getInstance();
        expanseDAO = ExpanseDAO.getInstance();
        userDAO = UserDAO.getInstance();
        accountDAO = AccountDAO.getInstance();
    }

    public boolean depositAmount(double amount, Account act){
        if(act.deposit(amount)){
            return account.addAmount(amount, act.getUserId(), false);
        }else{
            act.withdraw(amount);
        }
        return false;
    }

    public Account getAccount(Long userId){
        return account.getAccount(userId);
    }
    public void changeTotalAmount(Long groupId, double amount, long userId){
        groupDAO.changeTotalAmount(groupId, amount);
    }
    public boolean payAmount(double amount, Account act){
        if(act.withdraw(amount)){
            return account.payAmount(amount, act.getUserId());
        }else{
            act.deposit(amount);
        }
        return false;
    }

    public Map<Long, Double>  getDueAmount(Account account){
        Map<Long, Double>  balance = expanseDAO.getDueAmount(account);

        for(long key : balance.keySet()){
            System.out.println("Owe "+balance.get(key)+ " to "+userDAO.getName(key)+"\nExpanse id is "+key);
            System.out.println("---------");
        }
        return balance;
    }
    public void convertToPayed(Long expanseId){
        if(expanseDAO.changePaymentStatus(expanseId)) {
            double amount = expanseDAO.getAmount(expanseId);
            long userId = expanseDAO.getOwedByMe(expanseId);
            accountDAO.payAmount(userId, amount);
            System.out.println("Payment Successfully!");
        }else{
            System.out.println("Payment unSuccessful");
        }
    }

    public void createNewGroup(long userId){
        long groupId = groupDAO.createGroupWithId(userId);
        groupDAO.displayUsers();
        List<Long> userIds = view.getUserIds();
        userIds.add(userId);
        for(Long l: userIds) {
            groupDAO.addGroupMembers(groupId, l);
        }
        view.payAmount(userId, groupId, userIds);
    }
    public void changePayment(Long groupId, String method){
        groupDAO.changePaymentMethod(groupId, method);
    }
    public boolean containsId(Long userId){
        return groupDAO.containId(userId);
    }
    public void splitPay(List<Long> list, String methodType, double amount, long groupId, long userId){
        SplitingMethod splitAmount;

        splitAmount = switch (methodType) {
            case "Equal" -> new EvenSplit();
            case "Percentage" -> new PersentageSplit();
            case "Manual" -> new ManualSplit();
            default -> new ShareSplit();
        };

        List<User> userList = new ArrayList<>();
        for(long l : list){
            userList.add(groupDAO.getUserDetails(l));
        }

        String message = view.getMessage();
        Map<Long, Double> users = splitAmount.split(amount, list.size(), userList);
        for(Long key : users.keySet()){
            groupDAO.updateGroupMembers(groupId, key, users.get(key));
            expanseDAO.createExpanse(groupId, key, userId, users.get(key), message);
        }
        SplitWise.getInstance().initReduceTransaction(groupId);
        groupDAO.changePaymentStatus(userId, groupId);
        System.out.println(users);
    }
    public void searchGoup(long userId){
        List<Long> list = groupDAO.getGroupIds(userId);
        System.out.println("Groups Ids:");
        for(long l : list){
            System.out.println(l);
        }
        System.out.println("------------------");
        long groupId = view.getGroupId();
        int count = 0;
        while(!list.contains(groupId)){
            if(count>=3)break;
            System.out.println("There is no such Group Id you are Associated!");
            groupId = view.getGroupId();
            count++;
        }
        List<Long> userList = groupDAO.getUsersInGroup(groupId);
        view.getSelectOptions(groupId, userId, userList);
    }

    public void addNewMember(long groupId, long userId){
        groupDAO.addNewGroupMember(groupId, userId);
    }

    public void displayOwedAmount(long userId){
        expanseDAO.getOwedToMe(userId);
    }
}
