/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package university;

import javafx.beans.property.DoubleProperty;
import javafx.beans.property.SimpleDoubleProperty;
import javafx.beans.property.SimpleStringProperty;
import javafx.beans.property.StringProperty;

/**
 *
 * @author user
 */
public class StudentNote {
    private final SimpleStringProperty matricule;
    private final SimpleStringProperty nom;
    private final SimpleStringProperty prenom;
    private final SimpleDoubleProperty cc1;
    private final SimpleDoubleProperty cc2;
    private final SimpleDoubleProperty sn1;
    private final SimpleDoubleProperty cc3;
    private final SimpleDoubleProperty cc4;
    private final SimpleDoubleProperty sn2;

    public StudentNote(String matricule, String nom, String prenom,
                       double cc1, double cc2, double sn1,
                       double cc3, double cc4, double sn2) {
        this.matricule = new SimpleStringProperty(matricule);
        this.nom = new SimpleStringProperty(nom);
        this.prenom = new SimpleStringProperty(prenom);
        this.cc1 = new SimpleDoubleProperty(cc1);
        this.cc2 = new SimpleDoubleProperty(cc2);
        this.sn1 = new SimpleDoubleProperty(sn1);
        this.cc3 = new SimpleDoubleProperty(cc3);
        this.cc4 = new SimpleDoubleProperty(cc4);
        this.sn2 = new SimpleDoubleProperty(sn2);
    }

    // Getters pour TableView
    public StringProperty matriculeProperty() { return matricule; }
    public StringProperty nomProperty() { return nom; }
    public StringProperty prenomProperty() { return prenom; }

    public DoubleProperty cc1Property() { return cc1; }
    public DoubleProperty cc2Property() { return cc2; }
    public DoubleProperty sn1Property() { return sn1; }

    public DoubleProperty cc3Property() { return cc3; }
    public DoubleProperty cc4Property() { return cc4; }
    public DoubleProperty sn2Property() { return sn2; }
}
