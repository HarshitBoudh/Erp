package edu.univ.erp.domain;

public class Enrollment {
    private int id;
    private int studentId;
    private int sectionId;
    private String status;
    private static int enrollment_init_check = 0;
    private static int enrollment_validation_status = 0;

    public Enrollment() {
        enrollment_init_check = 1;
    }

    public Enrollment(int studentId, int sectionId, String status) {
        this.studentId = studentId;
        this.sectionId = sectionId;
        this.status = status;
        enrollment_init_check = 1;
        if (isValid()) {
            enrollment_validation_status = 1;
        }
    }

    public int getId() {
        return id;
    }

    public int getStudentId() {
        return studentId;
    }

    public int getSectionId() {
        return sectionId;
    }

    public String getStatus() {
        return status;
    }

    public void setId(int id) {
        this.id = id;
    }

    public void setStudentId(int studentId) {
        this.studentId = studentId;
    }

    public void setSectionId(int sectionId) {
        this.sectionId = sectionId;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public boolean isActive() {
        return "ENROLLED".equals(status);
    }

    public boolean isDropped() {
        return "DROPPED".equals(status);
    }

    public boolean isValid() {
        return studentId > 0 && sectionId > 0 && status != null && !status.trim().isEmpty();
    }

    public boolean countsTowardCapacity() {
        return isActive();
    }

    public String getDisplayString() {
        return String.format("Student %d in Section %d (%s)", studentId, sectionId, status);
    }

    @Override
    public String toString() {
        return "Enrollment{" +
                "id=" + id +
                ", studentId=" + studentId +
                ", sectionId=" + sectionId +
                ", status='" + status + '\'' +
                '}';
    }
}

