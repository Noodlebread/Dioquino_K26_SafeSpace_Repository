package safespace.PostManagement;

import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import safespace.Data.BookmarkManager;
import safespace.Data.Category;
import safespace.Data.HistoryManager;
import safespace.AccountManager.AuthManager;
import javafx.stage.Stage;

public class GuideViewer {

    @FXML
    private Label titleLabel;

    @FXML
    private Label subTitleLabel;

    @FXML
    private Label bodyLabel;

    @FXML
    private Button bookmarkButton;

    private Category currentCategory;

    @FXML
    private Label uploadedByLabel;

    



    public void setGuideData(Category category) {
        setGuideData(category, true);
    }

    





    public void setGuideData(Category category, boolean allowBookmark) {
        if (category == null) {
            return;
        }

        currentCategory = category;

        if (uploadedByLabel != null) {
            uploadedByLabel.setText(
                    "Uploaded by: "
                            + AuthManager.getUploaderName(category.getUploaderOwner())
            );
        }

        
        if (allowBookmark) {
            HistoryManager.recordViewed(category);
        }

        
        if (bookmarkButton != null) {
            bookmarkButton.setVisible(allowBookmark);
            bookmarkButton.setManaged(allowBookmark);
        }

        
        if (titleLabel != null) {
            titleLabel.setText(safe(category.getTitle()));
        }

        if (subTitleLabel != null) {
            subTitleLabel.setText(safe(category.getSubtitle()));
        }

        if (bodyLabel != null) {
            bodyLabel.setText(safe(category.getBody()));
            bodyLabel.setWrapText(true);
        }

        updateBookmarkButton();
    }

    


    private void updateBookmarkButton() {
        if (bookmarkButton == null || currentCategory == null) {
            return;
        }

        boolean bookmarked =
                BookmarkManager.isBookmarked(currentCategory.getId());

        bookmarkButton.setText(bookmarked ? "★" : "☆");

        bookmarkButton.setOnAction(event -> {
            BookmarkManager.toggle(currentCategory);
            updateBookmarkButton();
        });
    }

    private String safe(String value) {
        return value == null ? "" : value;
    }

    @FXML
    public void handleClose() {
        if (titleLabel != null && titleLabel.getScene() != null) {
            Stage stage = (Stage) titleLabel.getScene().getWindow();
            stage.close();
        }
    }
}