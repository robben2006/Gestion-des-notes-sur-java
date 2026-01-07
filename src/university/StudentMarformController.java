package university;

import java.io.File;
import java.io.IOException; import java.net.URL;import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
 import java.sql.Connection; import java.sql.PreparedStatement; import java.sql.ResultSet;import java.sql.SQLException;
 import java.sql.Timestamp;import java.util.List;
 import java.util.ResourceBundle;

import javafx.beans.property.SimpleDoubleProperty; import javafx.beans.property.SimpleStringProperty; import javafx.collections.FXCollections; import javafx.collections.ObservableList; import javafx.fxml.FXML; import javafx.fxml.FXMLLoader; import javafx.fxml.Initializable; import javafx.scene.Parent; import javafx.scene.Scene;import javafx.scene.chart.LineChart;
import javafx.scene.chart.XYChart;
 import javafx.scene.control.*; import javafx.scene.control.cell.PropertyValueFactory; import javafx.scene.image.Image; import javafx.scene.image.ImageView; import javafx.scene.layout.AnchorPane;import javafx.stage.FileChooser;
 import javafx.stage.Stage;

public class StudentMarformController implements Initializable {

private ObservableList<StudentCourseInfo> StudentCourseList = FXCollections.observableArrayList();

@FXML private Label studentFullNameLabel;
@FXML private ImageView studentImageView;
@FXML private TableView<StudentCourseInfo> courseTable;
@FXML private TableColumn<StudentCourseInfo, String> courseIdColumn;
@FXML private TableColumn<StudentCourseInfo, String> nameColumn;
@FXML private TableColumn<StudentCourseInfo, String> moduleColumn;
@FXML private TableColumn<StudentCourseInfo, Integer> creditColumn;
@FXML private TableColumn<StudentCourseInfo, String> periodeColumn;
@FXML private TableColumn<StudentCourseInfo, String> heureColumn;
@FXML private AnchorPane NoteStudent;
@FXML private AnchorPane HomeStudent;
@FXML private AnchorPane RequeteStudent ;
@FXML private Button logoutBtn;

@FXML private ComboBox<String> semestreComboBox;
@FXML private TableView<GradeData> gradesTable;
@FXML private TableColumn<GradeData, String> colCode;
@FXML private TableColumn<GradeData, String> colCourse;
@FXML private TableColumn<GradeData, String> colModule;
@FXML private TableColumn<GradeData, Double> colCredit;
@FXML private TableColumn<GradeData, Double> colCC1;
@FXML private TableColumn<GradeData, Double> colCC2;
@FXML private TableColumn<GradeData, Double> colSN;
@FXML private TableColumn<GradeData, Double> colNoteFinale;
@FXML private TableColumn<GradeData, String> colMention;

private String loggedStudentId;
private Database database = new Database();
private AlertMessage alert = new AlertMessage();
private ObservableList<GradeData> data = FXCollections.observableArrayList();

public void setLoggedStudentId(String id) {
    this.loggedStudentId = id;
    System.out.println("ID étudiant reçu : " + id);
    loadStudentProfile();
     loadCourseIdt();
     
      loadStudentRequests(id);
      
      showForm(HomeStudent);
}

public void loadStudentProfile() {
    if (loggedStudentId == null || loggedStudentId.trim().isEmpty()) {
        System.err.println("L'ID de l'étudiant n'est pas défini !");
        return;
    }

    StudentCourseList.clear();

    try (Connection conn = database.connectDB()) {
        String sql = "SELECT * FROM student WHERE REPLACE(student_id, ' ', '') = ?";
        try (PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, loggedStudentId.replaceAll("\\s+", ""));
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    String level = rs.getString("Level");
                    String className = rs.getString("Class");
                    String imagePath = rs.getString("image");
                    String firstName = rs.getString("First_name");
                    String lastName = rs.getString("Last_Name");
                    String fullName = firstName + " " + lastName;

                    if (studentFullNameLabel != null) {
                        studentFullNameLabel.setText(fullName);
                    }

                    if (imagePath != null && !imagePath.trim().isEmpty()) {
                        studentImageView.setImage(new Image("file:" + imagePath));
                    } else {
                        studentImageView.setImage(null);
                    }

                    String courseSql = "SELECT * FROM course WHERE class_name = ? AND level = ?";
                    try (PreparedStatement courseStmt = conn.prepareStatement(courseSql)) {
                        courseStmt.setString(1, className);
                        courseStmt.setString(2, level);
                        try (ResultSet courseRs = courseStmt.executeQuery()) {
                            while (courseRs.next()) {
                                String courseId = courseRs.getString("course_id");
                                String name = courseRs.getString("name");
                                String module = courseRs.getString("module");
                                int credit = courseRs.getInt("credit");
                                String periode = courseRs.getString("periode");
                                String heure = courseRs.getString("Heure");

                                StudentCourseInfo info = new StudentCourseInfo(courseId, name, module, credit, periode, heure);
                                StudentCourseList.add(info);
                            }
                        }
                    }
                    courseTable.setItems(StudentCourseList);
                } else {
                    System.err.println("Aucun étudiant trouvé avec ID : " + loggedStudentId);
                }
            }
        }
    } catch (Exception e) {
        e.printStackTrace();
    }
}

