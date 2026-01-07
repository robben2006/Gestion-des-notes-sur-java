/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package university;

import university.AlertMessage;
import java.net.URL;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.ResourceBundle;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Hyperlink;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;
import javafx.scene.layout.BorderPane;
import java.sql.ResultSet;
import java.text.SimpleDateFormat;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.image.Image;
import javafx.stage.Stage;
import javafx.stage.StageStyle;
import javax.swing.JOptionPane;

/**
 *
 * @author user
 */
@SuppressWarnings("empty-statement")
public class FXMLDocumentController implements Initializable {

    @FXML
    private PasswordField Admin_CPassword;

    @FXML
    private PasswordField Admin_Password;

    @FXML
    private TextField Admin_UserName;

    @FXML
    private BorderPane Admin_form;

    @FXML
    private Hyperlink Admin_signin;

    @FXML
    private Button Admin_signupbtn;

    @FXML
    private BorderPane STudent_form;

    @FXML
    private PasswordField Student_Cpassword;

    @FXML
    private TextField Student_Matricule;

   @FXML
    private TextField Student_Email;

    @FXML
    private PasswordField Student_password;

    @FXML
    private Hyperlink Student_signin;

    @FXML
    private Button Student_signupbtn;

    @FXML
    private BorderPane Teacher_form;

    @FXML
    private PasswordField login_Password;

    @FXML
    private TextField login_UserName;

    @FXML
    private Button login_btn;

    @FXML
    private BorderPane login_form;

    @FXML
    private ComboBox<String> login_role;

    @FXML
    private PasswordField teacher_Cpassword;

    @FXML
    private TextField teacher_Email;

    @FXML
    private TextField teacher_UserName;

    @FXML
    private PasswordField teacher_password;
    



    @FXML
    private Hyperlink teacher_signin;

    @FXML
    private Button teacher_signupbtn;
    
    private Connection connect;
    private PreparedStatement prepare;
    private ResultSet result;
    private Statement statement;
    
