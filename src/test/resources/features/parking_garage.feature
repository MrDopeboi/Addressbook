# Filename: parking_garage.feature
# Author:   Stephen Ajuebor & Abban Kelvin Kwabena
# Date:     Apr 04, 2026
# Description: Acceptance tests for the Parking Garage Fee Calculator.
#              Covers all business rules: free period, flat rate, hourly rate,
#              daily maximum, lost ticket, weekend surcharge, premium discount,
#              multiple vehicles, and input validation.

Feature: Parking Garage Fee Calculator
  As a parking garage operator
  I want the system to calculate parking fees accurately
  So that each vehicle is charged the correct amount based on current rules

  # ------------------------------------------------------------
  # Free period — first 30 minutes at no charge
  # ------------------------------------------------------------

  Scenario Outline: Parking within the free period incurs no charge
    When a vehicle parks for <Hours> hours and <Minutes> minutes
    Then the parking fee should be $0.00

    Examples:
      | Hours | Minutes |
      | 0     | 0       |
      | 0     | 15      |
      | 0     | 30      |

  # ------------------------------------------------------------
  # Flat rate — more than 30 minutes up to 2 hours: $5.00
  # ------------------------------------------------------------

  Scenario Outline: Parking between 31 minutes and 2 hours costs the flat rate
    When a vehicle parks for <Hours> hours and <Minutes> minutes
    Then the parking fee should be $5.00

    Examples:
      | Hours | Minutes |
      | 0     | 31      |
      | 1     | 0       |
      | 1     | 30      |
      | 2     | 0       |

  # ------------------------------------------------------------
  # Hourly rate — $2 per hour (partial hours rounded up) after 2 hours
  # ------------------------------------------------------------

  Scenario Outline: Parking beyond 2 hours incurs an additional hourly charge
    When a vehicle parks for <Hours> hours and <Minutes> minutes
    Then the parking fee should be $<Fee>

    Examples:
      | Hours | Minutes | Fee   |
      | 2     | 1       | 7.00  |
      | 3     | 0       | 7.00  |
      | 3     | 30      | 9.00  |
      | 4     | 0       | 9.00  |
      | 5     | 0       | 11.00 |
      | 7     | 0       | 15.00 |

  # ------------------------------------------------------------
  # Daily maximum — charge is capped at $20.00
  # ------------------------------------------------------------

  Scenario Outline: Parking fee is capped at the $20.00 daily maximum
    When a vehicle parks for <Hours> hours and <Minutes> minutes
    Then the parking fee should be $20.00

    Examples:
      | Hours | Minutes |
      | 9     | 30      |
      | 12    | 0       |
      | 24    | 0       |

  # ------------------------------------------------------------
  # Lost ticket — flat fee of $25.00 regardless of duration
  # ------------------------------------------------------------

  Scenario: A lost ticket results in the flat lost-ticket fee
    When a vehicle presents a lost ticket
    Then the parking fee should be $25.00

  Scenario: Lost ticket fee overrides any duration-based calculation
    When a vehicle presents a lost ticket after parking for 1 hours and 0 minutes
    Then the parking fee should be $25.00

  # ------------------------------------------------------------
  # Weekend surcharge — extra $3.00 on Saturdays and Sundays
  # ------------------------------------------------------------

  Scenario Outline: Weekend parking adds a $3.00 surcharge to the base fee
    Given it is a weekend day
    When a vehicle parks for <Hours> hours and <Minutes> minutes
    Then the parking fee should be $<Fee>

    Examples:
      | Hours | Minutes | Fee   |
      | 0     | 45      | 8.00  |
      | 2     | 0       | 8.00  |
      | 3     | 0       | 10.00 |

  Scenario: Weekend surcharge does not apply on weekdays
    Given it is a weekday
    When a vehicle parks for 1 hours and 0 minutes
    Then the parking fee should be $5.00

  # ------------------------------------------------------------
  # Premium member discount — 10% off the final fee
  # ------------------------------------------------------------

  Scenario Outline: A premium member receives a 10% discount on their fee
    Given the customer is a premium member
    When a vehicle parks for <Hours> hours and <Minutes> minutes
    Then the parking fee should be $<Fee>

    Examples:
      | Hours | Minutes | Fee  |
      | 1     | 0       | 4.50 |
      | 3     | 0       | 6.30 |

  Scenario: Premium discount applies on top of the weekend surcharge
    Given the customer is a premium member
    And it is a weekend day
    When a vehicle parks for 1 hours and 0 minutes
    Then the parking fee should be $7.20

  # ------------------------------------------------------------
  # Multiple vehicles — individual fees and grand total
  # ------------------------------------------------------------

  Scenario: The system calculates a grand total across multiple vehicles
    When the following vehicles are processed:
      | Vehicle   | Hours | Minutes | Weekend | Premium | LostTicket |
      | Vehicle 1 | 0     | 45      | false   | false   | false      |
      | Vehicle 2 | 3     | 0       | false   | false   | false      |
      | Vehicle 3 | 0     | 20      | false   | false   | false      |
    Then the individual fees should be:
      | Vehicle   | Fee  |
      | Vehicle 1 | 5.00 |
      | Vehicle 2 | 7.00 |
      | Vehicle 3 | 0.00 |
    And the grand total should be $12.00

  Scenario: Grand total accounts for a mix of discounts and surcharges
    When the following vehicles are processed:
      | Vehicle   | Hours | Minutes | Weekend | Premium | LostTicket |
      | Vehicle 1 | 1     | 0       | false   | true    | false      |
      | Vehicle 2 | 0     | 0       | false   | false   | true       |
      | Vehicle 3 | 2     | 0       | true    | false   | false      |
    Then the grand total should be $37.50

  # ------------------------------------------------------------
  # Input validation — no negative or invalid inputs
  # ------------------------------------------------------------

  Scenario: Negative hours are rejected as invalid input
    When a vehicle attempts to park for -1 hours and 0 minutes
    Then the system should raise an invalid input error

  Scenario: Negative minutes are rejected as invalid input
    When a vehicle attempts to park for 0 hours and -30 minutes
    Then the system should raise an invalid input error

  Scenario: Minutes value above 59 is rejected as invalid input
    When a vehicle attempts to park for 1 hours and 75 minutes
    Then the system should raise an invalid input error
