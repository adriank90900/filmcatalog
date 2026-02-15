package pl.com.interview.filmcatalog.application.film.port.out;

import java.time.Instant;
import java.util.Set;
import pl.com.interview.filmcatalog.domain.film.model.ProductionType;
import pl.com.interview.filmcatalog.domain.film.model.StreamingPlatform;
import pl.com.interview.filmcatalog.domain.film.model.UserRating;

public record DigiKatFilmData(
    String title,
    ProductionType productionType,
    Set<StreamingPlatform> streamingPlatforms,
    UserRating userRating,
    Instant lastUpdate
) {}
