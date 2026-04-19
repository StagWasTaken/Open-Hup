package io.github.stagwastaken.structs;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;

import java.io.File;
import java.io.IOException;

public class Skill {
    private final String name;
    private final String task;
    private final int cooldownSeconds;

    public Skill(String name, String task, int cooldownSeconds) {
        this.name = name;
        this.task = task;
        this.cooldownSeconds = cooldownSeconds;
    }

    public String getName() {
        return name;
    }

    public String getTask() {
        return task;
    }

    public int getCooldownSeconds() {
        return cooldownSeconds;
    }

    private static final ObjectMapper mapper = new ObjectMapper();

    public static Skill fromJson(File file) throws IOException {
        JsonNode json = mapper.readTree(file);
        return new Skill(
                json.get("name").asText(),
                json.get("task").asText(),
                json.get("cooldown").asInt()
        );
    }
}
