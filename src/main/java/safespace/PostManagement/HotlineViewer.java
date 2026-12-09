package safespace.PostManagement;

import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.input.Clipboard;
import javafx.scene.input.ClipboardContent;
import safespace.Data.BookmarkManager;
import safespace.Data.Category;
import safespace.Data.HistoryManager;
import safespace.AccountManager.AuthManager;
import javafx.stage.Stage;

public class HotlineViewer {

    @FXML
    private Label titleLabel;

    @FXML
    private Label subTitleLabel;

    @FXML
    private Label bodyLabel;

    @FXML
    private Button hotlineCallButton;

    @FXML
    private Button bookmarkButton;

    @FXML
    private Label uploadedByLabel;

    private Category currentHotline;

    public void setHotlineData(Category post) {
        setHotlineData(post, true);
    }

    public void setHotlineData(Category hotline, boolean allowBookmark) {
        if (hotline == null) {
            return;
        }

        currentHotline = hotline;

        if (uploadedByLabel != null) {
            uploadedByLabel.setText(
                    "Uploaded by: "
                            + AuthManager.getUploaderName(hotline.getUploaderOwner())
            );
        }

        if (allowBookmark) {
            HistoryManager.recordViewed(hotline);
        }

        if (bookmarkButton != null) {
            bookmarkButton.setVisible(allowBookmark);
            bookmarkButton.setManaged(allowBookmark);
        }

        if (titleLabel != null) {
            titleLabel.setText(safe(hotline.getTitle()));
        }

        if (subTitleLabel != null) {
            subTitleLabel.setText(safe(hotline.getSubtitle()));
        }

        if (bodyLabel != null) {
            bodyLabel.setText(safe(hotline.getBody()));
            bodyLabel.setWrapText(true);
        }

        setupPhoneButton();
        updateBookmarkButton();
    }

    private void setupPhoneButton() {
        if (hotlineCallButton == null || currentHotline == null) {
            return;
        }

        hotlineCallButton.setText("Copy phone number");

        hotlineCallButton.setOnAction(event -> {
            String phone = safe(currentHotline.getSubtitle());

            ClipboardContent content = new ClipboardContent();
            content.putString(phone);

            Clipboard.getSystemClipboard().setContent(content);
            hotlineCallButton.setText("Number copied");
        });
    }

    private void updateBookmarkButton() {
        if (bookmarkButton == null || currentHotline == null) {
            return;
        }

        boolean bookmarked = BookmarkManager.isBookmarked(
                currentHotline.getId()
        );

        bookmarkButton.setText(
                bookmarked ? "★" : "☆"
        );

        bookmarkButton.setOnAction(event -> {
            BookmarkManager.toggle(currentHotline);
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