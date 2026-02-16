package pl.com.interview.filmcatalog.integration.film.config

import pl.com.interview.filmcatalog.integration.digikat.config.DigiKatConfig
import spock.lang.Specification

class DigiKatConfigTest extends Specification {

    def "should create config with default values"() {
        when: "creating config"
        def config = new DigiKatConfig()

        then: "default values are set"
        config.mode == "mock"
        config.baseUrl == "https://digikat.pl"
        config.timeout == 5000
    }

    def "should set and get mode"() {
        given: "a config"
        def config = new DigiKatConfig()

        when: "setting mode"
        config.setMode("real")

        then: "mode is set"
        config.getMode() == "real"
    }

    def "should set and get base url"() {
        given: "a config"
        def config = new DigiKatConfig()

        when: "setting base url"
        config.setBaseUrl("https://custom-url.com")

        then: "base url is set"
        config.getBaseUrl() == "https://custom-url.com"
    }

    def "should set and get timeout"() {
        given: "a config"
        def config = new DigiKatConfig()

        when: "setting timeout"
        config.setTimeout(10000)

        then: "timeout is set"
        config.getTimeout() == 10000
    }

    def "should allow changing all properties"() {
        given: "a config"
        def config = new DigiKatConfig()

        when: "changing all properties"
        config.setMode("real")
        config.setBaseUrl("https://test.digikat.pl")
        config.setTimeout(3000)

        then: "all properties are updated"
        config.getMode() == "real"
        config.getBaseUrl() == "https://test.digikat.pl"
        config.getTimeout() == 3000
    }
}
