package pl.com.interview.filmcatalog.application.film.command

import spock.lang.Specification

class RegisterFilmCommandTest extends Specification {
    
    def "should create register film command with metadata only"() {
        given: "film data"
        def title = "Test Film"
        def director = "Test Director"
        def year = 2024
        
        when: "creating command"
        def command = new RegisterFilmCommand(title, director, year)
        
        then: "command has correct values"
        command.title() == title
        command.director() == director
        command.productionYear() == year

        and: "file fields are null"
        command.fileContent() == null
        command.originalFileName() == null
        command.fileSizeInBytes() == null
        command.contentType() == null
        !command.hasFile()
    }

    def "should create register film command with file data"() {
        given: "film data and file"
        def title = "Test Film"
        def director = "Test Director"
        def year = 2024
        def fileContent = "video bytes".bytes
        def fileName = "movie.mp4"
        def fileSize = (long) fileContent.length
        def contentType = "video/mp4"

        when: "creating command with file"
        def command = new RegisterFilmCommand(title, director, year, fileContent, fileName, fileSize, contentType)

        then: "command has correct metadata values"
        command.title() == title
        command.director() == director
        command.productionYear() == year

        and: "command has correct file values"
        command.fileContent() == fileContent
        command.originalFileName() == fileName
        command.fileSizeInBytes() == fileSize
        command.contentType() == contentType
        command.hasFile()
    }

    def "hasFile returns false when fileContent is null"() {
        when:
        def command = new RegisterFilmCommand("T", "D", 2024, null, "name.mp4", 100L, "video/mp4")

        then:
        !command.hasFile()
    }

    def "hasFile returns false when fileContent is empty"() {
        when:
        def command = new RegisterFilmCommand("T", "D", 2024, new byte[0], "name.mp4", 0L, "video/mp4")

        then:
        !command.hasFile()
    }
}
