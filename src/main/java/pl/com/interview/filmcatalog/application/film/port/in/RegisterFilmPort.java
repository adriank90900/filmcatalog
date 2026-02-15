package pl.com.interview.filmcatalog.application.film.port.in;

import pl.com.interview.filmcatalog.application.film.command.RegisterFilmCommand;
import pl.com.interview.filmcatalog.application.film.result.FilmResult;

public interface RegisterFilmPort {
    FilmResult register(RegisterFilmCommand command);
}
