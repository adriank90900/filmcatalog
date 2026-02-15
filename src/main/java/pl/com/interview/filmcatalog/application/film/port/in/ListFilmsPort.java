package pl.com.interview.filmcatalog.application.film.port.in;

import pl.com.interview.filmcatalog.application.film.command.ListFilmsCommand;
import pl.com.interview.filmcatalog.application.film.result.FilmListResult;

public interface ListFilmsPort {
    FilmListResult list(ListFilmsCommand command);
}
