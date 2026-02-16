package pl.com.interview.filmcatalog.api.film.dto.response

import spock.lang.Specification

class ErrorResponseTest extends Specification {
    
    def "should create error response with traceId"() {
        given: "error code, message and traceId"
        def code = "ERROR_CODE"
        def message = "Error message"
        def traceId = "abc-123-def"
        
        when: "creating error response"
        def response = new ErrorResponse(code, message, traceId)
        
        then: "response has correct values"
        response.code() == code
        response.message() == message
        response.traceId() == traceId
        response.timestamp() != null
    }
}
