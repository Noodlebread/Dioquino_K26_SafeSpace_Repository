package safespace.AccountManager;

import safespace.UINavigation.ButtonNavigation;

import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.event.ActionEvent;

import java.io.IOException;

public class StudentAuthController extends ButtonNavigation {

    @FXML
    private TextField identityField;

    @FXML
    private PasswordField passwordField;

    
    @FXML
    private void login(ActionEvent event) throws IOException {

        String id = identityField.getText() == null
                ? ""
                : identityField.getText().trim();

        String pw = passwordField.getText();

        
        if (id.isEmpty() || pw.isEmpty()) {

            warn("Please enter your username/email and password.");

            return;
        }

        
        String error = AuthManager.loginStudent(id, pw);

        
        if (error != null) {

            warn(error);

            return;
        }

        
        changeSceneStudentHomeMenu(event);
    }

    
    @FXML
    private void goRegister(
            javafx.scene.input.MouseEvent event)
            throws IOException {

        changeSceneStudentRegister(event);
    }

    
    private void warn(String msg) {

        Alert a = new Alert(Alert.AlertType.WARNING);

        a.setTitle("Student Login");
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
                                "/safespace/StudentInterface/"
                                        + "forgotPasswordStudent.fxml"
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