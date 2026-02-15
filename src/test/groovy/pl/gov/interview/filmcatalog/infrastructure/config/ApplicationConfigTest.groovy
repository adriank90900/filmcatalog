package pl.com.interview.filmcatalog.infrastructure.config

import pl.com.interview.filmcatalog.domain.film.service.RankingDomainService
import spock.lang.Specification

class ApplicationConfigTest extends Specification {

    def "should create ranking domain service bean"() {
        given: "application config"
        def config = new ApplicationConfig()

        when: "creating ranking service bean"
        def service = config.rankingDomainService()

        then: "service is created"
        service != null
        service instanceof RankingDomainService
    }

    def "should create new instance each time"() {
        given: "application config"
        def config = new ApplicationConfig()

        when: "creating two instances"
        def service1 = config.rankingDomainService()
        def service2 = config.rankingDomainService()

        then: "each instance is different (not singleton in this test)"
        service1 != null
        service2 != null
        service1 !== service2
    }
}
