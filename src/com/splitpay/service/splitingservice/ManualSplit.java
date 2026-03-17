package com.splitpay.service.splitingservice;

import com.splitpay.dto.User;
import com.splitpay.utile.InputUtil;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Scanner;

public class ManualSplit implements SplitingMethod {
    @Override
    public Map<Long, Double> split(double amount, int numberOfUsers, List<User> users){
        Map<Long, Double> result = new HashMap<>();
        if (amount <= 0 || numberOfUsers <= 0 || users.size() != numberOfUsers || amount>100000) {
            throw new IllegalArgumentException("Invalid data");
        }

        Scanner sc = InputUtil.getScanner();
        double balance = amount;
        for(int i=0; i<numberOfUsers; i++){
            double temp;

            if (i == numberOfUsers - 1) {
                result.put(users.get(i).getId(), balance);
                break;
            }

            while (true) {
                System.out.println("Balance Amount : "+balance);
                System.out.println("Enter amount for " + users.get(i).getName());

                temp = sc.nextDouble();

                if (temp >= 0 && temp <= balance) {
                    break;
                } else {
                    System.out.println("Invalid amount. Try again.");
                }
            }

            result.put(users.get(i).getId(), temp);
            balance -= temp;

        }

        System.out.println(result);

        return result;
    }
}
