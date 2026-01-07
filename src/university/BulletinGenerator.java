package university;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.*;
import java.util.*;
import java.util.stream.Collectors;

public class BulletinGenerator {

    public static String generate(StudentData student, List<CourseGradeData> notes, String semester) throws IOException {
    String template = new String(Files.readAllBytes(Paths.get("template_bulletin.html")), StandardCharsets.UTF_8);

    template = template.replace("{{first_name}}", student.getFirstName());
    template = template.replace("{{last_name}}", student.getLastName());
    template = template.replace("{{student_id}}", student.getStudentID());
    template = template.replace("{{class}}", student.getStudentClass());
    template = template.replace("{{level}}", student.getLevel());
    template = template.replace("{{gender}}", student.getGender());
    template = template.replace("{{photo_url}}", student.getImage() != null ? student.getImage() : "default.jpg");
    template = template.replace("{{semestre}}", semester);

    Map<String, List<CourseGradeData>> groupedByModule = notes.stream()
        .collect(Collectors.groupingBy(CourseGradeData::getModule));

    StringBuilder rows = new StringBuilder();
    double totalMoyenne = 0;
    int totalMatiere = 0;
    int totalCredits = 0;
    int creditsValides = 0;

    for (String module : groupedByModule.keySet()) {
        List<CourseGradeData> moduleCourses = groupedByModule.get(module);
        boolean moduleValide = true;

        rows.append("<tr><td rowspan=\"").append(moduleCourses.size()).append("\">")
            .append(module).append("</td>");

        for (int i = 0; i < moduleCourses.size(); i++) {
            CourseGradeData note = moduleCourses.get(i);
            double moyenne = (((note.getCc1() + note.getCc2()) * 0.5) * 0.4) + (note.getSn() * 0.6);
            String mention = getMention(moyenne);

            totalMoyenne += moyenne;
            totalMatiere++;
            totalCredits += note.getCredit();

            boolean matiereValidee = moyenne >= 10;
            if (matiereValidee) creditsValides += note.getCredit();
            else moduleValide = false;

            if (i > 0) rows.append("<tr>");

            rows.append("<td>").append(note.getCourseName()).append("</td>")
                .append("<td>").append(note.getCredit()).append("</td>")
                .append("<td>").append(String.format("%.2f", note.getCc1())).append("</td>")
                .append("<td>").append(String.format("%.2f", note.getCc2())).append("</td>")
                .append("<td>").append(String.format("%.2f", note.getSn())).append("</td>")
                .append("<td>").append(String.format("%.2f", moyenne)).append("</td>")
                .append("<td>").append(mention).append("</td>");

            if (matiereValidee) {
                rows.append("<td style='color:green;'>Validée</td>");
            } else {
                rows.append("<td style='color:red;'>Non Validé</td>");
            }

            rows.append("</tr>");
        }
    }

    double moyenneGenerale = totalMatiere == 0 ? 0 : totalMoyenne / totalMatiere;

    template = template.replace("{{rows}}", rows.toString());
    template = template.replace("{{total_credits}}", String.valueOf(totalCredits));
    template = template.replace("{{moyenne_generale}}", String.format("%.2f", moyenneGenerale));
    template = template.replace("{{credits_valides}}", String.valueOf(creditsValides));

    return template;
}



    private static String getMention(double moyenne) {
        if (moyenne >= 18) return "A+";
        if (moyenne >= 16) return "A";
        if (moyenne >= 14) return "A-";
        if (moyenne >= 13) return "B+";
        if (moyenne >= 12) return "B";
        if (moyenne >= 11) return "B-";
        if (moyenne >= 10) return "C+";
        if (moyenne >= 9) return "C";
        if (moyenne >= 8) return "D";
        
        
        
        return "E";
    }
}