package pl.com.interview.filmcatalog.api.film.dto.response;

import java.time.Instant;
import java.util.Set;
import java.util.UUID;


public record FilmResponse(
    UUID id,
    String title,
    String director,
    Integer productionYear,
    Long fileSizeBytes,
    Long fileSizeMB,
    Integer ranking,
    String filePath,
    String productionType,
    Set<String> streamingPlatforms,
    String userRating,
    Instant createdDate,
    Instant modifiedDate
) {}
