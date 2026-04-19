package io.github.stagwastaken.structs;

import io.github.stagwastaken.notificationsystems.Ntfy;
import org.yaml.snakeyaml.Yaml;

import java.io.File;
import java.io.IOException;
import java.util.*;

public class Config {
    private final List<Camera> cameras;
    private final String model;
    private final String ollamaURL;
    private final String ntfyHost;
    private final int tickLength;
    private final List<Skill> skills;
    public final Map<Skill, Long> skillUsage = new HashMap<>();
    private final List<INotificationSystem> notificationSystems = List.of(new Ntfy()); // just ntfy for now, but im designing this to scale

    public Config(List<Camera> cameras, String model, String ollamaURL, String ntfyHost, int tickLength, List<Skill> skills) {
        this.cameras = cameras;
        this.model = model;
        this.ollamaURL = ollamaURL;
        this.ntfyHost = ntfyHost;
        this.tickLength = tickLength;
        this.skills = skills;
    }

    public static Config build(String raw) {
        Yaml yaml = new Yaml();
        Map<String, Object> root = yaml.load(raw);
        Map<String, Object> cfg = (Map<String, Object>) root.get("config");

        String model = (String) cfg.get("model");
        String ollamaUrl = (String) cfg.get("ollamaUrl");
        String ntfyHost = (String) cfg.get("ntfyHost");
        String skillsDir = (String) cfg.get("skillsDir");
        int tickLength = (Integer) cfg.get("tickLength");

        List<Map<String, Object>> camList = (List<Map<String, Object>>) cfg.get("cameras");

        List<Camera> cameras = new ArrayList<>();

        for (Map<String, Object> cam : camList) {
            String name = (String) cam.get("name");
            String context = (String) cam.get("context");
            String streamUrl = (String) cam.get("streamUrl");

            cameras.add(new Camera(name, context, streamUrl));
        }

        File skillsFolder = new File(skillsDir);
        List<Skill> skills = new ArrayList<>();
        Arrays.stream(skillsFolder.listFiles()).filter(file -> file.getName().endsWith(".json")).forEach(file -> {
            try {
                skills.add(Skill.fromJson(file));
            } catch (IOException e) {
                throw new RuntimeException(e);
            }
        });

        return new Config(cameras, model, ollamaUrl,ntfyHost, tickLength, skills);
    }

    public List<Camera> getCameras() {
        return cameras;
    }

    public String getModel() {
        return model;
    }

    public String getOllamaURL() {
        return ollamaURL;
    }

    public String getNtfyHost() {
        return ntfyHost;
    }

    public int getTickLength() {
        return tickLength;
    }

    public List<Skill> getSkills() {
        return skills;
    }

    public List<INotificationSystem> getNotificationSystems() {
        return notificationSystems;
    }
}
