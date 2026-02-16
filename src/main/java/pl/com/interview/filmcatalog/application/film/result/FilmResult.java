package pl.com.interview.filmcatalog.application.film.result;

import java.time.Instant;
import java.util.Set;
import java.util.UUID;
import pl.com.interview.filmcatalog.domain.film.model.Film;
import pl.com.interview.filmcatalog.domain.film.model.ProductionType;
import pl.com.interview.filmcatalog.domain.film.model.StreamingPlatform;
import pl.com.interview.filmcatalog.domain.film.model.UserRating;

public record FilmResult(
    UUID id,
    String title,
    String director,
    Integer productionYear,
    Long fileSizeBytes,
    Integer ranking,
    String filePath,
    ProductionType productionType,
    Set<StreamingPlatform> streamingPlatforms,
    UserRating userRating,
    Instant createdDate,
    Instant modifiedDate
) {
    public static FilmResult from(Film film) {
        return new FilmResult(
            film.getId(),
            film.getTitle(),
            film.getDirector(),
            film.getProductionYear(),
            film.getFileSizeBytes(),
            film.getRanking() != null ? film.getRanking().getValue() : 0,
            film.getFilePath(),
            film.getProductionType(),
            film.getStreamingPlatforms(),
            film.getUserRating(),
            film.getCreatedDate(),
            film.getModifiedDate()
        );
    }
}
