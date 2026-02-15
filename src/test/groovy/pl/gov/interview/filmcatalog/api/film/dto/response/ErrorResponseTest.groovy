package pl.com.interview.filmcatalog.api.film.dto.response

import spock.lang.Specification

class ErrorResponseTest extends Specification {
    
    def "should create error response"() {
        given: "error code and message"
        def code = "ERROR_CODE"
        def message = "Error message"
        
        when: "creating error response"
        def response = new ErrorResponse(code, message)
        
        then: "response has correct values"
        response.code() == code
        response.message() == message
    }
}
