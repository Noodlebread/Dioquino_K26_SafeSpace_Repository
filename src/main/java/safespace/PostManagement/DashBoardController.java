
package safespace.PostManagement;

import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.text.Text;
import javafx.scene.layout.HBox;
import javafx.stage.Modality;
import javafx.stage.Stage;
import safespace.Data.Category;
import safespace.AccountManager.AuthManager;
import safespace.Data.CustomDynamicArray;
import safespace.StorageManager.DataManager;
import safespace.UINavigation.ButtonNavigation;

import java.io.IOException;


public class DashBoardController extends ButtonNavigation {

    
    @FXML private TableView<Category> guideTable;
    @FXML private TableColumn<Category, String> titleColumn;
    @FXML private TableColumn<Category, String> categoryColumn;
    @FXML private TableColumn<Category, String> statusColumn;
    @FXML private TableColumn<Category, Void> actionsColumn;
    @FXML private TextField searchField;
    @FXML private CheckBox allCheckBox;
    @FXML private CheckBox guidesCheckBox;
    @FXML private CheckBox audioCheckBox;
    @FXML private CheckBox hotlinesCheckBox;

    private final ObservableList<Category> tableObservableList = FXCollections.observableArrayList();
    private boolean updatingCategorySelection = false;


    
    
    
    @FXML
    public void initialize() {
        DataManager.loadCategories();

        titleColumn.setCellValueFactory(new PropertyValueFactory<>("title"));
        categoryColumn.setCellValueFactory(new PropertyValueFactory<>("category"));
        statusColumn.setCellValueFactory(new PropertyValueFactory<>("status"));

        setupActionsColumn();

        
        guideTable.setColumnResizePolicy(TableView.UNCONSTRAINED_RESIZE_POLICY);

        if (searchField != null) {
            searchField.textProperty().addListener(
                    (observable, oldValue, newValue) -> refreshTableData()
            );
        }

        initializeCategoryCheckboxes();
        refreshTableData();
    }

    
    public void refreshTableData() {
        tableObservableList.clear();

        CustomDynamicArray<Category> customArray = DataManager.getCategoryArray();
        String query = searchField == null || searchField.getText() == null
                ? ""
                : searchField.getText().trim();

        
        java.util.List<Category> searchResults =
                safespace.Data.SearchAlgorithm.search(customArray, query);

        
        if (!query.isEmpty()) {
            String normalizedQuery = query.toLowerCase();
            for (Category post : customArray) {
                if (post != null
                        && post.getStatus() != null
                        && post.getStatus().toLowerCase().contains(normalizedQuery)
                        && !searchResults.contains(post)) {
                    searchResults.add(post);
                }
            }
        }

        for (Category post : searchResults) {
            if (post != null
                    && java.util.Objects.equals(post.getUploaderOwner(), AuthManager.getActiveId())
                    && matchesSelectedCategory(post)) {
                tableObservableList.add(post);
            }
        }

        guideTable.setItems(tableObservableList);
        adjustColumnWidthsToContent();
        guideTable.refresh();
    }

    
    private void initializeCategoryCheckboxes() {
        updatingCategorySelection = true;
        if (allCheckBox != null) allCheckBox.setSelected(true);
        if (guidesCheckBox != null) guidesCheckBox.setSelected(false);
        if (audioCheckBox != null) audioCheckBox.setSelected(false);
        if (hotlinesCheckBox != null) hotlinesCheckBox.setSelected(false);
        updatingCategorySelection = false;
    }

    @FXML
    private void browseAll() {
        selectCategory(allCheckBox);
    }

    @FXML
    private void browseGuides() {
        selectCategory(guidesCheckBox);
    }

    @FXML
    private void browseAudio() {
        selectCategory(audioCheckBox);
    }

    @FXML
    private void browseHotlines() {
        selectCategory(hotlinesCheckBox);
    }

    private void selectCategory(CheckBox selectedBox) {
        if (updatingCategorySelection) return;
        updatingCategorySelection = true;

        
        if (selectedBox == null || !selectedBox.isSelected()) {
            if (allCheckBox != null) allCheckBox.setSelected(true);
            if (guidesCheckBox != null) guidesCheckBox.setSelected(false);
            if (audioCheckBox != null) audioCheckBox.setSelected(false);
            if (hotlinesCheckBox != null) hotlinesCheckBox.setSelected(false);
        } else {
            if (allCheckBox != null) allCheckBox.setSelected(selectedBox == allCheckBox);
            if (guidesCheckBox != null) guidesCheckBox.setSelected(selectedBox == guidesCheckBox);
            if (audioCheckBox != null) audioCheckBox.setSelected(selectedBox == audioCheckBox);
            if (hotlinesCheckBox != null) hotlinesCheckBox.setSelected(selectedBox == hotlinesCheckBox);
        }

        updatingCategorySelection = false;
        refreshTableData();
    }

