package pl.com.interview.filmcatalog.application.film.command

import spock.lang.Specification

class ListFilmsCommandTest extends Specification {
    
    def "should create list films command"() {
        given: "sort parameters"
        def sortBy = "ranking"
        def sortDirection = "desc"
        
        when: "creating command"
        def command = new ListFilmsCommand(sortBy, sortDirection)
        
        then: "command has correct values"
        command.sortBy() == sortBy
        command.sortDirection() == sortDirection
    }
}