private void showForm(AnchorPane targetForm) {
    NoteStudent.setVisible(false);
    HomeStudent.setVisible(false);
    RequeteStudent.setVisible(false);
    targetForm.setVisible(true);
}

@FXML private void openNoteForm() { showForm(NoteStudent); }
@FXML private void openHomeForm() { showForm(HomeStudent); }
  @FXML private void  openRequetForm() { showForm(RequeteStudent ); }

@FXML private void logoutBtn(javafx.event.ActionEvent event) {
    try {
        Stage currentStage = (Stage) logoutBtn.getScene().getWindow();
        currentStage.close();

        FXMLLoader loader = new FXMLLoader(getClass().getResource("FXMLDocument.fxml"));
        Parent root = loader.load();

        Stage stage = new Stage();
        stage.setScene(new Scene(root));
        stage.setTitle("Login Page");
        stage.show();
    } catch (IOException e) {
        e.printStackTrace();
    }
}

@FXML
private void onSemestreChange() {
    String semester = semestreComboBox.getValue();
    loadGradesForSemester(semester); 
    bindSemesterColumns(semester);
}

private void loadGradesForSemester(String semester) {
double total = 0;
int count = 0;

data.clear();
String sql = "SELECT g.course_id, c.name AS course_name, c.module, c.credit, " +
             "g.cc1, g.cc2, g.sn1, g.cc3, g.cc4, g.sn2 " +
             "FROM grades g JOIN course c ON g.course_id = c.course_id " +
             "WHERE g.student_id = ? AND g.semester = ?";

try (Connection conn = database.connectDB();
     PreparedStatement ps = conn.prepareStatement(sql)) {

    ps.setString(1, loggedStudentId);
    ps.setString(2, semester);

    ResultSet rs = ps.executeQuery();
    while (rs.next()) {
        GradeData g = new GradeData(
            loggedStudentId,
            rs.getString("course_id"),
            rs.getString("course_name"),
            semester, "", "", null,
            rs.getDouble("cc1"),
            rs.getDouble("cc2"),
            rs.getDouble("sn1")
        );
        g.setCc3(rs.getDouble("cc3"));
        g.setCc4(rs.getDouble("cc4"));
        g.setSn2(rs.getDouble("sn2"));
        g.setModule(rs.getString("module"));
        g.setCredit(rs.getDouble("credit"));

        // ➕ Incrémentation du total et du compteur
        double finalNote = calculateFinalNote(g);
        total += finalNote;
        count++;

        data.add(g);
    }
    gradesTable.setItems(data);
    

    if (count > 0) {
        double moyenne = total / count;
        moyenneLabel.setText(String.format("Moyenne générale : %.2f", moyenne));
        moyenneLabel.setStyle(moyenne >= 10
            ? "-fx-text-fill: green; -fx-font-weight: bold;"
            : "-fx-text-fill: red; -fx-font-weight: bold;");
    } else {
        moyenneLabel.setText("Aucune note disponible");
        moyenneLabel.setStyle("-fx-text-fill: gray;");
    }

    
    loadNoteEvolutionChart(data);
} catch (Exception e) {
    e.printStackTrace();
}
}

