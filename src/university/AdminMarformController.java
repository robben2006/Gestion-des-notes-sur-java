package university;

import java.awt.Desktop;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileNotFoundException;
import java.io.IOException;
import java.io.InputStream;
import java.net.URL;
import java.nio.charset.StandardCharsets;
import java.nio.file.*;
import java.sql.*;
import java.text.SimpleDateFormat;
import java.time.LocalDate;
import java.util.*;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.*;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.control.cell.TextFieldTableCell;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.AnchorPane;
import javafx.stage.*;
import javafx.util.converter.DoubleStringConverter;

import javafx.fxml.FXML;
import javafx.scene.chart.BarChart;
import javafx.scene.chart.CategoryAxis;
import javafx.scene.chart.LineChart;
import javafx.scene.chart.NumberAxis;
import javafx.scene.chart.PieChart;
import javafx.scene.chart.XYChart;
import javafx.scene.control.Button;
import javafx.stage.Stage;

public class AdminMarformController implements Initializable {

    private Connection connect;
    private PreparedStatement prepare;
    private ResultSet result;

    private AlertMessage alert = new AlertMessage();
    private Image image;

    @FXML private AnchorPane main_form;
    
 @FXML
private Button btnGenerateReport;
 
public List<CourseGradeData> getStudentGrades(String studentId, String semester) {
    List<CourseGradeData> list = new ArrayList<>();

    String sql = "SELECT g.*, c.name AS course_name, c.credit, c.module FROM grades g JOIN course c ON g.course_id = c.course_id WHERE g.student_id = ? AND g.semester = ?";

    try {
        connect = Database.connectDB();
        prepare = connect.prepareStatement(sql);
        prepare.setString(1, studentId);
        prepare.setString(2, semester);
        result = prepare.executeQuery();

        // Détermine dynamiquement les bons noms de colonnes
        String colCC1 = semester.equals("1") ? "cc1" : "cc3";
        String colCC2 = semester.equals("1") ? "cc2" : "cc4";
        String colSN = semester.equals("1") ? "sn1" : "sn2";

        while (result.next()) {
            list.add(new CourseGradeData(
                result.getString("module"),
                result.getString("course_name"),
                result.getInt("credit"),
                result.getDouble(colCC1),
                result.getDouble(colCC2),
                result.getDouble(colSN)
            ));
        }

    } catch (Exception e) {
        e.printStackTrace();
    }

    return list;
}
    
    
private StudentData getStudentInfo(String studentID) {
    String sql = "SELECT * FROM student WHERE student_id = ?";
    try (Connection conn = Database.connectDB();
         PreparedStatement stmt = conn.prepareStatement(sql)) {
        
        stmt.setString(1, studentID);
        ResultSet rs = stmt.executeQuery();
        
        if (rs.next()) {
            return new StudentData(
                rs.getInt("id"),
                rs.getString("student_id"),
                rs.getString("first_name"),
                rs.getString("last_name"),
                rs.getString("gender"),
                rs.getDate("birth_date"),
                rs.getString("year"),
                rs.getString("level"),
                rs.getString("class"),
                rs.getString("image"),
                rs.getDate("date_insert"),
                rs.getDate("date_update"),
                rs.getDate("date_delete")
            );
        }
    } catch (SQLException e) {
        e.printStackTrace();
    }
    return null;
}
 
@FXML
private void generateReportCard() {
    
    GradeData selected = grade_table.getSelectionModel().getSelectedItem();

    if (selected == null) {
        alert("Veuillez sélectionner un étudiant dans le tableau.", Alert.AlertType.WARNING);
        return;
    }

    try {
       
        StudentData student = getStudentInfo(selected.getStudentId());
        if (student == null) {
            alert("Informations de l'étudiant introuvables pour l'ID : " + selected.getStudentId(), Alert.AlertType.ERROR);
            return;
        }

       
        List<CourseGradeData> notes = getStudentGrades(selected.getStudentId(), selected.getSemester());
        if (notes == null || notes.isEmpty()) {
            alert("Aucune note trouvée pour cet étudiant au semestre " + selected.getSemester(), Alert.AlertType.INFORMATION);
            return;
        }

        
        String html = BulletinGenerator.generate(student, notes, selected.getSemester());

       
        Path file = Paths.get("bulletin_" + student.getStudentID() + ".html");
        Files.write(file, html.getBytes(StandardCharsets.UTF_8));

      
        Desktop.getDesktop().browse(file.toUri());

    } catch (Exception e) {
        e.printStackTrace(); 
        alert("Erreur lors de la génération du bulletin : " + e.getMessage(), Alert.AlertType.ERROR);
    }
}

    private boolean isDarkTheme = false;

    @FXML
    private void changeTheme() {
        // Récupérer la scène à partir du bouton
        Scene scene = btnTheme.getScene();
        if (scene == null) return; // sécurité

        if (isDarkTheme) {
            scene.getStylesheets().clear();
            scene.getStylesheets().add(getClass().getResource("/style_vert_blanc.css").toExternalForm());
            isDarkTheme = false;
        } else {
            scene.getStylesheets().clear();
            scene.getStylesheets().add(getClass().getResource("/style_sombre.css").toExternalForm());
            isDarkTheme = true;
        }
    }



private ObservableList<StudentData> studentList = FXCollections.observableArrayList();


ObservableList<CourseData> courseList = FXCollections.observableArrayList();

    
    @FXML private TableView<StudentData> addStudent_tableView;
    @FXML private TableColumn<StudentData, String> addStudent_cd_StudentNumber;
    @FXML private TableColumn<StudentData, String> addStudent_cd_name;
    @FXML private TableColumn<StudentData, String> addStudent_cd_lastname;
    @FXML private TableColumn<StudentData, String> addStudent_cd_gender;
    @FXML private TableColumn<StudentData, String> addStudent_cd_birthDate;
    @FXML private TableColumn<StudentData, String> addStudent_cd_year;
    @FXML private TableColumn<StudentData, String> addStudent_cd_level;
     @FXML private TableColumn<StudentData, java.sql.Date> addStudent_cd_class;
      @FXML private TableColumn<StudentData, java.sql.Date> addStudent_cd_dateinsert;
     
    @FXML private TextField Student_Matricule;
    @FXML private TextField Student_name;
    @FXML private TextField Student_lastName;
    @FXML private DatePicker Student_birthDate;
    @FXML private ComboBox<String> Student_course;
    @FXML private ComboBox<String> Student_section;
    @FXML private ComboBox<String> Student_gender;
    
    
    @FXML private TextField Course_ID;
    @FXML private TextField Course_Name;
    @FXML private ComboBox<String> Course_Level;
    @FXML private ComboBox<String> Course_Class;
    @FXML private ComboBox<String> Course_Module;
    @FXML private TextField Course_Credit;
    @FXML private ComboBox<String> Course_Periode;
    @FXML private TextField Course_Heure;
   
    @FXML private TableView<CourseData> course_table;
    @FXML private TableColumn<CourseData, String> col_id;
    @FXML private TableColumn<CourseData, String> col_idc;
    @FXML private TableColumn<CourseData, String> col_name;
    @FXML private TableColumn<CourseData, String> col_level;
    @FXML private TableColumn<CourseData, String> col_class;
    @FXML private TableColumn<CourseData, String> col_module;
    @FXML private TableColumn<CourseData, Integer> col_credit;
    @FXML private TableColumn<CourseData, String> col_periode;
 @FXML private TableColumn<CourseData, String> col_heure;
    
    
   

    @FXML
    private ComboBox<String> Teacher_Class;

    @FXML
    private ComboBox<String> Teacher_Course;

    @FXML
    private TextField Teacher_Experience;

    @FXML
    private TextField Teacher_FirstName;

    @FXML
    private ComboBox<String> Teacher_Gender;

    @FXML
    private TextField Teacher_LastName;

    @FXML
    private ComboBox<String> Teacher_Level;

    @FXML
    private TextField Teacher_Matricule;

    @FXML
    private Button Teacherimportn_Btn;
     @FXML
    private Button logoutBtn;
   @FXML private TableView<TeacherData> addTeacher_tableView;
   @FXML private ImageView Teacher_image;
   
   
   
   
   
   
   
   
@FXML private ComboBox<String> Filter_Semester, Filter_Class, Filter_Type;
@FXML private TableView<GradeData> grade_table;
@FXML private TableColumn<GradeData, String> grade_col_student, grade_col_course, grade_col_courseName,grade_col_level, grade_col_semester, grade_col_type, grade_col_class;
@FXML private TableColumn<GradeData, Double> grade_col_score;
@FXML private TableColumn<GradeData, Timestamp> grade_col_date;
   
   
   
   
     @FXML
    private TableColumn<TeacherData, String> teacher_col_class;

    @FXML
    private TableColumn<TeacherData, String> teacher_col_course;

    @FXML
    private TableColumn<TeacherData, String> teacher_col_dateinsert;

    @FXML
    private TableColumn<TeacherData, String> teacher_col_expérience;

    @FXML
    private TableColumn<TeacherData, String> teacher_col_firstname;

    @FXML
    private TableColumn<TeacherData, String> teacher_col_gender;

    @FXML
    private TableColumn<TeacherData, String> teacher_col_lastname;

    @FXML
    private TableColumn<TeacherData, String> teacher_col_level;

    @FXML
    private TableColumn<TeacherData, String> teacher_col_matricule;
  

    
    @FXML private TextField search_field;
    @FXML private TextField tearch_field;
    
    @FXML private TextField search_fieldcourse;
    @FXML private TextField teacherSearchField;
@FXML private ComboBox<String> filtreCombo;
@FXML private ComboBox<String> valeurCombo;;
    @FXML private ImageView Student_image;
    @FXML private Button Student_addbtn;
    @FXML private Button Student_importbtn;
    @FXML private Button Student_updateBtn;
    @FXML private Button Student_deleteBtn;
    
   
   
    
    @FXML private AnchorPane StudentForm;
@FXML private AnchorPane TeacherForm;
@FXML private AnchorPane DashboardForm;
@FXML private AnchorPane CourseForm;
@FXML private AnchorPane GradesForm;
@FXML private AnchorPane ReportCardsForm;
@FXML private AnchorPane UsersForm;
@FXML private AnchorPane TimeTableForm;




    

