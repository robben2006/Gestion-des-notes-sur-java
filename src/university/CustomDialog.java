package university;

import javafx.scene.control.Alert;
import javafx.scene.control.Alert.AlertType;
import javafx.scene.control.Button;
import javafx.scene.control.ButtonType;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;

public class CustomDialog {

    public static boolean showSuccess(String title, String message) {
        Alert alert = new Alert(AlertType.INFORMATION, message, ButtonType.OK);
        alert.setTitle(title);
        alert.setHeaderText(null);

        ImageView icon = new ImageView(new Image(CustomDialog.class.getResourceAsStream("/university/images/icon.jpg")));
        icon.setFitWidth(48);
        icon.setFitHeight(48);
        alert.setGraphic(icon);

        alert.getDialogPane().setStyle("-fx-background-color: #e8f5e9;");
        Button okButton = (Button) alert.getDialogPane().lookupButton(ButtonType.OK);
        okButton.setStyle("-fx-background-color: #4CAF50; -fx-text-fill: white;");

        alert.showAndWait();
        return true;
    }

    public static void showError(String title, String message) {
        Alert alert = new Alert(AlertType.ERROR, message, ButtonType.OK);
        alert.setTitle(title);
        alert.setHeaderText(null);

        ImageView icon = new ImageView(new Image(CustomDialog.class.getResourceAsStream("/university/images/icon.jpg")));
        icon.setFitWidth(48);
        icon.setFitHeight(48);
        alert.setGraphic(icon);

        alert.getDialogPane().setStyle("-fx-background-color: #ffebee;");
        Button okButton = (Button) alert.getDialogPane().lookupButton(ButtonType.OK);
        okButton.setStyle("-fx-background-color: #f44336; -fx-text-fill: white;");

        alert.showAndWait();
    }
}