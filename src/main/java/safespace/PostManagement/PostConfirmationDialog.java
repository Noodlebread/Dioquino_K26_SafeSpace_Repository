
package safespace.PostManagement;

import javafx.scene.control.Alert;
import javafx.scene.control.ButtonType;
import javafx.scene.control.Label;

public class PostConfirmationDialog {

    public static boolean confirmSaveDraft() {

        return showConfirmation(
                "Save as Draft",
                "Would you like to save this post as a draft?",
                "Your post will not appear in the feed until you submit it."
        );
    }

    public static boolean confirmCancelEditing() {

        return showConfirmation(
                "Cancel Editing",
                "Are you sure you want to cancel editing?",
                "Your unsaved changes will be discarded."
        );
    }

    private static boolean showConfirmation(
            String title,
            String header,
            String content) {

        Alert alert = new Alert(Alert.AlertType.CONFIRMATION);

        alert.setTitle(title);
        alert.setHeaderText(header);
        alert.setContentText(content);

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

        return alert.showAndWait()
                .orElse(ButtonType.NO) == ButtonType.YES;
    }
}
