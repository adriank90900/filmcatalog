package pl.com.interview.filmcatalog.infrastructure.film.jpa

import pl.com.interview.filmcatalog.domain.film.model.Film
import pl.com.interview.filmcatalog.domain.film.repository.FilmRepository
import pl.com.interview.filmcatalog.infrastructure.persistence.jpa.LoadFilmAdapter
import spock.lang.Specification

class LoadFilmAdapterTest extends Specification {
    
    FilmRepository filmRepository
    LoadFilmAdapter adapter
    
    def setup() {
        filmRepository = Mock()
        adapter = new LoadFilmAdapter(filmRepository)
    }
    
    def "should load film by id"() {
        given: "a film"
        def film = Film.create("Test Film", "Test Director", 2024)
        def filmId = film.getId()
        
        and: "repository returns the film"
        filmRepository.findById(filmId) >> Optional.of(film)
        
        when: "loading by id"
        def result = adapter.loadById(filmId)
        
        then: "film is returned"
        result.isPresent()
        result.get().id == filmId
    }
    
    def "should return empty when film not found"() {
        given: "a non-existent film id"
        def filmId = UUID.randomUUID()
        filmRepository.findById(filmId) >> Optional.empty()
        
        when: "loading by id"
        def result = adapter.loadById(filmId)
        
        then: "empty optional is returned"
        !result.isPresent()
    }
    
    def "should load all films"() {
        given: "films in repository"
        def films = [
            Film.create("Film 1", "Director 1", 2023),
            Film.create("Film 2", "Director 2", 2024)
        ]
        filmRepository.findAll() >> films
        
        when: "loading all films"
        def result = adapter.loadAll()
        
        then: "all films are returned"
        result.size() == 2
    }
    
    def "should load all films ordered by ranking"() {
        given: "films in repository"
        def films = [
            Film.create("Film 1", "Director 1", 2023),
            Film.create("Film 2", "Director 2", 2024)
        ]
        filmRepository.findAllOrderByRankingDesc() >> films
        
        when: "loading by ranking"
        def result = adapter.loadAllOrderByRankingDesc()
        
        then: "films are returned"
        result.size() == 2
    }
    
    def "should load all films ordered by file size"() {
        given: "films in repository"
        def films = [
            Film.create("Film 1", "Director 1", 2023)
        ]
        filmRepository.findAllOrderByFileSizeDesc() >> films
        
        when: "loading by file size"
        def result = adapter.loadAllOrderByFileSizeDesc()
        
        then: "films are returned"
        result.size() == 1
    }
}
