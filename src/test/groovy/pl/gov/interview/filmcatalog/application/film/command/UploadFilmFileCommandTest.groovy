package pl.com.interview.filmcatalog.application.film.command

import spock.lang.Specification

class UploadFilmFileCommandTest extends Specification {
    
    def "should create upload film file command"() {
        given: "file data"
        def filmId = UUID.randomUUID()
        def fileData = "test data".bytes
        def fileName = "test.mp4"
        def contentType = "video/mp4"
        def fileSize = 1024L
        
        when: "creating command"
        def command = new UploadFilmFileCommand(filmId, fileData, fileName, contentType, fileSize)
        
        then: "command has correct values"
        command.filmId() == filmId
        command.fileContent() == fileData
        command.originalFileName() == fileName
        command.contentType() == contentType
        command.fileSizeInBytes() == fileSize
    }
}
