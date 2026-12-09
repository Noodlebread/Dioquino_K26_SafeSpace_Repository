package safespace.UINavigation;

import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.stage.Stage;

import java.io.IOException;

public class HelloApplication extends Application {
    @Override
    public void start(Stage stage) throws IOException {
        FXMLLoader fxmlLoader = new FXMLLoader(HelloApplication.class.getResource("/safespace/StudentInterface/startUpScreen.fxml"));
        Scene scene = new Scene(fxmlLoader.load() , 335, 600);
        stage.setTitle("SafeSpace!");
        stage.setScene(scene);
        stage.show();
    }
}
