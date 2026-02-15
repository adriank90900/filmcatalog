package pl.com.interview.filmcatalog.application.film.port.in;

import pl.com.interview.filmcatalog.application.film.command.GetFilmDetailsCommand;
import pl.com.interview.filmcatalog.application.film.result.FilmResult;

public interface GetFilmDetailsPort {
    FilmResult getDetails(GetFilmDetailsCommand command);
}
