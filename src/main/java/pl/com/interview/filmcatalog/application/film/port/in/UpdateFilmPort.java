package pl.com.interview.filmcatalog.application.film.port.in;

import pl.com.interview.filmcatalog.application.film.command.UpdateFilmCommand;
import pl.com.interview.filmcatalog.application.film.result.FilmResult;

public interface UpdateFilmPort {
    FilmResult update(UpdateFilmCommand command);
}
