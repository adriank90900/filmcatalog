package pl.com.interview.filmcatalog.api.film.dto.request

import jakarta.validation.Validation
import jakarta.validation.Validator
import spock.lang.Specification

class SendCriticScoreRequestTest extends Specification {
    
    Validator validator
    
    def setup() {
        def factory = Validation.buildDefaultValidatorFactory()
        validator = factory.getValidator()
    }
    
    def "should create valid request"() {
        given: "a valid request"
        def request = new SendCriticScoreRequest(75)
        
        when: "validating"
        def violations = validator.validate(request)
        
        then: "no violations"
        violations.isEmpty()
    }
    
    def "should access critic score component"() {
        given: "a valid request"
        def request = new SendCriticScoreRequest(85)
        
        when: "accessing critic score"
        def score = request.criticScore()
        
        then: "correct value returned"
        score == 85
    }
    
    def "should fail validation when critic score is null"() {
        given: "a request with null critic score"
        def request = new SendCriticScoreRequest(null)
        
        when: "validating"
        def violations = validator.validate(request)
        
        then: "validation fails"
        !violations.isEmpty()
        violations.any { it.propertyPath.toString() == "criticScore" }
        violations.any { it.message == "Critic score must not be null" }
    }
    
    def "should fail validation when critic score is below 0"() {
        given: "a request with negative critic score"
        def request = new SendCriticScoreRequest(-1)
        
        when: "validating"
        def violations = validator.validate(request)
        
        then: "validation fails"
        !violations.isEmpty()
        violations.any { it.propertyPath.toString() == "criticScore" }
        violations.any { it.message == "Critic score must be at least 0" }
    }
    
    def "should fail validation when critic score is above 100"() {
        given: "a request with critic score above 100"
        def request = new SendCriticScoreRequest(101)
        
        when: "validating"
        def violations = validator.validate(request)
        
        then: "validation fails"
        !violations.isEmpty()
        violations.any { it.propertyPath.toString() == "criticScore" }
        violations.any { it.message == "Critic score must be at most 100" }
    }
    
    def "should pass validation with critic score 0"() {
        given: "a request with boundary critic score"
        def request = new SendCriticScoreRequest(0)
        
        when: "validating"
        def violations = validator.validate(request)
        
        then: "no violations"
        violations.isEmpty()
    }
    
    def "should pass validation with critic score 100"() {
        given: "a request with boundary critic score"
        def request = new SendCriticScoreRequest(100)
        
        when: "validating"
        def violations = validator.validate(request)
        
        then: "no violations"
        violations.isEmpty()
    }
}