    private boolean matchesSelectedCategory(Category post) {
        if (allCheckBox == null || allCheckBox.isSelected()) return true;
        String category = post.getCategory() == null ? "" : post.getCategory().trim().toLowerCase();
        if (guidesCheckBox != null && guidesCheckBox.isSelected()) {
            return category.equals("guide") || category.equals("guides");
        }
        if (audioCheckBox != null && audioCheckBox.isSelected()) {
            return category.equals("audio");
        }
        if (hotlinesCheckBox != null && hotlinesCheckBox.isSelected()) {
            return category.equals("hotline") || category.equals("hotlines");
        }
        return true;
    }

    
    
    private void adjustColumnWidthsToContent() {
        setColumnWidth(titleColumn, "Title", tableObservableList.stream()
                .map(Category::getTitle).filter(java.util.Objects::nonNull).toList());
        setColumnWidth(categoryColumn, "Category", tableObservableList.stream()
                .map(Category::getCategory).filter(java.util.Objects::nonNull).toList());
        setColumnWidth(statusColumn, "Status", tableObservableList.stream()
                .map(Category::getStatus).filter(java.util.Objects::nonNull).toList());
        actionsColumn.setPrefWidth(85);
        actionsColumn.setMinWidth(85);
    }

    private void setColumnWidth(TableColumn<Category, ?> column, String heading, java.util.List<String> values) {
        Text measure = new Text(heading);
        double width = measure.getLayoutBounds().getWidth() + 32;
        for (String value : values) {
            measure.setText(value);
            width = Math.max(width, measure.getLayoutBounds().getWidth() + 32);
        }
        column.setMinWidth(width);
        column.setPrefWidth(width);
    }

    
    @FXML
    private void handleCreatePost() {
        openCategoryEditorModal(null);
    }


    
    private void setupActionsColumn() {
        actionsColumn.setCellFactory(param -> new TableCell<>() {

            private final Button editBtn = new Button("🔧");
            private final Button deleteBtn = new Button("🗑");
            private final HBox container = new HBox(5, editBtn, deleteBtn);



            {
                editBtn.setTooltip(new Tooltip("Edit Post"));
                deleteBtn.setTooltip(new Tooltip("Delete Post"));

                editBtn.getStyleClass().add("edit-button");
                deleteBtn.getStyleClass().add("delete-button");

                editBtn.setOnAction(e -> {
                    int index = getIndex();
                    Category category = getTableView().getItems().get(index);

                    if (java.util.Objects.equals(
                            category.getUploaderOwner(),
                            AuthManager.getActiveId()
                    )) {
                        openCategoryEditorModal(category);
                    }
                });

                deleteBtn.setOnAction(e -> {
                    int index = getIndex();
                    Category selected = getTableView().getItems().get(index);

                    if (java.util.Objects.equals(
                            selected.getUploaderOwner(),
                            AuthManager.getActiveId()
                    )) {
                        confirmDeletePost(selected);
                    }
                });
            }

            @Override
            protected void updateItem(Void item, boolean empty) {
                super.updateItem(item, empty);
                setGraphic(empty ? null : container);
            }
        });
    }

    
    private void confirmDeletePost(Category selected) {

        Alert alert = new Alert(Alert.AlertType.CONFIRMATION);

        alert.setTitle("Delete Post Confirmation");
        alert.setHeaderText("Are you sure you want to delete this post?");
        alert.setContentText(
                "This action will permanently delete \"" +
                        selected.getTitle() + "\"."
        );

        Label customIcon = new Label("!");

        customIcon.setStyle(
                "-fx-background-color: #C62828;" +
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

        alert.showAndWait().ifPresent(response -> {

            if (response == ButtonType.YES) {

                DataManager.deleteOwnedGuide(selected);

                refreshTableData();
            }
        });
    }


    
    
    public void openCategoryEditorModal(Category existingCategory) {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/safespace/CreatorInterface/creatorPostShell.fxml"));
            Parent root = loader.load();

            PostShellController controller = loader.getController();
            if (existingCategory != null) {
                controller.setGuideData(existingCategory);
            }

            Stage stage = new Stage();
            stage.initModality(Modality.APPLICATION_MODAL);
            stage.setTitle(existingCategory == null ? "Create Guide" : "Edit Guide");
            stage.setScene(new Scene(root));
            stage.showAndWait();

            refreshTableData();
        } catch (IOException e) {
            e.printStackTrace();
        }

    }

    
    public TableView<Category> getCategoryTable() {
        return guideTable;
    }
}
