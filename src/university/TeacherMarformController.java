package university;

import java.awt.Desktop;
import java.io.File;
import java.io.IOException;
import java.net.URL;
import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.ResourceBundle;

import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.fxml.Initializable;
import javafx.scene.Cursor;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.chart.BarChart;
import javafx.scene.chart.LineChart;
import javafx.scene.chart.PieChart;
import javafx.scene.chart.XYChart;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.TableCell;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.control.cell.TextFieldTableCell;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.AnchorPane;
import javafx.stage.Stage;
import javafx.util.converter.DoubleStringConverter;

public class TeacherMarformController implements Initializable {
    
    
    @FXML
private Label totalStudentsLabel;
@FXML
private Label maleStudentsLabel;
@FXML
private Label femaleStudentsLabel;
@FXML
private Label totalCoursesLabel;

private Database database = new Database();


@FXML private PieChart genderPieChart;


public void loadTeacherDashboard(String teacherId) {
    
    try (Connection conn = database.connectDB()) {
        // 1. Récupérer les classes et niveaux associés à ce professeur
        String query = "SELECT Class, Level FROM teacher WHERE REPLACE(teacher_id, ' ', '') = ?";
        PreparedStatement ps = conn.prepareStatement(query);
        ps.setString(1, teacherId.replaceAll("\\s+", ""));
        ResultSet rs = ps.executeQuery();

        List<String> classes = new ArrayList<>();
        List<String> levels = new ArrayList<>();

        if (rs.next()) {
            String[] classArray = rs.getString("Class").split(",");
            String[] levelArray = rs.getString("Level").split(",");

            for (String cls : classArray) {
                if (!cls.trim().isEmpty()) classes.add(cls.trim());
            }
            for (String lvl : levelArray) {
                if (!lvl.trim().isEmpty()) levels.add(lvl.trim());
            }
        }

        if (classes.isEmpty() || levels.isEmpty()) {
            System.err.println("Aucune classe ou niveau trouvé pour l'enseignant.");
            return;
        }

        // 2. Créer des requêtes dynamiques avec les bons placeholders (?, ?, ...)
        String classPlaceholders = String.join(",", Collections.nCopies(classes.size(), "?"));
        String levelPlaceholders = String.join(",", Collections.nCopies(levels.size(), "?"));

        // 3. Compter tous les étudiants
        String sqlTotal = "SELECT COUNT(*) FROM student WHERE Class IN (" + classPlaceholders + ") AND Level IN (" + levelPlaceholders + ")";
        PreparedStatement psTotal = conn.prepareStatement(sqlTotal);
        int idx = 1;
        for (String cls : classes) psTotal.setString(idx++, cls);
        for (String lvl : levels) psTotal.setString(idx++, lvl);
        ResultSet rsTotal = psTotal.executeQuery();
        if (rsTotal.next()) {
            totalStudentsLabel.setText(String.valueOf(rsTotal.getInt(1)));
        }

        // 4. Compter les garçons
        String sqlMale = "SELECT COUNT(*) FROM student WHERE gender = 'Male' AND Class IN (" + classPlaceholders + ") AND Level IN (" + levelPlaceholders + ")";
        PreparedStatement psMale = conn.prepareStatement(sqlMale);
        idx = 1;
        for (String cls : classes) psMale.setString(idx++, cls);
        for (String lvl : levels) psMale.setString(idx++, lvl);
        ResultSet rsMale = psMale.executeQuery();
        if (rsMale.next()) {
            maleStudentsLabel.setText(String.valueOf(rsMale.getInt(1)));
        }

        // 5. Compter les filles
        String sqlFemale = "SELECT COUNT(*) FROM student WHERE gender = 'Female' AND Class IN (" + classPlaceholders + ") AND Level IN (" + levelPlaceholders + ")";
        PreparedStatement psFemale = conn.prepareStatement(sqlFemale);
        idx = 1;
        for (String cls : classes) psFemale.setString(idx++, cls);
        for (String lvl : levels) psFemale.setString(idx++, lvl);
        ResultSet rsFemale = psFemale.executeQuery();
        if (rsFemale.next()) {
            femaleStudentsLabel.setText(String.valueOf(rsFemale.getInt(1)));
        }

        // 6. Compter les cours (distincts) correspondant aux classes et niveaux
        String sqlCourse = "SELECT COUNT(*) FROM course WHERE class_name IN (" + classPlaceholders + ") AND level IN (" + levelPlaceholders + ")";
        PreparedStatement psCourse = conn.prepareStatement(sqlCourse);
        idx = 1;
        for (String cls : classes) psCourse.setString(idx++, cls);
        for (String lvl : levels) psCourse.setString(idx++, lvl);
        ResultSet rsCourse = psCourse.executeQuery();
        if (rsCourse.next()) {
            totalCoursesLabel.setText(String.valueOf(rsCourse.getInt(1)));
        }
        
        
        ObservableList<PieChart.Data> pieChartData = FXCollections.observableArrayList(
    new PieChart.Data("Garçons", Integer.parseInt(maleStudentsLabel.getText())),
    new PieChart.Data("Filles", Integer.parseInt(femaleStudentsLabel.getText()))
);
genderPieChart.setData(pieChartData);
genderPieChart.setTitle("Répartition par sexe");

    } catch (Exception e) {
        e.printStackTrace();
    }
}

