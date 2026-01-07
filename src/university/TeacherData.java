package university;

import java.sql.Date;

public class TeacherData {
    private int id;
    private String teacher_Id;
    private String firstName;
    private String lastName;
    private String gender;
    private String course;
    private String className;
    private String level;
    private String year_experience;
    private String image;
    private Date dateInsert;
    private Date dateUpdate;
    private Date dateDelete;

    public TeacherData(int id, String teacher_Id, String firstName, String lastName,
                       String gender, String course, String className, String level,
                       String year_experience, String image, Date dateInsert,
                       Date dateUpdate, Date dateDelete) {
        this.id = id;
        this.teacher_Id = teacher_Id;
        this.firstName = firstName;
        this.lastName = lastName;
        this.gender = gender;
        this.course = course;
        this.className = className;
        this.level = level;
        this.year_experience = year_experience;
        this.image = image;
        this.dateInsert = dateInsert;
        this.dateUpdate = dateUpdate;
        this.dateDelete = dateDelete;
    }

    // Getters
    public int getId() { return id; }
    public String getTeacher_Id() { return teacher_Id; }
    public String getFirstName() { return firstName; }
    public String getLastName() { return lastName; }
    public String getGender() { return gender; }
    public String getCourse() { return course; }
    public String getClassName() { return className; }
    public String getLevel() { return level; }
    public String getYear_experience() { return year_experience; }
    public String getImage() { return image; }
    public Date getDateInsert() { return dateInsert; }
    public Date getDateUpdate() { return dateUpdate; }
    public Date getDateDelete() { return dateDelete; }

    // Setters
    public void setId(int id) { this.id = id; }
    public void setTeacher_id(String teacher_id) { this.teacher_Id = teacher_Id; }
    public void setFirstName(String firstName) { this.firstName = firstName; }
    public void setLastName(String lastName) { this.lastName = lastName; }
    public void setGender(String gender) { this.gender = gender; }
    public void setCourse(String course) { this.course = course; }
    public void setClassName(String className) { this.className = className; }
    public void setLevel(String level) { this.level = level; }
    public void setYear_experience(String year_experience) { this.year_experience = year_experience; }
    public void setImage(String image) { this.image = image; }
    public void setDateInsert(Date dateInsert) { this.dateInsert = dateInsert; }
    public void setDateUpdate(Date dateUpdate) { this.dateUpdate = dateUpdate; }
    public void setDateDelete(Date dateDelete) { this.dateDelete = dateDelete; }
}
