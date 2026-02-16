package pl.com.interview.filmcatalog.application.film.result

import pl.com.interview.filmcatalog.application.film.result.FilmFileResult
import spock.lang.Specification

class FilmFileResultTest extends Specification {
    
    def "should create film file result"() {
        given: "file data"
        def filmId = UUID.randomUUID()
        def inputStream = new ByteArrayInputStream("test".bytes)
        def fileName = "test.mp4"
        def fileSize = 1024L
        
        when: "creating result"
        def result = new FilmFileResult(filmId, fileName, fileSize, inputStream)
        
        then: "result has correct values"
        result.filmId() == filmId
        result.fileName() == fileName
        result.fileSizeBytes() == fileSize
        result.fileStream() == inputStream
    }
}
