package safespace.AccountManager;

import safespace.UINavigation.ButtonNavigation;

import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.event.ActionEvent;

import java.io.IOException;

public class UploaderRegistrationController extends ButtonNavigation {

    @FXML
    private TextField firstNameField;

    @FXML
    private TextField lastNameField;

    @FXML
    private TextField emailField;

    @FXML
    private PasswordField passwordField;

    @FXML
    private PasswordField confirmField;

    
    @FXML
    private void register(ActionEvent event) throws IOException {

        String pw = passwordField.getText();

        String confirm = confirmField.getText();

        
        if (pw == null
                || confirm == null
                || !pw.equals(confirm)) {

            warn("Password and Confirm Password must match.");

            return;
        }

        
        String error = AuthManager.registerUploader(
                firstNameField.getText(),
                lastNameField.getText(),
                emailField.getText(),
                pw
        );

        
        if (error != null) {

            warn(error);

            return;
        }

        
        Alert a = new Alert(Alert.AlertType.INFORMATION);

        a.setTitle("Registration");
        a.setHeaderText("Registration successful");
        a.setContentText(
                "Your uploader account has been created. Please log in."
        );

        a.showAndWait();

        
        changeSceneUploaderLogin(event);
    }

    
    @FXML
    private void goLogin(
            javafx.scene.input.MouseEvent event)
            throws IOException {

        changeSceneCreatorLoginHyperLink(event);
    }

    
    private void warn(String msg) {

        Alert a = new Alert(Alert.AlertType.WARNING);

        a.setTitle("Uploader Registration");
        a.setHeaderText("Unable to register");
        a.setContentText(msg);

        a.showAndWait();
    }
}