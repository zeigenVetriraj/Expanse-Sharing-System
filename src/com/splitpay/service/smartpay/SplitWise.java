package com.splitpay.service.smartpay;

import com.splitpay.dao.ExpanseDAO;

import java.util.HashMap;
import java.util.Map;
import java.util.Scanner;

// currently not intregrated with the project smart payment system
public class SplitWise {
    private static SplitWise splitWise;
    private ExpanseDAO expanseDAO;
    private SplitWise(){
        expanseDAO = ExpanseDAO.getInstance();
    }

    public static SplitWise getInstance(){
        if(splitWise==null){
            splitWise = new SplitWise();
        }
        return splitWise;
    }

    public void initReduceTransaction(long groupId) {

        Map<Long, Map<Long, Double>> haveToPayAmounts = expanseDAO.handleHaveToPayAmounts(groupId);
        Map<Long, Map<Long, Double>> haveToGetAmounts = getTheAmounts(haveToPayAmounts);

        Map<Long, Double> netAmount = getNetAmount(haveToGetAmounts, haveToPayAmounts);

        getSettlement(netAmount, groupId);
    }

    public Map<Long, Double>
    getNetAmount(Map<Long, Map<Long, Double>> haveToGetAmounts,
                 Map<Long, Map<Long, Double>> haveToPayAmounts){

        Map<Long, Double> result = new HashMap<>();

        for(long key : haveToGetAmounts.keySet()){
            for(long in : haveToGetAmounts.get(key).keySet()){
                if(result.containsKey(in)){
                    result.put(in, result.get(in)-haveToGetAmounts.get(key).get(in));
                }else{
                    result.put(in, -haveToGetAmounts.get(key).get(in));
                }
            }
        }
        for(long key : haveToPayAmounts.keySet()){
            for(long in : haveToPayAmounts.get(key).keySet()){
                if(result.containsKey(in)){
                    result.put(in, result.get(in)+haveToPayAmounts.get(key).get(in));
                }else{
                    result.put(in, haveToPayAmounts.get(key).get(in));
                }
            }
        }

        return result;
    }
    public void getSettlement(Map<Long, Double> netAmount, long groupId) {
        int n = netAmount.size();
        MinHeap minHeap = new MinHeap(n);
        MaxHeap maxHeap = new MaxHeap(n);
        for(long key : netAmount.keySet()){
            Usr usr = new Usr(key, netAmount.get(key));
            if(usr.getAmount()>0)
                maxHeap.insert(usr);
            else
                minHeap.insert(usr);
        }

        while(!minHeap.isEmpty() && !maxHeap.isEmpty()){
            Usr minUsr = minHeap.pop();
            Usr maxUsr = maxHeap.pop();

            double transaction = minUsr.getAmount() + maxUsr.getAmount();

            if(transaction<0){
                minUsr.setAmount(transaction);
                minHeap.insert(minUsr);
            }else if(transaction>0){
                maxUsr.setAmount(transaction);
                maxHeap.insert(maxUsr);
            }

            double amountPayed = (transaction>0)? Math.abs(minUsr.getAmount()) : maxUsr.getAmount();
            expanseDAO.createExpanse(groupId, minUsr.getId(), maxUsr.getId(), amountPayed, "SmartPay");
        }
    }

    public Map<Long, Map<Long, Double>>
    getTheAmounts(Map<Long, Map<Long, Double>> haveToPayAmounts) {

        Map<Long, Map<Long, Double>> result = new HashMap<>();

        for (long out : haveToPayAmounts.keySet()) {

            for (long in : haveToPayAmounts.get(out).keySet()) {
                Map<Long, Double> map = result.getOrDefault(in, new HashMap<>());

                map.put(out, haveToPayAmounts.get(out).get(in));
                result.put(in, map);
            }
        }
        return result;
    }
}
