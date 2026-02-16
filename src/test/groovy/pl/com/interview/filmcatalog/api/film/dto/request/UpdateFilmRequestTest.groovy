package pl.com.interview.filmcatalog.api.film.dto.request

import jakarta.validation.Validation
import jakarta.validation.Validator
import spock.lang.Specification

class UpdateFilmRequestTest extends Specification {
    
    Validator validator
    
    def setup() {
        def factory = Validation.buildDefaultValidatorFactory()
        validator = factory.getValidator()
    }
    
    def "should create valid update request with all fields"() {
        given: "a valid request with all fields"
        def request = new UpdateFilmRequest("Updated Film", "Updated Director", 2024)
        
        when: "validating"
        def violations = validator.validate(request)
        
        then: "no violations"
        violations.isEmpty()
    }
    
    def "should allow null fields for partial update"() {
        given: "a request with null fields"
        def request = new UpdateFilmRequest(null, null, null)
        
        when: "validating"
        def violations = validator.validate(request)
        
        then: "no violations as nulls mean don't update"
        violations.isEmpty()
    }
    
    def "should fail validation when title exceeds max length"() {
        given: "a request with too long title"
        def longTitle = "a" * 301
        def request = new UpdateFilmRequest(longTitle, "Test Director", 2024)
        
        when: "validating"
        def violations = validator.validate(request)
        
        then: "validation fails"
        !violations.isEmpty()
        violations.any { it.message == "Title must not exceed 300 characters" }
    }
    
    def "should fail validation when production year is too low"() {
        given: "a request with invalid production year"
        def request = new UpdateFilmRequest("Test Film", "Test Director", 1887)
        
        when: "validating"
        def violations = validator.validate(request)
        
        then: "validation fails"
        !violations.isEmpty()
        violations.any { it.message == "Production year must be at least 1888" }
    }
    
    def "should fail validation when production year is too high"() {
        given: "a request with invalid production year"
        def request = new UpdateFilmRequest("Test Film", "Test Director", 2101)
        
        when: "validating"
        def violations = validator.validate(request)
        
        then: "validation fails"
        !violations.isEmpty()
        violations.any { it.message == "Production year must not exceed 2100" }
    }
}
