package safespace.PostManagement;

import java.io.IOException;

import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.control.ComboBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;
import safespace.Data.Category;

public class PostShellController {

    @FXML
    private ComboBox<String> categoryCombo;

    @FXML
    private VBox formContainer;

    private Category editingCategory;
    private String currentCategory;

    @FXML
    private void initialize() {
        VBox.setVgrow(formContainer, Priority.ALWAYS);

        categoryCombo.setItems(
                FXCollections.observableArrayList(
                        "Guides", "Audio", "Hotlines"
                )
        );

        categoryCombo.setValue("Guides");
        loadForm("Guides");
    }

    @FXML
    private void handleCategoryChange() {
        String selectedCategory = categoryCombo.getValue();

        if (selectedCategory != null
                && !selectedCategory.equals(currentCategory)) {
            loadForm(selectedCategory);
        }
    }

    private void loadForm(String category) {
        String fxmlPath;

        switch (category) {
            case "Audio":
                fxmlPath =
                        "/safespace/CreatorInterface/creatorAudioContent.fxml";
                break;

            case "Hotlines":
                fxmlPath =
                        "/safespace/CreatorInterface/creatorHotlineContent.fxml";
                break;

            default:
                fxmlPath =
                        "/safespace/CreatorInterface/creatorPostContent.fxml";
                category = "Guides";
        }

        try {
            FXMLLoader loader = new FXMLLoader(
                    getClass().getResource(fxmlPath)
            );

            Parent form = loader.load();

            if ("Audio".equals(category)) {
                AudioPostController controller =
                        loader.getController();

                if (editingCategory != null
                        && "Audio".equals(
                        editingCategory.getCategory())) {
                    controller.setGuideData(editingCategory);
                }

            } else if ("Hotlines".equals(category)) {
                HotlinePostController controller =
                        loader.getController();

                if (editingCategory != null
                        && "Hotlines".equals(
                        editingCategory.getCategory())) {
                    controller.setGuideData(editingCategory);
                }

            } else {
                GuidePostController controller =
                        loader.getController();

                if (editingCategory != null
                        && "Guides".equals(
                        editingCategory.getCategory())) {
                    controller.setGuideData(editingCategory);
                }
            }

            formContainer.getChildren().setAll(form);
            currentCategory = category;

        } catch (IOException | IllegalStateException ex) {
            ex.printStackTrace();
        }
    }

    public void setGuideData(Category guide) {
        editingCategory = guide;

        if (guide == null) {
            return;
        }

        String category = guide.getCategory();

        if (!"Audio".equals(category)
                && !"Hotlines".equals(category)) {
            category = "Guides";
        }

        categoryCombo.setValue(category);
        loadForm(category);
    }
}