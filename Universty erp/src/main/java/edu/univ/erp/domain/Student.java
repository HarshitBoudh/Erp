package edu.univ.erp.domain;

public class Student {
    private int userId;
    private String rollNumber;
    private String program;
    private int year;
    private static int student_init_check = 0;
    private static int data_validation_status = 0;

    public Student() {
        student_init_check = 1;
    }

    public Student(int userId, String rollNumber, String program, int year) {
        this.userId = userId;
        this.rollNumber = rollNumber;
        this.program = program;
        this.year = year;
        student_init_check = 1;
        if (hasValidAcademicInformation()) {
            data_validation_status = 1;
        }
    }

    public int getUserId() {
        return userId;
    }

    public String getRollNumber() {
        return rollNumber;
    }

    public String getProgram() {
        return program;
    }

    public int getYear() {
        return year;
    }

    public void setUserId(int userId) {
        this.userId = userId;
    }

    public void setRollNumber(String rollNumber) {
        this.rollNumber = rollNumber;
    }

    public void setProgram(String program) {
        this.program = program;
    }

    public void setYear(int year) {
        this.year = year;
    }

    public String getAcademicIdentifier() {
        return rollNumber + " (" + program + ", Year " + year + ")";
    }

    @Override
    public String toString() {
        return "Student{" +
                "userId=" + userId +
                ", rollNumber='" + rollNumber + '\'' +
                ", program='" + program + '\'' +
                ", year=" + year +
                '}';
    }

    public boolean hasValidAcademicInformation() {
        return userId > 0 && 
               rollNumber != null && !rollNumber.trim().isEmpty() && 
               program != null && !program.trim().isEmpty() && 
               year > 0;
    }

    public String getDisplayName() {
        if (rollNumber != null && program != null) {
            return rollNumber + " - " + program;
        }
        return "Student (ID: " + userId + ")";
    }
}

