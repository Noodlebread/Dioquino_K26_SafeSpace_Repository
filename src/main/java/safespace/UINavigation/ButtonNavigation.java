package safespace.UINavigation;

import javafx.fxml.FXML;
import javafx.event.ActionEvent;
import javafx.fxml.FXMLLoader;
import javafx.scene.Node;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.input.MouseEvent;
import javafx.stage.Stage;

import java.io.IOException;

public class ButtonNavigation {

    @FXML
    public void changeSceneUserOrUploader(ActionEvent event) throws IOException {
        Parent MenuParent = FXMLLoader.load(getClass().getResource("/safespace/StudentInterface/studentOrUploader.fxml"));
        Scene MenuScene = new Scene(MenuParent);
        Stage window = (Stage) ((Node) event.getSource()).getScene().getWindow();
        window.setScene(MenuScene);
        window.show();
    }

    @FXML
    public void changeSceneUserOrUploaderHyperLink(MouseEvent event) throws IOException {
        Parent MenuParent = FXMLLoader.load(getClass().getResource("/safespace/StudentInterface/studentOrUploader.fxml"));
        Scene MenuScene = new Scene(MenuParent);
        Stage window = (Stage) ((Node) event.getSource()).getScene().getWindow();
        window.setScene(MenuScene);
        window.show();
    }

    @FXML
    public void changeSceneStudentLogin(ActionEvent event) throws IOException {
        Parent MenuParent = FXMLLoader.load(getClass().getResource("/safespace/StudentInterface/studentLogin.fxml"));
        Scene MenuScene = new Scene(MenuParent);
        Stage window = (Stage) ((Node) event.getSource()).getScene().getWindow();
        window.setScene(MenuScene);
        window.show();
    }

    @FXML
    public void changeSceneStudentForgotPassword(ActionEvent event) throws IOException {
        Parent MenuParent = FXMLLoader.load(getClass().getResource("/safespace/StudentInterface/forgotPasswordStudent.fxml"));
        Scene MenuScene = new Scene(MenuParent);
        Stage window = (Stage) ((Node) event.getSource()).getScene().getWindow();
        window.setScene(MenuScene);
        window.show();
    }


    @FXML
    public void changeSceneStudentRegister(MouseEvent event) throws IOException {
        Parent MenuParent = FXMLLoader.load(getClass().getResource("/safespace/StudentInterface/studentRegister.fxml"));
        Scene MenuScene = new Scene(MenuParent);
        Stage window = (Stage) ((Node) event.getSource()).getScene().getWindow();
        window.setScene(MenuScene);
        window.show();
    }

    @FXML
    public void changeSceneStudentLoginHyperLink(MouseEvent event) throws IOException {
        Parent MenuParent = FXMLLoader.load(getClass().getResource("/safespace/StudentInterface/studentLogin.fxml"));
        Scene MenuScene = new Scene(MenuParent);
        Stage window = (Stage) ((Node) event.getSource()).getScene().getWindow();
        window.setScene(MenuScene);
        window.show();
    }

    @FXML
    public void changeSceneUploaderLogin(ActionEvent event) throws IOException {
        Parent MenuParent = FXMLLoader.load(getClass().getResource("/safespace/CreatorInterface/uploaderLogIn.fxml"));
        Scene MenuScene = new Scene(MenuParent);
        Stage window = (Stage) ((Node) event.getSource()).getScene().getWindow();
        window.setScene(MenuScene);
        window.show();
    }

    @FXML
    public void changeSceneUploaderForgotPassword(ActionEvent event) throws IOException {
        Parent MenuParent = FXMLLoader.load(getClass().getResource("/safespace/StudentInterface/forgotPasswordCreator.fxml"));
        Scene MenuScene = new Scene(MenuParent);
        Stage window = (Stage) ((Node) event.getSource()).getScene().getWindow();
        window.setScene(MenuScene);
        window.show();
    }

    @FXML
    public void changeSceneStudentHomeMenu(ActionEvent event) throws IOException {
        long startTime = System.nanoTime();
        Parent MenuParent = FXMLLoader.load(getClass().getResource("/safespace/StudentInterface/studentHomeMenu.fxml"));
        long endTime = System.nanoTime();
        long durationMs = (endTime - startTime) / 1_000_000;
        System.out.println("Load Time: " + durationMs + "ms");
        Scene MenuScene = new Scene(MenuParent);
        Stage window = (Stage) ((Node) event.getSource()).getScene().getWindow();
        window.setScene(MenuScene);
        window.show();
    }

