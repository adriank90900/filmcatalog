package pl.com.interview.filmcatalog.application.film.command;

import java.util.UUID;

public record UploadFilmFileCommand(
    UUID filmId,
    byte[] fileContent,
    String originalFileName,
    String contentType,
    Long fileSizeInBytes
) {}