 @FXML private TextField currentPassword;
@FXML private TextField newPassword;
@FXML private TextField confirmPassword;

  @FXML
    private Button ChangePassword;

@FXML
private void changeTeacherPassword() {
    String current = currentPassword.getText();
    String newPass = newPassword.getText();
    String confirm = confirmPassword.getText();

    if (current.isEmpty() || newPass.isEmpty() || confirm.isEmpty()) {
        CustomDialog.showError("Error", "All fields must be filled.");
        return;
    }

    if (!newPass.equals(confirm)) {
        CustomDialog.showError("Error", "Passwords do not match.");
        return;
    }

    String sql = "SELECT password FROM users WHERE teacher_id = ?";
    try (Connection conn = Database.connectDB();
         PreparedStatement ps = conn.prepareStatement(sql)) {
        ps.setString(1, loggedTeacherId);
        ResultSet rs = ps.executeQuery();

        if (rs.next()) {
            if (!rs.getString("password").equals(current)) {
                CustomDialog.showError("Error", "Current password is incorrect.");
                return;
            }

            // Mettre à jour le mot de passe
            String updateSql = "UPDATE users SET password = ? WHERE teacher_id = ?";
            PreparedStatement updatePs = conn.prepareStatement(updateSql);
            updatePs.setString(1, newPass);
            updatePs.setString(2, loggedTeacherId);
            updatePs.executeUpdate();

            CustomDialog.showSuccess("Success", "Password updated successfully.");
        }

    } catch (Exception e) {
        e.printStackTrace();
        CustomDialog.showError("Error", "An error occurred while changing the password.");
    }
}

    
    private String loggedTeacherId;

    public void setLoggedTeacherId(String id) {
    this.loggedTeacherId = id;
    this.teacherId = id;

    System.out.println("ID du professeur reçu : " + id);

    loadTeacherDashboard(id);
    loadTeacherCourseDetails();
    loadTeacherClasses();
    loadTeacherSubjects();
    loadStudentsForSelectedClass();

    showForm(DashboardTeacher); 
}
    
  
    
    @FXML
private TableView<StudentNote> tableNotes;

@FXML
private TableColumn<StudentNote, String> colMatricule, colNom, colPrenom;

@FXML
private ComboBox<String> classComboBox;

@FXML
private ComboBox<String> semesterComboBox;

@FXML
private ComboBox<String> comboSubject, comboStudent;





@FXML
    private AnchorPane CourseTeacher;

    @FXML
    private AnchorPane DashboardTeacher;

    @FXML
    private AnchorPane NotesTeacher;
    