    @FXML
    public void changeSceneStudentHomeMenuMouse(MouseEvent event) throws IOException {
        Parent MenuParent = FXMLLoader.load(getClass().getResource("/safespace/StudentInterface/studentHomeMenu.fxml"));
        Scene MenuScene = new Scene(MenuParent);
        Stage window = (Stage) ((Node) event.getSource()).getScene().getWindow();
        window.setScene(MenuScene);
        window.show();
    }

    @FXML
    public void changeSceneStudentHistoryMenu(MouseEvent event) throws IOException {
        Parent MenuParent = FXMLLoader.load(getClass().getResource("/safespace/StudentInterface/studentHistory.fxml"));
        Scene MenuScene = new Scene(MenuParent);
        Stage window = (Stage) ((Node) event.getSource()).getScene().getWindow();
        window.setScene(MenuScene);
        window.show();
    }

    @FXML
    public void changeSceneStudentBookmarkMenu(MouseEvent event) throws IOException {
        Parent MenuParent = FXMLLoader.load(getClass().getResource("/safespace/StudentInterface/studentBookmark.fxml"));
        Scene MenuScene = new Scene(MenuParent);
        Stage window = (Stage) ((Node) event.getSource()).getScene().getWindow();
        window.setScene(MenuScene);
        window.show();
    }

    @FXML
    public void changeSceneStudentProfileMenu(MouseEvent event) throws IOException {
        Parent MenuParent = FXMLLoader.load(getClass().getResource("/safespace/StudentInterface/studentProfile.fxml"));
        Scene MenuScene = new Scene(MenuParent);
        Stage window = (Stage) ((Node) event.getSource()).getScene().getWindow();
        window.setScene(MenuScene);
        window.show();
    }

    @FXML
    public void changeSceneCreatorLoginHyperLink(MouseEvent event) throws IOException {
        Parent MenuParent = FXMLLoader.load(getClass().getResource("/safespace/CreatorInterface/uploaderLogIn.fxml"));
        Scene MenuScene = new Scene(MenuParent);
        Stage window = (Stage) ((Node) event.getSource()).getScene().getWindow();
        window.setScene(MenuScene);
        window.show();
    }

    @FXML
    public void changeSceneCreatorRegister(MouseEvent event) throws IOException {
        Parent MenuParent = FXMLLoader.load(getClass().getResource("/safespace/CreatorInterface/uploaderRegister.fxml"));
        Scene MenuScene = new Scene(MenuParent);
        Stage window = (Stage) ((Node) event.getSource()).getScene().getWindow();
        window.setScene(MenuScene);
        window.show();
    }

    @FXML
    public void changeSceneCreatorDashboard(ActionEvent event) throws IOException {
        Parent MenuParent = FXMLLoader.load(getClass().getResource("/safespace/CreatorInterface/creatorDashboard.fxml"));
        Scene MenuScene = new Scene(MenuParent);
        Stage window = (Stage) ((Node) event.getSource()).getScene().getWindow();
        window.setScene(MenuScene);
        window.show();
    }
    @FXML
    public void changeSceneCreatorDashboardMouse(MouseEvent event) throws IOException {
        Parent MenuParent = FXMLLoader.load(getClass().getResource("/safespace/CreatorInterface/creatorDashboard.fxml"));
        Scene MenuScene = new Scene(MenuParent);
        Stage window = (Stage) ((Node) event.getSource()).getScene().getWindow();
        window.setScene(MenuScene);
        window.show();
    }
    @FXML
    public void changeSceneCreatorBrowse(MouseEvent event) throws IOException {
        Parent MenuParent = FXMLLoader.load(getClass().getResource("/safespace/CreatorInterface/creatorBrowseMenu.fxml"));
        Scene MenuScene = new Scene(MenuParent);
        Stage window = (Stage) ((Node) event.getSource()).getScene().getWindow();
        window.setScene(MenuScene);
        window.show();
    }
    @FXML
    public void changeSceneCreatorProfile(MouseEvent event) throws IOException {
        Parent MenuParent = FXMLLoader.load(getClass().getResource("/safespace/CreatorInterface/creatorProfile.fxml"));
        Scene MenuScene = new Scene(MenuParent);
        Stage window = (Stage) ((Node) event.getSource()).getScene().getWindow();
        window.setScene(MenuScene);
        window.show();
    }
}