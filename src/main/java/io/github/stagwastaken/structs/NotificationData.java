package io.github.stagwastaken.structs;

public class NotificationData {
    private final String cameraName;
    private final String info;
    private final long publishedAt;

    public NotificationData(String cameraName, String info, long publishedAt) {
        this.cameraName = cameraName;
        this.info = info;
        this.publishedAt = publishedAt;
    }

    public String getCameraName() {
        return cameraName;
    }

    public String getInfo() {
        return info;
    }

    public long getPublishedAt() {
        return publishedAt;
    }
}