    private ObservableList<StudentData> addStudentListData;
     private ObservableList<TeacherData> addTeacherListData;
     
     
public ObservableList<TeacherData> addTeacherGetData() {
    ObservableList<TeacherData> listData = FXCollections.observableArrayList();
    String sql = "SELECT * FROM teacher";

    connect = Database.connectDB();
    TeacherData tData;

    try {
        prepare = connect.prepareStatement(sql);
        result = prepare.executeQuery();

        while (result.next()) {
            java.sql.Date dateUpdate = result.getDate("date_update");
            java.sql.Date dateDelete = result.getDate("date_delete");

            tData = new TeacherData(
                result.getInt("id"),
                result.getString("teacher_id"),
                result.getString("First_name"),
                result.getString("Last_Name"),
                result.getString("gender"),
                result.getString("Course"),
                result.getString("Class"),
                result.getString("Level"),
                result.getString("year_experience"),
                result.getString("image"),
                result.getDate("date_insert"),
                dateUpdate,
                dateDelete
            );

            listData.add(tData);
        }
    } catch (Exception e) {
        e.printStackTrace();
    }

    return listData;
}


     
     public void addTeacherDisplayData() {
        
         teacher_col_matricule.setCellValueFactory(new PropertyValueFactory<>("teacher_Id"));
    teacher_col_firstname.setCellValueFactory(new PropertyValueFactory<>("FirstName"));
    teacher_col_lastname.setCellValueFactory(new PropertyValueFactory<>("LastName"));
     
    
    teacher_col_gender.setCellValueFactory(new PropertyValueFactory<>("gender"));
    
    teacher_col_course.setCellValueFactory(new PropertyValueFactory<>("course"));
    teacher_col_class.setCellValueFactory(new PropertyValueFactory<>("className"));
    teacher_col_level.setCellValueFactory(new PropertyValueFactory<>("level"));
    
    teacher_col_expérience.setCellValueFactory(new PropertyValueFactory<>("year_experience"));
    teacher_col_dateinsert.setCellValueFactory(new PropertyValueFactory<>("dateInsert"));
    
    

    addTeacherListData = addTeacherGetData();
    addTeacher_tableView.setItems(addTeacherListData);
}

@FXML
private void addTeacherBtn(javafx.event.ActionEvent event) {

    if (Teacher_Matricule.getText().isEmpty()
            || Teacher_FirstName.getText().isEmpty()
            || Teacher_LastName.getText().isEmpty()
            || Teacher_Gender.getSelectionModel().isEmpty()
            || Teacher_Course.getSelectionModel().isEmpty()
            || Teacher_Class.getSelectionModel().isEmpty()
            || Teacher_Level.getSelectionModel().isEmpty()
            || Teacher_Experience.getText().isEmpty()
            || ListData.path == null || ListData.path.isEmpty()) {

        alert.errorMessage("Please fill all blank fields.");
        return;
    }

    try {
        connect = Database.connectDB();

        String teacher_Id = Teacher_Matricule.getText();
        String firstName = Teacher_FirstName.getText();
        String lastName = Teacher_LastName.getText();
        String gender = Teacher_Gender.getSelectionModel().getSelectedItem();
        String course = Teacher_Course.getSelectionModel().getSelectedItem();
        String className = Teacher_Class.getSelectionModel().getSelectedItem();
        String level = Teacher_Level.getSelectionModel().getSelectedItem();
        String experience = Teacher_Experience.getText();

        java.sql.Date sqlDate = new java.sql.Date(System.currentTimeMillis());

        // Rechercher si le prof existe déjà dans la table teacher
        String checkSql = "SELECT * FROM teacher WHERE teacher_id = ?";
        PreparedStatement checkStmt = connect.prepareStatement(checkSql);
        checkStmt.setString(1, teacher_Id);
        ResultSet rs = checkStmt.executeQuery();

        if (rs.next()) {
            // Vérifier les données personnelles
            boolean sameInfo =
                    rs.getString("First_name").equalsIgnoreCase(firstName) &&
                    rs.getString("Last_Name").equalsIgnoreCase(lastName) &&
                    rs.getString("gender").equalsIgnoreCase(gender) &&
                    rs.getString("year_experience").equalsIgnoreCase(experience);

            if (!sameInfo) {
                alert.errorMessage("Conflict: Same matricule but different identity.");
                return;
            }

            // Fusionner les champs
            String newCourse = mergeUnique(rs.getString("Course"), course);
            String newClass = mergeUnique(rs.getString("Class"), className);
            String newLevel = mergeUnique(rs.getString("Level"), level);

            String updateSql = "UPDATE teacher SET Course = ?, Class = ?, Level = ?, date_update = ? WHERE teacher_id = ?";
            PreparedStatement updateStmt = connect.prepareStatement(updateSql);
            updateStmt.setString(1, newCourse);
            updateStmt.setString(2, newClass);
            updateStmt.setString(3, newLevel);
            updateStmt.setDate(4, sqlDate);
            updateStmt.setString(5, teacher_Id);

            updateStmt.executeUpdate();

            alert.successMessage("Teacher updated successfully!");

        } else {
            // Nettoyer nom de fichier image
            String cleanFileName = teacher_Id.replaceAll("[^a-zA-Z0-9\\.\\-]", "_") + ".jpg";

            Path destinationDir = Paths.get("src", "Teacher_Directory");
            if (!Files.exists(destinationDir)) {
                Files.createDirectories(destinationDir);
            }

            Path source = Paths.get(ListData.path);
            Path destination = destinationDir.resolve(cleanFileName);
            Files.copy(source, destination, StandardCopyOption.REPLACE_EXISTING);

            // Insert Teacher
            String insertSql = "INSERT INTO teacher (teacher_id, First_name, Last_Name, gender, Course, Class, Level, year_experience, image, date_insert) "
                             + "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?)";
            PreparedStatement insertStmt = connect.prepareStatement(insertSql);
            insertStmt.setString(1, teacher_Id);
            insertStmt.setString(2, firstName);
            insertStmt.setString(3, lastName);
            insertStmt.setString(4, gender);
            insertStmt.setString(5, course);
            insertStmt.setString(6, className);
            insertStmt.setString(7, level);
            insertStmt.setString(8, experience);
            insertStmt.setString(9, destination.toString());
            insertStmt.setDate(10, sqlDate);

            insertStmt.executeUpdate();

            // Créer l'utilisateur si pas encore
            String userSql = "SELECT * FROM users WHERE teacher_id = ?";
            PreparedStatement userCheck = connect.prepareStatement(userSql);
            userCheck.setString(1, teacher_Id);
            ResultSet r = userCheck.executeQuery();

            if (!r.next()) {
                String insertUser = "INSERT INTO users (email, username, password, role, teacher_id, date) VALUES (?, ?, ?, ?, ?, ?)";
                PreparedStatement userStmt = connect.prepareStatement(insertUser);
                userStmt.setString(1, "");
                userStmt.setString(2, firstName + "_" + lastName);
                userStmt.setString(3, "");
                userStmt.setString(4, "Teacher");
                userStmt.setString(5, teacher_Id);
                userStmt.setDate(6, sqlDate);
                userStmt.executeUpdate();
            }

            alert.successMessage("Teacher added successfully!");
        }

        // Rafraîchir TableView
        addTeacherListData = addTeacherGetData(); // méthode qui recharge les données
        addTeacher_tableView.setItems(addTeacherListData);

    } catch (Exception e) {
        e.printStackTrace();
        alert.errorMessage("Error during operation.");
    }
}

private String mergeUnique(String existing, String toAdd) {
    Set<String> unique = new LinkedHashSet<>(Arrays.asList(existing.split(",\\s*")));
    unique.add(toAdd);
    return String.join(", ", unique);
}

    


@FXML
private Button btnUpdateTeacher;

@FXML
private Button btnDeleteTeacher;


@FXML
private void handleUpdateTeacher(javafx.event.ActionEvent event) {
    TeacherData selectedTeacher = addTeacher_tableView.getSelectionModel().getSelectedItem();
    if (selectedTeacher == null) {
        alert.errorMessage("Please select a teacher to update.");
        return;
    }

    try {
        String newFirstName = Teacher_FirstName.getText();
        if (newFirstName.isEmpty()) {
            alert.errorMessage("First Name cannot be empty.");
            return;
        }

        // Mise à jour dans la base de données
        String sql = "UPDATE teacher SET First_name = ? WHERE teacher_id = ?";
        PreparedStatement stmt = connect.prepareStatement(sql);
        stmt.setString(1, newFirstName);
        stmt.setString(2, selectedTeacher.getTeacher_Id());
        int rows = stmt.executeUpdate();

        if (rows > 0) {
            alert.successMessage("Teacher updated successfully.");
            
            selectedTeacher.setFirstName(newFirstName);
            addTeacher_tableView.refresh();
        } else {
            alert.errorMessage("Failed to update teacher.");
        }

    } catch (Exception e) {
        e.printStackTrace();
        alert.errorMessage("Error updating teacher.");
    }
}


@FXML
private void handleDeleteTeacher(javafx.event.ActionEvent event) {
    TeacherData selectedTeacher = addTeacher_tableView.getSelectionModel().getSelectedItem();
    if (selectedTeacher == null) {
        alert.errorMessage("Please select a teacher to delete.");
        return;
    }

    try {
        String sql = "DELETE FROM teacher WHERE teacher_id = ?";
        PreparedStatement stmt = connect.prepareStatement(sql);
        stmt.setString(1, selectedTeacher.getTeacher_Id());
        int rows = stmt.executeUpdate();

        if (rows > 0) {
            alert.successMessage("Teacher deleted successfully.");
            addTeacherListData.remove(selectedTeacher);
        } else {
            alert.errorMessage("Failed to delete teacher.");
        }

    } catch (Exception e) {
        e.printStackTrace();
        alert.errorMessage("Error deleting teacher.");
    }
}

    

           public ObservableList<StudentData> addStudentGetData() {
        ObservableList<StudentData> listData = FXCollections.observableArrayList();
        String selectData = "SELECT * FROM student";

        connect = Database.connectDB();
        StudentData sData;

        try {
            prepare = connect.prepareStatement(selectData);
            result = prepare.executeQuery();

            while (result.next()) {
                java.sql.Date dateUpdate = result.getDate("date_update");
                java.sql.Date dateDelete = result.getDate("date_delete");

                sData = new StudentData(
                    result.getInt("id"),
                    result.getString("student_id"),
                    result.getString("first_name"),
                    result.getString("last_name"),
                    result.getString("gender"),
                    result.getDate("birth_date"),
                    result.getString("year"),
                    result.getString("level"),
                    result.getString("class"),
                    result.getString("image"),
                    result.getDate("date_insert"),
                    dateUpdate != null ? dateUpdate : null,
                    dateDelete != null ? dateDelete : null
                );
                listData.add(sData);
            }
        } catch (Exception e) {
            e.printStackTrace();
        }

        return listData;
    }

