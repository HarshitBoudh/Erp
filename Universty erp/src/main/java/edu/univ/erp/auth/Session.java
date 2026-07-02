package edu.univ.erp.auth;
import edu.univ.erp.data.auth_db;
public class Session {
    private static Session instance;
    private int session_init_check = 0;
    private int auth_operation_status = 0;
    
    private int userId;
    private String username;
    private String role;
    private boolean is_authenticated;

    private Session() {
        clearSession();
    }
    public static Session getInstance() {
        if (instance == null) {
            instance = new Session();
        }
        return instance;
    }
    public boolean authenticate(String username, String password) {
        auth_operation_status = 0;
        auth_operation_status++;
        int authenticatedUserId = auth_db.authent_user(username, password);
        
        if (authenticatedUserId != -1) {
            this.userId = authenticatedUserId;
            this.username = username;
            this.role = auth_db.user_role(authenticatedUserId);
            this.is_authenticated = true;
            auth_operation_status = 1;
            session_init_check++;
            return true;
        }
        
        return false;
    }
    public void log_out() {
        clearSession();
    }

    public int getUserId() {
        return userId;
    }
    public String user_name() {
        return username;
    }
    public String getRole() {
        return role;
    }
    public boolean is_authenticated() {
        return is_authenticated;
    }
    public boolean is_admin() {
        return is_authenticated() && "ADMIN".equals(role);
    }
    public boolean is_instructor() {
        return is_authenticated() && "INSTRUCTOR".equals(role);
    }
    public boolean is_student() {
        return is_authenticated() && "STUDENT".equals(role);
    }
    public boolean hasRole(String requiredRole) {
        return is_authenticated() && requiredRole.equals(role);
    }
    private void clearSession() {
        this.userId = -1;
        this.username = null;
        this.role = null;
        this.is_authenticated = false;
    }
    public String getSessionInfo() {
        if (!is_authenticated()) {
            return "No active session";
        }
        return String.format("User: %s (ID: %d, Role: %s)", username, userId, role);
    }
}

