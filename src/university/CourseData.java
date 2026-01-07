package university;

public class CourseData {

    private String courseId;
    private String name;
    private String level;
    private String className;
    private String module;
    private int credit;
    private String periode;
    private String heure;

    public CourseData(String courseId, String name, String level,
                      String className, String module, int credit, String periode, String heure) {
        this.courseId = courseId;
        this.name = name;
        this.level = level;
        this.className = className;
        this.module = module;
        this.credit = credit;
        this.periode = periode;
        this.heure = heure;
        
    }

    public String getCourseId() {
        return courseId;
    }

    public void setCourseId(String courseId) {
        this.courseId = courseId;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getLevel() {
        return level;
    }

    public void setLevel(String level) {
        this.level = level;
    }

    public String getClassName() {
        return className;
    }

    public void setClassName(String className) {
        this.className = className;
    }

    public String getModule() {
        return module;
    }

    public void setModule(String module) {
        this.module = module;
    }

    public int getCredit() {
        return credit;
    }

    public void setCredit(int credit) {
        this.credit = credit;
    }
    
    public String getPeriode() {
        return periode;
    }

    public void setPeriode(String periode) {
        this.periode = periode;
    }
    
     public String getHeure() {
        return heure;
    }

    public void setHeure(String heure) {
        this.heure = heure;
    }

   
}
