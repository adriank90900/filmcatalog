package pl.com.interview.filmcatalog.application.film.port.in;

import pl.com.interview.filmcatalog.application.film.command.DeleteFilmCommand;

public interface DeleteFilmPort {
    void delete(DeleteFilmCommand command);
}
