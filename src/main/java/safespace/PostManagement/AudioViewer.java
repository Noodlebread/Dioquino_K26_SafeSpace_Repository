package safespace.PostManagement;

import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.media.Media;
import javafx.scene.media.MediaPlayer;
import javafx.util.Duration;
import safespace.Data.BookmarkManager;
import safespace.Data.Category;
import safespace.Data.HistoryManager;
import safespace.AccountManager.AuthManager;
import javafx.stage.Stage;

import java.nio.file.Files;
import java.nio.file.Path;

public class AudioViewer {

    @FXML
    private Label titleLabel;

    @FXML
    private Label bodyLabel;

    @FXML
    private Button audioButton;

    @FXML
    private Button bookmarkButton;

    @FXML
    private Label uploadedByLabel;

    private Category currentPost;
    private MediaPlayer mediaPlayer;
    private boolean isPlaying = false;

    @FXML
    public void initialize() {
        audioButton.setOnAction(event -> toggleAudio());
        audioButton.setText("Loading audio...");
        audioButton.setDisable(true);
    }

    public void setAudioData(Category post) {
        setAudioData(post, true);
    }

    public void setAudioData(Category post, boolean allowBookmark) {
        if (post == null) {
            return;
        }


        currentPost = post;

        if (uploadedByLabel != null) {
            uploadedByLabel.setText(
                    "Uploaded by: "
                            + AuthManager.getUploaderName(post.getUploaderOwner())
            );
        }

        if (allowBookmark) {
            HistoryManager.recordViewed(post);
        }
        updateBookmarkButton();

        if (bookmarkButton != null) {
            bookmarkButton.setVisible(allowBookmark);
            bookmarkButton.setManaged(allowBookmark);
        }

        titleLabel.setText(
                post.getTitle() == null ? "" : post.getTitle()
        );

        bodyLabel.setText(
                post.getBody() == null ? "" : post.getBody()
        );

        disposeAudio();

        String audioPath = post.getAudioPath();

        if (audioPath == null || audioPath.isBlank()) {
            audioButton.setText("No audio file attached");
            audioButton.setDisable(true);
            return;
        }

        try {
            Path path = Path.of(audioPath);

            
            if (!path.isAbsolute()) {
                path = Path.of(System.getProperty("user.dir"))
                        .resolve(path);
            }

            path = path.normalize();

            if (!Files.isRegularFile(path)) {
                System.err.println("Audio file not found: " + path);
                audioButton.setText("Audio file not found");
                audioButton.setDisable(true);
                return;
            }

            Media media = new Media(path.toUri().toString());
            mediaPlayer = new MediaPlayer(media);

            mediaPlayer.setOnReady(() -> {
                audioButton.setText("▶ Play Audio");
                audioButton.setDisable(false);
            });

            mediaPlayer.setOnEndOfMedia(() -> {
                isPlaying = false;
                mediaPlayer.seek(Duration.ZERO);
                audioButton.setText("▶ Play Audio");
            });

            mediaPlayer.setOnError(() -> {
                System.err.println(
                        "Audio playback error: " + mediaPlayer.getError()
                );

                isPlaying = false;
                audioButton.setText("Audio playback failed");
                audioButton.setDisable(true);
            });

        } catch (Exception e) {
            System.err.println(
                    "Could not load audio: " + e.getMessage()
            );

            audioButton.setText("Unable to load audio");
            audioButton.setDisable(true);
        }
    }

    private void toggleAudio() {
        if (mediaPlayer == null) {
            return;
        }

        if (isPlaying) {
            mediaPlayer.stop();
            mediaPlayer.seek(Duration.ZERO);

            isPlaying = false;
            audioButton.setText("▶ Play Audio");
        } else {
            mediaPlayer.play();

            isPlaying = true;
            audioButton.setText("■ Stop Audio");
        }
    }

    private void updateBookmarkButton() {
        if (bookmarkButton == null || currentPost == null) {
            return;
        }

        bookmarkButton.setText(
                BookmarkManager.isBookmarked(currentPost.getId())
                        ? "★"
                        : "☆"
        );

        bookmarkButton.setOnAction(event -> {
            BookmarkManager.toggle(currentPost);
            updateBookmarkButton();
        });
    }

    private void disposeAudio() {
        if (mediaPlayer != null) {
            mediaPlayer.stop();
            mediaPlayer.dispose();
            mediaPlayer = null;
        }

        isPlaying = false;
    }

    @FXML
    public void handleClose() {
        disposeAudio();

        if (titleLabel != null && titleLabel.getScene() != null) {
            Stage stage = (Stage) titleLabel.getScene().getWindow();
            stage.close();
        }
    }
}
