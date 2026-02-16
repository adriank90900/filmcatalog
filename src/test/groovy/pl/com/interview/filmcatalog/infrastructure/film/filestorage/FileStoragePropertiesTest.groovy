package pl.com.interview.filmcatalog.infrastructure.film.filestorage

import pl.com.interview.filmcatalog.infrastructure.filestorage.FileStorageProperties
import spock.lang.Specification

class FileStoragePropertiesTest extends Specification {
    
    def "should create properties with location"() {
        given: "a storage location"
        def location = "/tmp/storage"
        
        when: "creating properties"
        def properties = new FileStorageProperties()
        properties.location = location
        
        then: "properties has correct location"
        properties.location == location
    }
}
