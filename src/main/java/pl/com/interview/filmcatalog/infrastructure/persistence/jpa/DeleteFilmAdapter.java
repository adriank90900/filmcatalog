package pl.com.interview.filmcatalog.infrastructure.persistence.jpa;

import java.util.UUID;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import pl.com.interview.filmcatalog.application.film.port.out.DeleteFilmPort;
import pl.com.interview.filmcatalog.domain.film.repository.FilmRepository;


@Component
@RequiredArgsConstructor
public class DeleteFilmAdapter implements DeleteFilmPort {
    
    private final FilmRepository filmRepository;
    
    @Override
    public void delete(UUID filmId) {
        filmRepository.delete(filmId);
    }
}
