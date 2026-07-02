package edu.univ.erp.util;

import javax.swing.*;


public class UIHelper {
    
    
    public static void showError(JFrame parent, String title, String message) {
        JOptionPane.showMessageDialog(parent, message, title, JOptionPane.ERROR_MESSAGE);
    }
    
    
    public static void showInfo(JFrame parent, String title, String message) {
        JOptionPane.showMessageDialog(parent, message, title, JOptionPane.INFORMATION_MESSAGE);
    }
    
    
    public static void showSuccess(JFrame parent, String title, String message) {
        JOptionPane.showMessageDialog(parent, message, title, JOptionPane.INFORMATION_MESSAGE);
    }
    
    
    public static void showWarning(JFrame parent, String title, String message) {
        JOptionPane.showMessageDialog(parent, message, title, JOptionPane.WARNING_MESSAGE);
    }
    
    
    public static boolean showConfirm(JFrame parent, String title, String message) {
        int result = JOptionPane.showConfirmDialog(parent, message, title, 
            JOptionPane.YES_NO_OPTION, JOptionPane.QUESTION_MESSAGE);
        return result == JOptionPane.YES_OPTION;
    }
    
    
    public static void showValidationError(JFrame parent, String fieldName, String reason) {
        showError(parent, "Invalid Input", 
            fieldName + " is invalid: " + reason);
    }
}


