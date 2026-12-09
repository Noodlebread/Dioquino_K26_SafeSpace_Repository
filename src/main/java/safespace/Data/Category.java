package safespace.Data;

public class Category {
    private String id;
    private String title;
    private String subtitle;
    private String body;
    private String category;
    private String status;
    private String audioPath;
    private String uploaderOwner;
    private long createdAt;

    public Category() {
        
    }

    public Category(
            String id,
            String title,
            String subtitle,
            String body,
            String category,
            String status) {
        this(id, title, subtitle, body, category, status, null);
    }

    public Category(
            String id,
            String title,
            String subtitle,
            String body,
            String category,
            String status,
            String audioPath) {

        this.id = id;
        this.title = title;
        this.subtitle = subtitle;
        this.body = body;
        this.category = category;
        this.status = status;
        this.audioPath = audioPath;
    }

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public String getSubtitle() {
        return subtitle;
    }

    public void setSubtitle(String subtitle) {
        this.subtitle = subtitle;
    }

    public String getBody() {
        return body;
    }

    public void setBody(String body) {
        this.body = body;
    }

    public String getCategory() {
        return category;
    }

    public void setCategory(String category) {
        this.category = category;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public String getUploaderOwner() {
        return uploaderOwner;
    }

    public void setUploaderOwner(String uploaderOwner) {
        this.uploaderOwner = uploaderOwner;
    }

    public long getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(long createdAt) {
        this.createdAt = createdAt;
    }

    public String getAudioPath() {
        return audioPath;
    }

    public void setAudioPath(String audioPath) {
        this.audioPath = audioPath;
    }
}