     @FXML
    private AnchorPane SettingTeacher;
    
    
     private void showForm(AnchorPane targetForm) {
    
    CourseTeacher.setVisible(false);
    DashboardTeacher.setVisible(false);
    NotesTeacher.setVisible(false);
    SettingTeacher.setVisible(false);
   
    targetForm.setVisible(true);
}
    
    
    @FXML
private void openCourseForm() {
    showForm(CourseTeacher);
    
}
 @FXML
private void openDashboardForm() {
    showForm(DashboardTeacher);
    
}
 @FXML
private void openNotesForm() {
    showForm(NotesTeacher);
    
}
 @FXML
private void openSettingForm() {
    showForm(SettingTeacher);
    
}


@FXML
    private Button logoutBtn;

private AlertMessage alert = new AlertMessage();

@FXML
private void logoutBtn(javafx.event.ActionEvent event) {
    try {
        // Fermer la fenêtre actuelle
        Stage currentStage = (Stage) logoutBtn.getScene().getWindow();
        currentStage.close();

        // Charger la page de connexion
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



private TableCell<StudentNote, Double> getColoredNoteCell() {
    return new TableCell<StudentNote, Double>() {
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




@FXML
private TableColumn<StudentNote, Double> colCC1, colCC2, colSN1; // semestre 1
@FXML
private TableColumn<StudentNote, Double> colCC3, colCC4, colSN2; // semestre 2

private ObservableList<StudentNote> studentNoteList = FXCollections.observableArrayList();

    @FXML
    private TableView<TeacherCourseInfo> tableTeacherCourse;
    
    @FXML
    private Label teacherFullNameLabel;

    @FXML
    private TableColumn<TeacherCourseInfo, String> colCourse, colModule, colSemester, colLevel, colClass,colHeure;

    @FXML
    private ImageView imageTeacher;
    
    @FXML private TextField txtCC1;
@FXML private TextField txtCC2;
@FXML private TextField txtSN;

@FXML
    private Button btnSaveNote;

    private ObservableList<TeacherCourseInfo> teacherCourseList = FXCollections.observableArrayList();

    @Override
    public void initialize(URL location, ResourceBundle resources) {
        displayTeacherCourseData();
       
        loadSemesterOptions();
        loadClassOptions();
        loadTeacherSubjects();
        loadStudentsForSelectedClass();
        classComboBox.setOnAction(e -> loadStudentsForSelectedClass());
        
        
         imageJustificatif.setOnMouseClicked(event -> {
        if (imagePath != null  && !imagePath.isEmpty()) {
            openImageWithDefaultViewer(imagePath);
        } else {
            System.out.println("Aucune image à ouvrir.");
   }
});
         
         imageJustificatif.setCursor(Cursor.HAND);

        
        
        setupRequeteTable(); loadRequetes();

tableRequetes.setOnMouseClicked(event -> {
    GradeRequestData selected = tableRequetes.getSelectionModel().getSelectedItem();
    if (selected != null) {
        afficherJustificatif(selected.getPhoto());
    }
});

    }
    
    private void openImageWithDefaultViewer(String imagePath) {
    try {
        File imageFile = new File(imagePath);
        if (imageFile.exists()) {
            Desktop.getDesktop().open(imageFile); // Ouvre dans l'application par défaut
        } else {
            System.out.println("Fichier introuvable : " + imagePath);
        }
    } catch (IOException e) {
        e.printStackTrace();
    }
}
    
    @FXML
private TableColumn<GradeRequestData, String> colStatus;


    
    
private void setupRequeteTable() { 
    colStudentId.setCellValueFactory(new PropertyValueFactory<>("studentId"));
    colCourses.setCellValueFactory(new PropertyValueFactory<>("course")); 
    colMessage.setCellValueFactory(new PropertyValueFactory<>("message")); 
    colDate.setCellValueFactory(new PropertyValueFactory<>("date")); 
    colStatus.setCellValueFactory(new PropertyValueFactory<>("status"));
}

@FXML private void loadRequetes() {
    requeteList.clear();
    String sql = "SELECT student_id, course_id, message, date_sent, photo_path, status FROM grade_request WHERE teacher_id = ?";
    try (Connection conn = database.connectDB();
         PreparedStatement ps = conn.prepareStatement(sql)) {
        ps.setString(1, loggedTeacherId);
        ResultSet rs = ps.executeQuery();
        while (rs.next()) {
            requeteList.add(new GradeRequestData(
                rs.getString("student_id"),
                rs.getString("course_id"),
                rs.getString("message"),
                rs.getString("date_sent"),
                rs.getString("photo_path") != null ? rs.getString("photo_path") : "Aucun",
                rs.getString("status") != null ? rs.getString("status") : "en attente"
            ));
        }
        tableRequetes.setItems(requeteList);
    } catch (SQLException e) {
        e.printStackTrace();
        alert.errorMessage("Erreur SQL : " + e.getMessage());
    }
}

 @FXML
private void accepterRequete() {
    GradeRequestData selected = tableRequetes.getSelectionModel().getSelectedItem();
    if (selected != null) {
        updateStatus(selected, "acceptée");
    } else {
        alert.warningMessage("Veuillez sélectionner une requête à accepter.");
    }
}

@FXML
private void refuserRequete() {
    GradeRequestData selected = tableRequetes.getSelectionModel().getSelectedItem();
    if (selected != null) {
        updateStatus(selected, "refusée");
    } else {
        alert.warningMessage("Veuillez sélectionner une requête à refuser.");
    }
}

private void updateStatus(GradeRequestData requete, String newStatus) {
    String sql = "UPDATE grade_request SET status = ? WHERE student_id = ? AND course_id = ?";

    try (Connection conn = database.connectDB();
         PreparedStatement ps = conn.prepareStatement(sql)) {

        ps.setString(1, newStatus);
        ps.setString(2, requete.getStudentId());
        ps.setString(3, requete.getCourse());  

        int rows = ps.executeUpdate();
        if (rows > 0) {
            alert.successMessage("Statut mis à jour en : " + newStatus);
            loadRequetes();
        } else {
            alert.errorMessage("La mise à jour a échoué.");
        }

    } catch (SQLException e) {
        e.printStackTrace();
        alert.errorMessage("Erreur SQL : " + e.getMessage());
    }
}
private void afficherJustificatif(String chemin) { 
    if (chemin == null || chemin.isEmpty() || "Aucun".equals(chemin)) { 
        imageJustificatif.setImage(null); 
        imagePath = null;
        return; 
    }

    try {
        File file = new File(chemin);
        if (file.exists()) {
            Image image = new Image(file.toURI().toString());
            imageJustificatif.setImage(image);
            imagePath = file.getAbsolutePath(); // ← C'est cette ligne qu'il manquait
        } else {
            imageJustificatif.setImage(null);
            imagePath = null;
            System.out.println("Fichier non trouvé : " + chemin);
        }
    } catch (Exception e) {
        e.printStackTrace();
        imageJustificatif.setImage(null);
        imagePath = null;
    }
}
private String imagePath;


    private void displayTeacherCourseData() {
        colCourse.setCellValueFactory(new PropertyValueFactory<>("courseName"));
        colModule.setCellValueFactory(new PropertyValueFactory<>("module"));
        colSemester.setCellValueFactory(new PropertyValueFactory<>("semester"));
        colLevel.setCellValueFactory(new PropertyValueFactory<>("level"));
        colClass.setCellValueFactory(new PropertyValueFactory<>("studentClass"));
        colHeure.setCellValueFactory(new PropertyValueFactory<>("heure"));
        tableTeacherCourse.setItems(teacherCourseList);
    }

    public void loadTeacherCourseDetails() {
        if (loggedTeacherId == null || loggedTeacherId.trim().isEmpty()) {
            System.err.println("L'ID du professeur n'est pas défini !");
            return;
        }

        teacherCourseList.clear();

        try (Connection conn = database.connectDB()) {
            String sql = "SELECT * FROM teacher WHERE REPLACE(teacher_id, ' ', '') = ?";
            try (PreparedStatement stmt = conn.prepareStatement(sql)) {
                stmt.setString(1, loggedTeacherId.replaceAll("\\s+", ""));
                try (ResultSet rs = stmt.executeQuery()) {
                    if (rs.next()) {
                        String courses = rs.getString("Course");
                        String levels = rs.getString("Level");
                        String classes = rs.getString("Class");
                        String imagePath = rs.getString("image");
                        String firstName = rs.getString("Last_Name");
                        String lastName = rs.getString("First_Name");
                        String fullName = firstName + "  " + lastName  ;
                        if (imagePath != null && !imagePath.trim().isEmpty() || (teacherFullNameLabel != null) ) {
                            imageTeacher.setImage(new Image("file:" + imagePath));
                             teacherFullNameLabel.setText(fullName);
                            
                        
                            
                        
                        } else {
                            imageTeacher.setImage(null);
                           
                        }

                        String[] courseArray = courses.split(",");
                        String[] levelArray = levels.split(",");
                        String[] classArray = classes.split(",");

                        int lineCount = Math.min(courseArray.length, Math.min(levelArray.length, classArray.length));

                        String courseSql = "SELECT * FROM course WHERE name = ?";
                        try (PreparedStatement courseStmt = conn.prepareStatement(courseSql)) {
                            for (int i = 0; i < lineCount; i++) {
                                String courseTrim = courseArray[i].trim();
                                String levelTrim = levelArray[i].trim();
                                String classTrim = classArray[i].trim();

                                if (courseTrim.isEmpty() || levelTrim.isEmpty() || classTrim.isEmpty())
                                    continue;

                                courseStmt.setString(1, courseTrim);
                                try (ResultSet courseRs = courseStmt.executeQuery()) {
                                    if (courseRs.next()) {
                                        String module = courseRs.getString("module");
                                        String semester = courseRs.getString("periode");
                                        String heure = courseRs.getString("Heure");
                                        

                                        TeacherCourseInfo info = new TeacherCourseInfo(
                                                courseTrim, module, semester, levelTrim, classTrim, heure
                                        );
                                        teacherCourseList.add(info);
                                        System.out.println("Ajouté : " + courseTrim + "|" + levelTrim + "|" + classTrim);
                                    } else {
                                        System.err.println("Cours non trouvé dans la table course : " + courseTrim);
                                    }
                                }
                            }
                        }

                        System.out.println("Nombre total de lignes : " + teacherCourseList.size());
                        tableTeacherCourse.setItems(teacherCourseList);

                    }
                    else  {
                        System.err.println("Aucun professeur trouvé avec ID : " + loggedTeacherId);
                    }
                }
            }
            
loadLineChartStudentLevels();
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
    
                
            private void loadLineChartStudentLevels() {
    Map<String, Integer> studentCountPerLevel = new HashMap<>();

    try (Connection conn = database.connectDB()) {
        String sql = "SELECT Level FROM teacher WHERE REPLACE(teacher_id, ' ', '') = ?";
        try (PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, loggedTeacherId.replaceAll("\\s+", ""));
            ResultSet rs = stmt.executeQuery();

            if (rs.next()) {
                String[] levels = rs.getString("Level").split(",");
                for (String level : levels) {
                    level = level.trim();
                    String countQuery = "SELECT COUNT(*) FROM student WHERE Level = ?";
                    try (PreparedStatement countStmt = conn.prepareStatement(countQuery)) {
                        countStmt.setString(1, level);
                        ResultSet countRs = countStmt.executeQuery();
                        if (countRs.next()) {
                            studentCountPerLevel.put(level, countRs.getInt(1));
                        }
                    }
                }
            }
        }

        XYChart.Series<String, Number> series = new XYChart.Series<>();
        series.setName("Étudiants par niveau");

        for (Map.Entry<String, Integer> entry : studentCountPerLevel.entrySet()) {
            series.getData().add(new XYChart.Data<>(entry.getKey(), entry.getValue()));
        }

        lineChartStudentLevels.getData().clear();
        lineChartStudentLevels.getData().add(series);

    } catch (Exception e) {
        e.printStackTrace();
    }
}
            
            @FXML private TableView<GradeRequestData> tableRequetes;

@FXML private TableColumn<GradeRequestData, String> colStudentId, colCourses, colMessage, colDate;

@FXML private ImageView imageJustificatif;

private final ObservableList<GradeRequestData> requeteList = FXCollections.observableArrayList();

            
            
            @FXML private LineChart<String, Number> lineChartStudentLevels;

   
    
   public void setupTableViewForSemester(int semester) {
    colMatricule.setCellValueFactory(data -> data.getValue().matriculeProperty());
    colNom.setCellValueFactory(data -> data.getValue().nomProperty());
    colPrenom.setCellValueFactory(data -> data.getValue().prenomProperty());

    if (semester == 1) {
        colCC1.setCellValueFactory(data -> data.getValue().cc1Property().asObject());
        colCC2.setCellValueFactory(data -> data.getValue().cc2Property().asObject());
        colSN1.setCellValueFactory(data -> data.getValue().sn1Property().asObject());

        colCC1.setCellFactory(column -> getColoredNoteCell());
        colCC2.setCellFactory(column -> getColoredNoteCell());
        colSN1.setCellFactory(column -> getColoredNoteCell());

        tableNotes.getColumns().setAll(colMatricule, colNom, colPrenom, colCC1, colCC2, colSN1);

    } else if (semester == 2) {
        colCC3.setCellValueFactory(data -> data.getValue().cc3Property().asObject());
        colCC4.setCellValueFactory(data -> data.getValue().cc4Property().asObject());
        colSN2.setCellValueFactory(data -> data.getValue().sn2Property().asObject());

        colCC3.setCellFactory(column -> getColoredNoteCell());
        colCC4.setCellFactory(column -> getColoredNoteCell());
        colSN2.setCellFactory(column -> getColoredNoteCell());

        tableNotes.getColumns().setAll(colMatricule, colNom, colPrenom, colCC3, colCC4, colSN2);
    }

    tableNotes.setItems(studentNoteList);
}

    
    private void loadClassOptions() {
    ObservableList<String> classes = FXCollections.observableArrayList();
    for (TeacherCourseInfo info : teacherCourseList) {
        if (!classes.contains(info.getStudentClass())) {
            classes.add(info.getStudentClass());
        }
    }
    classComboBox.setItems(classes);
}

private void loadSemesterOptions() {
    ObservableList<String> semestres = FXCollections.observableArrayList("Semestre 1", "Semestre 2");
    semesterComboBox.setItems(semestres);
}


private void loadTeacherClasses() {
    classComboBox.getItems().clear();

    try (Connection conn = database.connectDB()) {
        String sql = "SELECT Class FROM teacher WHERE REPLACE(teacher_id, ' ', '') = ?";
        try (PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, loggedTeacherId.replaceAll("\\s+", ""));
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    String classData = rs.getString("Class"); 
                    String[] classes = classData.split(",");

                    for (String cls : classes) {
                        if (!cls.trim().isEmpty()) {
                            classComboBox.getItems().add(cls.trim());
                        }
                    }
                }
            }
        }
    } catch (Exception e) {
        e.printStackTrace();
   }
}


private void loadTeacherSubjects() {
    if (comboSubject == null) {
        System.err.println("Erreur : comboSubject est null (vérifie le fx:id dans le fichier FXML).");
        return;
    }

    comboSubject.getItems().clear();

    try (Connection conn = database.connectDB()) {
        String sql = "SELECT Course FROM teacher WHERE REPLACE(teacher_id, ' ', '') = ?";
        try (PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, loggedTeacherId.replaceAll("\\s+", ""));
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    String courses = rs.getString("Course");
                    if (courses != null) {
                        String[] courseArray = courses.split(",");
                        for (String course : courseArray) {
                            if (!course.trim().isEmpty()) {
                                comboSubject.getItems().add(course.trim());
                            }
                        }
                    }
                }
            }
        }
    } catch (Exception e) {
        e.printStackTrace();
    }
}

