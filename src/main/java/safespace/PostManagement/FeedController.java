
package safespace.PostManagement;

import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.geometry.Insets;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.CheckBox;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.scene.layout.VBox;
import javafx.stage.Modality;
import javafx.stage.Stage;
import safespace.Data.Category;
import safespace.Data.CustomDynamicArray;
import safespace.Data.SearchAlgorithm;
import safespace.Data.FeedSortAlgorithm;
import safespace.StorageManager.DataManager;
import safespace.UINavigation.ButtonNavigation;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

public class FeedController extends ButtonNavigation {

    @FXML
    private VBox postsContainer;

    @FXML
    private VBox creatorBrowseRoot;

    private boolean updatingCategorySelection = false;

    @FXML
    private TextField searchField;

    @FXML
    private ComboBox<String> sortComboBox;

    @FXML
    private CheckBox allCheckBox;

    @FXML
    private CheckBox guidesCheckBox;

    @FXML
    private CheckBox audioCheckBox;

    @FXML
    private CheckBox hotlinesCheckBox;

    private VBox getPostsContainer() {
        if (postsContainer != null) {
            return postsContainer;
        }

        return creatorBrowseRoot;
    }

    private boolean isStudentBrowseMenu() {
        return postsContainer != null;
    }

    @FXML
    public void initialize() {
        DataManager.loadCategories();

        if (searchField != null) {
            searchField.textProperty().addListener(
                    (observable, oldValue, newValue) ->
                            populateUserFeed()
            );
        }

        if (sortComboBox != null) {
            sortComboBox.getItems().setAll(
                    "Newest",
                    "Oldest",
                    "A - Z"
            );

            sortComboBox.setValue("Newest");

            sortComboBox.valueProperty().addListener(
                    (observable, oldValue, newValue) ->
                            populateUserFeed()
            );
        }

        connectCategoryCheckboxes();
        populateUserFeed();
    }

    @FXML
    private void browseAll() {
        populateUserFeed();
    }

    @FXML
    private void browseGuides() {
        populateUserFeed();
    }

    @FXML
    private void browseAudio() {
        populateUserFeed();
    }

    @FXML
    private void browseHotlines() {
        populateUserFeed();
    }

    public void refreshFeed() {
        DataManager.loadCategories();
        populateUserFeed();
    }

    private void connectCategoryCheckboxes() {
        if (allCheckBox != null) {
            allCheckBox.setSelected(true);

            allCheckBox.selectedProperty().addListener(
                    (observable, oldValue, selected) -> {
                        if (updatingCategorySelection) {
                            return;
                        }

                        if (selected) {
                            selectAllCategories();

                        } else if (!anyCategorySelected()) {
                            updatingCategorySelection = true;

                            allCheckBox.setSelected(true);

                            updatingCategorySelection = false;
                        }
                    }
            );
        }

        if (guidesCheckBox != null) {
            guidesCheckBox.selectedProperty().addListener(
                    (observable, oldValue, selected) ->
                            categorySelectionChanged(
                                    "Guides",
                                    selected
                            )
            );
        }

        if (audioCheckBox != null) {
            audioCheckBox.selectedProperty().addListener(
                    (observable, oldValue, selected) ->
                            categorySelectionChanged(
                                    "Audio",
                                    selected
                            )
            );
        }

        if (hotlinesCheckBox != null) {
            hotlinesCheckBox.selectedProperty().addListener(
                    (observable, oldValue, selected) ->
                            categorySelectionChanged(
                                    "Hotlines",
                                    selected
                            )
            );
        }
    }

    private void selectAllCategories() {
        updatingCategorySelection = true;
        if (guidesCheckBox != null) guidesCheckBox.setSelected(false);
        if (audioCheckBox != null) audioCheckBox.setSelected(false);
        if (hotlinesCheckBox != null) hotlinesCheckBox.setSelected(false);
        if (allCheckBox != null) allCheckBox.setSelected(true);
        updatingCategorySelection = false;
        populateUserFeed();
    }

