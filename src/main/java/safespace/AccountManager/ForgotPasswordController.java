package safespace.AccountManager;

import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.Node;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;
import javafx.fxml.FXMLLoader;
import javafx.scene.input.MouseEvent;
import javafx.stage.Stage;

import java.io.IOException;

public class ForgotPasswordController {

    @FXML
    private TextField identityField;

    @FXML
    private PasswordField newPasswordField;

    @FXML
    private PasswordField confirmPasswordField;

    @FXML
    private void resetStudentPassword(ActionEvent event) throws IOException {
        resetPassword(event, true);
    }

    @FXML
    private void resetUploaderPassword(ActionEvent event) throws IOException {
        resetPassword(event, false);
    }

    private void resetPassword(
            ActionEvent event,
            boolean student) throws IOException {

        String identity = identityField == null
                || identityField.getText() == null
                ? ""
                : identityField.getText().trim();

        String newPassword = newPasswordField == null
                ? ""
                : newPasswordField.getText();

        String confirmPassword = confirmPasswordField == null
                ? ""
                : confirmPasswordField.getText();

        if (identity.isEmpty()
                || newPassword.isEmpty()
                || confirmPassword.isEmpty()) {

            showAlert(
                    Alert.AlertType.WARNING,
                    "Missing Information",
                    "Please fill in all fields."
            );

            return;
        }

        if (!newPassword.equals(confirmPassword)) {

            showAlert(
                    Alert.AlertType.WARNING,
                    "Password Mismatch",
                    "The new password and confirmation password do not match."
            );

            return;
        }

        String error;

        if (student) {
            error = AuthManager.resetStudentPassword(
                    identity,
                    newPassword
            );
        } else {
            error = AuthManager.resetUploaderPassword(
                    identity,
                    newPassword
            );
        }

        if (error != null) {

            showAlert(
                    Alert.AlertType.ERROR,
                    "Unable to Change Password",
                    error
            );

            return;
        }

        showAlert(
                Alert.AlertType.INFORMATION,
                "Password Changed",
                "Your password has been changed successfully. Please log in again."
        );

        String loginPath = student
                ? "/safespace/StudentInterface/studentLogin.fxml"
                : "/safespace/CreatorInterface/uploaderLogIn.fxml";

        Parent root = FXMLLoader.load(
                getClass().getResource(loginPath)
        );

        Stage stage = (Stage) ((Node) event.getSource())
                .getScene()
                .getWindow();

        stage.setScene(new Scene(root));
        stage.show();
    }

    @FXML
    private void backToStudentLogin(MouseEvent event)
            throws IOException {

        changeScene(
                event,
                "/safespace/StudentInterface/studentLogin.fxml"
        );
    }

    @FXML
    private void backToUploaderLogin(MouseEvent event)
            throws IOException {

        changeScene(
                event,
                "/safespace/CreatorInterface/uploaderLogIn.fxml"
        );
    }

    private void changeScene(
            MouseEvent event,
            String path) throws IOException {

        Parent root = FXMLLoader.load(
                getClass().getResource(path)
        );

        Stage stage = (Stage) ((Node) event.getSource())
                .getScene()
                .getWindow();

        stage.setScene(new Scene(root));
        stage.show();
    }

    private void showAlert(
            Alert.AlertType type,
            String title,
            String message) {

        Alert alert = new Alert(type);

        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);

        alert.showAndWait();
    }
}
