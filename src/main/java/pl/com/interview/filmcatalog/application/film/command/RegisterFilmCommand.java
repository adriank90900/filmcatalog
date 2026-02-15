package pl.com.interview.filmcatalog.application.film.command;

public record RegisterFilmCommand(
    String title,
    String director,
    Integer productionYear,
    byte[] fileContent,
    String originalFileName,
    Long fileSizeInBytes,
    String contentType
) {
    public RegisterFilmCommand(String title, String director, Integer productionYear) {
        this(title, director, productionYear, null, null, null, null);
    }

    public boolean hasFile() {
        return fileContent != null && fileContent.length > 0;
    }
}
