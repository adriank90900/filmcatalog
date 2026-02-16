package pl.com.interview.filmcatalog.infrastructure.film.jpa

import pl.com.interview.filmcatalog.domain.film.repository.FilmRepository
import pl.com.interview.filmcatalog.infrastructure.persistence.jpa.DeleteFilmAdapter
import spock.lang.Specification

class DeleteFilmAdapterTest extends Specification {
    
    FilmRepository filmRepository
    DeleteFilmAdapter adapter
    
    def setup() {
        filmRepository = Mock()
        adapter = new DeleteFilmAdapter(filmRepository)
    }
    
    def "should delete film by id"() {
        given: "a film id"
        def filmId = UUID.randomUUID()
        
        when: "deleting the film"
        adapter.delete(filmId)
        
        then: "repository delete is called"
        1 * filmRepository.delete(filmId)
    }
}
