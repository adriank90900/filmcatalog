package pl.com.interview.filmcatalog.application.film.command;

import lombok.Builder;

@Builder
public record RegisterFilmCommand(
    String title,
    String director,
    Integer productionYear,
    byte[] fileContent,
    String originalFileName,
    Long fileSizeInBytes,
    String contentType
) {
    public boolean hasFile() {
        return fileContent != null && fileContent.length > 0;
    }
}
