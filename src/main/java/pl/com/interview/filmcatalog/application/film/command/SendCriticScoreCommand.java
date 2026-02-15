package pl.com.interview.filmcatalog.application.film.command;

import pl.com.interview.filmcatalog.domain.film.exception.InvalidFilmDataException;

import java.util.Objects;
import java.util.UUID;

public record SendCriticScoreCommand(UUID filmId, int criticScore) {
    public SendCriticScoreCommand {
        Objects.requireNonNull(filmId, "Film ID must not be null");
        if (criticScore < 0 || criticScore > 100) {
            throw new InvalidFilmDataException("Critic score must be between 0 and 100");
        }
    }
}
