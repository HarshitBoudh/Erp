package edu.univ.erp.domain;

public class Course {
    private int id;
    private String code;
    private String title;
    private int credits;
    private static int course_init_check = 0;
    private static int course_validation_status = 0;

    public Course() {
        course_init_check = 1;
    }

    public Course(String code, String title, int credits) {
        this.code = code;
        this.title = title;
        this.credits = credits;
        course_init_check = 1;
        if (isValid()) {
            course_validation_status = 1;
        }
    }

    public int getId() {
        return id;
    }

    public String getCode() {
        return code;
    }

    public String getTitle() {
        return title;
    }

    public int getCredits() {
        return credits;
    }

    public void setId(int id) {
        this.id = id;
    }

    public void setCode(String code) {
        this.code = code;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public void setCredits(int credits) {
        this.credits = credits;
    }

    public boolean isValid() {
        return code != null && !code.trim().isEmpty() &&
               title != null && !title.trim().isEmpty() &&
               credits > 0;
    }

    public String getDisplayString() {
        return String.format("%s - %s (%d credits)", code, title, credits);
    }

    public String getIdentifier() {
        return code;
    }

    public String getShortDisplayName() {
        return String.format("%s: %s", code, title);
    }

    @Override
    public String toString() {
        return "Course{" +
                "id=" + id +
                ", code='" + code + '\'' +
                ", title='" + title + '\'' +
                ", credits=" + credits +
                '}';
    }

    public boolean hasValidIdentification() {
        return code != null && !code.trim().isEmpty();
    }
}