    private AlertMessage alert = new AlertMessage();
    
    
 public void loginAccount() {
    String loginInput = login_UserName.getText().replaceAll("\\s+", "").trim();
    String passwordInput = login_Password.getText();

    if (loginInput.isEmpty() || passwordInput.isEmpty()) {
        CustomDialog.showError("Login Failed", "Please fill in all fields.");
        return;
    }

    connect = Database.connectDB();

    try {
        String selectData = "SELECT * FROM users WHERE password = ?";
        prepare = connect.prepareStatement(selectData);
        prepare.setString(1, passwordInput);

        result = prepare.executeQuery();
        boolean found = false;

        while (result.next()) {
            String role = result.getString("role");

            if (role.equals("Admin") && loginInput.equals(result.getString("username"))) {
                found = true;
                if (CustomDialog.showSuccess("Admin Login", "Successfully logged in as Administrator.")) {
                    Parent root = FXMLLoader.load(getClass().getResource("AdminMarform.fxml"));
                    Stage stage = new Stage();
                    stage.setTitle("University Management System | Admin Portal");
                    stage.setScene(new Scene(root));
                    stage.getIcons().add(new Image(getClass().getResourceAsStream("/university/images/icon.jpg")));
                    stage.show();
                    login_btn.getScene().getWindow().hide();
                }
                break;

            } else if (role.equals("Teacher") &&
                    loginInput.equalsIgnoreCase(result.getString("teacher_id").replaceAll("\\s+", "").trim())) {
                found = true;
                if (CustomDialog.showSuccess("Teacher Login", "Successfully logged in as Teacher.")) {
                    FXMLLoader loader = new FXMLLoader(getClass().getResource("TeacherMarform.fxml"));
                    Parent root = loader.load();
                    TeacherMarformController controller = loader.getController();
                    controller.setLoggedTeacherId(result.getString("teacher_id"));
                    Stage stage = new Stage();
                    stage.setTitle("University Management System | Teacher Portal");
                    stage.setScene(new Scene(root));
                    stage.getIcons().add(new Image(getClass().getResourceAsStream("/university/images/icon.jpg")));
                    stage.show();
                    login_btn.getScene().getWindow().hide();
                }
                break;

            } else if (role.equals("Student") && loginInput.equals(result.getString("student_id"))) {
                found = true;
                if (CustomDialog.showSuccess("Student Login", "Successfully logged in as Student.")) {
                    FXMLLoader loader = new FXMLLoader(getClass().getResource("StudentMarform.fxml"));
                    Parent root = loader.load();
                    StudentMarformController controller = loader.getController();
                    controller.setLoggedStudentId(result.getString("student_id"));
                    Stage stage = new Stage();
                    stage.setTitle("University Management System | Student Portal");
                    stage.setScene(new Scene(root));
                    stage.getIcons().add(new Image(getClass().getResourceAsStream("/university/images/icon.jpg")));
                    stage.show();
                    login_btn.getScene().getWindow().hide();
                }
                break;
            }
        }

        if (!found) {
            CustomDialog.showError("Login Failed", "Incorrect username or password.");
        }

        connect.close();

    } catch (Exception e) {
        e.printStackTrace();
        CustomDialog.showError("Error", "An unexpected error occurred.");
    }
}
   public void registerAdmin() {
    if (Admin_UserName.getText().isEmpty() || Admin_Password.getText().isEmpty() || Admin_CPassword.getText().isEmpty()) {
        alert.errorMessage("Please fill all blank fields");
        return;
    }

    connect = Database.connectDB();

    String selectData = "SELECT * FROM users WHERE username = ?";
    try {
        statement = connect.createStatement();
        prepare = connect.prepareStatement(selectData);
        prepare.setString(1, Admin_UserName.getText());
        result = prepare.executeQuery();

        if (result.next()) {
            alert.errorMessage(Admin_UserName.getText() + " is already taken.");
        } else if (!Admin_Password.getText().equals(Admin_CPassword.getText())) {
            alert.errorMessage("Passwords do not match");
        } else if (Admin_Password.getText().length() < 8) {
            alert.errorMessage("Password must be at least 8 characters");
        } else {
            String insertData = "INSERT INTO users (username, password, role, date) VALUES (?,?,?,?)";
            Date date = new Date();
            java.sql.Date sqlDate = new java.sql.Date(date.getTime());

            prepare = connect.prepareStatement(insertData);
            prepare.setString(1, Admin_UserName.getText());
            prepare.setString(2, Admin_Password.getText());
            prepare.setString(3, "Admin");
            prepare.setDate(4, sqlDate);

            prepare.executeUpdate();

            alert.successMessage("Registered successfully!");
            login_form.setVisible(true);
            Admin_form.setVisible(false);
        }

    } catch (Exception e) {
        e.printStackTrace();
    }
}
    

public void registerStudent() {
    String studentId = Student_Matricule.getText().trim(); // champ matricule
    String email = Student_Email.getText().trim();
    String password = Student_password.getText().trim();
    String confirmPassword = Student_Cpassword.getText().trim();

    if (studentId.isEmpty() || email.isEmpty() || password.isEmpty() || confirmPassword.isEmpty()) {
        alert.errorMessage("Veuillez remplir tous les champs.");
        return;
    }

    if (!password.equals(confirmPassword)) {
        alert.errorMessage("Les mots de passe ne correspondent pas.");
        return;
    }

    if (password.length() < 8) {
        alert.errorMessage("Mot de passe trop court (min 8 caractères).");
        return;
    }

    try {
        connect = Database.connectDB();

        // Étape 1 : Vérifier si le student_id existe dans student
        String checkStudentSQL = "SELECT * FROM student WHERE student_id = ?";
        prepare = connect.prepareStatement(checkStudentSQL);
        prepare.setString(1, studentId);
        result = prepare.executeQuery();

        if (!result.next()) {
            alert.errorMessage("Matricule inexistant. Contactez l'administration.");
            return;
        }

        // Vérifier si un compte utilisateur existe déjà pour ce matricule avec mot de passe
        String checkUser = "SELECT * FROM users WHERE student_id = ? AND password IS NOT NULL AND password != ''";
        prepare = connect.prepareStatement(checkUser);
        prepare.setString(1, studentId);
        result = prepare.executeQuery();

        if (result.next()) {
            alert.errorMessage("Un compte existe déjà pour ce matricule.");
            return;
        }

        // Étape 3 : Insérer dans la table users
         String updateUserSQL = "UPDATE users SET email = ?, password = ? WHERE student_id = ?";
        prepare = connect.prepareStatement(updateUserSQL);
        prepare.setString(1, email);
        prepare.setString(2, password);
        prepare.setString(3, studentId); // ou "etudiant", selon ta logique de rôle

        int rows = prepare.executeUpdate();
        if (rows > 0) {
            alert.successMessage("Compte étudiant créé avec succès !");
            STudent_form.setVisible(false);
            login_form.setVisible(true);
        }

    } catch (Exception e) {
        e.printStackTrace();
        alert.errorMessage("Erreur lors de l'inscription.");
    } finally {
        try {
            if (result != null) result.close();
            if (prepare != null) prepare.close();
            if (connect != null) connect.close();
        } catch (Exception ex) {
            ex.printStackTrace();
        }
    }
}