    private void categorySelectionChanged(String category, boolean selected) {
        if (updatingCategorySelection) return;

        updatingCategorySelection = true;
        if (selected) {
            if (allCheckBox != null) allCheckBox.setSelected(false);
            if (!"Guides".equals(category) && guidesCheckBox != null) guidesCheckBox.setSelected(false);
            if (!"Audio".equals(category) && audioCheckBox != null) audioCheckBox.setSelected(false);
            if (!"Hotlines".equals(category) && hotlinesCheckBox != null) hotlinesCheckBox.setSelected(false);
        } else if (!anyCategorySelected()) {
            if (allCheckBox != null) allCheckBox.setSelected(true);
        }
        updatingCategorySelection = false;
        populateUserFeed();
    }

    private boolean anyCategorySelected() {
        return (guidesCheckBox != null && guidesCheckBox.isSelected())
                || (audioCheckBox != null && audioCheckBox.isSelected())
                || (hotlinesCheckBox != null && hotlinesCheckBox.isSelected());
    }

    private void populateUserFeed() {
        VBox container = getPostsContainer();

        if (container == null) {
            System.err.println(
                    "FeedController: No posts container was injected."
            );

            return;
        }

        container.getChildren().clear();
        container.setSpacing(12);
        container.setPadding(new Insets(10, 25, 10, 10));

        CustomDynamicArray<Category> posts =
                DataManager.getCategoryArray();

        String query = searchField == null
                ? ""
                : searchField.getText();

        List<Category> searchResults =
                SearchAlgorithm.search(
                        posts,
                        query
                );

        
        searchResults.removeIf(
                post -> !"Published".equalsIgnoreCase(
                        post.getStatus()
                )
        );

        FeedSortAlgorithm.SortMode sortMode =
                getSortMode();

        List<Category> displayPosts = new ArrayList<>();
        for (Category post : searchResults) {
            if (matchesSelectedCategory(post)) {
                displayPosts.add(post);
            }
        }
        displayPosts = FeedSortAlgorithm.mergeSort(displayPosts, sortMode);

        for (Category post : displayPosts) {
            container.getChildren().add(
                    createPostCard(post)
            );
        }

        if (container.getChildren().isEmpty()) {
            Label emptyLabel = new Label(
                    "No matching resources available."
            );

            emptyLabel.setWrapText(true);

            container.getChildren().add(emptyLabel);
        }
    }

    private FeedSortAlgorithm.SortMode getSortMode() {
        String selected = sortComboBox == null
                ? "A - Z"
                : sortComboBox.getValue();

        if ("Newest".equals(selected)) {
            return FeedSortAlgorithm.SortMode.NEWEST;
        }

        if ("Oldest".equals(selected)) {
            return FeedSortAlgorithm.SortMode.OLDEST;
        }

        return FeedSortAlgorithm.SortMode.AZ;
    }

    private boolean matchesSelectedCategory(Category post) {
        if (post == null || allCheckBox == null || allCheckBox.isSelected()) return true;
        if (guidesCheckBox != null && guidesCheckBox.isSelected()) return matchesCategory(post, "Guides");
        if (audioCheckBox != null && audioCheckBox.isSelected()) return matchesCategory(post, "Audio");
        if (hotlinesCheckBox != null && hotlinesCheckBox.isSelected()) return matchesCategory(post, "Hotlines");
        return true;
    }

    private boolean matchesCategory(
            Category post,
            String category) {

        if (post == null) {
            return false;
        }

        String postCategory =
                post.getCategory();

        if ("Guides".equals(category)) {
            return postCategory == null
                    || (!"Audio".equalsIgnoreCase(postCategory)
                    && !"Hotlines".equalsIgnoreCase(postCategory));
        }

        return category.equalsIgnoreCase(postCategory);
    }