@FXML
public void onSubjectSelected() {
    String selectedClass = classComboBox.getValue();
    String selectedSemester = semesterComboBox.getValue();
    String selectedSubject = comboSubject.getValue();

    if (selectedClass != null && selectedSemester != null && selectedSubject != null) {
        System.out.println("Chargement des notes pour: " + selectedClass + " - " + selectedSemester + " - " + selectedSubject);
        loadNotesForSelectedClassAndSubject(); 
    }
}

private void loadNotesForSelectedClassAndSubject() {
    studentNoteList.clear();

    String selectedClass = classComboBox.getValue();
    String selectedSubject = comboSubject.getValue();
    String selectedSemester = semesterComboBox.getValue();

    if (selectedClass == null || selectedSubject == null || selectedSemester == null) {
        System.out.println("Tous les champs doivent être remplis.");
        return;
    }

    int semester = Integer.parseInt(selectedSemester.replace("Semestre ", ""));
    String courseId = getCourseIdByName(selectedSubject);

    try (Connection conn = database.connectDB()) {
        // Charger les niveaux autorisés du professeur
        String levelQuery = "SELECT Level FROM teacher WHERE REPLACE(teacher_id, ' ', '') = ?";
        PreparedStatement levelStmt = conn.prepareStatement(levelQuery);
        levelStmt.setString(1, loggedTeacherId.replaceAll("\\s+", ""));
        ResultSet levelRs = levelStmt.executeQuery();

        String[] authorizedLevels = new String[]{};
        if (levelRs.next()) {
            String levelStr = levelRs.getString("Level");
            authorizedLevels = levelStr.split(",");
        }

        String sql = "SELECT s.student_id, s.First_name, s.Last_name, s.Level, g.cc1, g.cc2, g.sn1, g.cc3, g.cc4, g.sn2 " +
                     "FROM student s LEFT JOIN grades g ON s.student_id = g.student_id AND g.course_id = ? AND g.semester = ? " +
                     "WHERE s.Class = ?";
        try (PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, courseId);
            stmt.setInt(2, semester);
            stmt.setString(3, selectedClass);

            ResultSet rs = stmt.executeQuery();

            while (rs.next()) {
                String studentLevel = rs.getString("Level").trim();
                boolean levelAuthorized = false;
                for (String allowedLevel : authorizedLevels) {
                    if (studentLevel.equalsIgnoreCase(allowedLevel.trim())) {
                        levelAuthorized = true;
                        break;
                    }
                }

                if (!levelAuthorized) continue; // Passer l'étudiant

                // Charger les données valides
                String id = rs.getString("student_id");
                String nom = rs.getString("Last_name");
                String prenom = rs.getString("First_name");

                double cc1 = rs.getDouble("cc1");
                double cc2 = rs.getDouble("cc2");
                double sn1 = rs.getDouble("sn1");

                double cc3 = rs.getDouble("cc3");
                double cc4 = rs.getDouble("cc4");
                double sn2 = rs.getDouble("sn2");

                studentNoteList.add(new StudentNote(id, nom, prenom, cc1, cc2, sn1, cc3, cc4, sn2));
            }
        }

        setupTableViewForSemester(semester);

    } catch (Exception e) {
        e.printStackTrace();
    }
}


