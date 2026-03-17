package com.splitpay.service.splitingservice;

import com.splitpay.dto.User;
import com.splitpay.utile.InputUtil;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Scanner;

public class PersentageSplit implements SplitingMethod {
    @Override
    public Map<Long, Double> split(double amount, int numberOfUsers, List<User> users){
        Map<Long, Double> result = new HashMap<>();
        if (amount <= 0 || numberOfUsers <= 0 || users.size() != numberOfUsers || amount>1000_000) {
            throw new IllegalArgumentException("Invalid data");
        }

        Scanner sc = InputUtil.getScanner();

        double remainingPercentage = 100.0;
        long totalPaise = (long)(amount * 100);   // convert once
        long distributedPaise = 0;

        for(int i = 0; i < numberOfUsers; i++){

            double percentage;

            if (i == numberOfUsers - 1) {
                long sharePaise = totalPaise - distributedPaise;
                result.put(users.get(i).getId(), sharePaise / 100.0);
                break;
            }

            while (true) {
                System.out.println("Remaining Percentage: " + remainingPercentage);
                System.out.println("Enter percentage for " + users.get(i).getName());

                percentage = sc.nextDouble();

                if (percentage >= 0 && percentage <= remainingPercentage) {
                    break;
                } else {
                    System.out.println("Invalid percentage. Try again.");
                }
            }

            long sharePaise = Math.round(totalPaise * (percentage / 100.0));

            distributedPaise += sharePaise;

            result.put(users.get(i).getId(), sharePaise / 100.0);

            remainingPercentage -= percentage;
        }


        System.out.println(result);

        return result;
    }

}
