package com.splitpay.service.splitingservice;

import com.splitpay.dto.User;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class EvenSplit implements SplitingMethod {

    @Override
    public Map<Long, Double> split(double amount, int numberOfUsers, List<User> users){
        Map<Long, Double> result = new HashMap<>();
        if (amount <= 0 || numberOfUsers <= 0 || users.size() != numberOfUsers || amount>100000) {
            throw new IllegalArgumentException("Invalid data");
        }

        int cash = (int)(amount*100);
        int split = cash / numberOfUsers;
        int remainder = cash % numberOfUsers;

        for(int i=0; i<numberOfUsers; i++){
            int share = split;

            if(remainder > 0){
                share += 1;
                remainder--;
            }

            double temp = share / 100.0;
            result.put(users.get(i).getId(), temp);
        }

        System.out.println(result);
        return result;
    }
}