@FXML private void loadStudentsForSelectedClass() { comboStudent.getItems().clear();

String selectedClass = classComboBox.getValue();
if (selectedClass == null || selectedClass.isEmpty()) return;

try (Connection conn = database.connectDB()) {
    // Récupérer les niveaux du professeur
    String levelQuery = "SELECT Level FROM teacher WHERE REPLACE(teacher_id, ' ', '') = ?";
    PreparedStatement levelStmt = conn.prepareStatement(levelQuery);
    levelStmt.setString(1, loggedTeacherId.replaceAll("\\s+", ""));
    ResultSet levelRs = levelStmt.executeQuery();

    String[] authorizedLevels = new String[]{};
    if (levelRs.next()) {
        String levelStr = levelRs.getString("Level");
        authorizedLevels = levelStr.split(",");
    }

    String studentQuery = "SELECT student_id, First_name, Last_name, Level FROM student WHERE Class = ?";
    PreparedStatement stmt = conn.prepareStatement(studentQuery);
    stmt.setString(1, selectedClass);
    ResultSet rs = stmt.executeQuery();

    while (rs.next()) {
        String studentLevel = rs.getString("Level").trim();
        for (String allowedLevel : authorizedLevels) {
            if (studentLevel.equalsIgnoreCase(allowedLevel.trim())) {
                String fullName = rs.getString("student_id") + " - " + rs.getString("First_name") + " " + rs.getString("Last_name");
                comboStudent.getItems().add(fullName);
                break;
            }
        }
    }
} catch (Exception e) {
    e.printStackTrace();
}

}


