package io.github.stagwastaken;

import io.github.stagwastaken.structs.Camera;
import io.github.stagwastaken.structs.Config;
import io.github.stagwastaken.structs.NotificationData;
import io.github.stagwastaken.util.NotificationParser;
import io.github.stagwastaken.util.OllamaUtil;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class ProcessMoment {
    public static void process(Config config){
        System.out.println("Processing " + System.currentTimeMillis());

        Map<Camera,String> images = new HashMap<>();

        // we gotta grab images at ~the same time or else the AI processing time is going to be on different time frames of this earth
        config.getCameras().forEach(camera -> {
            try {
                images.put(camera,camera.getCurrentPictureBase64());
            } catch (Exception e) {
                System.out.println("Issue with camera " + camera.getName() + " : " + e.getMessage());
                throw new RuntimeException(e);
            }
        });

        System.out.println("Saved images");

        StringBuilder notifications = new StringBuilder();

        // Process skills on each image, add to notification list
        images.forEach((camera, string) -> {
            notifications.append("<").append(camera.getName()).append(">\n");

            config.getSkills().stream().filter(skill -> System.currentTimeMillis() - config.skillUsage.getOrDefault(skill, 0L) >= (skill.getCooldownSeconds() * 1000L)).forEach(skill -> {
                try {
                    config.skillUsage.put(skill, System.currentTimeMillis());
                    notifications.append(OllamaUtil.query(config, skill.getTask(), "respond", images.get(camera))).append("\n");
                } catch (Exception e) {
                    System.out.println("Failed to do skill " + skill.getName() + " on cam " + camera.getName() + " cuz " + e);
                }
            });

            notifications.append("</").append(camera.getName()).append(">").append("\n");
            System.out.println("Processed skills for " + camera.getName());
        });

        System.out.println("Cleaning output");

        // Ai slop to fix ai slop
        StringBuilder clean = new StringBuilder();
        clean.append("Ensure that the following is properly formatted in xml, and that all notifications use <notification></notification> and not other names. Drop notifications that shouldn't exist, like ones notifying you of 0 or [variable] things present, when the thing doesnt necessarily need to be there. Remove blank notifications. Remove junk. Return only XML, and do not add \"```\" Here is some context about the cameras: ");
        config.getCameras().forEach(camera -> {
            clean.append(camera.getName()).append(" has context: " + camera.getContext() + "\n");
        });
        clean.append("\n").append("If in the context it is stated that a set of cameras share significantly overlapping FOV, then remove notifications that likely communicate the same info, from all BUT 1 camera in that set. Do NOT assume cameras are overlapping, it should be based on the context I provided. It would be pretty verbatim if mentioned, so if not indicated that they are the same FOV, assume they are separate.\n");
        clean.append("Now, here is the XML:").append(notifications);

        String cleanedXML = null;
        try {
            cleanedXML = OllamaUtil.query(config, clean.toString());
        } catch (Exception e) {
            System.out.println("This moment wasnt processed cuz " + e);
        }

        System.out.println(cleanedXML);
        System.out.println("Sending notifications");

        // mala noticia mi gente
        List<NotificationData> the411 = null;
        try {
            the411 = NotificationParser.parse(cleanedXML);
        } catch (Exception e) {
            System.out.println("Couldnt parse the xml, ai prolly fucked up");
        }
        the411.forEach(notification -> {
            config.getNotificationSystems().forEach(system -> system.sendNotification(notification, config));
        });
    }
}
