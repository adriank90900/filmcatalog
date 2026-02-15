package pl.com.interview.filmcatalog.application.film.port.out;

import pl.com.interview.filmcatalog.domain.film.model.Film;

public interface SaveFilmPort {
    void save(Film film);
}
