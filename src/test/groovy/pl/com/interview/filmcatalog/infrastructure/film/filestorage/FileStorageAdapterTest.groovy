package pl.com.interview.filmcatalog.infrastructure.film.filestorage

import java.nio.file.Files
import java.nio.file.Path
import java.nio.file.attribute.AclEntry
import java.nio.file.attribute.AclEntryPermission
import java.nio.file.attribute.AclEntryType
import java.nio.file.attribute.AclFileAttributeView
import pl.com.interview.filmcatalog.infrastructure.filestorage.FileStorageAdapter
import pl.com.interview.filmcatalog.infrastructure.filestorage.FileStorageException
import pl.com.interview.filmcatalog.infrastructure.filestorage.FileStorageProperties
import spock.lang.Specification
import spock.lang.TempDir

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

    def "init should throw FileStorageException when storage location cannot be created"() {
        given: "a storage location path that is actually an existing regular file"
        def blockingFile = tempDir.resolve("blocked-location")
        Files.createFile(blockingFile)

        and: "properties pointing to a child of that file (Files.createDirectories will fail)"
        def badProperties = new FileStorageProperties()
        badProperties.location = blockingFile.resolve("subdir").toString()
        def badAdapter = new FileStorageAdapter(badProperties)

        when: "initializing the adapter"
        badAdapter.init()

        then: "FileStorageException is thrown wrapping the IOException"
        def ex = thrown(FileStorageException)
        ex.message == "Could not initialize storage location"
        ex.cause instanceof IOException
    }

    def "storeFile should throw FileStorageException when InputStream throws IOException"() {
        given: "a film id and an InputStream that throws IOException on read"
        def filmId = UUID.randomUUID()
        def brokenStream = new InputStream() {
            @Override
            int read() throws IOException {
                throw new IOException("simulated read failure")
            }

            @Override
            int read(byte[] b, int off, int len) throws IOException {
                throw new IOException("simulated read failure")
            }
        }

        when: "storing the file with the broken stream"
        adapter.storeFile(filmId, brokenStream, "test-film.mp4")

        then: "FileStorageException is thrown wrapping the IOException"
        def ex = thrown(FileStorageException)
        ex.message == "Failed to store file for film: " + filmId
        ex.cause instanceof IOException
    }

    def "retrieveFile should throw FileStorageException when IO error occurs during file listing"() {
        given: "a regular file (not a directory) at the filmId path so Files.list throws NotDirectoryException"
        def filmId = UUID.randomUUID()
        def filmPath = tempDir.resolve(filmId.toString())
        Files.createFile(filmPath)

        when: "retrieving the file"
        adapter.retrieveFile(filmId)

        then: "FileStorageException is thrown wrapping the IOException"
        def ex = thrown(FileStorageException)
        ex.message == "Failed to retrieve file for film: " + filmId
        ex.cause instanceof IOException
    }

    def "deleteFile should throw FileStorageException when Files.walk throws IOException"() {
        given: "a regular file (not a directory) at the filmId path"
        def filmId = UUID.randomUUID()

        and: "rootLocation is set to point to a location where resolve returns a non-walkable path"
        def brokenRoot = tempDir.resolve("broken-root")
        Files.createDirectories(brokenRoot)
        def filmPath = brokenRoot.resolve(filmId.toString())
        Files.createFile(filmPath)

        def badProperties = new FileStorageProperties()
        badProperties.location = brokenRoot.toString()
        def badAdapter = new FileStorageAdapter(badProperties)
        badAdapter.init()

        Files.delete(filmPath)
        Files.createDirectories(filmPath)
        Files.write(filmPath.resolve("dummy.mp4"), "content".bytes)

        def aclView = Files.getFileAttributeView(filmPath, AclFileAttributeView.class)
        if (aclView != null) {
            def owner = aclView.getOwner()
            def denyEntry = AclEntry.newBuilder()
                .setType(AclEntryType.DENY)
                .setPrincipal(owner)
                .setPermissions(AclEntryPermission.LIST_DIRECTORY,
                    AclEntryPermission.READ_DATA)
                .build()
            def acl = aclView.getAcl()
            acl.add(0, denyEntry)
            aclView.setAcl(acl)
        }

        when: "deleting the file"
        badAdapter.deleteFile(filmId)

        then: "FileStorageException is thrown wrapping the IOException"
        def ex = thrown(FileStorageException)
        ex.message == "Failed to delete file for film: " + filmId
        ex.cause instanceof IOException

        cleanup: "restore permissions so temp dir cleanup can succeed"
        if (aclView != null) {
            try {
                def acl = aclView.getAcl()
                if (acl.size() > 0) {
                    acl.remove(0)
                    aclView.setAcl(acl)
                }
            } catch (Exception ignored) {}
        }
    }
}
