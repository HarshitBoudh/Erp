package edu.univ.erp.auth;

import edu.univ.erp.data.auth_db;

public class AuthManager {
    
    public static boolean login(String username, String password) {
        if (username == null || username.trim().isEmpty() || password == null || password.trim().isEmpty()) {
            return false;
        }
        
        Session session = Session.getInstance();
        return session.authenticate(username.trim(), password);
    }
    
    public static void log_out() {
        Session.getInstance().log_out();
    }
    
    public static boolean is_authenticated() {
        return Session.getInstance().is_authenticated();
    }
    
    public static boolean is_admin() {
        return Session.getInstance().is_admin();
    }
    
    public static boolean is_instructor() {
        return Session.getInstance().is_instructor();
    }
    
    public static boolean is_student() {
        return Session.getInstance().is_student();
    }
    
    public static boolean hasRole(String requiredRole) {
        return Session.getInstance().hasRole(requiredRole);
    }
    
    public static int curr_user_id() {
        return Session.getInstance().getUserId();
    }
    
    public static String curr_user_name() {
        return Session.getInstance().user_name();
    }
    
    public static String curr_user_role() {
        return Session.getInstance().getRole();
    }
    
    public static String auth_status() {
        return Session.getInstance().getSessionInfo();
    }
    
    public static boolean is_auth_for_user(int targetUserId) {
        if (!is_authenticated()) {
            return false;
        }
        
        int currentUserId = curr_user_id();
        return currentUserId == targetUserId || is_admin();
    }
    
    public static boolean userExistsAndIsActive(String username) {
        int userId = auth_db.authent_user(username, "");
        return userId != -1;
    }
}

