package pl.com.interview.filmcatalog.application.film.command;

import java.util.UUID;

public record UpdateFilmCommand(
    UUID filmId,
    String title,
    String director,
    Integer productionYear
) {}
