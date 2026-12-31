Feature: Travel microservice trips and itinerary API verification

  Background:
    * url baseUrl

  Scenario: Unauthenticated travel calls fail and authenticated resident lists trips
    * configure headers = null
    Given path '/api/trips'
    When method GET
    Then match [401, 403] contains responseStatus

    Given path '/api/trips'
    And header Authorization = 'Bearer ' + residentToken
    When method GET
    Then status 200