@FXML
private Button btnDeleteNote;

@FXML
private void handleDeleteNote() {
    String selectedStudent = comboStudent.getValue();
    String selectedSubject = comboSubject.getValue();
    String selectedSemester = semesterComboBox.getValue();

    if (selectedStudent == null || selectedSubject == null || selectedSemester == null) {
        alert.errorMessage("Veuillez remplir tous les champs pour supprimer une note.");
        return;
    }

    String studentId = selectedStudent.split(" - ")[0];  // "ID - NOM" → "ID"
    String courseId = getCourseIdByName(selectedSubject);
    int semester = Integer.parseInt(selectedSemester.replace("Semestre ", ""));

    try (Connection conn = database.connectDB()) {
        String sql = "DELETE FROM grades WHERE student_id = ? AND course_id = ? AND semester = ?";
        try (PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, studentId);
            stmt.setString(2, courseId);
            stmt.setInt(3, semester);

            int rowsDeleted = stmt.executeUpdate();
            if (rowsDeleted > 0) {
                alert.successMessage("La note a été supprimée avec succès.");
                loadNotesForSelectedClassAndSubject(); // Rafraîchir le tableau
            } else {
                alert.errorMessage("Aucune note trouvée pour suppression.");
            }
        }
    } catch (Exception e) {
        e.printStackTrace();
        alert.errorMessage("Erreur lors de la suppression de la note.");
    }
}




