package university;

public class UserData {
    private Integer id;
    private String email;
    private String username;
    private String password;
    private String role;
    private String studentId;
    private String teacherId;
    private String date;

    public UserData(Integer id, String email, String username, String password, String role,
                    String studentId, String teacherId, String date) {
        this.id = id;
        this.email = email;
        this.username = username;
        this.password = password;
        this.role = role;
        this.studentId = studentId;
        this.teacherId = teacherId;
        this.date = date;
    }

    public Integer getId() { return id; }
    public String getEmail() { return email; }
    public String getUsername() { return username; }
    public String getPassword() { return password; }
    public String getRole() { return role; }
    public String getStudentId() { return studentId; }
    public String getTeacherId() { return teacherId; }
    public String getDate() { return date; }

    public void setId(Integer id) { this.id = id; }
    public void setEmail(String email) { this.email = email; }
    public void setUsername(String username) { this.username = username; }
    public void setPassword(String password) { this.password = password; }
    public void setRole(String role) { this.role = role; }
    public void setStudentId(String studentId) { this.studentId = studentId; }
    public void setTeacherId(String teacherId) { this.teacherId = teacherId; }
    public void setDate(String date) { this.date = date; }
}