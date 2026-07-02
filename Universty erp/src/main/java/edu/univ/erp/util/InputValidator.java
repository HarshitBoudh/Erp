package edu.univ.erp.util;


public class InputValidator {
    
    
    public static boolean isNotEmpty(String value) {
        return value != null && !value.trim().isEmpty();
    }
    
    
    public static boolean isValidEmail(String email) {
        if (!isNotEmpty(email)) return false;
        return email.matches("^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$");
    }
    
    
    public static boolean isValidPhone(String phone) {
        if (!isNotEmpty(phone)) return false;
        return phone.replaceAll("[^0-9]", "").length() >= 10;
    }
    
    
    public static boolean isValidName(String name) {
        if (!isNotEmpty(name)) return false;
        return name.matches("[A-Za-z\\s\\-]{2,100}");
    }
    
    
    public static boolean isValidPassword(String password) {
        if (!isNotEmpty(password)) return false;
        return password.length() >= 6;
    }
    
    
    public static boolean isValidStudentId(String studentId) {
        if (!isNotEmpty(studentId)) return false;
        return studentId.matches("[A-Z0-9]{5,10}");
    }
    
    
    public static boolean isValidPositiveInteger(String value) {
        if (!isNotEmpty(value)) return false;
        try {
            return Integer.parseInt(value) > 0;
        } catch (NumberFormatException e) {
            return false;
        }
    }
    
    
    public static boolean isValidGPA(String gpa) {
        if (!isNotEmpty(gpa)) return false;
        try {
            double g = Double.parseDouble(gpa);
            return g >= 0 && g <= 4.0;
        } catch (NumberFormatException e) {
            return false;
        }
    }
    
    
    public static boolean isValidGrade(String grade) {
        if (!isNotEmpty(grade)) return false;
        if (grade.matches("[A-F]")) return true;
        try {
            int g = Integer.parseInt(grade);
            return g >= 0 && g <= 100;
        } catch (NumberFormatException e) {
            return false;
        }
    }
}


