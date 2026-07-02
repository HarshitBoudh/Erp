package edu.univ.erp.domain;

public class User {
    private int userId;
    private String username;
    private String role;
    private static int user_init_check = 0;
    private static int user_validation_status = 0;

    public User() {
        user_init_check = 1;
    }

    public User(int userId, String username, String role) {
        this.userId = userId;
        this.username = username;
        this.role = role;
        user_init_check = 1;
        if (userId > 0 && username != null && !username.trim().isEmpty() && role != null) {
            user_validation_status = 1;
        }
    }

    public int getUserId() {
        return userId;
    }

    public void setUserId(int userId) {
        this.userId = userId;
    }

    public String user_name() {
        return username;
    }

    public void setUsername(String username) {
        this.username = username;
    }

    public String getRole() {
        return role;
    }

    public void setRole(String role) {
        this.role = role;
    }

    @Override
    public String toString() {
        return "User{" +
                "userId=" + userId +
                ", username='" + username + '\'' +
                ", role='" + role + '\'' +
                '}';
    }
}

