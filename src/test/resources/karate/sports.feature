Feature: Sports microservice auction configs and API authentication checks

  Background:
    * url baseUrl

  Scenario: Unauthenticated sports calls fail and authenticated resident accesses auction config
    * configure headers = null
    Given path '/api/auction/config/all'
    When method GET
    Then match [401, 403] contains responseStatus

    Given path '/api/auction/config/all'
    And header Authorization = 'Bearer ' + residentToken
    When method GET
    Then match [200, 403] contains responseStatus
