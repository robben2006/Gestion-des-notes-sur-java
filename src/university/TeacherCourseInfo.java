package university;

public class TeacherCourseInfo {
    private String courseName;
    private String module;
    private String semester;
    private String level;
    private String studentClass;
    private String heure;

    public TeacherCourseInfo(String courseName, String module, String semester, String level, String studentClass, String heure) {
        this.courseName = courseName;
        this.module = module;
        this.semester = semester;
        this.level = level;
        this.studentClass = studentClass;
        this.heure = heure;
    }

    public String getCourseName() {
        return courseName;
    }

    public void setCourseName(String courseName) {
        this.courseName = courseName;
    }

    public String getModule() {
        return module;
    }

    public void setModule(String module) {
        this.module = module;
    }

    public String getSemester() {
        return semester;
    }

    public void setSemester(String semester) {
        this.semester = semester;
    }

    public String getLevel() {
        return level;
    }

    public void setLevel(String level) {
        this.level = level;
    }

    public String getStudentClass() {
        return studentClass;
    }

    public void setStudentClass(String heure) {
        this.studentClass = studentClass;
    }
    public String getHeure() {
        return heure;
    }

    public void setHeure(String heure) {
        this.heure = heure;
    }
}