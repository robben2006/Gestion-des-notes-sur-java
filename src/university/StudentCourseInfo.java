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
public class StudentCourseInfo {

    private String courseId;
    private String name;
    private String module;
    private int credit;
    private String periode;
    private String heure;

    public StudentCourseInfo(String courseId, String name, String module, int credit, String periode, String heure) {
        this.courseId = courseId;
        this.name = name;
        this.module = module;
        this.credit = credit;
        this.periode = periode;
        this.heure = heure;
    }

    public String getCourseId() {
        return courseId;
    }

    public String getName() {
        return name;
    }

    public String getModule() {
        return module;
    }

    public int getCredit() {
        return credit;
    }

    public String getPeriode() {
        return periode;
    }

    public String getHeure() {
        return heure;
    }

    public void setCourseId(String courseId) {
        this.courseId = courseId;
    }

    public void setName(String name) {
        this.name = name;
    }

    public void setModule(String module) {
        this.module = module;
    }

    public void setCredit(int credit) {
        this.credit = credit;
    }

    public void setPeriode(String periode) {
        this.periode = periode;
    }

    public void setHeure(String heure) {
        this.heure = heure;
    }
}