package io.github.stagwastaken.structs;

import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Base64;
import java.util.concurrent.TimeUnit;

public class Camera {
    private final String name;
    private final String context;
    private final String stream;

    public Camera(String name, String context, String stream) {
        this.name = name;
        this.context = context;
        this.stream = stream;
    }

    public String getName() {
        return name;
    }

    public String getContext() {
        return context;
    }

    public String getStream() {
        return stream;
    }

    public String getCurrentPictureBase64() throws Exception {
        Path tempFile = Files.createTempFile("frame_", ".jpg");

        try {
            ProcessBuilder pb = new ProcessBuilder(
                    "ffmpeg",
                    "-rtsp_transport", "tcp",
                    "-i", stream,
                    "-vframes", "1",
                    "-q:v", "2", // put this to 1 if ai wants more resolution
                    "-y",
                    tempFile.toAbsolutePath().toString()
            );

            pb.redirectErrorStream(true);
            pb.redirectOutput(ProcessBuilder.Redirect.DISCARD);

            Process process = pb.start();
            boolean finished = process.waitFor(15, TimeUnit.SECONDS);

            if (!finished) {
                process.destroyForcibly();
                throw new RuntimeException("FFmpeg timed out after 15 seconds");
            }

            byte[] imageBytes = Files.readAllBytes(tempFile);
            if (imageBytes.length == 0) {
                throw new RuntimeException("FFmpeg produced an empty file (exit code: " + process.exitValue() + ")");
            }

            return Base64.getEncoder().encodeToString(imageBytes);

        } finally {
            Files.deleteIfExists(tempFile);
        }
    }
}
