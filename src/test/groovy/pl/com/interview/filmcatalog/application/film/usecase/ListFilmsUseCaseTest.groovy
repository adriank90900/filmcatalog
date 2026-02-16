package pl.com.interview.filmcatalog.application.film.usecase

import pl.com.interview.filmcatalog.application.film.command.ListFilmsCommand
import pl.com.interview.filmcatalog.application.film.port.out.LoadFilmPort
import pl.com.interview.filmcatalog.application.film.usecase.ListFilmsUseCase
import pl.com.interview.filmcatalog.domain.film.model.Film
import pl.com.interview.filmcatalog.domain.film.model.Ranking
import spock.lang.Specification
import spock.lang.Subject
import spock.lang.Unroll

class ListFilmsUseCaseTest extends Specification {

    LoadFilmPort loadFilmPort = Mock()

    @Subject
    ListFilmsUseCase useCase = new ListFilmsUseCase(loadFilmPort)

    @Unroll
    def "list(): sortBy='#sortBy', dir='#dir' -> sortedBy=#expectedSortedBy; uses #expectedLoad port; asc=#expectedAsc"() {
        given:
        def command = new ListFilmsCommand(sortBy, dir)

        when:
        def result = useCase.list(command)

        then: "deleguje do właściwego portu i nie robi innych interakcji"
        if (expectedLoad == 'ranking') {
            1 * loadFilmPort.loadAllOrderByRankingDesc() >> portFilms
            0 * loadFilmPort.loadAllOrderByFileSizeDesc()
        } else {
            1 * loadFilmPort.loadAllOrderByFileSizeDesc() >> portFilms
            0 * loadFilmPort.loadAllOrderByRankingDesc()
        }
        0 * _

        and: "zwraca poprawne metadata + zachowuje kolejność (desc) / odwraca (asc)"
        result.sortedBy() == expectedSortedBy
        result.films().size() == portFilms.size()
        assertRankingsOrdered(result.films()*.ranking(), expectedAsc)

        where:
        sortBy       | dir       || expectedLoad | expectedSortedBy | expectedAsc | portFilms
        ' RANKING '  | 'DESC'    || 'ranking'    | 'ranking-desc'   | false       | filmsByRankingDesc()
        '   '        | 'asc'     || 'ranking'    | 'ranking-asc'    | true        | filmsByRankingDesc()
        'size'       | 'desc'    || 'size'       | 'size-desc'      | false       | filmsBySizeDesc()
        ' Size '     | ' ASC '   || 'size'       | 'size-asc'       | true        | filmsBySizeDesc()
        null         | null      || 'ranking'    | 'ranking-desc'   | false       | []
    }

    def "list(): propaguje wyjątek rzucony przez LoadFilmPort"() {
        given:
        def command = new ListFilmsCommand('ranking', 'desc')
        def portException = new RuntimeException('DB down')

        when:
        useCase.list(command)

        then:
        1 * loadFilmPort.loadAllOrderByRankingDesc() >> { throw portException }
        0 * loadFilmPort.loadAllOrderByFileSizeDesc()
        0 * _
        def ex = thrown(RuntimeException)
        ex.is(portException)
    }

    private static void assertRankingsOrdered(List rankings, boolean asc) {
        for (int i = 0; i < rankings.size() - 1; i++) {
            assert asc ? rankings[i] <= rankings[i + 1] : rankings[i] >= rankings[i + 1]
        }
    }

    private static List<Film> filmsByRankingDesc() {
        [
            filmWithRanking('A', 100),
            filmWithRanking('B', 90),
            filmWithRanking('C', 80),
        ]
    }

    private static List<Film> filmsBySizeDesc() {
        [
            filmWithFileAndRanking('Big', 30, 3_000_000L),
            filmWithFileAndRanking('Mid', 20, 2_000_000L),
            filmWithFileAndRanking('Small', 10, 1_000_000L),
        ]
    }

    private static Film filmWithRanking(String suffix, int ranking) {
        def film = Film.create("Film ${suffix}", "Director ${suffix}", 2020)
        film.updateRanking(Ranking.of(ranking))
        return film
    }

    private static Film filmWithFileAndRanking(String suffix, int ranking, long size) {
        def film = filmWithRanking(suffix, ranking)
        film.attachFile("${suffix}.mp4", "video/mp4", size)
        film.setFilePath("path/${suffix}.mp4")
        return film
    }
}
