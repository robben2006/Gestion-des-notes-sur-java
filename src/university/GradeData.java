package university;

import java.sql.Timestamp;

public class GradeData {
    private String studentId;
    private String courseId;
    private String courseName;
    private String module;
    private double credit;
    private String semester;
    private String className;
    private String level;
    private Timestamp dateInsert;

    private double cc1, cc2, sn1;
    private double cc3, cc4, sn2;

    public GradeData(String studentId, String courseId, String courseName,
                     String semester, String className, String level, Timestamp dateInsert,
                     double cc1, double cc2, double sn) {
        this.studentId = studentId;
        this.courseId = courseId;
        this.courseName = courseName;
        this.semester = semester;
        this.level = level;
        this.className = className;
        this.dateInsert = dateInsert;

        if ("1".equals(semester)) {
            this.cc1 = cc1;
            this.cc2 = cc2;
            this.sn1 = sn;
        } else {
            this.cc3 = cc1;
            this.cc4 = cc2;
            this.sn2 = sn;
        }
    }

    // Getters et setters

    public String getStudentId() { return studentId; }
    public String getCourseId() { return courseId; }
    public String getCourseName() { return courseName; }
    public String getSemester() { return semester; }
    public String getClassName() { return className; }
    public String getLevel() { return level; }
    public Timestamp getDateInsert() { return dateInsert; }

    public double getCc1() { return cc1; }
    public double getCc2() { return cc2; }
    public double getSn1() { return sn1; }

    public double getCc3() { return cc3; }
    public double getCc4() { return cc4; }
    public double getSn2() { return sn2; }

    public String getModule() { return module; }
    public void setModule(String module) { this.module = module; }

    public double getCredit() { return credit; }
    public void setCredit(double credit) { this.credit = credit; }

    public void setCc1(double cc1) { this.cc1 = cc1; }
    public void setCc2(double cc2) { this.cc2 = cc2; }
    public void setSn1(double sn1) { this.sn1 = sn1; }
    public void setCc3(double cc3) { this.cc3 = cc3; }
    public void setCc4(double cc4) { this.cc4 = cc4; }
    public void setSn2(double sn2) { this.sn2 = sn2; }
}