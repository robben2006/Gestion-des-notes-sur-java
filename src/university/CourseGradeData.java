/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package university;

/**
 *
 * @author user
 */
public class CourseGradeData {
    
    private String module, courseName, courseId;
    private int credit;
    private double cc1, cc2, sn;

    public CourseGradeData(String module, String courseName, int credit, double cc1, double cc2, double sn) {
        this.module = module;
        this.courseName = courseName;
        this.credit = credit;
        this.cc1 = cc1;
        this.cc2 = cc2;
        this.sn = sn;
    }

        public CourseGradeData(String courseId, String courseName, String module, int credit, double cc1, double cc2, double sn) {
        this.courseId = courseId;
        this.courseName = courseName;
        this.module = module;
        this.credit = credit;
        this.cc1 = cc1;
        this.cc2 = cc2;
        this.sn = sn;
    }
    
    public String getModule() { return module; }
    public String getCourseName() { return courseName; }
    public int getCredit() { return credit; }
    public double getCc1() { return cc1; }
    public double getCc2() { return cc2; }
    public double getSn () {return sn;}

    
}
