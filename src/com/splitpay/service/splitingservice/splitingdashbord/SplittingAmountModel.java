package com.splitpay.service.splitingservice.splitingdashbord;

import com.splitpay.dao.GroupDAO;
import com.splitpay.dto.ShareGroup;
import com.splitpay.dto.User;
import com.splitpay.service.splitingservice.*;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

public class SplittingAmountModel {
    private final SplittingAmountView view;
    private GroupDAO group = GroupDAO.getInstance();

    public SplittingAmountModel(SplittingAmountView view){
        this.view = view;
    }

    public void getGroupIds(Long userId, double amount){
        List<Long> list =  group.getGroupIds(userId);
        if(list.isEmpty()){
            System.out.println("There is no Group with this user id!");
            return;
        }
        System.out.println("Group Ids: ");
        for(long l : list){
            System.out.println(l);
        }
        System.out.println("------------------");
        view.getIds(list, userId, amount);
    }
    public void getMembers(Long groupId, Long userId, double amount){
        List<Long> list = group.getGroupMembers(groupId);
        ShareGroup shareGroup = new ShareGroup(userId, amount, group.getSplitingMethod(groupId));
        group.createGroup(shareGroup);
        createGroupMembers(list, shareGroup);
    }

    public void createGroup(ShareGroup shareGroup){
        if(group.createGroup(shareGroup)){
            System.out.println("Successful creation of Group");

            view.enterGroupMembers(shareGroup);

        }else{
            System.out.println("Creation Failed");
        }
    }

    public void createGroupMembers(List<Long> list, ShareGroup shareGroup){
        SplitingMethod splitAmount;
        String methodType = shareGroup.getSplittingMethod();

        splitAmount = switch (methodType) {
            case "Equal" -> new EvenSplit();
            case "Percentage" -> new PersentageSplit();
            case "Manual" -> new ManualSplit();
            default -> new ShareSplit();
        };

        List<User> userList = new ArrayList<>();
        for(long l : list){
            userList.add(group.getUserDetails(l));
        }
        System.out.println(userList);

        Map<Long, Double> users = splitAmount.split(shareGroup.getDueAmount(), list.size(), userList);
        for(Long key : users.keySet()){
            group.addGroupMembers(shareGroup.getGroupId(), key, users.get(key));
        }
        group.changePaymentStatus(shareGroup.getCreatedBy(), shareGroup.getGroupId());
        System.out.println(users);
    }

    public boolean checkId(Long id){
        return group.containId(id);
    }
}
