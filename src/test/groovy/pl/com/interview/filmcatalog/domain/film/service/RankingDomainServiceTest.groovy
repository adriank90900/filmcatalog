package pl.com.interview.filmcatalog.domain.film.service

import pl.com.interview.filmcatalog.domain.film.model.Film
import pl.com.interview.filmcatalog.domain.film.model.ProductionType
import pl.com.interview.filmcatalog.domain.film.model.StreamingPlatform
import pl.com.interview.filmcatalog.domain.film.model.UserRating
import pl.com.interview.filmcatalog.domain.film.service.RankingDomainService
import spock.lang.Specification
import spock.lang.Unroll

class RankingDomainServiceTest extends Specification {

    private final RankingDomainService service = new RankingDomainService()

    @Unroll
    def "should calculate ranking = #expected for #caseDescription"() {
        given: "film aggregate created and enriched only via public API"
        def film = Film.create("Title", "Director", 2024, sizeBytes)
        film.updateDigiKatData(productionType, platforms, userRating)

        expect:
        service.calculateRanking(film).value == expected

        where:
        caseDescription                                        | sizeBytes      | productionType               | platforms                                        | userRating              || expected
        "small foreign film (base bonus only)"                 | 150_000_000L   | ProductionType.FOREIGN       | [] as Set                                        | UserRating.GOOD         || 100
        "large foreign film (no bonuses)"                      | 300_000_000L   | ProductionType.FOREIGN       | [] as Set                                        | UserRating.GOOD         || 0
        "small Polish PISF production (+polish bonus)"         | 150_000_000L   | ProductionType.POLISH_PISF   | [] as Set                                        | UserRating.GOOD         || 300
        "small Polish OTHER on Netflix + outstanding (mix)"    | 180_000_000L   | ProductionType.POLISH_OTHER  | [StreamingPlatform.NETFLIX] as Set               | UserRating.OUTSTANDING  || 350
        "large foreign on Netflix cannot go below zero (clamp)"| 500_000_000L   | ProductionType.FOREIGN       | [StreamingPlatform.NETFLIX] as Set               | UserRating.POOR         || 0
    }

    def "should throw IllegalArgumentException for null film"() {
        when:
        service.calculateRanking(null)

        then:
        def ex = thrown(IllegalArgumentException)
        ex.message == "Film cannot be null"
    }
}
