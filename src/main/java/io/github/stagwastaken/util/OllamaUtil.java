package io.github.stagwastaken.util;

import io.github.ollama4j.OllamaAPI;
import io.github.ollama4j.models.chat.*;
import io.github.ollama4j.models.response.OllamaResult;
import io.github.stagwastaken.structs.Config;

import java.io.File;
import java.nio.file.Files;

import java.util.Base64;
import java.util.List;

public class OllamaUtil {
    private static OllamaAPI api;

    public static void initOllama(Config config) {
        api = new OllamaAPI(config.getOllamaURL());
        api.setRequestTimeoutSeconds(600);
    }

    public static String query(Config config, String systemPrompt, String userPrompt, String base64Image) throws Exception {
        File tmp = Files.createTempFile("img", ".jpg").toFile();
        Files.write(tmp.toPath(), Base64.getDecoder().decode(base64Image));
        try {
            OllamaChatRequest request = OllamaChatRequestBuilder.getInstance(config.getModel())
                    .withMessage(OllamaChatMessageRole.SYSTEM, systemPrompt)
                    .withMessage(OllamaChatMessageRole.USER, userPrompt, null, List.of(tmp))
                    .build();

            return api.chat(request).getResponse();
        } finally {
            tmp.delete();
        }
    }

    public static String query(Config config, String prompt) throws Exception {
        OllamaResult result = api.generate(config.getModel(), prompt, null);

        return result.getResponse();
    }
}
