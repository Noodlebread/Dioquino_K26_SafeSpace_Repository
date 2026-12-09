
package safespace.PostManagement;

import java.io.File;
import java.io.IOException;
import java.util.UUID;

import javafx.fxml.FXML;
import javafx.scene.control.Alert;
import javafx.scene.control.Label;
import javafx.scene.control.TextArea;
import javafx.scene.control.TextField;
import javafx.stage.FileChooser;
import javafx.stage.Stage;
import safespace.Data.Category;
import safespace.AccountManager.AuthManager;
import safespace.StorageManager.AudioStorage;
import safespace.StorageManager.DataManager;

public class AudioPostController {

    @FXML
    private TextField titleField;

    @FXML
    private TextArea bodyArea;

    @FXML
    private Label audioFileLabel;

    private File selectedAudioFile;
    private Category editingCategory;

    public void setGuideData(Category category) {

        if (category == null) {
            return;
        }

        editingCategory = category;

        titleField.setText(category.getTitle());
        bodyArea.setText(category.getBody());

        String audioPath = category.getAudioPath();

        if (audioPath != null && !audioPath.isBlank()) {

            audioFileLabel.setText(
                    new File(audioPath).getName()
            );

        } else {

            audioFileLabel.setText("No audio selected");
        }
    }

    @FXML
    private void handleChooseAudio() {

        FileChooser chooser = new FileChooser();

        chooser.setTitle("Choose Audio File");

        chooser.getExtensionFilters().add(
                new FileChooser.ExtensionFilter(
                        "Supported Audio Files",
                        "*.mp3",
                        "*.wav",
                        "*.m4a",
                        "*.aac",
                        "*.aiff"
                )
        );

        File file = chooser.showOpenDialog(
                titleField.getScene().getWindow()
        );

        if (file == null) {
            return;
        }

        if (!AudioStorage.isValidAudio(file)) {

            showError(
                    "Choose a supported audio file smaller than 10 MB."
            );

            return;
        }

        selectedAudioFile = file;

        audioFileLabel.setText(file.getName());
    }

    @FXML
    private void handleSave() {

        String title = titleField.getText().trim();
        String body = bodyArea.getText();

        if (title.isEmpty()) {

            showError("Please enter a title.");

            return;
        }

        boolean hasExistingAudio =
                editingCategory != null
                        && editingCategory.getAudioPath() != null
                        && !editingCategory.getAudioPath().isBlank();

        if (selectedAudioFile == null && !hasExistingAudio) {

            showError("Please choose an audio file.");

            return;
        }

        try {

            String audioPath;

            if (selectedAudioFile != null) {

                audioPath = AudioStorage.saveAudio(
                        selectedAudioFile
                );

            } else {

                audioPath = editingCategory.getAudioPath();
            }

            if (editingCategory == null) {

                Category category = new Category(
                        UUID.randomUUID().toString(),
                        title,
                        "",
                        body,
                        "Audio",
                        "Published",
                        audioPath
                );

                category.setUploaderOwner(
                        AuthManager.getActiveId()
                );

                DataManager.addGuide(category);

            } else {

                editingCategory.setTitle(title);
                editingCategory.setSubtitle("");
                editingCategory.setBody(body);
                editingCategory.setCategory("Audio");
                editingCategory.setAudioPath(audioPath);
                editingCategory.setStatus("Published");

                DataManager.updateGuide(editingCategory);
            }

            closeStage();

        } catch (IOException ex) {

            showError(
                    "Could not save audio: " + ex.getMessage()
            );
        }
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
                || !bodyArea.getText().trim().isEmpty()
                || selectedAudioFile != null;
    }

    private void saveDraft() {

        try {

            String audioPath = null;

            if (selectedAudioFile != null) {

                audioPath = AudioStorage.saveAudio(
                        selectedAudioFile
                );
            }

            Category draft = new Category(
                    UUID.randomUUID().toString(),
                    titleField.getText().trim(),
                    "",
                    bodyArea.getText(),
                    "Audio",
                    "Draft",
                    audioPath
            );

            draft.setUploaderOwner(
                    AuthManager.getActiveId()
            );

            DataManager.addGuide(draft);

        } catch (IOException ex) {

            showError(
                    "Could not save draft audio: "
                            + ex.getMessage()
            );
        }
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

        alert.setTitle("Audio Post Error");
        alert.setHeaderText(null);
        alert.setContentText(message);

        alert.showAndWait();
    }
}
