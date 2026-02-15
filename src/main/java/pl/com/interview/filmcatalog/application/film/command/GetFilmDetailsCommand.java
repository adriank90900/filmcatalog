package pl.com.interview.filmcatalog.application.film.command;

import java.util.UUID;

public record GetFilmDetailsCommand(
    UUID filmId
) {}
