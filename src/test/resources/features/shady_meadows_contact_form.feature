Feature: Shady Meadows B&B Contact Form

  Background:
    Given the user is on the Contact form at "https://automationintesting.online/#contact"

  @positive @smoke
  Scenario Outline: Accept valid Contact form submissions at length boundaries
    When the user enters the following values into the "Send Us a Message" form:
      | Field   | Value     |
      | Name    | <name>    |
      | Email   | <email>   |
      | Phone   | <phone>   |
      | Subject | <subject> |
      | Message | <message> |
    And the user clicks the 'Submit' button
    Then a confirmation message is displayed for the submitted inquiry

    Examples: Exact minimum and maximum lengths
      | case                  | name       | email            | phone                 | subject        | message              |
      | Minimum valid lengths | Alex Smith | alex@example.com | 01234567890           | Hello          | This message has 20! |
      | Maximum valid lengths | Alex Smith | alex@example.com | 012345678901234567890 | <repeat_a_100> | <repeat_a_2000>      |

  @negative
  Scenario Outline: Validate individual field errors on the Contact form
    When the user enters the following values into the "Send Us a Message" form:
      | Field   | Value     |
      | Name    | <name>    |
      | Email   | <email>   |
      | Phone   | <phone>   |
      | Subject | <subject> |
      | Message | <message> |
    And the user clicks the 'Submit' button
    And the user scrolls down to the validation error alert
    Then the validation error alert contains '<expected_error>'

    @blank
    Examples: Required fields left blank
      | case          | name       | email            | phone       | subject       | message                                        | expected_error           |
      | Blank name    |            | alex@example.com | 01234567890 | Booking query | Hello, I have a question about booking a room. | Name may not be blank    |
      | Blank email   | Alex Smith |                  | 01234567890 | Booking query | Hello, I have a question about booking a room. | Email may not be blank   |
      | Blank phone   | Alex Smith | alex@example.com |             | Booking query | Hello, I have a question about booking a room. | Phone may not be blank   |
      | Blank subject | Alex Smith | alex@example.com | 01234567890 |               | Hello, I have a question about booking a room. | Subject may not be blank |
      | Blank message | Alex Smith | alex@example.com | 01234567890 | Booking query |                                                | Message may not be blank |

    @length
    Examples: Field length boundaries (just below min and above max)
      | case              | name       | email            | phone                  | subject        | message              | expected_error                                  |
      | Phone 10 chars    | Alex Smith | alex@example.com | 1234567890             | Booking query  | Hello, I have a question about booking a room. | Phone must be between 11 and 21 characters.     |
      | Phone 22 chars    | Alex Smith | alex@example.com | 0123456789012345678901 | Booking query  | Hello, I have a question about booking a room. | Phone must be between 11 and 21 characters.     |
      | Subject 4 chars   | Alex Smith | alex@example.com | 01234567890            | Test           | Hello, I have a question about booking a room. | Subject must be between 5 and 100 characters.   |
      | Subject 101 chars | Alex Smith | alex@example.com | 01234567890            | <repeat_a_101> | Hello, I have a question about booking a room. | Subject must be between 5 and 100 characters.   |
      | Message 19 chars  | Alex Smith | alex@example.com | 01234567890            | Booking query  | Too short a message                            | Message must be between 20 and 2000 characters. |
      | Message 2001 chars| Alex Smith | alex@example.com | 01234567890            | Booking query  | <repeat_a_2001>| Message must be between 20 and 2000 characters. |