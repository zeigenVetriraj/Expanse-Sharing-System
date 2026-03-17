package com.splitpay.service.splitingservice;

import com.splitpay.dto.User;
import java.util.List;
import java.util.Map;

public interface SplitingMethod {
    public Map<Long,Double> split(double amount, int numberOfUser, List<User> user);
}