private void loadNoteEvolutionChart(List<GradeData> notes) {
    gradeLineChart.getData().clear();

    XYChart.Series<String, Number> cc1Series = new XYChart.Series<>();
    cc1Series.setName("CC1");
    XYChart.Series<String, Number> cc2Series = new XYChart.Series<>();
    cc2Series.setName("CC2");
    XYChart.Series<String, Number> sn1Series = new XYChart.Series<>();
    sn1Series.setName("SN1");
    XYChart.Series<String, Number> cc3Series = new XYChart.Series<>();
    cc3Series.setName("CC3");
    XYChart.Series<String, Number> cc4Series = new XYChart.Series<>();
    cc4Series.setName("CC4");
    XYChart.Series<String, Number> sn2Series = new XYChart.Series<>();
    sn2Series.setName("SN2");

    for (GradeData note : notes) {
        String courseName = note.getCourseName();

        cc1Series.getData().add(new XYChart.Data<>(courseName, note.getCc1()));
        cc2Series.getData().add(new XYChart.Data<>(courseName, note.getCc2()));
        sn1Series.getData().add(new XYChart.Data<>(courseName, note.getSn1()));
        cc3Series.getData().add(new XYChart.Data<>(courseName, note.getCc3()));
        cc4Series.getData().add(new XYChart.Data<>(courseName, note.getCc4()));
        sn2Series.getData().add(new XYChart.Data<>(courseName, note.getSn2()));
    }

    gradeLineChart.getData().addAll(cc1Series, cc2Series, sn1Series, cc3Series, cc4Series, sn2Series);
}

public void checkAndPromoteStudent(String studentId) {
    String[] year = {"1st year", "2nd year", "3rd year", "4th year"};

    try (Connection conn = database.connectDB()) {
        // 1. Récupérer le niveau actuel de l'étudiant
        String levelQuery = "SELECT Level FROM student WHERE student_id = ?";
        PreparedStatement levelStmt = conn.prepareStatement(levelQuery);
        levelStmt.setString(1, studentId);
        ResultSet levelRs = levelStmt.executeQuery();

        if (levelRs.next()) {
            String currentLevel = levelRs.getString("Level").trim();

            // Trouver l’index actuel
            int currentIndex = -1;
            for (int i = 0; i < year.length; i++) {
                if (year[i].equalsIgnoreCase(currentLevel)) {
                    currentIndex = i;
                    break;
                }
            }

            if (currentIndex == -1 || currentIndex >= year.length - 1) {
                System.out.println("Étudiant déjà au niveau maximum ou niveau introuvable.");
                return;
            }

            // 2. Calcul des crédits validés du semestre 1
            String creditS1 = "SELECT SUM(c.credit) AS credits_valides " +
                    "FROM grades g JOIN course c ON g.course_id = c.course_id " +
                    "WHERE g.student_id = ? AND g.semester = 1 AND " +
                    "((cc1 + cc2)/2 * 0.4 + sn1 * 0.6) >= 10";
            PreparedStatement s1Stmt = conn.prepareStatement(creditS1);
            s1Stmt.setString(1, studentId);
            ResultSet s1Rs = s1Stmt.executeQuery();
            double validatedS1 = 0;
            if (s1Rs.next()) validatedS1 = s1Rs.getDouble("credits_valides");

            // 3. Crédits totaux semestre 1
            String totalS1 = "SELECT SUM(c.credit) AS total_credits FROM grades g JOIN course c ON g.course_id = c.course_id WHERE g.student_id = ? AND g.semester = 1";
            PreparedStatement totalStmt = conn.prepareStatement(totalS1);
            totalStmt.setString(1, studentId);
            ResultSet totalRs = totalStmt.executeQuery();
            double totalCreditS1 = 0;
            if (totalRs.next()) totalCreditS1 = totalRs.getDouble("total_credits");

            // Vérifier les 2/3
            boolean creditOK = validatedS1 >= (2.0 / 3.0 * totalCreditS1);

            // 4. Vérifier si toutes les matières du semestre 2 sont validées
            String s2Query = "SELECT COUNT(*) AS total, " +
                    "SUM(CASE WHEN ((cc3 + cc4)/2 * 0.4 + sn2 * 0.6) >= 10 THEN 1 ELSE 0 END) AS valides " +
                    "FROM grades WHERE student_id = ? AND semester = 2";
            PreparedStatement s2Stmt = conn.prepareStatement(s2Query);
            s2Stmt.setString(1, studentId);
            ResultSet s2Rs = s2Stmt.executeQuery();

            boolean allS2Validated = false;
            if (s2Rs.next()) {
                int total = s2Rs.getInt("total");
                int valid = s2Rs.getInt("valides");
                allS2Validated = (total > 0 && total == valid);
            }

            if (creditOK && allS2Validated) {
                // 5. Incrémentation du niveau
                String newLevel = year[currentIndex + 1];
                String updateLevel = "UPDATE student SET Level = ? WHERE student_id = ?";
                PreparedStatement updateStmt = conn.prepareStatement(updateLevel);
                updateStmt.setString(1, newLevel);
                updateStmt.setString(2, studentId);
                int rows = updateStmt.executeUpdate();
                if (rows > 0) {
                    System.out.println("Étudiant promu en " + newLevel);
                }
            } else {
                System.out.println("Conditions non remplies pour la promotion.");
            }

        }

    } catch (Exception e) {
        e.printStackTrace();
    }
}



