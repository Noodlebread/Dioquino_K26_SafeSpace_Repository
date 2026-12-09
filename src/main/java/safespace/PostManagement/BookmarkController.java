
package safespace.PostManagement;

import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.geometry.Insets;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.CheckBox;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.scene.layout.VBox;
import javafx.stage.Modality;
import javafx.stage.Stage;

import safespace.Data.BookmarkManager;
import safespace.Data.Category;
import safespace.Data.CustomDynamicArray;
import safespace.Data.SearchAlgorithm;
import safespace.Data.FeedSortAlgorithm;
import safespace.UINavigation.ButtonNavigation;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public class BookmarkController extends ButtonNavigation {

    @FXML
    private VBox bookmarkContainer;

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
    private javafx.scene.control.ComboBox<String> sortComboBox;

    private boolean updatingCategorySelection = false;

    @FXML
    public void initialize() {

        if (sortComboBox != null) {

            sortComboBox.getItems().setAll(
                    "Recent",
                    "Oldest",
                    "A-Z"
            );

            sortComboBox.setValue("Recent");

            sortComboBox.valueProperty().addListener(
                    (observable, oldValue, newValue) ->
                            refreshBookmarks()
            );
        }

        initializeCategoryCheckboxes();

        if (searchField != null) {

            searchField.textProperty().addListener(
                    (observable, oldValue, newValue) ->
                            refreshBookmarks()
            );
        }

        refreshBookmarks();
    }

    private void initializeCategoryCheckboxes() {

        if (allCheckBox == null
                || guidesCheckBox == null
                || audioCheckBox == null
                || hotlinesCheckBox == null) {
            return;
        }

        updatingCategorySelection = true;

        allCheckBox.setSelected(true);
        guidesCheckBox.setSelected(false);
        audioCheckBox.setSelected(false);
        hotlinesCheckBox.setSelected(false);

        updatingCategorySelection = false;

    }

    @FXML
    private void browseAll() {
        if (updatingCategorySelection) return;
        if (allCheckBox.isSelected() || !anyCategorySelected()) {
            selectAllCategories();
        } else {
            refreshBookmarks();
        }
    }

    @FXML private void browseGuides() { categorySelectionChanged("Guides", guidesCheckBox.isSelected()); }
    @FXML private void browseAudio() { categorySelectionChanged("Audio", audioCheckBox.isSelected()); }
    @FXML private void browseHotlines() { categorySelectionChanged("Hotlines", hotlinesCheckBox.isSelected()); }

    private void selectAllCategories() {
        updatingCategorySelection = true;
        allCheckBox.setSelected(true);
        guidesCheckBox.setSelected(false);
        audioCheckBox.setSelected(false);
        hotlinesCheckBox.setSelected(false);
        updatingCategorySelection = false;
        refreshBookmarks();
    }

    private void categorySelectionChanged(String category, boolean selected) {
        if (updatingCategorySelection) return;
        updatingCategorySelection = true;
        if (selected) {
            allCheckBox.setSelected(false);
            if (!"Guides".equals(category)) guidesCheckBox.setSelected(false);
            if (!"Audio".equals(category)) audioCheckBox.setSelected(false);
            if (!"Hotlines".equals(category)) hotlinesCheckBox.setSelected(false);
        } else if (!anyCategorySelected()) {
            allCheckBox.setSelected(true);
        }
        updatingCategorySelection = false;
        refreshBookmarks();
    }

    private boolean anyCategorySelected() {
        return guidesCheckBox.isSelected() || audioCheckBox.isSelected() || hotlinesCheckBox.isSelected();
    }

    public void refreshBookmarks() {

        if (bookmarkContainer == null) {
            return;
        }

        bookmarkContainer.getChildren().clear();
        bookmarkContainer.setSpacing(12);
        bookmarkContainer.setPadding(new Insets(10, 25, 10, 10));

        String query = searchField == null
                || searchField.getText() == null
                ? ""
                : searchField.getText();

        List<Category> bookmarkedPosts =
                BookmarkManager.getBookmarkedGuides();

        CustomDynamicArray<Category> bookmarkArray =
                new CustomDynamicArray<>();

        for (Category post : bookmarkedPosts) {
            bookmarkArray.add(post);
        }

        List<Category> filteredPosts =
                SearchAlgorithm.search(
                        bookmarkArray,
                        query
                );

        List<Category> matchingPosts = new ArrayList<>();
        for (Category post : filteredPosts) {
            if (post != null && matchesSelectedCategories(post)) matchingPosts.add(post);
        }
        matchingPosts = FeedSortAlgorithm.mergeSort(matchingPosts, getSortMode());

        for (Category post : matchingPosts) {

            bookmarkContainer.getChildren().add(
                    createCard(post)
            );
        }

        if (bookmarkContainer.getChildren().isEmpty()) {

            Label empty = new Label(
                    bookmarkedPosts.isEmpty()
                            ? "You have no bookmarked posts yet."
                            : "No matching bookmarked posts."
            );

            empty.setWrapText(true);

            bookmarkContainer.getChildren().add(empty);
        }
    }

    private boolean matchesSelectedCategories(
            Category post) {

        if (allCheckBox == null
                || allCheckBox.isSelected()) {
            return true;
        }

        String category = normalize(post.getCategory());

        if (guidesCheckBox.isSelected()
                && isGuide(category)) {
            return true;
        }

        if (audioCheckBox.isSelected()
                && category.equals("audio")) {
            return true;
        }

        if (hotlinesCheckBox.isSelected()
                && category.contains("hotline")) {
            return true;
        }

        return false;
    }

    private boolean isGuide(String category) {

        return category.isEmpty()
                || category.equals("guides")
                || (!category.equals("audio")
                && !category.contains("hotline"));
    }

    private String normalize(String value) {

        return value == null
                ? ""
                : value.trim().toLowerCase(Locale.ROOT);
    }

    private FeedSortAlgorithm.SortMode getSortMode() {

        String selected = sortComboBox.getValue();

        if ("A-Z".equals(selected)) {
            return FeedSortAlgorithm.SortMode.AZ;
        }

        if ("Oldest".equals(selected)) {
            return FeedSortAlgorithm.SortMode.OLDEST;
        }

        return FeedSortAlgorithm.SortMode.NEWEST;
    }

    private VBox createCard(Category post) {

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

        Label title = new Label(
                safe(post.getTitle())
        );

        title.setStyle(
                "-fx-font-weight: bold; -fx-font-size: 15px;"
        );

        title.setWrapText(true);

        Label subtitle =
                new Label(safe(post.getSubtitle()));

        subtitle.setStyle(
                "-fx-text-fill: #555555; -fx-font-size: 12px;"
        );

        subtitle.setWrapText(true);

        Button open = new Button(getOpenCategoryButtonText(post));
        open.getStyleClass().add("card-open-button");

        open.setOnAction(event -> openPost(post));

        Button remove = new Button("Remove bookmark");
        remove.getStyleClass().add("card-remove-button");

        remove.setOnAction(event -> {

            BookmarkManager.toggle(post);
            refreshBookmarks();
        });

        card.getChildren().addAll(
                title,
                subtitle,
                open,
                remove
        );

        return card;
    }

    private String getOpenCategoryButtonText(Category post) {

        String category = normalize(post.getCategory());

        if (category.contains("audio")) {
            return "Open Audio";
        }

        if (category.contains("hotline")) {
            return "Open Hotline";
        }

        return "Open Guide";
    }

    private void openPost(Category post) {

        String category = post.getCategory() == null
                ? "Guides"
                : post.getCategory();

        String path;

        if ("Audio".equalsIgnoreCase(category)) {

            path = "/safespace/StudentInterface/"
                    + "studentAudioDisplay.fxml";

        } else if ("Hotlines".equalsIgnoreCase(category)) {

            path = "/safespace/StudentInterface/"
                    + "studentHotlineDisplay.fxml";

        } else {

            path = "/safespace/StudentInterface/"
                    + "studentGuideDisplay.fxml";
        }

        try {

            FXMLLoader loader = new FXMLLoader(
                    getClass().getResource(path)
            );

            Parent root = loader.load();

            if ("Audio".equalsIgnoreCase(category)) {

                AudioViewer controller =
                        loader.getController();

                controller.setAudioData(post);

            } else if ("Hotlines".equalsIgnoreCase(category)) {

                HotlineViewer controller =
                        loader.getController();

                controller.setHotlineData(post);

            } else {

                GuideViewer controller =
                        loader.getController();

                controller.setGuideData(post);
            }

            Stage stage = new Stage();

            stage.initModality(Modality.APPLICATION_MODAL);
            stage.setTitle(safe(post.getTitle()));
            stage.setScene(new Scene(root));
            stage.showAndWait();

            refreshBookmarks();

        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    private String safe(String value) {
        return value == null ? "" : value;
    }
}
