package pl.com.interview.filmcatalog.api.film.dto.response;

import java.util.UUID;

public record CriticScoreResponse(UUID filmId, String filmTitle, int criticScore) {}