private double calculateFinalNote(GradeData g) {
    if ("1".equals(g.getSemester())) {
        double moyenneCC = (g.getCc1() + g.getCc2()) / 2;
        return (moyenneCC * 0.4) + (g.getSn1() * 0.6);
    } else {
        double moyenneCC = (g.getCc3() + g.getCc4()) / 2;
        return (moyenneCC * 0.4) + (g.getSn2() * 0.6);
    }
}


@FXML
private Label moyenneLabel;

private void bindSemesterColumns(String semester) {
    if ("1".equals(semester)) {
        colCC1.setText("CC1");
        colCC2.setText("CC2");
        colSN.setText("SN1");
        colCC1.setCellValueFactory(cell -> new SimpleDoubleProperty(cell.getValue().getCc1()).asObject());
        colCC2.setCellValueFactory(cell -> new SimpleDoubleProperty(cell.getValue().getCc2()).asObject());
        colSN.setCellValueFactory(cell -> new SimpleDoubleProperty(cell.getValue().getSn1()).asObject());
    } else {
        colCC1.setText("CC3");
        colCC2.setText("CC4");
        colSN.setText("SN2");
        colCC1.setCellValueFactory(cell -> new SimpleDoubleProperty(cell.getValue().getCc3()).asObject());
        colCC2.setCellValueFactory(cell -> new SimpleDoubleProperty(cell.getValue().getCc4()).asObject());
        colSN.setCellValueFactory(cell -> new SimpleDoubleProperty(cell.getValue().getSn2()).asObject());
    }
}



private String calculateMention(double note) {
       if (note >= 18) return "A+";
        if (note >= 16) return "A";
        if (note >= 14) return "A-";
        if (note >= 13) return "B+";
        if (note >= 12) return "B";
        if (note >= 11) return "B-";
        if (note>= 10) return "C+";
        if (note >= 9) return "C";
        if (note >= 8) return "D";
        
        
        
        return "E";
}

@FXML
private void generateBulletin() {
    try {
        String semester = semestreComboBox.getValue();
        if (semester == null) {
            alert.errorMessage("Veuillez choisir un semestre.");
            return;
        }

       
        StudentData student = database.getStudentDataById(loggedStudentId);
        if (student == null) {
            alert.errorMessage("Étudiant introuvable.");
            return;
        }

       
        List<CourseGradeData> notes = database.getNotesByStudentAndSemester(loggedStudentId, semester);
        if (notes.isEmpty()) {
            alert.errorMessage("Aucune note trouvée pour le semestre sélectionné.");
            return;
        }

       
        String html = BulletinGenerator.generate(student, notes, semester);

        
        Path outputPath = Paths.get("bulletin_" + loggedStudentId + "_S" + semester + ".html");
        Files.write(outputPath, html.getBytes(StandardCharsets.UTF_8));

        
        java.awt.Desktop.getDesktop().browse(outputPath.toUri());
        
        checkAndPromoteStudent(loggedStudentId);

    } catch (Exception e) {
        e.printStackTrace();
        alert.errorMessage("Erreur lors de la génération du bulletin.");
    }
}




@FXML
private LineChart<String, Number> gradeLineChart;




@FXML private ComboBox<String> comboRequeteCourse;
@FXML private TextArea txtMessageRequete;
@FXML private Label lblNomPhoto;
private File photoJustificatif;
@FXML private Button btnImporterPhoto;
@FXML private Button btnEnvoyerRequete;




