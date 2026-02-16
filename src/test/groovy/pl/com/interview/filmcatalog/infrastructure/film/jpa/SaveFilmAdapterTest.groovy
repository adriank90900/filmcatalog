package pl.com.interview.filmcatalog.infrastructure.film.jpa

import pl.com.interview.filmcatalog.domain.film.model.Film
import pl.com.interview.filmcatalog.domain.film.repository.FilmRepository
import pl.com.interview.filmcatalog.infrastructure.persistence.jpa.SaveFilmAdapter
import spock.lang.Specification

class SaveFilmAdapterTest extends Specification {
    
    FilmRepository filmRepository
    SaveFilmAdapter adapter
    
    def setup() {
        filmRepository = Mock()
        adapter = new SaveFilmAdapter(filmRepository)
    }
    
    def "should save film through repository"() {
        given: "a film to save"
        def film = Film.create("Test Film", "Test Director", 2024)
        
        when: "saving the film"
        adapter.save(film)
        
        then: "repository save is called"
        1 * filmRepository.save(film)
    }
}
