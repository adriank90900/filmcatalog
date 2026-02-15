package pl.com.interview.filmcatalog.application.film.port.out;

import java.io.InputStream;
import java.util.UUID;

public interface FileStoragePort {
    
    void storeFile(UUID filmId, InputStream fileStream, String fileName);
    
    InputStream retrieveFile(UUID filmId);
    
    void deleteFile(UUID filmId);
    
    boolean fileExists(UUID filmId);
}
