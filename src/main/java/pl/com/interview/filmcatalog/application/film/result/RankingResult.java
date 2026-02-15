package pl.com.interview.filmcatalog.application.film.result;

import java.util.UUID;

public record RankingResult(
    UUID filmId,
    Integer ranking
) {}
