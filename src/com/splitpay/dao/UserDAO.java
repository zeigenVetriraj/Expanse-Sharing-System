package com.splitpay.dao;

import com.splitpay.database.DBConnection;
import com.splitpay.dto.User;

import java.sql.*;

public class UserDAO {
    private static UserDAO userDAO;
    private UserDAO(){

    }

    public static UserDAO getInstance(){
        if(userDAO==null){
            userDAO = new UserDAO();
        }
        return userDAO;
    }

    public boolean validateUser(long userID, String password){
        String sql = "SELECT password FROM users WHERE user_id = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setLong(1, userID);

            try(ResultSet rs = ps.executeQuery()){
                if(rs.next()){
                    String newPassword = rs.getString("password");
                    return newPassword.equals(password);
                }
            }
        }catch(SQLException e) {
            System.out.println("Invalid input");
        }catch(Exception e){
            System.out.println("Invalid Input");
        }
        return false;
    }

    public synchronized boolean createUser(User user){
        String sql = "INSERT INTO users (name, email, password) VALUES (?, ?, ?)";

        try(Connection con = DBConnection.getConnection();
            PreparedStatement ps = con.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)){

            ps.setString(1, user.getName());
            ps.setString(2, user.getEmail());
            ps.setString(3, user.getPasswordHash());

            int rows = ps.executeUpdate();
            if(rows==0){
                throw new SQLException("User Creation failed");
            }

            try(ResultSet rs = ps.getGeneratedKeys()){
                if(rs.next()){
                    long userId = rs.getLong(1);
                    user.setId(userId);
                    return true;
                }
            }
        }catch(SQLException e){
            e.printStackTrace();
            return false;
        }
        catch (Exception e){
            e.printStackTrace();
        }

        return false;
    }

    public boolean validateNameUser(String username, String password) {

        String sql = "SELECT password FROM users WHERE name = ?";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, username);

            try (ResultSet rs = ps.executeQuery()) {

                if (rs.next()) {
                    String storedPass = rs.getString("password");
                    return storedPass.equals(password);
                }
            }

        } catch (SQLException e) {
            e.printStackTrace(); // Don't hide real DB errors
        }

        return false;
    }

    public long getId(String name){
        String sql = "SELECT user_id FROM users WHERE name = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, name);

            try(ResultSet rs = ps.executeQuery()){
                if(rs.next()){
                    return rs.getLong("user_id");
                }
            }
        }catch(SQLException e) {
            System.out.println("Invalid input");
        }catch(Exception e){
            System.out.println("Invalid Input");
        }
        return 0;
    }
    public String getName(long userId) {

        String sql = "SELECT name FROM users WHERE user_id = ?";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setLong(1, userId);

            ResultSet rs = ps.executeQuery();

            if (rs.next()) {
                return rs.getString("name");
            } else {
                return null;
            }

        } catch (SQLException e) {
            e.printStackTrace();
            return null;
        }
    }
}
