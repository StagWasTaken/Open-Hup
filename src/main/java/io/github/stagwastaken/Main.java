package io.github.stagwastaken;

import io.github.stagwastaken.structs.Config;
import io.github.stagwastaken.util.OllamaUtil;

import java.io.File;
import java.nio.file.Files;

public class Main {
    public static void main(String[] args) throws Exception {
        if (args.length != 1) {
            System.out.println("Usage: OpenHup.jar config.yaml");
            System.exit(1);
        }
        Config config = Config.build(Files.readString(new File(args[0]).toPath()));
        OllamaUtil.initOllama(config);

        long lastProcess = 0;
        for (;;) {
            if ((System.currentTimeMillis() - lastProcess) >= (config.getTickLength() * 1000L)) {
                lastProcess = System.currentTimeMillis();
                ProcessMoment.process(config);
            }
        }
    }
}