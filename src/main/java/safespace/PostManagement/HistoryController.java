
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
import safespace.Data.HistoryManager;
import safespace.UINavigation.ButtonNavigation;

import java.io.IOException;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Locale;

public class HistoryController extends ButtonNavigation {

    @FXML
    private VBox historyContainer;

    @FXML
    private TextField searchField;

    @FXML
    private CheckBox allCheckBox;

    @FXML
    private CheckBox guidesCheckBox;

    @FXML
    private CheckBox audioCheckBox;

    @FXML
    private CheckBox hotlinesCheckBox;

    @FXML
    private ComboBox<String> sortComboBox;

    private boolean updatingCategorySelection = false;

    @FXML
    public void initialize() {

        if (allCheckBox != null) {
            allCheckBox.setSelected(true);
        }

        if (guidesCheckBox != null) {
            guidesCheckBox.setSelected(false);
        }

        if (audioCheckBox != null) {
            audioCheckBox.setSelected(false);
        }

        if (hotlinesCheckBox != null) {
            hotlinesCheckBox.setSelected(false);
        }

        if (sortComboBox != null) {
            sortComboBox.getItems().setAll(
                    "Viewed",
                    "Oldest"
            );

            sortComboBox.setValue("Viewed");

            sortComboBox.valueProperty().addListener(
                    (observable, oldValue, newValue) ->
                            populateHistory()
            );
        }

        if (searchField != null) {
            searchField.textProperty().addListener(
                    (observable, oldValue, newValue) ->
                            populateHistory()
            );
        }

        populateHistory();
    }

    @FXML
    public void browseAll() {
        if (updatingCategorySelection) return;
        if (allCheckBox != null && allCheckBox.isSelected()) {
            selectAllCategories();
        } else if (!anyCategorySelected()) {
            selectAllCategories();
        } else {
            populateHistory();
        }
    }

    @FXML public void browseGuides() { categorySelectionChanged("Guides", guidesCheckBox != null && guidesCheckBox.isSelected()); }
    @FXML public void browseAudio() { categorySelectionChanged("Audio", audioCheckBox != null && audioCheckBox.isSelected()); }
    @FXML public void browseHotlines() { categorySelectionChanged("Hotlines", hotlinesCheckBox != null && hotlinesCheckBox.isSelected()); }

    private void selectAllCategories() {
        updatingCategorySelection = true;
        if (allCheckBox != null) allCheckBox.setSelected(true);
        if (guidesCheckBox != null) guidesCheckBox.setSelected(false);
        if (audioCheckBox != null) audioCheckBox.setSelected(false);
        if (hotlinesCheckBox != null) hotlinesCheckBox.setSelected(false);
        updatingCategorySelection = false;
        populateHistory();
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
        populateHistory();
    }

    private boolean anyCategorySelected() {
        return (guidesCheckBox != null && guidesCheckBox.isSelected())
                || (audioCheckBox != null && audioCheckBox.isSelected())
                || (hotlinesCheckBox != null && hotlinesCheckBox.isSelected());
    }

    private void populateHistory() {

        if (historyContainer == null) {
            return;
        }

        historyContainer.getChildren().clear();
        historyContainer.setSpacing(12);
        historyContainer.setPadding(new Insets(10, 25, 10, 10));

        List<Category> viewedPosts =
                HistoryManager.getRecentlyViewed();

        List<Category> orderedPosts =
                new ArrayList<>(viewedPosts);

        if (sortComboBox != null
                && "Oldest".equals(
                sortComboBox.getValue())) {

            Collections.reverse(orderedPosts);
        }

        String query = searchField == null
                || searchField.getText() == null
                ? ""
                : searchField.getText().trim()
                .toLowerCase(Locale.ROOT);

        List<Category> searchResults =
                filterHistoryRecursive(
                        orderedPosts,
                        query,
                        0
                );

        for (Category post : searchResults) {

            if (post == null || !matchesCategory(post)) {
                continue;
            }

            historyContainer.getChildren().add(
                    createHistoryCard(post)
            );
        }

        if (historyContainer.getChildren().isEmpty()) {

            Label emptyLabel = new Label(
                    viewedPosts.isEmpty()
                            ? "Posts you view will appear here."
                            : "No matching viewing history."
            );

            emptyLabel.setWrapText(true);
            emptyLabel.setStyle(
                    "-fx-text-fill: #666666;"
                            + "-fx-font-size: 13px;"
            );

            historyContainer.getChildren().add(emptyLabel);
        }
    }

    private List<Category> filterHistoryRecursive(
            List<Category> posts,
            String query,
            int index) {

        List<Category> results = new ArrayList<>();

        if (posts == null || index >= posts.size()) {
            return results;
        }

        Category currentPost = posts.get(index);

        if (currentPost != null
                && matchesSearch(currentPost, query)) {

            results.add(currentPost);
        }

        results.addAll(
                filterHistoryRecursive(
                        posts,
                        query,
                        index + 1
                )
        );

        return results;
    }

