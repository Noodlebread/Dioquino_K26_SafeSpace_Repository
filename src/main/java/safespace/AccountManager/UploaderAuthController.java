package safespace.AccountManager;

import safespace.UINavigation.ButtonNavigation;

import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.event.ActionEvent;

import java.io.IOException;

public class UploaderAuthController extends ButtonNavigation {

    @FXML
    private TextField emailField;

    @FXML
    private PasswordField passwordField;

    
    @FXML
    private void login(ActionEvent event) throws IOException {

        String email = emailField.getText() == null
                ? ""
                : emailField.getText().trim();

        String pw = passwordField.getText();

        
        if (email.isEmpty() || pw.isEmpty()) {

            warn("Please enter your email and password.");

            return;
        }

        
        String error = AuthManager.loginUploader(email, pw);

        
        if (error != null) {

            warn(error);

            return;
        }

        
        changeSceneCreatorDashboard(event);
    }

    
    @FXML
    private void goRegister(
            javafx.scene.input.MouseEvent event)
            throws IOException {

        changeSceneCreatorRegister(event);
    }

    
    private void warn(String msg) {

        Alert a = new Alert(Alert.AlertType.WARNING);

        a.setTitle("Uploader Login");
        a.setHeaderText("Unable to log in");
        a.setContentText(msg);

        a.showAndWait();
    }

    @FXML
    private void goForgotPassword(
            javafx.scene.input.MouseEvent event)
            throws IOException {

        javafx.fxml.FXMLLoader loader =
                new javafx.fxml.FXMLLoader(
                        getClass().getResource(
                                "/safespace/CreatorInterface/"
                                        + "forgotPasswordCreator.fxml"
                        )
                );

        javafx.scene.Parent root = loader.load();

        javafx.stage.Stage stage =
                (javafx.stage.Stage)
                        ((javafx.scene.Node) event.getSource())
                                .getScene()
                                .getWindow();

        stage.setScene(new javafx.scene.Scene(root));
        stage.show();
    }
}