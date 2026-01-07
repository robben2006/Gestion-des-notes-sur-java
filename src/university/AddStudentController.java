/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package university;

import java.io.File;
import java.net.URL;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.text.SimpleDateFormat;
import java.time.LocalDate;
import java.time.Period;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.ResourceBundle;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.Initializable;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.DatePicker;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.AnchorPane;
import javafx.stage.FileChooser;
import javafx.stage.FileChooser.ExtensionFilter;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException; 
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;


/**
 *
 * @author user
 */
public class AddStudentController implements Initializable{


    @FXML
    private TextField Student_Mat;

    @FXML
    private Button Student_addbtn;

    @FXML
    private ComboBox<String> Student_course;

    @FXML
    private ImageView Student_image;
    
    @FXML
    private TextField Student_lastName;

    @FXML
    private Button Student_importbtn;

    @FXML
    private TextField Student_name;

    @FXML
    private DatePicker Student_birthDate;
    
    @FXML
    private TextField Student_pay;

    @FXML
    private ComboBox<String> Student_payStatus;

    @FXML
    private ComboBox<String> Student_section;

    @FXML
    private Button Student_updatebtn;
    
     @FXML
    private ComboBox<String> Student_status;

    @FXML
    private ComboBox<String> Student_year;

    @FXML
    private AnchorPane main_form;
    
      @FXML
    private Label Student_price;
      
      @FXML
    private ComboBox<String> Student_sem;
      
      @FXML
    private ComboBox<String> Student_gender;
      
      @FXML
private TableView<StudentData> tableView;

@FXML
private TableColumn<StudentData, String> colStudentId;

@FXML
private TableColumn<StudentData, String> colFirstName;


 
    private Connection connect;
    private PreparedStatement Prepare;
    private ResultSet result;

    
    private AlertMessage alert = new AlertMessage();

    private Image image;
    
public void addBtn() {
    if (Student_Mat.getText().isEmpty()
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

        // Vérifie si le matricule existe déjà
        String checkStudent = "SELECT * FROM student WHERE student_id = ?";
        PreparedStatement checkStmt = connect.prepareStatement(checkStudent);
        checkStmt.setString(1, Student_Mat.getText());
        ResultSet rs = checkStmt.executeQuery();

        if (rs.next()) {
            alert.errorMessage("Student ID " + Student_Mat.getText() + " is already registered.");
            return;
        }

        // 🧠 Calcul automatique de l’âge à partir de birthDate
        LocalDate birthDate = Student_birthDate.getValue();
        int age = Period.between(birthDate, LocalDate.now()).getYears();
        String year = String.valueOf(age); // Ex : "19"

        // Requête d'insertion dans student
        String insertQuery = "INSERT INTO student (student_id, First_name, Last_Name, gender, birth_date, Year, Level, Class, image, date_insert) "
                           + "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?)";
        PreparedStatement insertStmt = connect.prepareStatement(insertQuery);

        insertStmt.setString(1, Student_Mat.getText());
        insertStmt.setString(2, Student_name.getText());
        insertStmt.setString(3, Student_lastName.getText());
        insertStmt.setString(4, Student_gender.getSelectionModel().getSelectedItem());
        insertStmt.setString(5, String.valueOf(birthDate));
        insertStmt.setString(6, year); // ✅ Âge automatique ici
        insertStmt.setString(7, Student_course.getSelectionModel().getSelectedItem());
        insertStmt.setString(8, Student_section.getSelectionModel().getSelectedItem());

        // Copie de l'image
        String imagePath = ListData.path.replace("\\", "\\\\");
        insertStmt.setString(9, imagePath);

        java.sql.Date sqlDate = new java.sql.Date(new java.util.Date().getTime());
        insertStmt.setDate(10, sqlDate); // date_insert

        insertStmt.executeUpdate();

        // Copier l’image dans Student_Directory
        Path source = Paths.get(ListData.path);
        Path destination = Paths.get("src/Student_Directory/" + Student_Mat.getText() + ".jpg");
        Files.copy(source, destination, StandardCopyOption.REPLACE_EXISTING);

        alert.successMessage("Student added successfully!");

        // Création compte utilisateur s’il n’existe pas déjà
        String checkUserQuery = "SELECT * FROM users WHERE student_id = ?";
        PreparedStatement checkUserStmt = connect.prepareStatement(checkUserQuery);
        checkUserStmt.setString(1, Student_Mat.getText());
        ResultSet checkResult = checkUserStmt.executeQuery();

        if (!checkResult.next()) {
            String insertUser = "INSERT INTO users (email, username, password, role, student_id, date) VALUES (?, ?, ?, ?, ?, ?)";
            PreparedStatement insertUserStmt = connect.prepareStatement(insertUser);

            insertUserStmt.setString(1, "");
            insertUserStmt.setString(2, Student_name.getText() + "_" + Student_lastName.getText());
            insertUserStmt.setString(3, "");
            insertUserStmt.setString(4, "Student");
            insertUserStmt.setString(5, Student_Mat.getText());
            insertUserStmt.setDate(6, sqlDate);

            insertUserStmt.executeUpdate();
        }


    } catch (Exception e) {
        e.printStackTrace();
        alert.errorMessage("Error during student registration.");
    }
}


    
   private int getAge = 0;
   public void countAge(){
       if(Student_birthDate.getValue() != null){
           LocalDate birthDate = Student_birthDate.getValue();
           int age = Period.between(birthDate,  LocalDate.now()).getYears();
           
           getAge = age;
           
           System.out.println(getAge);
       }
       
   }
   
