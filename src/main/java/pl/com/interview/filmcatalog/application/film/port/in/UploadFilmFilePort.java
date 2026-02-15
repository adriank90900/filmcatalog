package pl.com.interview.filmcatalog.application.film.port.in;

import pl.com.interview.filmcatalog.application.film.command.UploadFilmFileCommand;
import pl.com.interview.filmcatalog.application.film.result.FilmResult;

public interface UploadFilmFilePort {
    FilmResult uploadFile(UploadFilmFileCommand command);
}
