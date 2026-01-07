package university;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.util.ArrayList;
import java.util.List;

public class Database {

    public static Connection connectDB() {
        try {
            Class.forName("com.mysql.cj.jdbc.Driver"); 
            String url = "jdbc:mysql://localhost:3306/university"; 
            String user = "root"; 
            String password = ""; 

            return DriverManager.getConnection(url, user, password);

        } catch (Exception e) {
            e.printStackTrace();
            return null;
        }
    }

    public StudentData getStudentDataById(String studentId) {
        String sql = "SELECT student_id, First_name, Last_name, Class, Level, Gender, image FROM student WHERE student_id = ?";
        try (Connection conn = connectDB();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, studentId);
            ResultSet rs = ps.executeQuery();

            if (rs.next()) {
                return new StudentData(
                    rs.getString("student_id"),
                    rs.getString("First_name"),
                    rs.getString("Last_name"),
                    rs.getString("Class"),
                    rs.getString("Level"),
                    rs.getString("Gender"),
                    rs.getString("image")
                );
            }

        } catch (Exception e) {
            e.printStackTrace();
        }

        return null;
    }

    public List<CourseGradeData> getNotesByStudentAndSemester(String studentId, String semester) {
        List<CourseGradeData> notes = new ArrayList<>();
        String sql = "SELECT g.*, c.name as course_name, c.module, c.credit " +
                     "FROM grades g JOIN course c ON g.course_id = c.course_id " +
                     "WHERE g.student_id = ? AND g.semester = ?";

        try (Connection conn = connectDB();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, studentId);
            ps.setString(2, semester);
            ResultSet rs = ps.executeQuery();

            while (rs.next()) {
                double cc1 = semester.equals("1") ? rs.getDouble("cc1") : rs.getDouble("cc3");
                double cc2 = semester.equals("1") ? rs.getDouble("cc2") : rs.getDouble("cc4");
                double sn  = semester.equals("1") ? rs.getDouble("sn1") : rs.getDouble("sn2");

                notes.add(new CourseGradeData(
                    rs.getString("course_id"),
                    rs.getString("course_name"),
                    rs.getString("module"),
                    rs.getInt("credit"),
                    cc1,
                    cc2,
                    sn
                ));
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return notes;
    }
}