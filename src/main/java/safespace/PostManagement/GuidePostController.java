
package safespace.PostManagement;

import java.util.UUID;

import javafx.fxml.FXML;
import javafx.scene.control.Alert;
import javafx.scene.control.TextArea;
import javafx.scene.control.TextField;
import javafx.stage.Stage;
import safespace.Data.Category;
import safespace.AccountManager.AuthManager;
import safespace.StorageManager.DataManager;

public class GuidePostController {

    @FXML
    private TextField titleField;

    @FXML
    private TextField subtitleField;

    @FXML
    private TextArea bodyArea;

    private Category editingCategory;

    public void setGuideData(Category category) {
        if (category == null) {
            return;
        }

        editingCategory = category;

        titleField.setText(category.getTitle());
        subtitleField.setText(category.getSubtitle());
        bodyArea.setText(category.getBody());
    }

    @FXML
    private void handleSave() {
        String title = titleField.getText().trim();
        String subtitle = subtitleField.getText().trim();
        String body = bodyArea.getText();

        if (title.isEmpty()) {
            showError("Please enter a title.");
            return;
        }

        if (editingCategory == null) {

            Category category = new Category(
                    UUID.randomUUID().toString(),
                    title,
                    subtitle,
                    body,
                    "Guides",
                    "Published"
            );

            category.setUploaderOwner(AuthManager.getActiveId());

            DataManager.addGuide(category);

        } else {

            editingCategory.setTitle(title);
            editingCategory.setSubtitle(subtitle);
            editingCategory.setBody(body);
            editingCategory.setCategory("Guides");
            editingCategory.setStatus("Published");

            DataManager.updateGuide(editingCategory);
        }

        closeStage();
    }

    @FXML
    private void handleCancel() {

        if (editingCategory != null) {

            if (PostConfirmationDialog.confirmCancelEditing()) {
                closeStage();
            }

            return;
        }

        if (hasContent()) {

            if (PostConfirmationDialog.confirmSaveDraft()) {
                saveDraft();
            }
        }

        closeStage();
    }

    private boolean hasContent() {

        return !titleField.getText().trim().isEmpty()
                || !subtitleField.getText().trim().isEmpty()
                || !bodyArea.getText().trim().isEmpty();
    }

    private void saveDraft() {

        Category draft = new Category(
                UUID.randomUUID().toString(),
                titleField.getText().trim(),
                subtitleField.getText().trim(),
                bodyArea.getText(),
                "Guides",
                "Draft"
        );

        draft.setUploaderOwner(AuthManager.getActiveId());

        DataManager.addGuide(draft);
    }

    private void closeStage() {

        if (titleField.getScene() != null) {

            Stage stage =
                    (Stage) titleField.getScene().getWindow();

            stage.close();
        }
    }

    private void showError(String message) {

        Alert alert = new Alert(Alert.AlertType.ERROR);

        alert.setTitle("Guide Error");
        alert.setHeaderText(null);
        alert.setContentText(message);

        alert.showAndWait();
    }
}