    public void addStudentDisplayData() {
    addStudent_cd_StudentNumber.setCellValueFactory(new PropertyValueFactory<>("studentID"));
    addStudent_cd_name.setCellValueFactory(new PropertyValueFactory<>("firstName"));
    addStudent_cd_lastname.setCellValueFactory(new PropertyValueFactory<>("lastName"));
    addStudent_cd_gender.setCellValueFactory(new PropertyValueFactory<>("gender"));
    addStudent_cd_birthDate.setCellValueFactory(new PropertyValueFactory<>("birthDate"));
    addStudent_cd_year.setCellValueFactory(new PropertyValueFactory<>("year"));
    addStudent_cd_level.setCellValueFactory(new PropertyValueFactory<>("level"));
    addStudent_cd_class.setCellValueFactory(new PropertyValueFactory<>("studentClass"));
    addStudent_cd_dateinsert.setCellValueFactory(new PropertyValueFactory<>("dateInsert"));

    addStudentListData = addStudentGetData();
    addStudent_tableView.setItems(addStudentListData); 
}
    
    @FXML private Button btnDashboard;
@FXML private Button btnCourses;
@FXML private Button btnNotes;
@FXML private Button btnSettings;

private List<Button> menuButtons;



private void setActiveButton(Button activeButton) {
    for (Button btn : menuButtons) {
        btn.getStyleClass().removeAll("button-active");
        if (!btn.getStyleClass().contains("button-default")) {
            btn.getStyleClass().add("button-default");
        }
    }

    activeButton.getStyleClass().removeAll("button-default");
    if (!activeButton.getStyleClass().contains("button-active")) {
        activeButton.getStyleClass().add("button-active");
    }
}
    
    private void showForm(AnchorPane targetForm) {
    
    StudentForm.setVisible(false);
    TeacherForm.setVisible(false);
    DashboardForm.setVisible(false);
    TeacherForm.setVisible(false);
    CourseForm.setVisible(false);
    GradesForm.setVisible(false);
    ReportCardsForm.setVisible(false);
    UsersForm.setVisible(false);
    TimeTableForm.setVisible(false);
    
   
    targetForm.setVisible(true);
}
    
    
    @FXML
private void openStudentForm() {
    showForm(StudentForm);
    
}
 @FXML
private void openDashboardForm() {
    showForm(DashboardForm);
    setActiveButton(btnDashboard);

    
}
 @FXML
private void openTeacherForm() {
    showForm(TeacherForm);
    
}
 @FXML
private void openCourseForm() {
    showForm(CourseForm);
     setActiveButton(btnCourses);

    
}
 @FXML
private void openGradesForm() {
    showForm(GradesForm);
    
}
 @FXML
private void openReportCardsForm() {
    showForm(ReportCardsForm);
    
}
 @FXML
private void openUsersForm() {
    showForm(UsersForm);
    
}
 @FXML
private void openTimeTableForm() {
    showForm(TimeTableForm);
    
}
    
    @FXML
private void addBtn(javafx.event.ActionEvent event) {
    if (Student_Matricule.getText().isEmpty()
            || Student_name.getText().isEmpty()
            || Student_lastName.getText().isEmpty()
            
            || Student_course.getSelectionModel().isEmpty()
            || Student_section.getSelectionModel().isEmpty()
            || Student_gender.getSelectionModel().isEmpty()
            || Student_birthDate.getValue() == null
            || ListData.path == null || ListData.path.isEmpty()) {

        alert.errorMessage("Please fill all blank fields.");
        return;
    }

    try {
        connect = Database.connectDB();

        String checkStudent = "SELECT * FROM student WHERE student_id = ?";
        PreparedStatement checkStmt = connect.prepareStatement(checkStudent);
        checkStmt.setString(1, Student_Matricule.getText());
        ResultSet rs = checkStmt.executeQuery();

        if (rs.next()) {
            alert.errorMessage("Student ID " + Student_Matricule.getText() + " is already registered.");
            return;
        }

        String insertQuery = "INSERT INTO student (student_id, First_name, Last_Name, gender, birth_date, Level, Class, image, date_insert) "
                           + "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?)";
        PreparedStatement insertStmt = connect.prepareStatement(insertQuery);

        insertStmt.setString(1, Student_Matricule.getText());
        insertStmt.setString(2, Student_name.getText());
        insertStmt.setString(3, Student_lastName.getText());
        insertStmt.setString(4, Student_gender.getSelectionModel().getSelectedItem());
        insertStmt.setString(5, String.valueOf(Student_birthDate.getValue()));
        insertStmt.setString(6, Student_course.getSelectionModel().getSelectedItem());
        insertStmt.setString(7, Student_section.getSelectionModel().getSelectedItem());

        String imagePath = ListData.path.replace("\\", "\\\\");
        insertStmt.setString(8, imagePath);

        java.sql.Date sqlDate = new java.sql.Date(new java.util.Date().getTime());
        insertStmt.setDate(9, sqlDate);

        insertStmt.executeUpdate();

        Path source = Paths.get(ListData.path);
        Path destination = Paths.get("src/Student_Directory/" + Student_Matricule.getText() + ".jpg");
        Files.copy(source, destination, StandardCopyOption.REPLACE_EXISTING);

        alert.successMessage("Student added successfully!");

        String checkUserQuery = "SELECT * FROM users WHERE student_id = ?";
        PreparedStatement checkUserStmt = connect.prepareStatement(checkUserQuery);
        checkUserStmt.setString(1, Student_Matricule.getText());
        ResultSet checkResult = checkUserStmt.executeQuery();

        if (!checkResult.next()) {
            String insertUser = "INSERT INTO users (email, username, password, role, student_id, date) VALUES (?, ?, ?, ?, ?, ?)";
            PreparedStatement insertUserStmt = connect.prepareStatement(insertUser);

            insertUserStmt.setString(1, "");
            insertUserStmt.setString(2, Student_name.getText() + "_" + Student_lastName.getText());
            insertUserStmt.setString(3, "");
            insertUserStmt.setString(4, "Student");
            insertUserStmt.setString(5, Student_Matricule.getText());
            insertUserStmt.setDate(6, sqlDate);

            insertUserStmt.executeUpdate();
        }
        
StudentData newStudent = new StudentData(
    0, 
    Student_Matricule.getText(),
    Student_name.getText(),
    Student_lastName.getText(),
    Student_gender.getSelectionModel().getSelectedItem(),
    java.sql.Date.valueOf(Student_birthDate.getValue()),
    Student_course.getSelectionModel().getSelectedItem(),
    Student_section.getSelectionModel().getSelectedItem(),
    "", // Classe
    "src/Student_Directory/" + Student_Matricule.getText() + ".jpg",
    sqlDate,
    null,
    null
);

addStudentListData.add(newStudent); // Ajout immédiat à la TableView

    } catch (Exception e) {
        e.printStackTrace();
        alert.errorMessage("Error during student registration.");
    }
}


    @FXML
private void deleteBtn(javafx.event.ActionEvent event) {
    StudentData selected = addStudent_tableView.getSelectionModel().getSelectedItem();

    if (selected == null) {
        alert.errorMessage("Please select a student to delete.");
        return;
    }

    Alert confirm = new Alert(Alert.AlertType.CONFIRMATION);
    confirm.setTitle("Confirmation");
    confirm.setHeaderText(null);
    confirm.setContentText("Are you sure you want to delete " + selected.getFirstName() + " " + selected.getLastName() + "?");

    Optional<ButtonType> result = confirm.showAndWait();
    if (result.get() == ButtonType.OK) {
        try {
            connect = Database.connectDB();

            String deleteQuery = "DELETE FROM student WHERE student_id = ?";
            prepare = connect.prepareStatement(deleteQuery);
            prepare.setString(1, selected.getStudentID());
            prepare.executeUpdate();

            alert.successMessage("Student deleted successfully!");
            addStudentDisplayData();
            clearFields();

        } catch (Exception e) {
            e.printStackTrace();
            alert.errorMessage("Failed to delete student.");
        }
    }
}


      @FXML
private void updateBtn(javafx.event.ActionEvent event) {
    StudentData selected = addStudent_tableView.getSelectionModel().getSelectedItem();

    if (selected == null) {
        alert.errorMessage("Please select a student to update.");
        return;
    }

    if (Student_name.getText().isEmpty()
            || Student_lastName.getText().isEmpty()
            || Student_birthDate.getValue() == null
            || Student_gender.getSelectionModel().isEmpty()
            || Student_course.getSelectionModel().isEmpty()
            || Student_section.getSelectionModel().isEmpty()) {
        alert.errorMessage("Please fill all required fields.");
        return;
    }

    try {
        connect = Database.connectDB();

        // Calcul automatique de l’année à partir de la date de naissance
        String year = String.valueOf(Student_birthDate.getValue().getYear());

        String updateQuery = "UPDATE student SET first_name = ?, last_name = ?, gender = ?, birth_date = ?, year = ?, level = ?, class = ?, image = ?, date_update = ? WHERE student_id = ?";
        prepare = connect.prepareStatement(updateQuery);

        prepare.setString(1, Student_name.getText());
        prepare.setString(2, Student_lastName.getText());
        prepare.setString(3, Student_gender.getValue());
        prepare.setDate(4, java.sql.Date.valueOf(Student_birthDate.getValue()));
        prepare.setString(5, year); // ✅ année calculée automatiquement
        prepare.setString(6, Student_course.getValue()); // level
        prepare.setString(7, Student_section.getValue()); // class
        prepare.setString(8, ListData.path.replace("\\", "\\\\"));
        prepare.setDate(9, new java.sql.Date(new java.util.Date().getTime()));
        prepare.setString(10, Student_Matricule.getText());

        prepare.executeUpdate();
        alert.successMessage("Student updated successfully!");

        addStudentDisplayData();
        clearFields();

    } catch (Exception e) {
        e.printStackTrace();
        alert.errorMessage("Failed to update student.");
    }
}


    public void clearFields() {
        displayStudentMatricule();
        
        
        Student_name.clear();
        Student_lastName.clear();
        Student_birthDate.setValue(null);
        Student_gender.getSelectionModel().clearSelection();
        Student_course.getSelectionModel().clearSelection();
        Student_section.getSelectionModel().clearSelection();
        
        Student_image.setImage(null);
        ListData.path = "";
    }

    
    
    
    public void importBtn() {
        FileChooser open = new FileChooser();
        open.getExtensionFilters().add(
            new FileChooser.ExtensionFilter("Image Files", "*.jpg", "*.jpeg", "*.png")
        );

        File file = open.showOpenDialog(Student_importbtn.getScene().getWindow());

        if (file != null) {
            ListData.path = file.getAbsolutePath();
            image = new Image(file.toURI().toString(), 100, 126, false, true);
            Student_image.setImage(image);
            Teacher_image.setImage(image);
        }
    }