private void loadCourseIdt() {
    ObservableList<String> list = FXCollections.observableArrayList();

    try (Connection connect = Database.connectDB()) {
       
        String sql = "SELECT DISTINCT g.course_id, c.name " +
                     "FROM grades g JOIN course c ON g.course_id = c.course_id " +
                     "WHERE g.student_id = ?";
        PreparedStatement prepare = connect.prepareStatement(sql);
        prepare.setString(1, loggedStudentId);
        ResultSet result = prepare.executeQuery();

        boolean hasCourses = false;
        while (result.next()) {
            hasCourses = true;
            String courseName = result.getString("name");
            list.add(courseName);
            System.out.println("Cours chargé : " + courseName);
        }

        if (!hasCourses) {
            System.out.println("⚠ Aucun cours trouvé pour l'étudiant : " + loggedStudentId);
        }

     comboRequeteCourse.setItems(list);

    } catch (Exception e) {
        e.printStackTrace();
    }
}


@FXML
private void envoyerRequeteAuProf() {
    String selectedCourse = comboRequeteCourse.getValue();
    String message = txtMessageRequete.getText();

    if (selectedCourse == null || message.isEmpty()) {
        alert.errorMessage("Veuillez remplir tous les champs !");
        return;
    }

    try (Connection conn = database.connectDB()) {
        String courseId = getCourseIdByName(selectedCourse);
        String teacherId = getTeacherIdByCourse(loggedStudentId, courseId);

        
String destinationPath = null;
if (photoJustificatif != null) {
   
    File folder = new File("images/supports");
    if (!folder.exists()) {
        folder.mkdirs(); 
    }

    
    File dest = new File(folder, photoJustificatif.getName());
    Files.copy(photoJustificatif.toPath(), dest.toPath(), StandardCopyOption.REPLACE_EXISTING);
    destinationPath = dest.getAbsolutePath();
}

        PreparedStatement ps = conn.prepareStatement(
            "INSERT INTO grade_request (student_id, teacher_id, course_id, message, photo_path) VALUES (?, ?, ?, ?, ?)"
        );
        ps.setString(1, loggedStudentId);
        ps.setString(2, teacherId);
        ps.setString(3, courseId);
        ps.setString(4, message);
        ps.setString(5, destinationPath);
        ps.executeUpdate();

        alert.successMessage("Requête envoyée au professeur !");
        txtMessageRequete.clear();
        lblNomPhoto.setText("Aucun fichier choisi");
    } catch (Exception e) {
        e.printStackTrace();
    }
}


private String getCourseIdByName(String name) throws SQLException {
    String sql = "SELECT course_id FROM course WHERE name = ?";
    try (Connection conn = database.connectDB();
         PreparedStatement ps = conn.prepareStatement(sql)) {
        ps.setString(1, name);
        ResultSet rs = ps.executeQuery();
        return rs.next() ? rs.getString("course_id") : null;
    }
}

private String getTeacherIdByCourse(String studentId, String courseId) throws SQLException {
    String sql = "SELECT teacher_id FROM grades WHERE student_id = ? AND course_id = ? LIMIT 1";
    try (Connection conn = database.connectDB();
         PreparedStatement ps = conn.prepareStatement(sql)) {
        ps.setString(1, studentId);
        ps.setString(2, courseId);
        ResultSet rs = ps.executeQuery();
        return rs.next() ? rs.getString("teacher_id") : null;
    }
}

@FXML
private void importerPhotoSupport() {
    FileChooser fileChooser = new FileChooser();
    fileChooser.setTitle("Choisir un justificatif");
    fileChooser.getExtensionFilters().addAll(
        new FileChooser.ExtensionFilter("Images", "*.jpg", "*.jpeg", "*.png")
    );
    File selectedFile = fileChooser.showOpenDialog(null);
    if (selectedFile != null) {
        photoJustificatif = selectedFile;
        lblNomPhoto.setText(photoJustificatif.getName());
    }
}




@FXML private TableView<GradeRequestData> tableReponse;
@FXML private TableColumn<GradeRequestData, String> ColCourse, ColMessage, ColDate, ColStatus;

private ObservableList<GradeRequestData> studentRequests = FXCollections.observableArrayList();

