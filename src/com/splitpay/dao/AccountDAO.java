package com.splitpay.dao;

import com.splitpay.database.DBConnection;
import com.splitpay.dto.Account;

import java.sql.*;

public class AccountDAO {
    private static AccountDAO accountDAO;
    private AccountDAO(){

    }

    public static AccountDAO getInstance(){
        if(accountDAO==null){
            accountDAO = new AccountDAO();
        }
        return accountDAO;
    }

    public boolean payAmount(double amount, long userId){
        String sql = "UPDATE account SET amount = amount - ? WHERE user_id = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setDouble(1, amount);
            ps.setLong(2, userId);

            int affectedRows = ps.executeUpdate();
            return affectedRows > 0;
        }
        catch (Exception e){
            e.printStackTrace();
        }
        return false;
    }

    public boolean addAmount(double amount, long userID, boolean isInitial) {
        String sql = (isInitial) ?
                "INSERT INTO account (user_id, amount) VALUES (?, ?)" :
                "UPDATE account SET amount = amount + ? WHERE user_id = ?";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            if (isInitial) {
                ps.setLong(1, userID);
                ps.setDouble(2, amount);
            } else {
                ps.setDouble(1, amount);
                ps.setLong(2, userID);
            }

            int affectedRows = ps.executeUpdate();

            return affectedRows > 0;

        } catch (SQLException e) {
            e.printStackTrace();
        }

        return false;
    }

    public double checkBalance(long userID) {

        String sql = "SELECT amount FROM account WHERE user_id = ?";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setLong(1, userID);

            try (ResultSet rs = ps.executeQuery()) {

                if (rs.next()) {
                    double amount = rs.getDouble("amount");
                    System.out.println("The Account Balance is " + amount);
                    return amount;
                } else {
                    throw new SQLException("Account not found");
                }
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }

        return 0.00;
    }

    public Account getAccount(Long userId){
        String sql = "SELECT amount FROM account WHERE user_id = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setLong(1, userId);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return new Account(userId, rs.getDouble("amount"));
                }
            }
        }catch (Exception e){
            e.printStackTrace();
        }
        return null;
    }
    public boolean payAmount(long userID, double amount){
        String sql = "UPDATE account SET amount = amount + ? WHERE user_id = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setDouble(1, amount);
            ps.setLong(2, userID);
            int rows = ps.executeUpdate();
            return rows > 0;
        }catch(SQLException e){
            System.out.println("Invalid input");
        }catch(Exception e){
            System.out.println("Invalid Input");
        }
        return false;
    }

}
