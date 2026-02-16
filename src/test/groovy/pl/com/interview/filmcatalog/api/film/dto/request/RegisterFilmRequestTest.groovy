package pl.com.interview.filmcatalog.api.film.dto.request

import jakarta.validation.Validation
import jakarta.validation.Validator
import spock.lang.Specification

class RegisterFilmRequestTest extends Specification {
    
    Validator validator
    
    def setup() {
        def factory = Validation.buildDefaultValidatorFactory()
        validator = factory.getValidator()
    }
    
    def "should create valid request"() {
        given: "a valid request"
        def request = new RegisterFilmRequest("Test Film", "Test Director", 2024)
        
        when: "validating"
        def violations = validator.validate(request)
        
        then: "no violations"
        violations.isEmpty()
    }
    
    def "should fail validation when title is blank"() {
        given: "a request with blank title"
        def request = new RegisterFilmRequest("", "Test Director", 2024)
        
        when: "validating"
        def violations = validator.validate(request)
        
        then: "validation fails"
        !violations.isEmpty()
        violations.any { it.propertyPath.toString() == "title" }
        violations.any { it.message == "Title cannot be blank" }
    }
    
    def "should fail validation when director is blank"() {
        given: "a request with blank director"
        def request = new RegisterFilmRequest("Test Film", "", 2024)
        
        when: "validating"
        def violations = validator.validate(request)
        
        then: "validation fails"
        !violations.isEmpty()
        violations.any { it.propertyPath.toString() == "director" }
        violations.any { it.message == "Director cannot be blank" }
    }
    
    def "should fail validation when production year is null"() {
        given: "a request with null production year"
        def request = new RegisterFilmRequest("Test Film", "Test Director", null)
        
        when: "validating"
        def violations = validator.validate(request)
        
        then: "validation fails"
        !violations.isEmpty()
        violations.any { it.propertyPath.toString() == "productionYear" }
        violations.any { it.message == "Production year is required" }
    }
    
    def "should fail validation when production year is too low"() {
        given: "a request with year before 1888"
        def request = new RegisterFilmRequest("Test Film", "Test Director", 1800)
        
        when: "validating"
        def violations = validator.validate(request)
        
        then: "validation fails"
        !violations.isEmpty()
        violations.any { it.propertyPath.toString() == "productionYear" }
        violations.any { it.message == "Production year must be at least 1888" }
    }
    
    def "should fail validation when production year is too high"() {
        given: "a request with year after 2100"
        def request = new RegisterFilmRequest("Test Film", "Test Director", 2200)
        
        when: "validating"
        def violations = validator.validate(request)
        
        then: "validation fails"
        !violations.isEmpty()
        violations.any { it.propertyPath.toString() == "productionYear" }
        violations.any { it.message == "Production year must not exceed 2100" }
    }
    
    def "should fail validation when title exceeds max length"() {
        given: "a request with title longer than 300 characters"
        def longTitle = "a" * 301
        def request = new RegisterFilmRequest(longTitle, "Test Director", 2024)
        
        when: "validating"
        def violations = validator.validate(request)
        
        then: "validation fails"
        !violations.isEmpty()
        violations.any { it.propertyPath.toString() == "title" }
        violations.any { it.message == "Title must not exceed 300 characters" }
    }
    
    def "should fail validation when director exceeds max length"() {
        given: "a request with director longer than 200 characters"
        def longDirector = "a" * 201
        def request = new RegisterFilmRequest("Test Film", longDirector, 2024)
        
        when: "validating"
        def violations = validator.validate(request)
        
        then: "validation fails"
        !violations.isEmpty()
        violations.any { it.propertyPath.toString() == "director" }
        violations.any { it.message == "Director must not exceed 200 characters" }
    }
}
