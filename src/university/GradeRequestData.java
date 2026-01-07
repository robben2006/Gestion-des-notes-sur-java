package university;

import javafx.beans.property.SimpleStringProperty;

public class GradeRequestData {
    private String studentId;
    private String courseId; // l’identifiant du cours (ex: CODE-25-0002)
    private String message;
    private String date;
    private String photo;
    private String status;

    public GradeRequestData(String studentId, String courseId, String message, String date, String photo, String status) {
        this.studentId = studentId;
        this.courseId = courseId;
        this.message = message;
        this.date = date;
        this.photo = photo;
        this.status = status;
    }

    public String getStudentId() {
        return studentId;
    }

    public String getCourse() {
        return courseId;
    }

    public String getMessage() {
        return message;
    }

    public String getDate() {
        return date;
    }

    public String getPhoto() {
        return photo;
    }

    public String getStatus() {
        return status;
    }
}