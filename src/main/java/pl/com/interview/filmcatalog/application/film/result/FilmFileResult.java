package pl.com.interview.filmcatalog.application.film.result;

import java.io.InputStream;
import java.util.UUID;

public record FilmFileResult(
    UUID filmId,
    String fileName,
    Long fileSizeBytes,
    InputStream fileStream
) {}