@FXML
private void loadStudentRequests(String studentId) {
    studentRequests.clear();
    String sql = "SELECT r.course_id, r.message, r.date_sent, r.status FROM grade_request r WHERE r.student_id = ?";

    try (Connection conn = database.connectDB();
         PreparedStatement ps = conn.prepareStatement(sql)) {

        ps.setString(1, studentId);
        ResultSet rs = ps.executeQuery();

        while (rs.next()) {
            studentRequests.add(new GradeRequestData(
                studentId,
                rs.getString("course_id"),
                rs.getString("message"),
                rs.getString("date_sent"),
                null,  
                rs.getString("status") != null ? rs.getString("status") : "en attente"
            ));
        }

        tableReponse.setItems(studentRequests);

    } catch (SQLException e) {
        e.printStackTrace();
    }
}

private void verifierNotification(String studentId) {
    String sql = "SELECT COUNT(*) FROM grade_request WHERE student_id = ? AND status != 'en attente'";

    try (Connection conn = database.connectDB();
         PreparedStatement ps = conn.prepareStatement(sql)) {

        ps.setString(1, studentId);
        ResultSet rs = ps.executeQuery();

        if (rs.next() && rs.getInt(1) > 0) {
            notificationLabel.setText("Vous avez " + rs.getInt(1) + " réponse(s)");
            notificationLabel.setStyle("-fx-background-color: red; -fx-text-fill: white;");
        }

    } catch (SQLException e) {
        e.printStackTrace();
    }
}
  @FXML
    private Label notificationLabel;
  
  private void setupRequestTable() {
    ColCourse.setCellValueFactory(new PropertyValueFactory<>("course"));
    ColMessage.setCellValueFactory(new PropertyValueFactory<>("message"));
    ColDate.setCellValueFactory(new PropertyValueFactory<>("date"));
    ColStatus.setCellValueFactory(new PropertyValueFactory<>("status"));
}
  
  
  @FXML private TextField currentPassword;
@FXML private TextField newPassword;
@FXML private TextField confirmPassword;

  @FXML
    private Button ChangePassword;

@FXML
private void changeStudentPassword() {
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

    String sql = "SELECT password FROM users WHERE student_id = ?";
    try (Connection conn = Database.connectDB();
         PreparedStatement ps = conn.prepareStatement(sql)) {
        ps.setString(1, loggedStudentId);
        ResultSet rs = ps.executeQuery();

        if (rs.next()) {
            if (!rs.getString("password").equals(current)) {
                CustomDialog.showError("Error", "Current password is incorrect.");
                return;
            }

            // Mettre à jour le mot de passe
            String updateSql = "UPDATE users SET password = ? WHERE student_id = ?";
            PreparedStatement updatePs = conn.prepareStatement(updateSql);
            updatePs.setString(1, newPass);
            updatePs.setString(2, loggedStudentId);
            updatePs.executeUpdate();

            CustomDialog.showSuccess("Success", "Password updated successfully.");
        }

    } catch (Exception e) {
        e.printStackTrace();
        CustomDialog.showError("Error", "An error occurred while changing the password.");
    }
}


@Override
public void initialize(URL location, ResourceBundle resources) {
    courseIdColumn.setCellValueFactory(new PropertyValueFactory<>("courseId"));
    nameColumn.setCellValueFactory(new PropertyValueFactory<>("name"));
    moduleColumn.setCellValueFactory(new PropertyValueFactory<>("module"));
    creditColumn.setCellValueFactory(new PropertyValueFactory<>("credit"));
    periodeColumn.setCellValueFactory(new PropertyValueFactory<>("periode"));
    heureColumn.setCellValueFactory(new PropertyValueFactory<>("heure"));

    semestreComboBox.getItems().addAll("1", "2");
    semestreComboBox.setValue("Choose...");
    
    
    
    setupRequestTable();
     loadStudentRequests(loggedStudentId); 
   

    colCode.setCellValueFactory(new PropertyValueFactory<>("courseId"));
    colCourse.setCellValueFactory(new PropertyValueFactory<>("courseName"));
    colModule.setCellValueFactory(new PropertyValueFactory<>("module"));
    colCredit.setCellValueFactory(new PropertyValueFactory<>("credit"));

    colNoteFinale.setCellValueFactory(cell -> {
        double note = calculateFinalNote(cell.getValue());
        return new SimpleDoubleProperty(note).asObject();
    });

    colMention.setCellValueFactory(cell -> {
        String mention = calculateMention(calculateFinalNote(cell.getValue()));
        return new SimpleStringProperty(mention);
    });

    loadGradesForSemester("1");
    bindSemesterColumns("1");
}

}