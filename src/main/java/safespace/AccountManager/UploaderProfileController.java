
package safespace.AccountManager;

import safespace.UINavigation.ButtonNavigation;

import javafx.scene.shape.Circle;
import javafx.scene.shape.SVGPath;
import javafx.fxml.FXML;
import javafx.scene.control.Label;
import javafx.scene.control.Alert;
import javafx.scene.control.ButtonType;
import javafx.event.ActionEvent;

import java.io.IOException;

public class UploaderProfileController extends ButtonNavigation {

    @FXML
    private Label nameLabel;

    @FXML
    private Label emailLabel;

    @FXML
    private Label statusLabel;

    
    @FXML
    public void initialize() {

        AuthManager.Account a = AuthManager.getActive();

        if (a != null) {

            nameLabel.setText(
                    "Name: " + a.getDisplayName()
            );

            emailLabel.setText(
                    "Email: " + a.email
            );

            statusLabel.setText(
                    "Status: Uploader"
            );
        }
    }


    
    @FXML
    private void logout(ActionEvent event) throws IOException {

        Alert alert = new Alert(Alert.AlertType.CONFIRMATION);

        alert.setTitle("Logout Confirmation");
        alert.setHeaderText("Are you sure you want to log out?");
        alert.setContentText("Do you want to end your current session?");

        Label customIcon = new Label("?");

        customIcon.setStyle(
                "-fx-background-color: #2E7D32;" +
                        "-fx-text-fill: white;" +
                        "-fx-font-size: 24px;" +
                        "-fx-font-weight: bold;" +
                        "-fx-alignment: center;" +
                        "-fx-background-radius: 50%;" +
                        "-fx-min-width: 40px;" +
                        "-fx-min-height: 40px;" +
                        "-fx-max-width: 40px;" +
                        "-fx-max-height: 40px;"
        );

        alert.setGraphic(customIcon);

        alert.getButtonTypes().setAll(
                ButtonType.YES,
                ButtonType.NO
        );

        alert.showAndWait().ifPresent(response -> {

            if (response == ButtonType.YES) {

                AuthManager.logout();

                try {
                    changeSceneUserOrUploader(event);
                } catch (IOException e) {
                    e.printStackTrace();
                }
            }
        });
    }
}
