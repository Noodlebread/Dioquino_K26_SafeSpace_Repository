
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

public class HotlinePostController {

    @FXML
    private TextField titleField;

    @FXML
    private TextField phoneField;

    @FXML
    private TextArea bodyArea;

    private Category editingCategory;

    public void setGuideData(Category category) {

        if (category == null) {
            return;
        }

        editingCategory = category;

        titleField.setText(category.getTitle());
        phoneField.setText(category.getSubtitle());
        bodyArea.setText(category.getBody());
    }

    @FXML
    private void handleSave() {

        String title = titleField.getText() == null
                ? "" : titleField.getText().trim();

        String phone = phoneField.getText() == null
                ? "" : phoneField.getText().trim();

        String body = bodyArea.getText() == null
                ? "" : bodyArea.getText().trim();

        if (title.isEmpty()) {

            showError("Please enter the organization name.");

            return;
        }

        if (phone.isEmpty() || !phone.matches(".*\\d.*")) {

            showError("Please enter a valid phone number.");

            return;
        }

        if (editingCategory == null) {

            Category hotline = new Category(
                    UUID.randomUUID().toString(),
                    title,
                    phone,
                    body,
                    "Hotlines",
                    "Published"
            );

            hotline.setUploaderOwner(
                    AuthManager.getActiveId()
            );

            DataManager.addGuide(hotline);

        } else {

            editingCategory.setTitle(title);
            editingCategory.setSubtitle(phone);
            editingCategory.setBody(body);
            editingCategory.setCategory("Hotlines");
            editingCategory.setAudioPath(null);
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
                || !phoneField.getText().trim().isEmpty()
                || !bodyArea.getText().trim().isEmpty();
    }

    private void saveDraft() {

        Category draft = new Category(
                UUID.randomUUID().toString(),
                titleField.getText().trim(),
                phoneField.getText().trim(),
                bodyArea.getText().trim(),
                "Hotlines",
                "Draft"
        );

        draft.setUploaderOwner(
                AuthManager.getActiveId()
        );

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

        alert.setTitle("Hotline Error");
        alert.setHeaderText(null);
        alert.setContentText(message);

        alert.showAndWait();
    }
}
