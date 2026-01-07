/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package university;

/**
 *
 * @author user
 */
public class PromotionLog {
    private String studentId;
    private String oldLevel;
    private String newLevel;
    private String date;
    private int missingS1Credits; // ✅ nouveau champ

    public PromotionLog(String studentId, String oldLevel, String newLevel, String date, int missingS1Credits) {
        this.studentId = studentId;
        this.oldLevel = oldLevel;
        this.newLevel = newLevel;
        this.date = date;
        this.missingS1Credits = missingS1Credits;
    }

    public String getStudentId() { return studentId; }
    public String getOldLevel() { return oldLevel; }
    public String getNewLevel() { return newLevel; }
    public String getDate() { return date; }
    public int getMissingS1Credits() { return missingS1Credits; } // ✅ getter
}
   
