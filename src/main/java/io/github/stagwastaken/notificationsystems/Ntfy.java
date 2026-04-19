package io.github.stagwastaken.notificationsystems;

import io.github.stagwastaken.structs.Config;
import io.github.stagwastaken.structs.INotificationSystem;
import io.github.stagwastaken.structs.NotificationData;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;

public class Ntfy implements INotificationSystem {
    private static final HttpClient httpClient = HttpClient.newHttpClient();

    @Override
    public void sendNotification(NotificationData data, Config config) {
        try {
            HttpRequest request = HttpRequest.newBuilder().uri(URI.create(config.getNtfyHost() + "/" + data.getCameraName())).header("Title", data.getCameraName()).POST(HttpRequest.BodyPublishers.ofString(data.getInfo())).build();
            HttpResponse<String> response = httpClient.send(request, HttpResponse.BodyHandlers.ofString());
            System.out.println("ntfy [" + data.getCameraName() + "] status: " + response.statusCode());
        } catch (Exception e) {
            System.out.println("ntfy failed for " + data.getCameraName() + ": " + e.getMessage());
        }
    }
}