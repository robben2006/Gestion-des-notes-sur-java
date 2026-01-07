package university;

import java.util.Optional;
import javafx.scene.control.Alert;
import javafx.scene.control.Alert.AlertType;
import javafx.scene.control.ButtonType;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.stage.Stage;
import javafx.stage.StageStyle;

public class AlertMessage {

    private final String iconPath = "/university/images/icon.jpg"; // icône personnalisée

    private void showAlert(Alert.AlertType type, String title, String message) {
        Alert alert = new Alert(type, message, ButtonType.OK);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.initStyle(StageStyle.UTILITY);

        // Icône dans la fenêtre (barre des tâches)
        Stage stage = (Stage) alert.getDialogPane().getScene().getWindow();
        stage.getIcons().add(new Image(getClass().getResourceAsStream(iconPath)));

        // Icône à gauche du message
        ImageView icon = new ImageView(new Image(getClass().getResourceAsStream(iconPath)));
        icon.setFitWidth(48);
        icon.setFitHeight(48);
        alert.setGraphic(icon);

        // Appliquer le style CSS (optionnel)
        try {
            alert.getDialogPane().getStylesheets().add(getClass().getResource("alert-style.css").toExternalForm());
        } catch (Exception e) {
            System.out.println("Feuille de style non trouvée.");
        }

        alert.showAndWait();
    }

    public void warningMessage(String message) {
        showAlert(AlertType.WARNING, "Attention", message);
    }

    public void infoMessage(String message) {
        showAlert(AlertType.INFORMATION, "Information", message);
    }

    public void errorMessage(String message) {
        showAlert(AlertType.ERROR, "Erreur", message);
    }

    public void successMessage(String message) {
        showAlert(AlertType.INFORMATION, "Succès", message);
    }

    public boolean confirmMessage(String message) {
        Alert alert = new Alert(AlertType.CONFIRMATION, message, ButtonType.OK, ButtonType.CANCEL);
        alert.setTitle("Confirmation");
        alert.setHeaderText(null);
        alert.initStyle(StageStyle.UTILITY);

        // Icônes personnalisées
        Stage stage = (Stage) alert.getDialogPane().getScene().getWindow();
        stage.getIcons().add(new Image(getClass().getResourceAsStream(iconPath)));
        ImageView icon = new ImageView(new Image(getClass().getResourceAsStream(iconPath)));
        icon.setFitWidth(48);
        icon.setFitHeight(48);
        alert.setGraphic(icon);

        try {
            alert.getDialogPane().getStylesheets().add(getClass().getResource("alert-style.css").toExternalForm());
        } catch (Exception e) {
            System.out.println("Feuille de style non trouvée.");
        }

        Optional<ButtonType> option = alert.showAndWait();
        return option.isPresent() && option.get().equals(ButtonType.OK);
    }
}