package pl.com.interview.filmcatalog.application.film.port.out;

import java.util.UUID;


public interface DeleteFilmPort {
    void delete(UUID filmId);
}
