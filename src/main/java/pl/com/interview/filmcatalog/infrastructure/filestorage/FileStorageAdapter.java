package pl.com.interview.filmcatalog.infrastructure.filestorage;

import jakarta.annotation.PostConstruct;
import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.util.Comparator;
import java.util.UUID;
import java.util.stream.Stream;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import pl.com.interview.filmcatalog.application.film.port.out.FileStoragePort;

@Component
@RequiredArgsConstructor
@Slf4j
public class FileStorageAdapter implements FileStoragePort {
    
    private final FileStorageProperties properties;
    private Path rootLocation;
    
    @PostConstruct
    public void init() {
        this.rootLocation = Paths.get(properties.getLocation());
        try {
            Files.createDirectories(rootLocation);
            log.info("File storage initialized at: {}", rootLocation.toAbsolutePath());
        } catch (IOException e) {
            throw new FileStorageException("Could not initialize storage location", e);
        }
    }
    
    @Override
    public void storeFile(UUID filmId, InputStream fileStream, String fileName) {
        try {
            if (fileStream == null) {
                throw new FileStorageException("Failed to store empty file");
            }
            Path filmDirectory = rootLocation.resolve(filmId.toString());
            Files.createDirectories(filmDirectory);
            Path targetPath = filmDirectory.resolve(fileName);
            Files.copy(fileStream, targetPath, StandardCopyOption.REPLACE_EXISTING);
            log.info("Stored file for film: {} at: {}", filmId, targetPath);
        } catch (IOException e) {
            throw new FileStorageException("Failed to store file for film: " + filmId, e);
        }
    }
    
    @Override
    public InputStream retrieveFile(UUID filmId) {
        try {
            Path filmPath = resolveFilmPath(filmId);
            return Files.newInputStream(filmPath);
        } catch (IOException e) {
            throw new FileStorageException("Failed to retrieve file for film: " + filmId, e);
        }
    }

    @Override
    public void deleteFile(UUID filmId) {
        Path path = rootLocation.resolve(filmId.toString());
        if (!Files.exists(path)) {
            return;
        }
        try (var walk = Files.walk(path)) {
            walk.sorted(Comparator.reverseOrder())
                .forEach(this::deleteQuietly);
            log.info("Deleted file for film: {}", filmId);
        } catch (IOException e) {
            throw new FileStorageException("Failed to delete file for film: " + filmId, e);
        }
    }

    private void deleteQuietly(Path path) {
        try {
            Files.deleteIfExists(path);
        } catch (IOException e) {
            log.warn("Failed to delete: {}", path, e);
        }
    }
    
    @Override
    public boolean fileExists(UUID filmId) {
        Path filmDirectory = rootLocation.resolve(filmId.toString());
        return Files.exists(filmDirectory) && Files.isDirectory(filmDirectory);
    }
    
    private Path resolveFilmPath(UUID filmId) throws IOException {
        Path filmDirectory = rootLocation.resolve(filmId.toString());
        
        if (!Files.exists(filmDirectory)) {
            throw new FileStorageException("Film directory not found: " + filmId);
        }
        
        try (Stream<Path> files = Files.list(filmDirectory)) {
            return files.filter(Files::isRegularFile)
                       .findFirst()
                       .orElseThrow(() -> new FileStorageException("No file found for film: " + filmId));
        }
    }
}
