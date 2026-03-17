package com.splitpay.service.splitingservice;

import com.splitpay.dto.User;
import com.splitpay.utile.InputUtil;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Scanner;

public class ShareSplit implements SplitingMethod{

    @Override
    public Map<Long, Double> split(double amount, int numberOfUsers, List<User> users) {
        Map<Long, Double> result = new HashMap<>();
        if (amount <= 0 || numberOfUsers <= 0 || users.size() != numberOfUsers || amount > 100000) {
            throw new IllegalArgumentException("Invalid data");
        }

        Scanner sc = InputUtil.getScanner();

        int totalShare = 0;
        Map<Long, Integer> shares = new HashMap<>();
        for(int i=0; i<numberOfUsers; i++){
            System.out.println("Enter the shares for "+ users.get(i).getName()+ ":");
            int share = sc.nextInt();
            shares.put(users.get(i).getId(), share);
            totalShare += share;
        }
        double forOneShare = amount / totalShare;

        for(long key : shares.keySet()){
            result.put(key, (shares.get(key) * forOneShare));
        }

        return result;
    }
}