    public void courseList() {
        ObservableList<String> listData = FXCollections.observableArrayList(ListData.course);
        Student_course.setItems(listData);
        Teacher_Level.setItems(listData);
        Course_Level.setItems(listData);
    }

    public void sectionList() {
        ObservableList<String> listData = FXCollections.observableArrayList(ListData.section);
        Student_section.setItems(listData);
        Teacher_Class.setItems(listData);
        Course_Class.setItems(listData);
    }
    
    public void semesterList() {
        ObservableList<String> listData = FXCollections.observableArrayList(ListData.semester);
        Course_Periode.setItems(listData);
        
    }

    public void genderList() {
        ObservableList<String> listData = FXCollections.observableArrayList(ListData.gender);
        Student_gender.setItems(listData);
        Teacher_Gender.setItems(listData);
    }
    
    public void filterList() {
        ObservableList<String> listData = FXCollections.observableArrayList(ListData.filter);
        filtreCombo.setItems(listData);
    }
    
     public void moduleList() {
        ObservableList<String> listData = FXCollections.observableArrayList(ListData.module);
        Course_Module.setItems(listData);
    }
    
  @FXML
public void searchStudentData() {
    String filter = filtreCombo.getSelectionModel().getSelectedItem();
    String valeur = valeurCombo.getSelectionModel().getSelectedItem();

    if (filter == null || valeur == null) {
        alert.errorMessage("Veuillez sélectionner un critère et une valeur.");
        return;
    }

    ObservableList<StudentData> filteredList = FXCollections.observableArrayList();

    for (StudentData student : addStudentListData) {
        switch (filter) {
            case "Level":
                if (student.getLevel().equals(valeur)) {
                    filteredList.add(student);
                }
                break;
            case "Class":
                if (student.getStudentClass().equals(valeur)) {
                    filteredList.add(student);
                }
                break;
            case "Gender":
                if (student.getGender().equals(valeur)) {
                    filteredList.add(student);
                }
                break;
            case "Year":
                if (student.getYear().equals(valeur)) {
                    filteredList.add(student);
                }
                break;
            case "Date_insert":
                if (student.getDateInsert().toString().equals(valeur)) {
                    filteredList.add(student);
                }
                break;
        }
    }

    addStudent_tableView.setItems(filteredList);
}


@FXML
public void searchTeacherData() {
    String filter = filtreTeacherCombo.getSelectionModel().getSelectedItem();
    String valeur = valeurTeacherCombo.getSelectionModel().getSelectedItem();

    if (filter == null || valeur == null) {
        alert.errorMessage("Veuillez sélectionner un critère et une valeur.");
        return;
    }

    ObservableList<TeacherData> filteredList = FXCollections.observableArrayList();

    for (TeacherData teacher : addTeacherListData) {
        switch (filter) {
            case "Level":
                if (teacher.getLevel().equals(valeur)) filteredList.add(teacher);
                break;
            case "Class":
                if (teacher.getClassName().equals(valeur)) filteredList.add(teacher);
                break;
            case "Gender":
                if (teacher.getGender().equals(valeur)) filteredList.add(teacher);
                break;
            case "Experience":
                if (teacher.getYear_experience().equals(valeur)) filteredList.add(teacher);
                break;
            case "Date_insert":
                if (teacher.getDateInsert() != null && teacher.getDateInsert().toString().equals(valeur))
                    filteredList.add(teacher);
                break;
        }
    }

    addTeacher_tableView.setItems(filteredList);
}


@FXML
private void resetTeacherFilters() {
    filtreTeacherCombo.getSelectionModel().clearSelection();
    valeurTeacherCombo.getItems().clear();
    addTeacher_tableView.setItems(addTeacherListData); // Restaure la liste complète
}

@FXML
private void handleValeurTeacherComboChanged() {
    String critere = filtreTeacherCombo.getValue();
    String valeur = valeurTeacherCombo.getValue();

    ObservableList<TeacherData> filteredList = FXCollections.observableArrayList();

    for (TeacherData teacher : addTeacherListData) {
        switch (critere) {
            case "Class":
                if (teacher.getClassName().equals(valeur)) filteredList.add(teacher);
                break;
            case "Gender":
                if (teacher.getGender().equals(valeur)) filteredList.add(teacher);
                break;
            case "Level":
                if (teacher.getLevel().equals(valeur)) filteredList.add(teacher);
                break;
            case "Experience":
                if (teacher.getYear_experience().equals(valeur)) filteredList.add(teacher);
                break;
            case "Date_insert":
                if (teacher.getDateInsert() != null && teacher.getDateInsert().toString().equals(valeur))
                    filteredList.add(teacher);
                break;
        }
    }

    addTeacher_tableView.setItems(filteredList);
}

public void filterTeacherList() {
    ObservableList<String> listData = FXCollections.observableArrayList(
        "Class", "Gender", "Level", "Experience", "Date_insert"
    );
    filtreTeacherCombo.setItems(listData);
}
 




@FXML
private void handleFiltreTeacherComboChanged() {
    valeurTeacherCombo.getItems().clear();
    String selectedCritere = filtreTeacherCombo.getValue();

    Set<String> valeurs = new HashSet<>();

    for (TeacherData teacher : addTeacherListData) {
        switch (selectedCritere) {
            case "Class":
                valeurs.add(teacher.getClassName());
                break;
            case "Gender":
                valeurs.add(teacher.getGender());
                break;
            case "Level":
                valeurs.add(teacher.getLevel());
                break;
            case "Experience":
                valeurs.add(teacher.getYear_experience());
                break;
            case "Date_insert":
                if (teacher.getDateInsert() != null)
                    valeurs.add(teacher.getDateInsert().toString());
                break;
        }
    }

    valeurTeacherCombo.setItems(FXCollections.observableArrayList(valeurs));
}

    
    @FXML
private void handleFiltreComboChanged() {
    valeurCombo.getItems().clear();
    String selectedCritere = filtreCombo.getValue();

    Set<String> valeurs = new HashSet<>();

    for (StudentData student : addStudentListData) {
        switch (selectedCritere) {
            case "Class":
                valeurs.add(student.getStudentClass());
                break;
            case "Gender":
                valeurs.add(student.getGender());
                break;
            case "Level":
                valeurs.add(student.getLevel());
                break;
            case "Year":
                int age = java.time.Period.between(student.getBirthDate().toLocalDate(), java.time.LocalDate.now()).getYears();
                valeurs.add(String.valueOf(age));
                break;
            case "Date_insert":
                valeurs.add(student.getDateInsert().toString());
                break;
        }
    }

    valeurCombo.setItems(FXCollections.observableArrayList(valeurs));
}



    @FXML
private void handleValeurComboChanged() {
    String critere = filtreCombo.getValue();
    String valeur = valeurCombo.getValue();

    ObservableList<StudentData> filteredList = FXCollections.observableArrayList();

    for (StudentData student : addStudentListData) {
        switch (critere) {
            case "Class":
                if (student.getStudentClass().equals(valeur)) filteredList.add(student);
                break;
            case "Gender":
                if (student.getGender().equals(valeur)) filteredList.add(student);
                break;
            case "Level":
                if (student.getLevel().equals(valeur)) filteredList.add(student);
                break;
            case "Year":
                int age = java.time.Period.between(student.getBirthDate().toLocalDate(), java.time.LocalDate.now()).getYears();
                if (String.valueOf(age).equals(valeur)) filteredList.add(student);
                break;
            case "Date_insert":
                if (student.getDateInsert().toString().equals(valeur)) filteredList.add(student);
                break;
        }
    }

    addStudent_tableView.setItems(filteredList);
}


@FXML
private void resetFilters() {
    filtreCombo.getSelectionModel().clearSelection();
    valeurCombo.getItems().clear();
    addStudent_tableView.setItems(addStudentListData); 
}


@FXML
private void resetFilte() {
    
    course_table.setItems(courseList); 
}
    
@FXML
private void resetFilter() {
    Grade_StudentID.getSelectionModel().clearSelection();
    Grade_CourseID.getSelectionModel().clearSelection();
    Filter_Semester.getSelectionModel().clearSelection();
    Filter_Class.getSelectionModel().clearSelection();
    
    
    grade_table.setItems(gradeListData); 
}
    
    
    public void displayStudentMatricule() {
        connect = Database.connectDB();
        String newMatricule = "";
        String currentYear = new SimpleDateFormat("yyyy").format(new java.util.Date());

        String sql = "SELECT student_id FROM student WHERE student_id LIKE 'TIENOVA-" + currentYear + "-%' ORDER BY id DESC LIMIT 1";

        try {
            prepare = connect.prepareStatement(sql);
            result = prepare.executeQuery();

            int lastNumber = 0;
            if (result.next()) {
                String lastMatricule = result.getString("student_id");
                String numberPart = lastMatricule.substring(lastMatricule.lastIndexOf("-") + 1);
                lastNumber = Integer.parseInt(numberPart);
            }

            lastNumber++;
            String formattedNumber = String.format("%04d", lastNumber);
            newMatricule = "TIENOVA-" + currentYear + "-" + formattedNumber;

            Student_Matricule.setText(newMatricule);

        } catch (Exception e) {
            e.printStackTrace();
        }
    }

@FXML
private void selectStudent() {
    StudentData student = addStudent_tableView.getSelectionModel().getSelectedItem();
    if (student == null) return;

    Student_Matricule.setText(student.getStudentID());
    Student_name.setText(student.getFirstName());
    Student_lastName.setText(student.getLastName());
    Student_gender.setValue(student.getGender());
    Student_birthDate.setValue(student.getBirthDate().toLocalDate());

    // Student_year est calculé automatiquement à partir de birthDate

    Student_course.setValue(student.getLevel());
    Student_section.setValue(student.getStudentClass());

    File imageFile = new File(student.getImage());
    if (imageFile.exists()) {
        image = new Image(imageFile.toURI().toString(), 100, 126, false, true);
        Student_image.setImage(image);
        ListData.path = imageFile.getAbsolutePath();
    }
}



private void filterTableByLastName(String keyword) {
    ObservableList<StudentData> filteredList = FXCollections.observableArrayList();

    if (keyword == null || keyword.isEmpty()) {
        // Si rien n'est saisi, on remet tous les étudiants
        addStudent_tableView.setItems(addStudentListData);
        return;
    }

    String lowerKeyword = keyword.toLowerCase();

    for (StudentData student : addStudentListData) {
        if (student.getLastName().toLowerCase().startsWith(lowerKeyword)) {
            filteredList.add(student);
        }
    }

    addStudent_tableView.setItems(filteredList);
}
private void filterTeacherByLastName(String keyword) {
    ObservableList<TeacherData> filteredList = FXCollections.observableArrayList();

    if (keyword == null || keyword.isEmpty()) {
        // Si rien n'est saisi, on remet tous les étudiants
        addStudent_tableView.setItems(addStudentListData);
        return;
    }

    String lowerKeyword = keyword.toLowerCase();

    for (TeacherData teacher : addTeacherListData) {
        if (teacher.getLastName().toLowerCase().startsWith(lowerKeyword)) {
            filteredList.add(teacher);
        }
    }

    addTeacher_tableView.setItems(filteredList);
}




private void filterCourse(String keyword) {
    ObservableList<CourseData> filteredList = FXCollections.observableArrayList();

    if (keyword == null || keyword.isEmpty()) {
        // Si rien n'est saisi, on remet tous les étudiants
        addStudent_tableView.setItems(addStudentListData);
        return;
    }

    String lowerKeyword = keyword.toLowerCase();

    for (CourseData course : courseList) {
        if (course.getName().toLowerCase().startsWith(lowerKeyword)) {
            filteredList.add(course);
        }
    }

    course_table.setItems(filteredList);
}


public void displayTeacherMatricule() {
        connect = Database.connectDB();
        String newMatricule = "";
        String currentYear = new SimpleDateFormat("yyyy").format(new java.util.Date());

        String sql = "SELECT teacher_id FROM teacher WHERE teacher_id LIKE 'TIENO-" + currentYear + "-%' ORDER BY id DESC LIMIT 1";

        try {
            prepare = connect.prepareStatement(sql);
            result = prepare.executeQuery();

            int lastNumber = 0;
            if (result.next()) {
                String lastMatricule = result.getString("teacher_Id");
                String numberPart = lastMatricule.substring(lastMatricule.lastIndexOf("-") + 1);
                lastNumber = Integer.parseInt(numberPart);
            }

            lastNumber++;
            String formattedNumber = String.format("%04d", lastNumber);
            newMatricule = "TIENO-" + currentYear + "-" + formattedNumber;

            Teacher_Matricule.setText(newMatricule);

        } catch (Exception e) {
            e.printStackTrace();
        }
    }



public void displayCourseMatricule() {
        connect = Database.connectDB();
        String newMatricule = "";
        String currentYear = new SimpleDateFormat("yy").format(new java.util.Date());

        String sql = "SELECT course_id FROM course WHERE course_id LIKE 'CODE-" + currentYear + "-%' ORDER BY id DESC LIMIT 1";

        try {
            prepare = connect.prepareStatement(sql);
            result = prepare.executeQuery();

            int lastNumber = 0;
            if (result.next()) {
                String lastMatricule = result.getString("course_id");
                String numberPart = lastMatricule.substring(lastMatricule.lastIndexOf("-") + 1);
                lastNumber = Integer.parseInt(numberPart);
            }

            lastNumber++;
            String formattedNumber = String.format("%04d", lastNumber);
            newMatricule = "CODE-" + currentYear + "-" + formattedNumber;

            Course_ID.setText(newMatricule);

        } catch (Exception e) {
            e.printStackTrace();
        }
    }


@FXML
private void selectTeacher() {
    TeacherData selected = addTeacher_tableView.getSelectionModel().getSelectedItem();
    if (selected != null) {
        Teacher_Matricule.setText(selected.getTeacher_Id());
        Teacher_FirstName.setText(selected.getFirstName());
        Teacher_LastName.setText(selected.getLastName());
        Teacher_Gender.setValue(selected.getGender());
        Teacher_Course.setValue(selected. getCourse());
        Teacher_Class.setValue(selected.getClassName());
        Teacher_Level.setValue(selected.getLevel());
        Teacher_Experience.setText(selected.getYear_experience());
       
        
    }
}



