package pl.com.interview.filmcatalog.infrastructure.film.jpa

import pl.com.interview.filmcatalog.domain.film.model.Film
import pl.com.interview.filmcatalog.infrastructure.persistence.jpa.FilmJpaRepository
import pl.com.interview.filmcatalog.infrastructure.persistence.jpa.FilmRepositoryAdapter
import spock.lang.Specification

class FilmRepositoryAdapterTest extends Specification {
    
    FilmJpaRepository jpaRepository
    FilmRepositoryAdapter adapter
    
    def setup() {
        jpaRepository = Mock()
        adapter = new FilmRepositoryAdapter(jpaRepository)
    }
    
    def "should find film by id"() {
        given: "a film"
        def film = Film.create("Test Film", "Test Director", 2024)
        def filmId = film.getId()
        jpaRepository.findById(filmId) >> Optional.of(film)
        
        when: "finding by id"
        def result = adapter.findById(filmId)
        
        then: "film is returned"
        result.isPresent()
        result.get().id == filmId
    }
    
    def "should find all films"() {
        given: "films in database"
        def films = [
            Film.create("Film 1", "Director 1", 2023),
            Film.create("Film 2", "Director 2", 2024)
        ]
        jpaRepository.findAll() >> films
        
        when: "finding all"
        def result = adapter.findAll()
        
        then: "all films are returned"
        result.size() == 2
    }
    
    def "should find all films ordered by ranking"() {
        given: "films in database"
        def films = [
            Film.create("Film 1", "Director 1", 2023)
        ]
        jpaRepository.findAllOrderByRankingDesc() >> films
        
        when: "finding all by ranking"
        def result = adapter.findAllOrderByRankingDesc()
        
        then: "films are returned"
        result.size() == 1
    }
    
    def "should find all films ordered by file size"() {
        given: "films in database"
        def films = [
            Film.create("Film 1", "Director 1", 2023)
        ]
        jpaRepository.findAllOrderByFileSizeDesc() >> films
        
        when: "finding all by file size"
        def result = adapter.findAllOrderByFileSizeDesc()
        
        then: "films are returned"
        result.size() == 1
    }
    
    def "should save film"() {
        given: "a film to save"
        def film = Film.create("Test Film", "Test Director", 2024)
        
        when: "saving the film"
        adapter.save(film)
        
        then: "jpa repository save is called"
        1 * jpaRepository.save(film)
    }
    
    def "should delete film by id"() {
        given: "a film id"
        def filmId = UUID.randomUUID()
        
        when: "deleting the film"
        adapter.delete(filmId)
        
        then: "jpa repository deleteById is called"
        1 * jpaRepository.deleteById(filmId)
    }
    
    def "should check if film exists by title, director and year"() {
        given: "film details"
        def title = "Test Film"
        def director = "Test Director"
        def year = 2024
        jpaRepository.existsByTitleAndDirectorAndProductionYear(title, director, year) >> true
        
        when: "checking existence"
        def result = adapter.existsByTitleAndDirectorAndProductionYear(title, director, year)
        
        then: "existence check is delegated"
        result == true
    }
}
