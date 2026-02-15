package pl.com.interview.filmcatalog.application.film.result;

import java.util.List;

public record FilmListResult(
    List<FilmResult> films,
    Integer totalCount,
    String sortedBy
) {
    public static FilmListResult of(List<FilmResult> films, String sortedBy) {
        return new FilmListResult(films, films.size(), sortedBy);
    }
}