@FXML
private void saveNote() {
    String selectedClasse = classComboBox.getValue();
    String selectedSemestre = semesterComboBox.getValue();
    String selectedSubject = comboSubject.getValue();
    String selectedStudent = comboStudent.getValue();

    if (isGradeLocked()) {
        Alert alert = new Alert(Alert.AlertType.WARNING);
        alert.setTitle("Ajout bloqué");
        alert.setHeaderText(null);
        alert.setContentText("Les notes sont actuellement verrouillées. Impossible d'ajouter une note.");
        alert.showAndWait();
        return;
    }

    if (selectedClasse == null || selectedSemestre == null || selectedSubject == null || selectedStudent == null) {
        alert.errorMessage("Veuillez remplir tous les champs obligatoires.");
        return;
    }

    String studentId = selectedStudent.split(" - ")[0];
    int semester = Integer.parseInt(selectedSemestre.replace("Semestre ", ""));
    String courseId = getCourseIdByName(selectedSubject);
    String level = getLevelByClass(selectedClasse);

    Double noteCC1 = tryParseDouble(txtCC1.getText());
    Double noteCC2 = tryParseDouble(txtCC2.getText());
    Double noteSN = tryParseDouble(txtSN.getText());

    try (Connection conn = database.connectDB()) {
        String checkSql = "SELECT * FROM grades WHERE student_id=? AND teacher_id=? AND course_id=? AND semester=?";
        try (PreparedStatement checkStmt = conn.prepareStatement(checkSql)) {
            checkStmt.setString(1, studentId);
            checkStmt.setString(2, loggedTeacherId);
            checkStmt.setString(3, courseId);
            checkStmt.setInt(4, semester);

            ResultSet rs = checkStmt.executeQuery();

            if (rs.next()) {
                // On garde les anciennes valeurs si le champ est vide
                Double oldCC1 = rs.getDouble("cc1");
                Double oldCC2 = rs.getDouble("cc2");
                Double oldSN1 = rs.getDouble("sn1");

                Double oldCC3 = rs.getDouble("cc3");
                Double oldCC4 = rs.getDouble("cc4");
                Double oldSN2 = rs.getDouble("sn2");

                String updateSql = semester == 1 ?
                    "UPDATE grades SET cc1=?, cc2=?, sn1=?, class_name=?, level=? WHERE student_id=? AND teacher_id=? AND course_id=? AND semester=1"
                    :
                    "UPDATE grades SET cc3=?, cc4=?, sn2=?, class_name=?, level=? WHERE student_id=? AND teacher_id=? AND course_id=? AND semester=2";

                try (PreparedStatement updateStmt = conn.prepareStatement(updateSql)) {
                    if (semester == 1) {
                        updateStmt.setDouble(1, noteCC1 != null ? noteCC1 : oldCC1);
                        updateStmt.setDouble(2, noteCC2 != null ? noteCC2 : oldCC2);
                        updateStmt.setDouble(3, noteSN != null ? noteSN : oldSN1);
                    } else {
                        updateStmt.setDouble(1, noteCC1 != null ? noteCC1 : oldCC3);
                        updateStmt.setDouble(2, noteCC2 != null ? noteCC2 : oldCC4);
                        updateStmt.setDouble(3, noteSN != null ? noteSN : oldSN2);
                    }
                    updateStmt.setString(4, selectedClasse);
                    updateStmt.setString(5, level);
                    updateStmt.setString(6, studentId);
                    updateStmt.setString(7, loggedTeacherId);
                    updateStmt.setString(8, courseId);

                    updateStmt.executeUpdate();
                    alert.successMessage("Note mise à jour avec succès !");
                }
            } else {
                // INSERT initial
                String insertSql = "INSERT INTO grades (student_id, teacher_id, course_id, level, class_name, semester, cc1, cc2, sn1, cc3, cc4, sn2) VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)";
                try (PreparedStatement insertStmt = conn.prepareStatement(insertSql)) {
                    insertStmt.setString(1, studentId);
                    insertStmt.setString(2, loggedTeacherId);
                    insertStmt.setString(3, courseId);
                    insertStmt.setString(4, level);
                    insertStmt.setString(5, selectedClasse);
                    insertStmt.setInt(6, semester);

                    if (semester == 1) {
                        insertStmt.setObject(7, noteCC1);
                        insertStmt.setObject(8, noteCC2);
                        insertStmt.setObject(9, noteSN);
                        insertStmt.setNull(10, java.sql.Types.DOUBLE);
                        insertStmt.setNull(11, java.sql.Types.DOUBLE);
                        insertStmt.setNull(12, java.sql.Types.DOUBLE);
                    } else {
                        insertStmt.setNull(7, java.sql.Types.DOUBLE);
                        insertStmt.setNull(8, java.sql.Types.DOUBLE);
                        insertStmt.setNull(9, java.sql.Types.DOUBLE);
                        insertStmt.setObject(10, noteCC1);
                        insertStmt.setObject(11, noteCC2);
                        insertStmt.setObject(12, noteSN);
                    }

                    insertStmt.executeUpdate();
                    alert.successMessage("Note enregistrée avec succès !");
                }
            }

            loadNotesForSelectedClassAndSubject(); // Refresh TableView
            clearNoteFields(); // reset fields après insertion

        }
    } catch (Exception e) {
        e.printStackTrace();
        alert.errorMessage("Erreur lors de l'enregistrement de la note.");
    }
}

