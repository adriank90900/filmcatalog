package pl.com.interview.filmcatalog.api.film.dto.response;

import java.util.UUID;


public record RankingResponse(
    UUID filmId,
    Integer ranking,
    String message
) {}