 @FXML
private void selectCourse() {
    CourseData selected = course_table.getSelectionModel().getSelectedItem();
    if (selected != null) {
        Course_ID.setText(selected.getCourseId());
        Course_Name.setText(selected.getName());
        Course_Level.setValue(selected.getLevel());
        Course_Class.setValue(selected.getClassName());
        Course_Module.setValue(selected.getModule());
        Course_Credit.setText(String.valueOf(selected.getCredit()));
        Course_Periode.setValue(selected.getPeriode());
        Course_Heure.setText(selected.getHeure());
        
    }
}


public void refreshCourseTable() {
    courseList = getCourseListData();
    course_table.setItems(courseList);
}



   @FXML
private void addCourse(javafx.event.ActionEvent event) {
    if (Course_ID.getText().isEmpty() || Course_Name.getText().isEmpty()
            || Course_Level.getValue() == null || Course_Class.getValue() == null
            || Course_Module.getValue().isEmpty() || Course_Periode.getValue().isEmpty() 
            || Course_Credit.getText().isEmpty() || Course_Heure.getText().isEmpty()
            ) {
        alert("Veuillez remplir tous les champs", Alert.AlertType.ERROR);
        return;
    }
    try {
        connect = Database.connectDB();
        String sql = "INSERT INTO course (course_id, name, level, class_name, module, credit, periode, heure) VALUES (?, ?, ?, ?, ?, ?, ?, ?)";
        prepare = connect.prepareStatement(sql);
        prepare.setString(1, Course_ID.getText());
        prepare.setString(2, Course_Name.getText());
        prepare.setString(3, Course_Level.getValue());
        prepare.setString(4, Course_Class.getValue());
        prepare.setString(5, Course_Module.getValue());
        prepare.setInt(6, Integer.parseInt(Course_Credit.getText()));
        prepare.setString(7, Course_Periode.getValue());
        prepare.setString(8, Course_Heure.getText());
       
        prepare.executeUpdate();
        alert("Matière ajoutée avec succès", Alert.AlertType.INFORMATION);
        displayCourseData();
        clearCourseFields();
    } catch (Exception e) {
        e.printStackTrace();
        alert("Erreur lors de l'ajout", Alert.AlertType.ERROR);
    }
    refreshCourseTable();
}

@FXML
private void updateCourse(javafx.event.ActionEvent event) {
    CourseData selected = course_table.getSelectionModel().getSelectedItem();
    if (selected == null) return;
    try {
        connect = Database.connectDB();
        String sql = "UPDATE course SET name=?, level=?, class_name=?, module=?, credit=?, periode=? heure=? WHERE course_id=?";
        prepare = connect.prepareStatement(sql);
        prepare.setString(1, Course_Name.getText());
        prepare.setString(2, Course_Level.getValue());
        prepare.setString(3, Course_Class.getValue());
        prepare.setString(4, Course_Module.getValue());
        prepare.setInt(5, Integer.parseInt(Course_Credit.getText()));
        prepare.setString(6, Course_Periode.getValue());
        prepare.setString(7, Course_Heure.getText());
        prepare.setString(8, selected.getCourseId());
        prepare.executeUpdate();
        alert("Matière mise à jour", Alert.AlertType.INFORMATION);
        displayCourseData();
        clearCourseFields();
    } catch (Exception e) {
        e.printStackTrace();
        alert("Erreur de mise à jour", Alert.AlertType.ERROR);
    }
}

@FXML
private void deleteCourse(javafx.event.ActionEvent event) {
    CourseData selected = course_table.getSelectionModel().getSelectedItem();
    if (selected == null) return;
    try {
        connect = Database.connectDB();
        String sql = "DELETE FROM course WHERE course_id=?";
        prepare = connect.prepareStatement(sql);
        prepare.setString(1, selected.getCourseId());
        prepare.executeUpdate();
        alert("Matière supprimée", Alert.AlertType.INFORMATION);
        displayCourseData();
        clearCourseFields();
    } catch (Exception e) {
        e.printStackTrace();
        alert("Erreur de suppression", Alert.AlertType.ERROR);
    }
}

private void clearCourseFields() {
    
    Course_Name.clear();
    Course_Level.getSelectionModel().clearSelection();
    Course_Class.getSelectionModel().clearSelection();
    Course_Module.getSelectionModel().clearSelection();
    Course_Credit.clear();
    Course_Periode.getSelectionModel().clearSelection();
    Course_Heure.clear();
   
}

private void alert(String message, Alert.AlertType type) {
    Alert alert = new Alert(type);
    alert.setContentText(message);
    alert.showAndWait();
}







  

private ObservableList<CourseData> getCourseListData() {
    ObservableList<CourseData> list = FXCollections.observableArrayList();
    try {
        connect = Database.connectDB();
        String sql = "SELECT * FROM course";
        prepare = connect.prepareStatement(sql);
        result = prepare.executeQuery();
        while (result.next()) {
            CourseData course = new CourseData(
                result.getString("course_id"),
                result.getString("name"),
                result.getString("level"),
                result.getString("class_name"),
                result.getString("module"),
                result.getInt("credit"),
                 result.getString("periode"), 
                    result.getString("heure") 
            );
            list.add(course);
        }
    } catch (Exception e) {
        e.printStackTrace();
    }
    return list;
}

private void displayCourseData() {
    courseList = getCourseListData();
    course_table.setItems(courseList);

    col_idc.setCellValueFactory(new PropertyValueFactory<>("courseId"));
    col_name.setCellValueFactory(new PropertyValueFactory<>("name"));
    col_level.setCellValueFactory(new PropertyValueFactory<>("level"));
    col_class.setCellValueFactory(new PropertyValueFactory<>("className"));
    col_module.setCellValueFactory(new PropertyValueFactory<>("module"));
    col_credit.setCellValueFactory(new PropertyValueFactory<>("credit"));
   col_periode.setCellValueFactory(new PropertyValueFactory<>("periode"));
   col_heure.setCellValueFactory(new PropertyValueFactory<>("heure"));
}




private void loadCourseIdt() {
    try {
        connect = Database.connectDB();
        String sql = "SELECT name FROM course";
        prepare = connect.prepareStatement(sql);
        result = prepare.executeQuery();
        ObservableList<String> list = FXCollections.observableArrayList();
        while (result.next()) {
            list.add(result.getString("name"));
        }
        Teacher_Course.setItems(list);
    } catch (Exception e) {
        e.printStackTrace();
    }
}

public ObservableList<String> loadCourseIdg() {
    ObservableList<String> courseIds = FXCollections.observableArrayList();

    try {
        Connection conn = DriverManager.getConnection("jdbc:mysql://localhost/university", "root", "");
        String query = "SELECT course_id FROM course"; 
        PreparedStatement ps = conn.prepareStatement(query);
        ResultSet rs = ps.executeQuery();

        while (rs.next()) {
            courseIds.add(rs.getString("course_id"));
        }

        ps.close();
        conn.close();
    } catch (Exception e) {
        e.printStackTrace();
    }

    return courseIds;
}





public ObservableList<String> loadStudentIdg() {
    ObservableList<String> StudentIds = FXCollections.observableArrayList();

    try {
        Connection conn = DriverManager.getConnection("jdbc:mysql://localhost/university", "root", "");
        String query = "SELECT student_id FROM student"; 
        PreparedStatement ps = conn.prepareStatement(query);
        ResultSet rs = ps.executeQuery();

        while (rs.next()) {
            StudentIds.add(rs.getString("student_id"));
        }

        ps.close();
        conn.close();
    } catch (Exception e) {
        e.printStackTrace();
    }

    return StudentIds;
} 

 

 




