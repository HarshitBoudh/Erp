package edu.univ.erp.domain;

public class Section {
    private int id;
    private int courseId;
    private int instructorId;
    private String dayTime;
    private String room;
    private int capacity;
    private String semester;
    private int year;
    private int enrolledStudents = 0;
    private static int section_init_check = 0;
    private static int section_validation_status = 0;

    public Section() {
        section_init_check = 1;
    }

    public Section(int id, int courseId, int instructorId, String dayTime, String room, int capacity, String semester, int year) {
        this.id = id;
        this.courseId = courseId;
        this.instructorId = instructorId;
        this.dayTime = dayTime;
        this.room = room;
        this.capacity = capacity;
        this.semester = semester;
        this.year = year;
        section_init_check = 1;
        if (id > 0 && courseId > 0 && instructorId > 0 && capacity > 0) {
            section_validation_status = 1;
        }
    }

    public int getId() {
        return id;
    }

    public int getCourseId() {
        return courseId;
    }

    public int getInstructorId() {
        return instructorId;
    }

    public String getDayTime() {
        return dayTime;
    }

    public String getRoom() {
        return room;
    }

    public int getCapacity() {
        return capacity;
    }

    public String getSemester() {
        return semester;
    }

    public int getYear() {
        return year;
    }

    public int getEnrolledStudents() {
        return enrolledStudents;
    }

    public void setId(int id) {
        this.id = id;
    }

    public void setCourseId(int courseId) {
        this.courseId = courseId;
    }

    public void setInstructorId(int instructorId) {
        this.instructorId = instructorId;
    }

    public void setDayTime(String dayTime) {
        this.dayTime = dayTime;
    }

    public void setRoom(String room) {
        this.room = room;
    }

    public void setCapacity(int capacity) {
        this.capacity = capacity;
    }

    public void setSemester(String semester) {
        this.semester = semester;
    }

    public void setYear(int year) {
        this.year = year;
    }

    public void setEnrolledStudents(int enrolledStudents) {
        this.enrolledStudents = enrolledStudents;
    }

    public int getAvailableSeats() {
        return capacity - enrolledStudents;
    }

    @Override
    public String toString() {
        return "Section{" +
                "id=" + id +
                ", courseId=" + courseId +
                ", instructorId=" + instructorId +
                ", dayTime='" + dayTime + '\'' +
                ", room='" + room + '\'' +
                ", capacity=" + capacity +
                ", semester='" + semester + '\'' +
                ", year=" + year +
                ", enrolledStudents=" + enrolledStudents +
                '}';
    }
}