    private boolean matchesSearch(
            Category post,
            String query) {

        if (query == null || query.isEmpty()) {
            return true;
        }

        return contains(post.getTitle(), query)
                || contains(post.getSubtitle(), query)
                || contains(post.getBody(), query)
                || contains(post.getCategory(), query);
    }

    private boolean contains(
            String text,
            String query) {

        return text != null
                && text.toLowerCase(Locale.ROOT)
                .contains(query);
    }

    private boolean matchesCategory(Category post) {

        String category = normalize(post.getCategory());

        boolean allSelected =
                allCheckBox == null
                        || allCheckBox.isSelected();

        if (allSelected) {
            return true;
        }

        boolean guidesSelected =
                guidesCheckBox != null
                        && guidesCheckBox.isSelected();

        boolean audioSelected =
                audioCheckBox != null
                        && audioCheckBox.isSelected();

        boolean hotlinesSelected =
                hotlinesCheckBox != null
                        && hotlinesCheckBox.isSelected();

        boolean isAudio = category.equals("audio");

        boolean isHotline = category.contains("hotline");

        boolean isGuide = !isAudio && !isHotline;

        return (guidesSelected && isGuide)
                || (audioSelected && isAudio)
                || (hotlinesSelected && isHotline);
    }

    private String normalize(String value) {

        return value == null
                ? ""
                : value.trim().toLowerCase(Locale.ROOT);
    }

    private VBox createHistoryCard(Category post) {

        VBox card = new VBox(8);

        card.getStylesheets().add(
                getClass().getResource("/stylesheets/cardOpenButton.css").toExternalForm()
        );

        card.setStyle(
                "-fx-border-color: #cccccc;"
                        + "-fx-border-radius: 6;"
                        + "-fx-padding: 12;"
                        + "-fx-background-color: #ffffff;"
        );

        card.setPrefWidth(255);
        card.setMinWidth(50);

        Label title = new Label(
                post.getTitle() == null
                        ? "Untitled post"
                        : post.getTitle()
        );

        title.setWrapText(true);
        title.setStyle(
                "-fx-font-weight: bold;"
                        + "-fx-font-size: 15px;"
        );

        Label subtitle = new Label(
                post.getSubtitle() == null
                        ? ""
                        : post.getSubtitle()
        );

        subtitle.setWrapText(true);
        subtitle.setStyle(
                "-fx-text-fill: #555555;"
                        + "-fx-font-size: 12px;"
        );

        Button openButton = new Button();
        openButton.getStyleClass().add("card-open-button");

        String category = normalize(post.getCategory());

        if (category.equals("audio")) {
            openButton.setText("Listen to Audio");

        } else if (category.contains("hotline")) {
            openButton.setText("View Hotline");

        } else {
            openButton.setText("Open Guide");
        }

        openButton.setOnAction(
                event -> openPost(post)
        );

        card.getChildren().addAll(
                title,
                subtitle,
                openButton
        );

        return card;
    }

    private void openPost(Category post) {

        String category = normalize(post.getCategory());

        String fxmlPath;
        ViewerType viewerType;

        if (category.equals("audio")) {

            fxmlPath =
                    "/safespace/StudentInterface/"
                            + "studentAudioDisplay.fxml";

            viewerType = ViewerType.AUDIO;

        } else if (category.contains("hotline")) {

            fxmlPath =
                    "/safespace/StudentInterface/"
                            + "studentHotlineDisplay.fxml";

            viewerType = ViewerType.HOTLINE;

        } else {

            fxmlPath =
                    "/safespace/StudentInterface/"
                            + "studentGuideDisplay.fxml";

            viewerType = ViewerType.GUIDE;
        }

        try {

            FXMLLoader loader = new FXMLLoader(
                    getClass().getResource(fxmlPath)
            );

            Parent root = loader.load();

            HistoryManager.recordViewed(post);

            switch (viewerType) {

                case AUDIO:

                    AudioViewer audioViewer =
                            loader.getController();

                    audioViewer.setAudioData(post);
                    break;

                case HOTLINE:

                    HotlineViewer hotlineViewer =
                            loader.getController();

                    hotlineViewer.setHotlineData(post);
                    break;

                case GUIDE:
                default:

                    GuideViewer guideViewer =
                            loader.getController();

                    guideViewer.setGuideData(post);
                    break;
            }

            Stage stage = new Stage();

            stage.initModality(
                    Modality.APPLICATION_MODAL
            );

            stage.setTitle(
                    post.getTitle() == null
                            ? "Post"
                            : post.getTitle()
            );

            stage.setScene(new Scene(root));

            stage.showAndWait();

            populateHistory();

        } catch (IOException | ClassCastException e) {

            System.err.println(
                    "Could not open history item: "
                            + e.getMessage()
            );

            e.printStackTrace();
        }
    }

    private enum ViewerType {
        GUIDE,
        AUDIO,
        HOTLINE
    }
}