   public void importBtn(){
       
       FileChooser open = new FileChooser();
       open.getExtensionFilters().add(new ExtensionFilter("Open Image", ".jpeg", ".jpg", ".png"));
       
       File file = open.showOpenDialog(Student_importbtn.getScene().getWindow());
       
       if(file != null){
           ListData.path = file.getAbsolutePath();
           
           image = new Image(file.toURI().toString(), 100, 126, false, true);
           Student_image.setImage(image);
       }
       
   }
public void displayStudentMatricule() {
    connect = Database.connectDB();
    
    String newMatricule = "";
    String currentYear = new SimpleDateFormat("yyyy").format(new Date());
    
    String sql = "SELECT student_id FROM student WHERE student_id LIKE 'TIENOVA-" + currentYear + "-%' ORDER BY id DESC LIMIT 1";
    
    try {
        Prepare = connect.prepareStatement(sql);
        result = Prepare.executeQuery();

        int lastNumber = 0;

        if (result.next()) {
            // Récupère l'ancien matricule, ex: TIENOVA-2025-0007
            String lastMatricule = result.getString("student_id");
            
            // Extrait juste la partie numéro : 0007 → 7
            String numberPart = lastMatricule.substring(lastMatricule.lastIndexOf("-") + 1);
            lastNumber = Integer.parseInt(numberPart);
        }

        // Incrémente
        lastNumber++;

        // Formate avec zéro : 0008
        String formattedNumber = String.format("%04d", lastNumber);

        // Reconstruit le matricule
        newMatricule = "TIENOVA-" + currentYear + "-" + formattedNumber;
        
        Student_Mat.setText(newMatricule);

    } catch (Exception e) {
        e.printStackTrace();
    }
}

   public void yearList(){
       
       List<String> listY = new ArrayList<>();
       
       for(String data : ListData.year){
           listY.add(data);
       }
       
       ObservableList listData = FXCollections.observableArrayList(listY);
       Student_year.setItems(listData);
   }
   
    public void courseList(){
       
       List<String> listC = new ArrayList<>();
       
       for(String data : ListData.course){
           listC.add(data);
       }
       
       ObservableList listData = FXCollections.observableArrayList(listC);
       Student_course.setItems(listData);
       
        
   }
    
     public void semesterList(){
       
       List<String> listSe = new ArrayList<>();
       
       for(String data : ListData.semester){
           listSe.add(data);
       }
       
       ObservableList listData = FXCollections.observableArrayList(listSe);
       Student_sem.setItems(listData);
   }
     
     private double price = 0;
    
    private void priceList(){
        
        if(Student_course.getSelectionModel().getSelectedItem() != null){
             if(Student_course.getSelectionModel().getSelectedItem().equals("3IAC")){
            price = 100;
        }else if(Student_course.getSelectionModel().getSelectedItem().equals("ISTDI")){
            price = 105;
        }else{
            price = 50;
        } 
        
       Student_pay.setText("€" + String.valueOf(price));
        
    }   
        }
        
    
    
    
    
    public void sectionList(){
       
       List<String> listS = new ArrayList<>();
       
       for(String data : ListData.section){
           listS.add(data);
       }
       
       ObservableList listData = FXCollections.observableArrayList(listS);
       Student_section.setItems(listData);
   }
    
        public void genderList(){
       
       List<String> listG = new ArrayList<>();
       
       for(String data : ListData.gender){
           listG.add(data);
       }
       
       ObservableList listData = FXCollections.observableArrayList(listG);
       Student_gender.setItems(listData);
   }
    
    public void payStatusList(){
       
       List<String> listP = new ArrayList<>();
       
       for(String data : ListData.statusPayment){
           listP.add(data);
       }
       
       ObservableList listData = FXCollections.observableArrayList(listP);
       Student_payStatus.setItems(listData);
   }
    
     public void StatusList(){
       
       List<String> listS = new ArrayList<>();
       
       for(String data : ListData.status){
           listS.add(data);
       }
       
       ObservableList listData = FXCollections.observableArrayList(listS);
       Student_status.setItems(listData);
   }
    
    @Override
    public void initialize(URL location, ResourceBundle resources) {
     yearList();
     courseList();
     sectionList();
     payStatusList();
     StatusList();
     semesterList();
     genderList();
     
      displayStudentMatricule();
      
     
      
    }
private ObservableList<StudentData> studentList = FXCollections.observableArrayList();


}    
    
    

