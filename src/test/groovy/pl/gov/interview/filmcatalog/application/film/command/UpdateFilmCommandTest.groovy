package pl.com.interview.filmcatalog.application.film.command

import spock.lang.Specification

class UpdateFilmCommandTest extends Specification {
    
    def "should create update film command"() {
        given: "film data"
        def filmId = UUID.randomUUID()
        def title = "Updated Film"
        def director = "Updated Director"
        def year = 2024
        
        when: "creating command"
        def command = new UpdateFilmCommand(filmId, title, director, year)
        
        then: "command has correct values"
        command.filmId() == filmId
        command.title() == title
        command.director() == director
        command.productionYear() == year
    }
}
