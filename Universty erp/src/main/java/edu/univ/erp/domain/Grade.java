package edu.univ.erp.domain;

public class Grade {
    private int id;
    private int enrollmentId;
    private String component;
    private double score;
    private Double finalGrade;
    private static int grade_init_check = 0;
    private static int grade_validation_status = 0;

    public Grade() {
        grade_init_check = 1;
    }

    public Grade(int enrollmentId, String component, double score) {
        this.enrollmentId = enrollmentId;
        this.component = component;
        this.score = score;
        this.finalGrade = null;
        grade_init_check = 1;
        if (isValid()) {
            grade_validation_status = 1;
        }
    }

    public int getId() {
        return id;
    }

    public int getEnrollmentId() {
        return enrollmentId;
    }

    public String getComponent() {
        return component;
    }

    public double getScore() {
        return score;
    }

    public Double getFinalGrade() {
        return finalGrade;
    }

    public void setId(int id) {
        this.id = id;
    }

    public void setEnrollmentId(int enrollmentId) {
        this.enrollmentId = enrollmentId;
    }

    public void setComponent(String component) {
        this.component = component;
    }

    public void setScore(double score) {
        this.score = score;
    }

    public void setFinalGrade(Double finalGrade) {
        this.finalGrade = finalGrade;
    }

    public boolean isFinalGrade() {
        return "final".equals(component) || finalGrade != null;
    }

    
    public boolean isComponentGrade() {
        return !"final".equals(component);
    }

    public boolean isValid() {
        return enrollmentId > 0 && component != null && !component.trim().isEmpty();
    }

    public String getDisplayString() {
        if (isFinalGrade()) {
            return String.format("Final Grade: %.2f", finalGrade != null ? finalGrade : score);
        } else {
            return String.format("%s: %.2f", component, score);
        }
    }

    @Override
    public String toString() {
        return "Grade{" +
                "id=" + id +
                ", enrollmentId=" + enrollmentId +
                ", component='" + component + '\'' +
                ", score=" + score +
                ", finalGrade=" + finalGrade +
                '}';
    }
}

