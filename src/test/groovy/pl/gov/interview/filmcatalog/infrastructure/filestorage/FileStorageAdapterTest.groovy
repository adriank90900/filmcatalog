package pl.com.interview.filmcatalog.infrastructure.filestorage

import spock.lang.Specification
import spock.lang.TempDir

import java.nio.file.Files
import java.nio.file.Path

class FileStorageAdapterTest extends Specification {
    
    @TempDir
    Path tempDir
    
    FileStorageProperties properties
    FileStorageAdapter adapter
    
    def setup() {
        properties = new FileStorageProperties()
        properties.location = tempDir.toString()
        adapter = new FileStorageAdapter(properties)
        adapter.init()
    }
    
    def "should initialize storage location"() {
        when: "adapter is initialized"
        def initialized = Files.exists(tempDir)
        
        then: "storage directory exists"
        initialized
    }
    
    def "should store file for film"() {
        given: "a film id and file content"
        def filmId = UUID.randomUUID()
        def fileName = "test-film.mp4"
        def content = "test file content".bytes
        def inputStream = new ByteArrayInputStream(content)
        
        when: "storing the file"
        adapter.storeFile(filmId, inputStream, fileName)
        
        then: "file is stored in film directory"
        def filmDir = tempDir.resolve(filmId.toString())
        Files.exists(filmDir)
        
        and: "file exists with correct name"
        def storedFile = filmDir.resolve(fileName)
        Files.exists(storedFile)
        
        and: "file content is correct"
        Files.readAllBytes(storedFile) == content
    }
    
    def "should throw exception when storing null stream"() {
        given: "a film id and null stream"
        def filmId = UUID.randomUUID()
        
        when: "storing null stream"
        adapter.storeFile(filmId, null, "test.mp4")
        
        then: "exception is thrown"
        thrown(FileStorageException)
    }
    
    def "should retrieve stored file"() {
        given: "a stored file"
        def filmId = UUID.randomUUID()
        def fileName = "test-film.mp4"
        def content = "test file content".bytes
        def filmDir = tempDir.resolve(filmId.toString())
        Files.createDirectories(filmDir)
        Files.write(filmDir.resolve(fileName), content)
        
        when: "retrieving the file"
        def inputStream = adapter.retrieveFile(filmId)
        
        then: "file content is returned"
        inputStream.readAllBytes() == content
    }
    
    def "should throw exception when retrieving non-existent file"() {
        given: "a non-existent film id"
        def filmId = UUID.randomUUID()
        
        when: "retrieving file"
        adapter.retrieveFile(filmId)
        
        then: "exception is thrown"
        thrown(FileStorageException)
    }
    
    def "should delete film file and directory"() {
        given: "a stored file"
        def filmId = UUID.randomUUID()
        def fileName = "test-film.mp4"
        def filmDir = tempDir.resolve(filmId.toString())
        Files.createDirectories(filmDir)
        Files.write(filmDir.resolve(fileName), "content".bytes)
        
        when: "deleting the file"
        adapter.deleteFile(filmId)
        
        then: "film directory is deleted"
        !Files.exists(filmDir)
    }
    
    def "should handle deletion of non-existent file gracefully"() {
        given: "a non-existent film id"
        def filmId = UUID.randomUUID()
        
        when: "deleting file"
        adapter.deleteFile(filmId)
        
        then: "no exception is thrown"
        noExceptionThrown()
    }
    
    def "should check if file exists"() {
        given: "a stored file"
        def filmId = UUID.randomUUID()
        def filmDir = tempDir.resolve(filmId.toString())
        Files.createDirectories(filmDir)
        Files.write(filmDir.resolve("test.mp4"), "content".bytes)
        
        when: "checking existence"
        def exists = adapter.fileExists(filmId)
        
        then: "returns true"
        exists
    }
    
    def "should return false when file does not exist"() {
        given: "a non-existent film id"
        def filmId = UUID.randomUUID()
        
        when: "checking existence"
        def exists = adapter.fileExists(filmId)
        
        then: "returns false"
        !exists
    }
    
    def "should throw exception when no file found in directory"() {
        given: "a film directory without files"
        def filmId = UUID.randomUUID()
        def filmDir = tempDir.resolve(filmId.toString())
        Files.createDirectories(filmDir)
        
        when: "retrieving file"
        adapter.retrieveFile(filmId)
        
        then: "exception is thrown"
        thrown(FileStorageException)
    }
}
