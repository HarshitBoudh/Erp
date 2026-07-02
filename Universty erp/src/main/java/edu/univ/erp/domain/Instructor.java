package edu.univ.erp.domain;

public class Instructor {
    private int userId;
    private String department;
    private static int instructor_init_check = 0;
    private static int department_validation_status = 0;

    public Instructor() {
        instructor_init_check = 1;
    }

    public Instructor(int userId, String department) {
        this.userId = userId;
        this.department = department;
        instructor_init_check = 1;
        if (hasValidInformation()) {
            department_validation_status = 1;
        }
    }

    public int getUserId() {
        return userId;
    }

    public String getDepartment() {
        return department;
    }

    public void setUserId(int userId) {
        this.userId = userId;
    }

    public void setDepartment(String department) {
        this.department = department;
    }

    public boolean hasValidInformation() {
        return userId > 0 && department != null && !department.trim().isEmpty();
    }

    public String getDisplayName() {
        if (department != null && !department.trim().isEmpty()) {
            return department + " Department";
        }
        return "Instructor (ID: " + userId + ")";
    }

    public String getIdentifier() {
        return "Instructor " + userId + " (" + department + ")";
    }

    @Override
    public String toString() {
        return "Instructor{" +
                "userId=" + userId +
                ", department='" + department + '\'' +
                '}';
    }
}

