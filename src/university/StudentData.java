package university;

import java.time.LocalDate; import java.time.Period;

public class StudentData { private int id; private String studentID; private String firstName; private String lastName; private String gender; private java.sql.Date birthDate; private String year; private String level; private String studentClass; private String image; private java.sql.Date dateInsert; private java.sql.Date dateUpdate; private java.sql.Date dateDelete;

// Constructeur complet
public StudentData(int id, String studentID, String firstName, String lastName, String gender,
                   java.sql.Date birthDate, String year, String level, String studentClass,
                   String image, java.sql.Date dateInsert, java.sql.Date dateUpdate, java.sql.Date dateDelete) {
    this.id = id;
    this.studentID = studentID;
    this.firstName = firstName;
    this.lastName = lastName;
    this.gender = gender;
    this.birthDate = birthDate;
    this.year = year;
    this.level = level;
    this.studentClass = studentClass;
    this.image = image;
    this.dateInsert = dateInsert;
    this.dateUpdate = dateUpdate;
    this.dateDelete = dateDelete;
}

public StudentData(String studentID, String firstName, String lastName,
                   String studentClass, String level, String gender, String image) {
    this.studentID = studentID;
    this.firstName = firstName;
    this.lastName = lastName;
    this.studentClass = studentClass;
    this.level = level;
    this.gender = gender;
    this.image = image;
}
public StudentData(String studentID, String firstName, String lastName,
                    String level) {
    this.studentID = studentID;
    this.firstName = firstName;
    this.lastName = lastName;
   
    this.level = level;
   
}

// Getters requis pour la TableView
public String getStudentID() { return studentID; }
public String getFirstName() { return firstName; }
public String getLastName() { return lastName; }
public String getGender() { return gender; }
public java.sql.Date getBirthDate() { return birthDate; }
public String getYear() {
    if (birthDate == null) return "";
    LocalDate birth = birthDate.toLocalDate();
    int age = Period.between(birth, LocalDate.now()).getYears();
    return age + " ans";
}
public String getLevel() { return level; }
public String getStudentClass() { return studentClass; }
public String getImage() { return image; }
public java.sql.Date getDateInsert() { return dateInsert; }

// Ajout pour le nom complet (optionnel pour le bulletin)
public String getFullName() {
    return firstName + " " + lastName;
}

}