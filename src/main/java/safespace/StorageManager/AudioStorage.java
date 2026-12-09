package safespace.StorageManager;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.util.Locale;
import java.util.Set;
import java.util.UUID;

public final class AudioStorage {

    private static final long MAX_SIZE = 10L * 1024 * 1024;

    private static final Set<String> ALLOWED_EXTENSIONS = Set.of(
            ".mp3",
            ".wav",
            ".m4a",
            ".aac",
            ".aiff"
    );

    private static final Path AUDIO_DIRECTORY =
            Paths.get("audio").toAbsolutePath().normalize();

    private AudioStorage() {
    }

    public static boolean isValidAudio(File file) {
        if (file == null || !file.isFile()) {
            return false;
        }

        
        if (file.length() >= MAX_SIZE) {
            return false;
        }

        String filename = file.getName().toLowerCase(Locale.ROOT);
        int dotIndex = filename.lastIndexOf('.');

        if (dotIndex < 0) {
            return false;
        }

        String extension = filename.substring(dotIndex);

        return ALLOWED_EXTENSIONS.contains(extension);
    }

    public static String saveAudio(File file) throws IOException {
        if (!isValidAudio(file)) {
            throw new IOException(
                    "The audio file must be a supported format "
                            + "and smaller than 10 MB."
            );
        }

        Files.createDirectories(AUDIO_DIRECTORY);

        String originalFilename = file.getName();
        int dotIndex = originalFilename.lastIndexOf('.');

        String extension = dotIndex >= 0
                ? originalFilename.substring(dotIndex)
                .toLowerCase(Locale.ROOT)
                : "";

        String newFilename = UUID.randomUUID() + extension;

        Path destination = AUDIO_DIRECTORY.resolve(newFilename);

        Files.copy(
                file.toPath(),
                destination,
                StandardCopyOption.REPLACE_EXISTING
        );

        return Paths.get("audio", newFilename)
                .toString()
                .replace("\\", "/");
    }
}
