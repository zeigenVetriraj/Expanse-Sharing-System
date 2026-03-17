package com.splitpay.dao;


import com.splitpay.database.DBConnection;
import com.splitpay.dto.Account;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class ExpanseDAO {
    private static ExpanseDAO expanseDAO;
    private ExpanseDAO(){

    }

    public static ExpanseDAO getInstance(){
        if(expanseDAO==null){
            expanseDAO = new ExpanseDAO();
        }
        return expanseDAO;
    }

    public boolean createExpanse(long groupId, long userId, long owedUserID, double amount, String message) {

        String sql = "INSERT INTO expanse " +
                "(group_id, owes_user_id, owed_to_user_id, amount, message, is_paid) " +
                "VALUES (?, ?, ?, ?, ?, ?)";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setLong(1, groupId);
            ps.setLong(2, userId);
            ps.setLong(3, owedUserID);
            ps.setDouble(4, amount);
            ps.setString(5, message);

            ps.setBoolean(6, userId == owedUserID);

            return ps.executeUpdate() > 0;

        } catch (SQLException e) {
            e.printStackTrace();
        }

        return false;
    }

    public Map<Long, Double> getDueAmount(Account account) {

        Map<Long, Double> map = new HashMap<>();

        String sql = "SELECT due_id, amount " +
                "FROM expanse " +
                "WHERE owes_user_id = ? AND is_paid = FALSE ";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setLong(1, account.getUserId());

            ResultSet rs = ps.executeQuery();

            while (rs.next()) {
                long owedTo = rs.getLong("due_id");
                double amount = rs.getDouble("amount");
                map.put(owedTo, amount);
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }

        return map;
    }
    public boolean changePaymentStatus(long expanseId){
        String sql = "UPDATE expanse SET is_paid = TRUE WHERE due_id = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setLong(1, expanseId);
            int rows = ps.executeUpdate();
            return (rows>0);
        }catch(SQLException e){
            System.out.println("Invalid input");
        }catch(Exception e){
            System.out.println("Invalid Input");
        }
        return false;
    }

    public double getAmount(long expanseID){
        String sql = "SELECT amount FROM expanse WHERE due_id = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setLong(1, expanseID);
            ResultSet rs = ps.executeQuery();
            if(rs.next()){
                return rs.getDouble("amount");
            }
        }catch(SQLException e){
            System.out.println("Invalid input");
        }catch(Exception e){
            e.printStackTrace();
        }
        return 0.00;
    }
    public long getOwedByMe(long expanseID){
        String sql = "SELECT owed_to_user_id FROM expanse WHERE due_id = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setLong(1, expanseID);
            ResultSet rs = ps.executeQuery();
            if(rs.next()){
                return rs.getLong("owed_to_user_id");
            }
        }catch(SQLException e){
            System.out.println("Invalid input");
        }catch(Exception e){
            e.printStackTrace();
        }
        return 0;
    }

    public void getOwedToMe(long userId) {

        String sql = """
        SELECT u.name, e.amount
        FROM expanse e
        JOIN users u ON e.owes_user_id = u.user_id
        WHERE e.owed_to_user_id = ?
        AND e.is_paid = 0
    """;

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setLong(1, userId);

            ResultSet rs = ps.executeQuery();

            while (rs.next()) {
                String name = rs.getString("name");
                double amount = rs.getDouble("amount");

                System.out.println(name + " owes you ₹" + amount);
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    public Map<Long, Map<Long, Double>> handleHaveToPayAmounts(long groupId){

        String sql = "SELECT due_id,owes_user_id, owed_to_user_id, amount FROM expanse WHERE group_id = ? AND is_paid = 0";
        Map<Long, Map<Long, Double>> result = new HashMap<>();
        List<Long> list = new ArrayList<>();

        try(Connection con = DBConnection.getConnection();
            PreparedStatement ps = con.prepareStatement(sql)){

            ps.setLong(1, groupId);

            ResultSet rs = ps.executeQuery();

            while(rs.next()){
                long userId = rs.getLong("owes_user_id");
                Map<Long, Double> temp = result.getOrDefault(userId, new HashMap<>());
                temp.put(rs.getLong("owed_to_user_id"), rs.getDouble("amount"));

                list.add(rs.getLong("due_id"));
                result.put(userId, temp);
            }

        }catch (Exception e){
            e.printStackTrace();
        }

        for(long id : list){
            removeTransactions(id);
        }
        return result;
    }
    private void removeTransactions(long dueId){
        String sql = "DELETE FROM expanse WHERE due_id = ?";

        try(Connection con = DBConnection.getConnection();
            PreparedStatement ps = con.prepareStatement(sql)){

            ps.setLong(1, dueId);

            ps.executeUpdate();

        } catch (Exception e) {
            e.printStackTrace();
        }

    }
}
