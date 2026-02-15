package pl.com.interview.filmcatalog.application.film.port.in;

import pl.com.interview.filmcatalog.application.film.command.DownloadFilmCommand;
import pl.com.interview.filmcatalog.application.film.result.FilmFileResult;

public interface DownloadFilmPort {
    FilmFileResult download(DownloadFilmCommand command);
}
