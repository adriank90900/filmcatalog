package pl.com.interview.filmcatalog.application.film.usecase

import pl.com.interview.filmcatalog.application.film.command.DeleteFilmCommand
import pl.com.interview.filmcatalog.application.film.port.out.FileStoragePort
import pl.com.interview.filmcatalog.domain.film.exception.FilmNotFoundException
import pl.com.interview.filmcatalog.domain.film.model.Film
import pl.com.interview.filmcatalog.domain.film.repository.FilmInMemoryRepository
import pl.com.interview.filmcatalog.infrastructure.filestorage.FileStorageAdapter
import pl.com.interview.filmcatalog.infrastructure.filestorage.FileStorageProperties
import spock.lang.Specification
import spock.lang.TempDir

import java.nio.file.Path

class DeleteFilmUseCaseTest extends Specification {
    
    @TempDir
    Path tempDir
    
    FilmInMemoryRepository filmRepository
    FileStorageAdapter fileStorageAdapter
    DeleteFilmUseCase useCase
    
    def setup() {
        filmRepository = new FilmInMemoryRepository()
        def storageProperties = new FileStorageProperties()
        storageProperties.setLocation(tempDir.toString())
        fileStorageAdapter = new FileStorageAdapter(storageProperties)
        fileStorageAdapter.init()
        
        useCase = new DeleteFilmUseCase(filmRepository, filmRepository, fileStorageAdapter)
    }
    
    def cleanup() {
        filmRepository.clear()
    }
    
    def "should delete film successfully"() {
        given: "a registered film"
        def film = Film.create("Test Film", "Director", 2024)
        filmRepository.save(film)
        
        and: "a delete command"
        def command = new DeleteFilmCommand(film.id)
        
        when: "deleting the film"
        useCase.delete(command)
        
        then: "film is removed from repository"
        filmRepository.findById(film.id).isEmpty()
        filmRepository.size() == 0
    }
    
    def "should delete film and its associated file"() {
        given: "a film with uploaded file"
        def film = Film.create("Test Film", "Director", 2024)
        filmRepository.save(film)
        
        and: "file exists in storage"
        byte[] fileContent = "test video content".bytes
        fileStorageAdapter.storeFile(film.id, new ByteArrayInputStream(fileContent), "movie.mp4")
        film.attachFile("movie.mp4", "video/mp4", fileContent.length as Long)
        film.setFilePath("${film.id}/movie.mp4")
        filmRepository.save(film)
        assert fileStorageAdapter.fileExists(film.id)
        
        and: "a delete command"
        def command = new DeleteFilmCommand(film.id)
        
        when: "deleting the film"
        useCase.delete(command)
        
        then: "film is removed from repository"
        filmRepository.findById(film.id).isEmpty()
        
        and: "file is deleted from storage"
        !fileStorageAdapter.fileExists(film.id)
    }
    
    def "should throw FilmNotFoundException for non-existent film"() {
        given: "a delete command for non-existent film"
        def command = new DeleteFilmCommand(UUID.randomUUID())
        
        when: "attempting to delete"
        useCase.delete(command)
        
        then: "FilmNotFoundException is thrown"
        thrown(FilmNotFoundException)
    }
    
    def "should handle file deletion failure gracefully"() {
        given: "a film without file"
        def film = Film.create("Test Film", "Director", 2024)
        filmRepository.save(film)
        
        and: "a delete command"
        def command = new DeleteFilmCommand(film.id)
        
        when: "deleting the film"
        useCase.delete(command)
        
        then: "film is still deleted despite no file to clean up"
        filmRepository.findById(film.id).isEmpty()
        notThrown(Exception)
    }
    
