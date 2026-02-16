package pl.com.interview.filmcatalog.domain.film.model

import pl.com.interview.filmcatalog.domain.film.model.UserRating
import spock.lang.Specification

class UserRatingTest extends Specification {
    
    def "should have all user ratings"() {
        expect: "all ratings exist"
        UserRating.values().length == 3
        UserRating.POOR != null
        UserRating.GOOD != null
        UserRating.OUTSTANDING != null
    }
    
    def "should convert from string"() {
        expect: "string conversion works"
        UserRating.valueOf("POOR") == UserRating.POOR
        UserRating.valueOf("GOOD") == UserRating.GOOD
        UserRating.valueOf("OUTSTANDING") == UserRating.OUTSTANDING
    }
}