  public void registerTeacher() {
    String teacherId = teacher_Email.getText().trim();
    String email = teacher_UserName.getText().trim();
    String password = teacher_password.getText().trim();
    String confirmPassword = teacher_Cpassword.getText().trim();

    if (teacherId.isEmpty() || email.isEmpty() || password.isEmpty() || confirmPassword.isEmpty()) {
        alert.errorMessage("Veuillez remplir tous les champs.");
        return;
    }

    if (!password.equals(confirmPassword)) {
        alert.errorMessage("Les mots de passe ne correspondent pas.");
        return;
    }

    if (password.length() < 8) {
        alert.errorMessage("Mot de passe trop court (min 8 caractères).");
        return;
    }

    try {
        connect = Database.connectDB();

        // 1. Vérifier que le matricule existe déjà dans la table `teacher`
        String checkTeacherSQL = "SELECT * FROM teacher WHERE teacher_id = ?";
        prepare = connect.prepareStatement(checkTeacherSQL);
        prepare.setString(1, teacherId);
        result = prepare.executeQuery();

        if (!result.next()) {
            alert.errorMessage("Matricule inexistant. Contactez l'administration.");
            return;
        }

        // 2. Vérifier s’il existe déjà un compte utilisateur avec un mot de passe
        String checkUser = "SELECT * FROM users WHERE teacher_id = ? AND password IS NOT NULL AND password != ''";
        prepare = connect.prepareStatement(checkUser);
        prepare.setString(1, teacherId);
        result = prepare.executeQuery();

        if (result.next()) {
            alert.errorMessage("Un compte existe déjà pour ce matricule.");
            return;
        }

        // 3. Mise à jour de la table `users`
        String updateUserSQL = "UPDATE users SET email = ?, password = ? WHERE teacher_id = ?";
        prepare = connect.prepareStatement(updateUserSQL);
        prepare.setString(1, email);
        prepare.setString(2, password);
        prepare.setString(3, teacherId);

        int rows = prepare.executeUpdate();

        if (rows > 0) {
            alert.successMessage("Compte enseignant créé avec succès !");
            Teacher_form.setVisible(false);
            login_form.setVisible(true);
        }

    } catch (Exception e) {
        e.printStackTrace();
        alert.errorMessage("Erreur lors de l'inscription.");
    } finally {
        try {
            if (result != null) result.close();
            if (prepare != null) prepare.close();
            if (connect != null) connect.close();
        } catch (Exception ex) {
            ex.printStackTrace();
        }
    }
}


    
    public void roleList() {

        List<String> ListR = new ArrayList<>();

        for (String data : ListData.role) {
            ListR.add(data);
        }
        ObservableList listData = FXCollections.observableArrayList(ListR);
        login_role.setItems(listData);
    }

    public void signInForm() {
        login_form.setVisible(true);
        Admin_form.setVisible(false);
        STudent_form.setVisible(false);
        Teacher_form.setVisible(false);
    }

    @FXML
    public void switchForm(ActionEvent event) {
        switch (login_role.getSelectionModel().getSelectedItem()){

                case "Admin":
            login_form.setVisible(false);
            Admin_form.setVisible(true);
            STudent_form.setVisible(false);
            Teacher_form.setVisible(false);
            break;
                case "Student":
             login_form.setVisible(false);
            Admin_form.setVisible(false);
            STudent_form.setVisible(true);
            Teacher_form.setVisible(false);
            break;
                case "Teacher":
             login_form.setVisible(false);
            Admin_form.setVisible(false);
            STudent_form.setVisible(false);
            Teacher_form.setVisible(true);
            break;
                default:
                    break;
        }
    }

    @Override
    public void initialize(URL url, ResourceBundle rb) {
        roleList();
    }

    private static class parent {

        public parent() {
        }
    }

}
