package pl.com.interview.filmcatalog.infrastructure.persistence.jpa;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import pl.com.interview.filmcatalog.application.film.port.out.DeleteFilmPort;
import pl.com.interview.filmcatalog.domain.film.repository.FilmRepository;

import java.util.UUID;


@Component
@RequiredArgsConstructor
public class DeleteFilmAdapter implements DeleteFilmPort {
    
    private final FilmRepository filmRepository;
    
    @Override
    public void delete(UUID filmId) {
        filmRepository.delete(filmId);
    }
}