 @FXML private ComboBox<String> Grade_StudentID, Grade_CourseID;
@FXML private TextField Grade_Score;

@FXML private TableColumn<GradeData, Double> grade_col_cc1, grade_col_cc2, grade_col_sn;



@FXML private TextField txtCC1, txtCC2, txtSN;

@FXML
private void selectGrade() {
    GradeData selected = grade_table.getSelectionModel().getSelectedItem();

    if (selected != null) {
        
        Grade_StudentID.setValue(selected.getStudentId());
        Grade_CourseID.setValue(selected.getCourseId());
        Filter_Semester.setValue(selected.getSemester());
        Filter_Class.setValue(selected.getClassName());

       
        if ("S1".equals(selected.getSemester())) {
            txtCC1.setText(String.valueOf(selected.getCc1()));
            txtCC2.setText(String.valueOf(selected.getCc2()));
            txtSN.setText(String.valueOf(selected.getSn1()));
        } else if ("S2".equals(selected.getSemester())) {
            txtCC1.setText(String.valueOf(selected.getCc3()));
            txtCC2.setText(String.valueOf(selected.getCc4()));
            txtSN.setText(String.valueOf(selected.getSn2()));
        }
    }
}


@FXML
private void filterGrades() {
    ObservableList<GradeData> list = FXCollections.observableArrayList();
    try {
        connect = Database.connectDB();

        String sql = "SELECT g.*, c.name AS course_name FROM grades g " +
                     "JOIN course c ON g.course_id = c.course_id WHERE 1=1";

        if (Filter_Semester.getValue() != null) {
            sql += " AND g.semester = '" + Filter_Semester.getValue() + "'";
        }
        if (Grade_StudentID.getValue() != null) {
            sql += " AND g.student_id = '" + Grade_StudentID.getValue() + "'";
        }
        if (Grade_CourseID.getValue() != null) {
            sql += " AND g.course_id = '" + Grade_CourseID.getValue() + "'";
        }

        prepare = connect.prepareStatement(sql);
        result = prepare.executeQuery();

        while (result.next()) {
            String semester = result.getString("semester");

            double cc1_or_cc3 = "1".equals(semester) ? result.getDouble("cc1") : result.getDouble("cc3");
            double cc2_or_cc4 = "1".equals(semester) ? result.getDouble("cc2") : result.getDouble("cc4");
            double sn = "1".equals(semester) ? result.getDouble("sn1") : result.getDouble("sn2");

            GradeData g = new GradeData(
                result.getString("student_id"),
                result.getString("course_id"),
                result.getString("course_name"),
                semester,
                result.getString("class_name"),
                result.getString("level"),
                result.getTimestamp("date_recorded"),
                cc1_or_cc3,
                cc2_or_cc4,
                sn
            );

            list.add(g);
        }

        grade_table.setItems(list);
        updateEditableColumns(); // Adapter dynamiquement les colonnes affichées

    } catch (Exception e) {
        e.printStackTrace();
    }
}


public void displayGradeData() {
    gradeListData = FXCollections.observableArrayList();

    String semester = Filter_Semester.getValue();
    String sql = "SELECT g.student_id, g.course_id, c.name AS course_name, g.level, g.class_name, g.semester, " +
                 (semester.equals("S1") ? "g.cc1, g.cc2, g.sn1" : "g.cc3, g.cc4, g.sn2") +
                 ", g.date_recorded " +
                 "FROM grades g " +
                 "JOIN course c ON g.course_id = c.course_id";

    try {
        connect = Database.connectDB();
        prepare = connect.prepareStatement(sql);
        result = prepare.executeQuery();

        while (result.next()) {
            GradeData data = new GradeData(
                result.getString("student_id"),
                result.getString("course_id"),
                result.getString("course_name"),
                    result.getString("course_name"),
                semester,
                result.getString("class_name"),
                result.getTimestamp("date_recorded"),
                semester.equals("S1") ? result.getDouble("cc1") : result.getDouble("cc3"),
                semester.equals("S1") ? result.getDouble("cc2") : result.getDouble("cc4"),
                semester.equals("S1") ? result.getDouble("sn1") : result.getDouble("sn2")
            );
            gradeListData.add(data);
        }

        grade_table.setItems(gradeListData);
    } catch (Exception e) {
        e.printStackTrace();
    }
}



private void updateEditableColumns() {
    String semester = Filter_Semester.getValue();
    if ("1".equals(semester)) {
        grade_col_cc1.setText("CC1");
        grade_col_cc2.setText("CC2");
        grade_col_sn.setText("EXAM");
        grade_col_cc1.setCellValueFactory(new PropertyValueFactory<>("cc1"));
        grade_col_cc2.setCellValueFactory(new PropertyValueFactory<>("cc2"));
        grade_col_sn.setCellValueFactory(new PropertyValueFactory<>("sn1"));
        
        grade_col_cc1.setCellFactory(column -> getColoredNoteCell());
        grade_col_cc2.setCellFactory(column -> getColoredNoteCell());
        grade_col_sn.setCellFactory(column -> getColoredNoteCell());
    } else {
        grade_col_cc1.setText("CC3");
        grade_col_cc2.setText("CC4");
        grade_col_sn.setText("SN2");
        grade_col_cc1.setCellValueFactory(new PropertyValueFactory<>("cc3"));
        grade_col_cc2.setCellValueFactory(new PropertyValueFactory<>("cc4"));
        grade_col_sn.setCellValueFactory(new PropertyValueFactory<>("sn2"));
        
        
        grade_col_cc1.setCellFactory(column -> getColoredNoteCell());
        grade_col_cc2.setCellFactory(column -> getColoredNoteCell());
        grade_col_sn.setCellFactory(column -> getColoredNoteCell());
    }
}

private void updateGradeScore(GradeData data, String column, Double value) {
    try {
        connect = Database.connectDB();
        String sql = "UPDATE grades SET " + column + " = ? WHERE student_id = ? AND course_id = ? AND semester = ?";
        prepare = connect.prepareStatement(sql);
        prepare.setDouble(1, value);
        prepare.setString(2, data.getStudentId());
        prepare.setString(3, data.getCourseId());
        prepare.setString(4, data.getSemester());
        prepare.executeUpdate();
        alert("Note mise à jour avec succès", Alert.AlertType.INFORMATION);
    } catch (Exception e) {
        e.printStackTrace();
        alert("Erreur lors de la mise à jour de la note", Alert.AlertType.ERROR);
    }
    
    displayGradeData();
}


private ObservableList<GradeData> gradeListData;

@FXML
private void displayAllGradesUnfiltered() {
    Filter_Semester.setValue("1");
    Filter_Class.setValue(null);
    Filter_Type.setValue(null);
    Grade_CourseID.setValue(null);
    Grade_StudentID.setValue(null);
    filterGrades();
}


@FXML
private void handleChangePassword(javafx.event.ActionEvent event) {
    UserData selectedUser = user_tableView.getSelectionModel().getSelectedItem();

    if (selectedUser == null) {
        Alert alert = new Alert(Alert.AlertType.WARNING);
        alert.setTitle("Aucun utilisateur sélectionné");
        alert.setHeaderText(null);
        alert.setContentText("Veuillez sélectionner un utilisateur dans le tableau.");
        alert.showAndWait();
        return;
    }

    TextInputDialog dialog = new TextInputDialog();
    dialog.setTitle("Changement de mot de passe");
    dialog.setHeaderText("Changer le mot de passe pour : " + selectedUser.getUsername());
    dialog.setContentText("Nouveau mot de passe :");

    Optional<String> result = dialog.showAndWait();
    if (result.isPresent()) {
        String newPassword = result.get().trim();

        if (newPassword.isEmpty()) {
            Alert alert = new Alert(Alert.AlertType.ERROR);
            alert.setTitle("Erreur");
            alert.setHeaderText(null);
            alert.setContentText("Le mot de passe ne peut pas être vide.");
            alert.showAndWait();
            return;
        }

        try {
            Connection connect = Database.connectDB();
            String sql = "UPDATE users SET password = ? WHERE id = ?";
            PreparedStatement prepare = connect.prepareStatement(sql);
            prepare.setString(1, newPassword);
            prepare.setInt(2, selectedUser.getId());
            int updated = prepare.executeUpdate();

            if (updated > 0) {
                Alert alert = new Alert(Alert.AlertType.INFORMATION);
                alert.setTitle("Succès");
                alert.setHeaderText(null);
                alert.setContentText("Mot de passe mis à jour avec succès.");
                alert.showAndWait();

                loadUserData(); 
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}



@FXML
private TextField searchMatricule;

@FXML
private Label labelName;

@FXML
private Label labelBirth;

@FXML
private Label labelClass;

@FXML
private Label labelLevel;

@FXML
private Label labelGender;

@FXML
private ImageView imagePhoto;



@FXML
private ComboBox<String> comboSemester;
  




  

  private String getMention(double nf) {
    if (nf >= 18) return "Excellent";
    else if (nf >= 16) return "Très Bien";
    else if (nf >= 14) return "Bien";
    else if (nf >= 12) return "Assez Bien";
    else if (nf >= 10) return "Passable";
    else return "Insuffisant";
}
  
  

@FXML
private Button btnTheme;


@FXML private TableView<UserData> user_tableView;
@FXML private Button btnChangePassword;
@FXML private TableColumn<UserData, String> col_email;
@FXML private TableColumn<UserData, String> col_username;
@FXML private TableColumn<UserData, String> col_password;
@FXML private TableColumn<UserData, String> col_role;
@FXML private TableColumn<UserData, String> col_studentId;
@FXML private TableColumn<UserData, String> col_teacherId;
@FXML private TableColumn<UserData, String> col_date;

private ObservableList<UserData> userList = FXCollections.observableArrayList();

public void loadUserData() {
    String sql = "SELECT * FROM users";

    try {
        Connection connect = Database.connectDB();
        PreparedStatement prepare = connect.prepareStatement(sql);
        ResultSet result = prepare.executeQuery();
        userList.clear();

        while (result.next()) {
            userList.add(new UserData(
                result.getInt("id"),
                result.getString("email"),
                result.getString("username"),
                result.getString("password"),
                result.getString("role"),
                result.getString("student_id"),
                result.getString("teacher_id"),
                result.getString("date")
            ));
        }

        col_id.setCellValueFactory(new PropertyValueFactory<>("id"));
        col_email.setCellValueFactory(new PropertyValueFactory<>("email"));
        col_username.setCellValueFactory(new PropertyValueFactory<>("username"));
        col_password.setCellValueFactory(new PropertyValueFactory<>("password"));
        col_role.setCellValueFactory(new PropertyValueFactory<>("role"));
        col_studentId.setCellValueFactory(new PropertyValueFactory<>("studentId"));
        col_teacherId.setCellValueFactory(new PropertyValueFactory<>("teacherId"));
        col_date.setCellValueFactory(new PropertyValueFactory<>("date"));

        user_tableView.setItems(userList);

    } catch (Exception e) {
        e.printStackTrace();
    }
}





@FXML
private void logoutBtn(javafx.event.ActionEvent event) {
    try {
       
        Stage currentStage = (Stage) logoutBtn.getScene().getWindow();
        currentStage.close();

        
        FXMLLoader loader = new FXMLLoader(getClass().getResource("FXMLDocument.fxml")); 
        Parent root = loader.load();

        Stage stage = new Stage();
        Scene scene = new Scene(root);
        stage.setScene(scene);
        stage.setTitle("Login Page");
        stage.show();

    } catch (IOException e) {
        e.printStackTrace();
}
}

@FXML
private ComboBox<String> filtreTeacherCombo;

@FXML
private ComboBox<String> valeurTeacherCombo;

@FXML
private TableView<TeacherData> teacher_tableView;


private String getColorFromNote(double note) {
   
    note = Math.max(0, Math.min(20, note));

    if (note < 10) {
        int red = 255;
        int green = (int) (255 * (note / 10));  
        return String.format("-fx-background-color: rgb(%d,%d,%d); -fx-text-fill: white;", red, green, 0);
    } else {
        int green = 255;
        int red = (int) (255 * ((20 - note) / 10)); 
        return String.format("-fx-background-color: rgb(%d,%d,%d); -fx-text-fill: black;", red, green, 0);
    }
}


private TableCell<GradeData, Double> getColoredNoteCell() {
    return new TableCell<GradeData, Double>() {
        @Override
        protected void updateItem(Double note, boolean empty) {
            super.updateItem(note, empty);

            if (empty || note == null) {
                setText(null);
                setStyle("");
            } else {
                setText(String.format("%.2f", note));

                // Ratio entre 0 (rouge) et 1 (vert)
                double ratio = Math.min(Math.max(note / 20.0, 0), 1);
                int red = (int) ((1 - ratio) * 255);
                int green = (int) (ratio * 204);
                int blue = 0;

                String color = String.format("#%02x%02x%02x", red, green, blue);
                setStyle("-fx-background-color: " + color + "; -fx-text-fill: white; -fx-alignment: CENTER;");
            }
        }
    };
}






@FXML private Label studentCountLabel;
@FXML private Label teacherCountLabel;
@FXML private Label courseCountLabel;
@FXML private Label successRateLabel;

public void loadDashboardStats() {
    try {
        connect = Database.connectDB();

        // Étudiants
        String sql1 = "SELECT COUNT(*) FROM student";
        prepare = connect.prepareStatement(sql1);
        result = prepare.executeQuery();
        if (result.next()) {
            studentCountLabel.setText(String.valueOf(result.getInt(1)));
        }

        // Professeurs
        String sql2 = "SELECT COUNT(*) FROM teacher";
        prepare = connect.prepareStatement(sql2);
        result = prepare.executeQuery();
        if (result.next()) {
            teacherCountLabel.setText(String.valueOf(result.getInt(1)));
        }

        // Matières (cours)
        String sql3 = "SELECT COUNT(*) FROM course";
        prepare = connect.prepareStatement(sql3);
        result = prepare.executeQuery();
        if (result.next()) {
            courseCountLabel.setText(String.valueOf(result.getInt(1)));
        }

        // Étudiants ayant une moyenne >= 10
       String sql4 = 
    "SELECT COUNT(DISTINCT student_id) " +
    "FROM grades " +
    "WHERE " +
    "(semester = '1' AND ((cc1 + cc2)*(0.4)*(0.5)) + (sn1)*0.6) >= 10) " +
    "OR " +
    "(semester = '2' AND (((cc3 + cc4)*(0.4)*(0.5)) + (sn2)*0.6) >= 10)";
        prepare = connect.prepareStatement(sql4);
        result = prepare.executeQuery();
        int successCount = 0;
        if (result.next()) {
            successCount = result.getInt(1);
        }

        // Total d’étudiants notés
        String sql5 = "SELECT COUNT(DISTINCT student_id) FROM grades";
        prepare = connect.prepareStatement(sql5);
        result = prepare.executeQuery();
        int totalGraded = 0;
        if (result.next()) {
            totalGraded = result.getInt(1);
        }

        // Calcul du taux (en pourcentage sans texte)
        int rate = (totalGraded == 0) ? 0 : (int) ((successCount * 100.0 / totalGraded) + 0.5);
        successRateLabel.setText(rate + "");

    } catch (Exception e) {
        e.printStackTrace();
    }
}



@FXML
private PieChart genderPieChart;

public void loadGenderDistributionChart() {
    String sql = "SELECT gender, COUNT(*) AS total FROM student GROUP BY gender";

    try (Connection connect = Database.connectDB();
         PreparedStatement stmt = connect.prepareStatement(sql);
         ResultSet rs = stmt.executeQuery()) {

        ObservableList<PieChart.Data> data = FXCollections.observableArrayList();

        while (rs.next()) {
            String gender = rs.getString("gender");
            int count = rs.getInt("total");
            data.add(new PieChart.Data(gender, count));
        }

        genderPieChart.setData(data);
        genderPieChart.setTitle("Répartition par genre");

    } catch (SQLException e) {
        e.printStackTrace();
    }
}


@FXML
private BarChart<String, Number> levelChart;
@FXML
private CategoryAxis levelXAxis;
@FXML
private NumberAxis levelYAxis;

public void loadStudentByLevelChart() {
    String sql = "SELECT level, COUNT(*) AS total FROM student GROUP BY level";

    try (Connection connect = Database.connectDB();
         PreparedStatement stmt = connect.prepareStatement(sql);
         ResultSet rs = stmt.executeQuery()) {

        XYChart.Series<String, Number> series = new XYChart.Series<>();
        series.setName("Étudiants par niveau");

        while (rs.next()) {
            String level = rs.getString("level");
            int count = rs.getInt("total");
            series.getData().add(new XYChart.Data<>(level, count));
        }

        levelChart.getData().clear();
        levelChart.getData().add(series);

    } catch (SQLException e) {
        e.printStackTrace();
    }
}


@FXML
private LineChart<String, Number> successRateChart;
@FXML
private CategoryAxis semesterAxis;
@FXML
private NumberAxis successAxis;

public void loadSuccessRateChart() {
   String sql = 
    "SELECT semester, " +
    "       COUNT(DISTINCT student_id) AS total, " +
    "       SUM(CASE " +
    "               WHEN semester = '1' AND COALESCE((((cc1 + cc2)*(0.4)*(0.5)) + (sn1)*(0.6)) >= 10 THEN 1 " +
    "               WHEN semester = '2' AND COALESCE(((cc3 + cc4)*(0.4)*(0.5)) + (sn2)*(0.6)) >= 10 THEN 1 " +
    "               ELSE 0 " +
    "           END) AS success " +
    "FROM grades " +
    "GROUP BY semester";

    try (Connection connect = Database.connectDB();
         PreparedStatement stmt = connect.prepareStatement(sql);
         ResultSet rs = stmt.executeQuery()) {

        XYChart.Series<String, Number> series = new XYChart.Series<>();
        series.setName("Taux de réussite (%)");

        while (rs.next()) {
            String semester = rs.getString("semester");
            int total = rs.getInt("total");
            int success = rs.getInt("success");

            double rate = total > 0 ? (success * 100.0) / total : 0;
            series.getData().add(new XYChart.Data<>(semester, rate));
        }

        successRateChart.getData().clear();
        successRateChart.getData().add(series);

    } catch (SQLException e) {
        e.printStackTrace();
    }
}





@FXML
private DatePicker startDatePicker;

@FXML
private DatePicker endDatePicker;

@FXML
private CheckBox lockNotesCheckbox; // Doit correspondre à l'id de la CheckBox dans le FXML

@FXML
private void saveSettings(javafx.event.ActionEvent event) {
    boolean locked = lockNotesCheckbox.isSelected(); // Récupère l’état de la case à cocher

    String sql = "UPDATE settings SET lock_grades = ?, start_date = ?, end_date = ? WHERE id = 1";

try (Connection connect = Database.connectDB();
     PreparedStatement statement = connect.prepareStatement(sql)) {

    statement.setBoolean(1, lockNotesCheckbox.isSelected());
    statement.setDate(2, java.sql.Date.valueOf(startDatePicker.getValue()));
    statement.setDate(3, java.sql.Date.valueOf(endDatePicker.getValue()));

    int updated = statement.executeUpdate();

    if (updated > 0) {

            Alert alert = new Alert(Alert.AlertType.INFORMATION);
            alert.setTitle("Paramètres mis à jour");
            alert.setHeaderText(null);
            alert.setContentText("Le verrouillage des notes a été " + (locked ? "activé." : "désactivé."));
            alert.showAndWait();
        } else {
            Alert alert = new Alert(Alert.AlertType.WARNING);
            alert.setTitle("Aucun changement");
            alert.setHeaderText("Aucun paramètre n'a été mis à jour");
            alert.setContentText("Vérifiez que la table settings contient bien une ligne avec id = 1.");
            alert.showAndWait();
        }

    } catch (SQLException e) {
        e.printStackTrace();
        Alert alert = new Alert(Alert.AlertType.ERROR);
        alert.setTitle("Erreur");
        alert.setHeaderText("Impossible de sauvegarder les paramètres");
        alert.setContentText(e.getMessage());
        alert.showAndWait();
    }
}

private boolean loadLockStateFromDB() {
    boolean lock_grades = false;
    String sql = "SELECT lock_grades FROM settings LIMIT 1";

    try {
        Connection connect = Database.connectDB();
        PreparedStatement prepare = connect.prepareStatement(sql);
        ResultSet result = prepare.executeQuery();

        if (result.next()) {
            lock_grades = result.getBoolean("lock_grades");
        }

        result.close();
        prepare.close();
        connect.close();
    } catch (Exception e) {
        e.printStackTrace();
    }

    return lock_grades;
}




@FXML
private TableView<PromotionLog> promotionTable;

@FXML
private TableColumn<PromotionLog, String> colStudentId, colOldLevel, colNewLevel, colDate;

@FXML
private TableColumn<PromotionLog, Integer> colMissingS1Credits;


private final Database database = new Database();
private final ObservableList<PromotionLog> promotionList = FXCollections.observableArrayList();



private void setupPromotionTable() {
    colStudentId.setCellValueFactory(new PropertyValueFactory<>("studentId"));
    colOldLevel.setCellValueFactory(new PropertyValueFactory<>("oldLevel"));
    colNewLevel.setCellValueFactory(new PropertyValueFactory<>("newLevel"));
    colDate.setCellValueFactory(new PropertyValueFactory<>("date"));
     colMissingS1Credits.setCellValueFactory(new PropertyValueFactory<>("missingS1Credits"));

}

private void loadPromotionLog() {
    promotionList.clear();
    try (Connection conn = database.connectDB();
         PreparedStatement ps = conn.prepareStatement("SELECT * FROM promotion_log");
         ResultSet rs = ps.executeQuery()) {

        while (rs.next()) {
        promotionList.add(new PromotionLog(
    rs.getString("student_id"),
    rs.getString("old_level"),
    rs.getString("new_level"),
    rs.getString("promotion_date"),
    rs.getInt("missing_s1_credits")
));
        }
        promotionTable.setItems(promotionList);
    } catch (SQLException e) {
        e.printStackTrace();
    }
}

private void promoteStudentsIfEligible() {
    String[] levels = {"1st year", "2nd year", "3rd year", "4th year"};

    try (Connection conn = database.connectDB()) {
        String getAllStudents = "SELECT DISTINCT student_id, Level FROM student";
        PreparedStatement ps = conn.prepareStatement(getAllStudents);
        ResultSet rs = ps.executeQuery();

        while (rs.next()) {
            String studentId = rs.getString("student_id");
            String currentLevel = rs.getString("Level");

            Double moyenneSem2 = getMoyenne(conn, studentId, "2");
            if (moyenneSem2 == null) continue; // moyenne manquante = pas de promotion

            double creditsSem2 = getCreditsValides(conn, studentId, "2");
            double totalCreditsSem1 = getTotalCredits(conn, studentId, "1");
            double creditsValidesSem1 = getCreditsValides(conn, studentId, "1");

            if (creditsSem2 > 0 && creditsValidesSem1 >= (2.0 / 3.0 * totalCreditsSem1)) {
                String nextLevel = getNextLevel(currentLevel, levels);
                if (nextLevel != null) {
                    PreparedStatement update = conn.prepareStatement("UPDATE student SET Level = ? WHERE student_id = ?");
                    update.setString(1, nextLevel);
                    update.setString(2, studentId);
                    update.executeUpdate();

int missingS1 = (int) (totalCreditsSem1 - creditsValidesSem1);
PreparedStatement log = conn.prepareStatement(
    "INSERT INTO promotion_log (student_id, old_level, new_level, promotion_date, missing_s1_credits) " +
    "VALUES (?, ?, ?, CURDATE(), ?)"
);
log.setString(1, studentId);
log.setString(2, currentLevel);
log.setString(3, nextLevel);
log.setInt(4, missingS1);
log.executeUpdate();
                }
            }
        }
    } catch (Exception e) {
        e.printStackTrace();
    }
}

private Double getMoyenne(Connection conn, String studentId, String semester) throws SQLException {
    String sql = "SELECT cc1, cc2, sn1, cc3, cc4, sn2 FROM grades WHERE student_id = ? AND semester = ?";
    PreparedStatement stmt = conn.prepareStatement(sql);
    stmt.setString(1, studentId);
    stmt.setString(2, semester);
    ResultSet rs = stmt.executeQuery();

    double total = 0;
    int count = 0;
    while (rs.next()) {
        double cc1 = rs.getDouble("cc1");
        double cc2 = rs.getDouble("cc2");
        double sn1 = rs.getDouble("sn1");
        double cc3 = rs.getDouble("cc3");
        double cc4 = rs.getDouble("cc4");
        double sn2 = rs.getDouble("sn2");

        double note = semester.equals("1") ? (cc1 + cc2) * 0.4 + sn1 * 0.6 : (cc3 + cc4) * 0.4 + sn2 * 0.6;
        total += note;
        count++;
    }
    return count > 0 ? total / count : null;
}

private double getCreditsValides(Connection conn, String studentId, String semester) throws SQLException {
    String sql = "SELECT c.credit, g.cc1, g.cc2, g.sn1, g.cc3, g.cc4, g.sn2 " +
            "FROM grades g JOIN course c ON g.course_id = c.course_id " +
            "WHERE g.student_id = ? AND g.semester = ?";

    PreparedStatement stmt = conn.prepareStatement(sql);
    stmt.setString(1, studentId);
    stmt.setString(2, semester);
    ResultSet rs = stmt.executeQuery();

    double credits = 0;
    while (rs.next()) {
        double cc1 = rs.getDouble("cc1");
        double cc2 = rs.getDouble("cc2");
        double sn1 = rs.getDouble("sn1");
        double cc3 = rs.getDouble("cc3");
        double cc4 = rs.getDouble("cc4");
        double sn2 = rs.getDouble("sn2");

        double finalNote = semester.equals("1") ? (cc1 + cc2) * 0.4 + sn1 * 0.6 : (cc3 + cc4) * 0.4 + sn2 * 0.6;

        if (finalNote >= 10) credits += rs.getDouble("credit");
    }
    return credits;
}

private double getTotalCredits(Connection conn, String studentId, String semester) throws SQLException {
    String sql = "SELECT SUM(c.credit) FROM grades g JOIN course c ON g.course_id = c.course_id WHERE g.student_id = ? AND g.semester = ?";
    PreparedStatement stmt = conn.prepareStatement(sql);
    stmt.setString(1, studentId);
    stmt.setString(2, semester);
    ResultSet rs = stmt.executeQuery();
    return rs.next() ? rs.getDouble(1) : 0;
}

private String getNextLevel(String currentLevel, String[] levels) {
    for (int i = 0; i < levels.length - 1; i++) {
        if (levels[i].equalsIgnoreCase(currentLevel)) {
            return levels[i + 1];
        }
    }
    return null;
}












    @Override
    public void initialize(URL location, ResourceBundle resources) {
        
        
         setupPromotionTable();
    promoteStudentsIfEligible();
    loadPromotionLog();

   
        
        loadDashboardStats();
        
        addStudentDisplayData();
        displayStudentMatricule();
        courseList();
        sectionList();
        genderList();
        filterList();
        
        
  lockNotesCheckbox.setSelected(loadLockStateFromDB());
   
        
        addTeacherDisplayData();
        displayTeacherMatricule();
        displayCourseMatricule();
        
           
    displayCourseData();
    loadCourseIdt();
    

grade_col_course.setCellValueFactory(new PropertyValueFactory<>("courseName"));
    
    
    course_table.setOnMouseClicked(e -> selectCourse());
    addTeacher_tableView.setOnMouseClicked(e -> selectTeacher());
    
       search_field.textProperty().addListener((observable, oldValue, newValue) -> {
    filterTableByLastName(newValue);
});
      

    // Afficher les données complètes au départ
    addTeacher_tableView.setItems(addTeacherListData);

    // Ajouter un listener pour filtrer en tapant
    tearch_field.setOnKeyReleased(event -> {
        String keyword = tearch_field.getText();
        filterTeacherByLastName(keyword);
});

       
              search_fieldcourse.textProperty().addListener((observable, oldValue, newValue) -> {
    filterCourse(newValue);
});
      
 
    
    Filter_Type.setItems(FXCollections.observableArrayList("CC1", "CC2", "EXAMEN"));
    Filter_Class.setItems(FXCollections.observableArrayList("3IL", "ISTDI", "ICIA"));
       Grade_CourseID.setItems(loadCourseIdg());
       Grade_StudentID.setItems(loadStudentIdg());

    
    Grade_CourseID.setOnAction(event -> {
        String selected = Grade_CourseID.getSelectionModel().getSelectedItem();
        System.out.println("Sélectionné : " + selected);
         Grade_CourseID.setOnAction(e -> filterGrades());
});
    
       Grade_StudentID.setOnAction(event -> {
        String selected = Grade_StudentID.getSelectionModel().getSelectedItem();
        System.out.println("Sélectionné : " + selected);
         Grade_StudentID.setOnAction(e -> filterGrades());
});

    
    
    
    grade_col_student.setCellValueFactory(new PropertyValueFactory<>("studentId"));

grade_col_courseName.setCellValueFactory(new PropertyValueFactory<>("courseId"));

grade_col_level.setCellValueFactory(new PropertyValueFactory<>("level"));
grade_col_class.setCellValueFactory(new PropertyValueFactory<>("className"));
grade_col_date.setCellValueFactory(new PropertyValueFactory<>("dateInsert"));

// Colonnes notes dynamiques (gérées dans updateEditableColumns)
grade_col_cc1.setCellValueFactory(new PropertyValueFactory<>("cc3")); // pour S2 par défaut
grade_col_cc2.setCellValueFactory(new PropertyValueFactory<>("cc4"));
grade_col_sn.setCellValueFactory(new PropertyValueFactory<>("sn2"));
   

   
   

   
    
    
    
    Filter_Semester.setItems(FXCollections.observableArrayList("1", "2"));

    
    Filter_Semester.setValue("1"); 
    updateEditableColumns();
    filterGrades();

    // Chaque fois qu’on change la valeur du semestre
    Filter_Semester.setOnAction(e -> filterGrades());

   
    Filter_Class.setOnAction(e -> filterGrades());
    Filter_Type.setOnAction(e -> filterGrades());
    Grade_StudentID.setOnAction(e -> filterGrades());
    Grade_CourseID.setOnAction(e -> filterGrades());

    grade_table.setEditable(true);


     loadUserData();
     
     filterTeacherList();
     moduleList();
     semesterList();
     
     loadStudentByLevelChart();
     loadGenderDistributionChart();
     loadSuccessRateChart();
     
      showForm(DashboardForm);
      
        
    menuButtons = new ArrayList<>();
menuButtons.add(btnDashboard);
menuButtons.add(btnCourses);
menuButtons.add(btnNotes);
menuButtons.add(btnSettings);

   
    for (Button btn : menuButtons) {
        btn.getStyleClass().add("button-default");
    }
   
    }
}
