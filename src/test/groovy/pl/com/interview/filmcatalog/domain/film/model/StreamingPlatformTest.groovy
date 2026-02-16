package pl.com.interview.filmcatalog.domain.film.model

import pl.com.interview.filmcatalog.domain.film.model.StreamingPlatform
import spock.lang.Specification

class StreamingPlatformTest extends Specification {
    
    def "should have all streaming platforms"() {
        expect: "all platforms exist"
        StreamingPlatform.values().length == 4
        StreamingPlatform.NETFLIX != null
        StreamingPlatform.HBO != null
        StreamingPlatform.DISNEY != null
        StreamingPlatform.YOUTUBE != null
    }
    
    def "should convert from string"() {
        expect: "string conversion works"
        StreamingPlatform.valueOf("NETFLIX") == StreamingPlatform.NETFLIX
        StreamingPlatform.valueOf("HBO") == StreamingPlatform.HBO
        StreamingPlatform.valueOf("DISNEY") == StreamingPlatform.DISNEY
        StreamingPlatform.valueOf("YOUTUBE") == StreamingPlatform.YOUTUBE
    }
}