    def "should delete multiple films independently"() {
        given: "multiple films"
        def film1 = Film.create("Film 1", "Director 1", 2021)
        def film2 = Film.create("Film 2", "Director 2", 2022)
        def film3 = Film.create("Film 3", "Director 3", 2023)
        filmRepository.save(film1)
        filmRepository.save(film2)
        filmRepository.save(film3)
        assert filmRepository.size() == 3
        
        when: "deleting one film"
        useCase.delete(new DeleteFilmCommand(film2.id))
        
        then: "only that film is deleted"
        filmRepository.findById(film2.id).isEmpty()
        filmRepository.findById(film1.id).isPresent()
        filmRepository.findById(film3.id).isPresent()
        filmRepository.size() == 2
    }
    
    def "should delete film from database even when file deletion throws exception"() {
        given: "a film in the repository"
        def film = Film.create("Test Film", "Director", 2024)
        filmRepository.save(film)
        
        and: "a mock file storage port that throws exception on delete"
        def mockFileStoragePort = Mock(FileStoragePort)
        mockFileStoragePort.fileExists(film.id) >> true
        mockFileStoragePort.deleteFile(film.id) >> { throw new RuntimeException("File deletion failed") }
        
        and: "use case with mock file storage"
        def useCaseWithMock = new DeleteFilmUseCase(
            filmRepository,
            filmRepository,
            mockFileStoragePort
        )
        
        and: "a delete command"
        def command = new DeleteFilmCommand(film.id)
        
        when: "deleting the film"
        useCaseWithMock.delete(command)
        
        then: "film is still deleted from repository despite file deletion failure"
        filmRepository.findById(film.id).isEmpty()
        
        and: "no exception is propagated"
        notThrown(Exception)
        
        and: "file deletion was attempted"
        1 * mockFileStoragePort.fileExists(film.id) >> true
        1 * mockFileStoragePort.deleteFile(film.id) >> { throw new RuntimeException("File deletion failed") }
    }
    
    def "should continue with database deletion when fileExists throws exception"() {
        given: "a film in the repository"
        def film = Film.create("Test Film", "Director", 2024)
        filmRepository.save(film)
        
        and: "a mock file storage port that throws exception on fileExists"
        def mockFileStoragePort = Mock(FileStoragePort)
        mockFileStoragePort.fileExists(film.id) >> { throw new RuntimeException("Storage unavailable") }
        
        and: "use case with mock file storage"
        def useCaseWithMock = new DeleteFilmUseCase(
            filmRepository,
            filmRepository,
            mockFileStoragePort
        )
        
        and: "a delete command"
        def command = new DeleteFilmCommand(film.id)
        
        when: "deleting the film"
        useCaseWithMock.delete(command)
        
        then: "film is still deleted from repository"
        filmRepository.findById(film.id).isEmpty()
        
        and: "no exception is propagated"
        notThrown(Exception)
        
        and: "fileExists was attempted but deleteFile was not called"
        1 * mockFileStoragePort.fileExists(film.id) >> { throw new RuntimeException("Storage unavailable") }
        0 * mockFileStoragePort.deleteFile(_)
    }
    
    def "should delete film from database when file deletion throws IOException"() {
        given: "a film in the repository"
        def film = Film.create("Test Film", "Director", 2024)
        filmRepository.save(film)
        
        and: "a mock file storage port that throws IOException on delete"
        def mockFileStoragePort = Mock(FileStoragePort)
        mockFileStoragePort.fileExists(film.id) >> true
        mockFileStoragePort.deleteFile(film.id) >> { throw new IOException("Disk I/O error") }
        
        and: "use case with mock file storage"
        def useCaseWithMock = new DeleteFilmUseCase(
            filmRepository,
            filmRepository,
            mockFileStoragePort
        )
        
        and: "a delete command"
        def command = new DeleteFilmCommand(film.id)
        
        when: "deleting the film"
        useCaseWithMock.delete(command)
        
        then: "film is still deleted from repository"
        filmRepository.findById(film.id).isEmpty()
        filmRepository.size() == 0
        
        and: "no exception is propagated to caller"
        notThrown(Exception)
    }
}