// Pour parser les doubles sans erreur
private Double tryParseDouble(String value) {
    try {
        return value != null && !value.trim().isEmpty() ? Double.parseDouble(value.trim()) : null;
    } catch (NumberFormatException e) {
        return null;
    }
}

// Effacer les champs après insertion
private void clearNoteFields() {
    txtCC1.clear();
    txtCC2.clear();
    txtSN.clear();
}

@FXML
private void clearCC1Note() {
    String selectedStudent = comboStudent.getValue();
    if (selectedStudent == null || !selectedStudent.contains(" - ")) {
        alert.errorMessage("Aucun étudiant sélectionné !");
        return;
    }
    String studentId = selectedStudent.split(" - ")[0];
    String courseId = getCourseIdByName(comboSubject.getValue());
    int semester = Integer.parseInt(semesterComboBox.getValue().replace("Semestre ", ""));

    try (Connection conn = database.connectDB()) {
        String updateSql = semester == 1
                ? "UPDATE grades SET cc1 = NULL WHERE student_id=? AND course_id=? AND semester=?"
                : "UPDATE grades SET cc3 = NULL WHERE student_id=? AND course_id=? AND semester=?";

        try (PreparedStatement stmt = conn.prepareStatement(updateSql)) {
            stmt.setString(1, studentId);
            stmt.setString(2, courseId);
            stmt.setInt(3, semester);
            stmt.executeUpdate();

            alert.successMessage("Note supprimée !");
            loadNotesForSelectedClassAndSubject();
        }
    } catch (Exception e) {
        e.printStackTrace();
        alert.errorMessage("Erreur lors de la suppression.");
    }
}

private String getCourseIdByName(String courseName) {
    try (Connection conn = database.connectDB()) {
        String sql = "SELECT course_id FROM course WHERE name = ?";
        try (PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, courseName);
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) return rs.getString("course_id");
            }
        }
    } catch (Exception e) {
        e.printStackTrace();
    }
    return null;
}

private String getLevelByClass(String className) {
    try (Connection conn = database.connectDB()) {
        String sql = "SELECT Level FROM student WHERE Class = ? LIMIT 1";
        try (PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, className);
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) return rs.getString("Level");
            }
        }
    } catch (Exception e) {
        e.printStackTrace();
    }
    return "";
}




private double parseDouble(String value) {
    try {
        return Double.parseDouble(value);
    } catch (NumberFormatException e) {
        return 0.0;
    }
}
public boolean isGradeLocked() {
    String sql = "SELECT lock_grades FROM settings LIMIT 1";

    try (Connection conn = Database.connectDB(); 
         PreparedStatement stmt = conn.prepareStatement(sql);
         ResultSet rs = stmt.executeQuery()) {

        if (rs.next()) {
            return rs.getBoolean("lock_grades");
        }

    } catch (Exception e) {
        e.printStackTrace();
    }

    return false; 
}




private Connection connect;
private PreparedStatement prepare;
private ResultSet result;


private String teacherId;



}
