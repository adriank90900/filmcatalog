package pl.com.interview.filmcatalog.application.film.result;

import java.util.UUID;

public record CriticScoreResult(UUID filmId, String filmTitle, int criticScore) {}