    private VBox createPostCard(Category post) {
        VBox card = new VBox(8);

        card.getStylesheets().add(
                getClass().getResource("/stylesheets/cardOpenButton.css").toExternalForm()
        );

        card.setStyle(
                "-fx-border-color: #cccccc;"
                        + "-fx-border-radius: 6;"
                        + "-fx-padding: 12;"
                        + "-fx-background-color: white;"
        );

        card.setPrefWidth(265);
        card.setMinWidth(50);

        Label titleLabel = new Label(
                safe(post.getTitle())
        );

        titleLabel.setWrapText(true);

        titleLabel.setStyle(
                "-fx-font-weight: bold;"
                        + "-fx-font-size: 15px;"
        );

        Label subtitleLabel = new Label(
                safe(post.getSubtitle())
        );

        subtitleLabel.setWrapText(true);

        subtitleLabel.setStyle(
                "-fx-text-fill: #555555;"
                        + "-fx-font-size: 12px;"
        );

        Button openButton = new Button();
        openButton.getStyleClass().add("card-open-button");

        if ("Audio".equalsIgnoreCase(post.getCategory())) {
            openButton.setText("Listen to Audio");

            openButton.setOnAction(
                    event -> openAudioViewer(post)
            );

        } else if ("Hotlines".equalsIgnoreCase(post.getCategory())) {
            openButton.setText("View Hotline");

            openButton.setOnAction(
                    event -> openHotlineViewer(post)
            );

        } else {
            openButton.setText("Open Guide");

            openButton.setOnAction(
                    event -> openGuideViewer(post)
            );
        }

        card.getChildren().addAll(
                titleLabel,
                subtitleLabel,
                openButton
        );

        return card;
    }

    private void openGuideViewer(Category post) {
        openViewer(
                post,
                "/safespace/StudentInterface/"
                        + "studentGuideDisplay.fxml"
        );
    }

    private void openViewer(
            Category post,
            String fxmlPath) {

        try {
            FXMLLoader loader =
                    new FXMLLoader(
                            getClass().getResource(fxmlPath)
                    );

            Parent root = loader.load();

            GuideViewer controller =
                    loader.getController();

            controller.setGuideData(
                    post,
                    isStudentBrowseMenu()
            );

            Stage stage = new Stage();

            stage.initModality(
                    Modality.APPLICATION_MODAL
            );

            stage.setTitle(
                    safe(post.getTitle())
            );

            stage.setScene(new Scene(root));
            stage.showAndWait();

        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    private void openAudioViewer(Category post) {
        try {
            FXMLLoader loader =
                    new FXMLLoader(
                            getClass().getResource(
                                    "/safespace/StudentInterface/"
                                            + "studentAudioDisplay.fxml"
                            )
                    );

            Parent root = loader.load();

            AudioViewer controller =
                    loader.getController();

            controller.setAudioData(
                    post,
                    isStudentBrowseMenu()
            );

            Stage stage = new Stage();

            stage.initModality(
                    Modality.APPLICATION_MODAL
            );

            stage.setTitle(
                    safe(post.getTitle())
            );

            stage.setScene(new Scene(root));
            stage.showAndWait();

        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    private void openHotlineViewer(Category post) {
        try {
            FXMLLoader loader =
                    new FXMLLoader(
                            getClass().getResource(
                                    "/safespace/StudentInterface/"
                                            + "studentHotlineDisplay.fxml"
                            )
                    );

            Parent root = loader.load();

            HotlineViewer controller =
                    loader.getController();

            controller.setHotlineData(
                    post,
                    isStudentBrowseMenu()
            );

            Stage stage = new Stage();

            stage.initModality(
                    Modality.APPLICATION_MODAL
            );

            stage.setTitle(
                    safe(post.getTitle())
            );

            stage.setScene(new Scene(root));
            stage.showAndWait();

        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    private String safe(String value) {
        return value == null
                ? ""
                : value;
    }
}
