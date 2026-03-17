package com.splitpay.dao;

import com.splitpay.database.DBConnection;
import com.splitpay.dto.ShareGroup;
import com.splitpay.dto.User;

import java.sql.*;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class GroupDAO {
    private static GroupDAO groupDAO;
    private GroupDAO(){

    }

    public static GroupDAO getInstance(){
        if(groupDAO==null){
            groupDAO = new GroupDAO();
        }
        return groupDAO;
    }

    public List<Long> getGroupIds(Long userId){
        List<Long> list = new ArrayList<>();
        String sql = "SELECT group_id FROM group_members WHERE user_id = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setLong(1, userId);
            ResultSet rs = ps.executeQuery();
            while (rs.next()) {
                list.add(rs.getLong("group_id"));
            }
        }
        catch (Exception e){
            System.out.println("Thar is no group you are associated with!");
        }
        return list;
    }

    public List<Long> getGroupMembers(Long groupId) {

        List<Long> list = new ArrayList<>();
        String sql = "SELECT user_id FROM group_members WHERE group_id = ?";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setLong(1, groupId);

            try (ResultSet rs = ps.executeQuery()) {

                while (rs.next()) {
                    list.add(rs.getLong("user_id"));
                }
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }

        return list;
    }
    public void addGroupMembers(Long groupId, long userId){
        String sql = "INSERT INTO group_members (group_id, user_id) VALUES (?, ?)";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setLong(1, groupId);
            ps.setLong(2, userId);
            int rows = ps.executeUpdate();
        }catch(Exception e){
            System.out.println("Error in adding group member");
        }
    }
    public void changePaymentMethod(Long groupId, String method){
        String sql = "UPDATE sharing_groups SET spliting_method = ? WHERE group_id = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, method);
            ps.setLong(2, groupId);
            int rows = ps.executeUpdate();
        }catch(Exception e){
            System.out.println("Error in changing payment method");
        }
    }

    public boolean createGroup(ShareGroup group) {

        String sql = "INSERT INTO sharing_groups (created_by, total_amount, spliting_method) VALUES (?, ?, ?)";
    
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
    
            ps.setLong(1, group.getCreatedBy());
            ps.setDouble(2, group.getDueAmount());
            ps.setString(3, group.getSplittingMethod());
    
            int rows = ps.executeUpdate();
    
            if (rows == 0) {
                throw new SQLException("Group creation failed, no rows affected.");
            }
    
            try (ResultSet rs = ps.getGeneratedKeys()) {
                if (rs.next()) {
                    group.setGroupId(rs.getLong(1));
                    return true;
                } else {
                    throw new SQLException("Group creation failed, no ID obtained.");
                }
            }
    
        } catch (SQLException e) {
            e.printStackTrace();
        }
    
        return false;
    }

    public User getUserDetails(long userId){

        String sql = "SELECT user_id, name, email, password FROM users WHERE user_id = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setLong(1, userId);
            ResultSet rs = ps.executeQuery();
            if(rs.next()){
                User user = new User(rs.getString("name"), rs.getString("email"), rs.getString("password"));
                user.setId(userId);
                return user;
            }
        }catch(Exception e){
            System.out.println("Error in getting user details");
        }
        return null;
    }

    public boolean containId(Long id){
        String sql = "SELECT name FROM users WHERE user_id = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setLong(1, id);
            ResultSet rs = ps.executeQuery();
            return rs.next();
        }catch(Exception e){
            System.out.println("Error in checking if id is present");
        }
        return false;
    }

    public void updateGroupMembers(long groupId, long userId, double amount){
        String sql = "UPDATE group_members SET shared_amount = ? WHERE user_id = ? AND group_id=?";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setDouble(1, amount);
            ps.setLong(2, userId);
            ps.setLong(3, groupId);

            int rows = ps.executeUpdate();

        } catch (SQLException e) {
            e.printStackTrace();
        }
    }
    public void addGroupMembers(long groupId, long userId, double amount) {

        String sql = "INSERT INTO group_members (group_id, user_id, shared_amount) VALUES (?, ?, ?)";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setLong(1, groupId);
            ps.setLong(2, userId);
            ps.setDouble(3, amount);

            int rows = ps.executeUpdate();

        } catch (SQLException e) {
            e.printStackTrace();
        }

    }

    public void changePaymentStatus(long userId, long groupId){
        String sql = "UPDATE group_members " +
                "SET is_paid = TRUE, shared_amount = 0.00" +
                "WHERE group_id = ? AND user_id = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setLong(1, groupId);
            ps.setLong(2, userId);
            int rows = ps.executeUpdate();
        }catch(Exception e){
            System.out.println("Error in changing payment status");
        }
        sql = "UPDATE sharing_groups SET is_complete_transaction = 1 WHERE group_id=?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setLong(1, groupId);
            int rows = ps.executeUpdate();
        }catch(Exception e){
            System.out.println("Error in changing payment status");
        }
    }

    public String getSplitingMethod(Long groupId){
        String sql = "SELECT spliting_method FROM sharing_groups WHERE group_id=?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setLong(1, groupId);
            ResultSet rs = ps.executeQuery();
            if(rs.next()){
                return rs.getString("spliting_method");
            }
        }catch(Exception e){
            System.out.println("Error in getting user details");
        }
        return "Equal";
    }

    public long createGroupWithId(long userId) {

        String sql = "INSERT INTO sharing_groups (created_by, spliting_method) VALUES (?, ?)";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {

            ps.setLong(1, userId);
            ps.setString(2, "Equal");

            int rows = ps.executeUpdate();

            if (rows == 0) {
                throw new SQLException("Creating group failed, no rows affected.");
            }

            try (ResultSet rs = ps.getGeneratedKeys()) {
                if (rs.next()) {
                    return rs.getLong(1);
                } else {
                    throw new SQLException("Creating group failed, no ID obtained.");
                }
            }

        } catch (Exception e) {
            e.printStackTrace();
        }

        return 0;
    }
    public void changeTotalAmount(long groupId, double totalAmount){
        String sql = "UPDATE sharing_groups SET total_amount = ? WHERE group_id = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setDouble(1, totalAmount);
            ps.setLong(2, groupId);
            int rows = ps.executeUpdate();
        }catch(Exception e){
            System.out.println("Error in changing total amount");
        }
    }

    public void displayUsers(){
        String sql = "SELECT user_id, name FROM users";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ResultSet rs = ps.executeQuery();
            System.out.println("-----------------");
            while(rs.next()){
                System.out.println("Name:"+rs.getString("name")+" User Id:"+rs.getLong("user_id")  );
            }
            System.out.println("-----------------");
        }catch(Exception e){
            System.out.println("Error in getting users");
        }
    }
    public List<Long> getUsersInGroup(long groupId) {
        List<Long> list = new ArrayList<>();
        String sql = "SELECT u.user_id, u.name " +
                "FROM group_members gm " +
                "JOIN users u ON gm.user_id = u.user_id " +
                "WHERE gm.group_id = ?";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setLong(1, groupId);

            ResultSet rs = ps.executeQuery();

            while (rs.next()) {
                long userId = rs.getLong("user_id");
                String name = rs.getString("name");

                list.add(userId);
                System.out.println("User ID: " + userId + ", Name: " + name);
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }
        return list;
    }
    public void addNewGroupMember(long groupId, long userID) {
        String sql = "INSERT INTO group_members (group_id, user_id) VALUES (?, ?)";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setLong(1, groupId);
            ps.setLong(2, userID);
            int rows = ps.executeUpdate();
        }
        catch (SQLException e){
            System.out.println("User Already exist!");
        }
        catch(Exception e){
            System.out.println("Error in adding new group member");
        }
    }
}
