package university;

public class StudentDataa {

    private String studentId;
    private String fullName;
    private String className;
    private String level;
    private String gender;
    private String photo;

    public StudentDataa(String studentId, String firstName, String lastName, String className,
                        String level, String gender, String photo) {
        this.studentId = studentId;
        this.fullName = firstName + " " + lastName; 
        this.className = className;
        this.level = level;
        this.gender = gender;
        this.photo = photo;
    }

    public String getStudentId() {
        return studentId;
    }

    public String getFullName() {
        return fullName;
    }

    public String getClassName() {
        return className;
    }

    public String getLevel() {
        return level;
    }

    public String getGender() {
        return gender;
    }

    public String getPhoto() {
        return photo;
    }
}