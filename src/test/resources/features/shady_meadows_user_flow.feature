Feature: Shady Meadows B&B End-to-End Navigation, Room booking, and Contact Form Validation
  As a vistor to Shady Meadows B&B
  I want to check availability, inspect a random room reservation, return home, and validate the contact form
  So that core navigation, redirection, and form-validation behaviors are verified

  # Known failure in Action 9: live contact API returns 8 validation messages instead of 9
  @known
  Scenario: Complete the 9-step Shady Meadows B&B user flow
    Given the user is on the Shady Meadows B&B main page
    # Action 1
    When the user clicks the 'Book Now' button
    Then the page state changes to show the booking section
    # Action 2
    When the user clicks the 'Check Availability' button
    Then the 'Our Rooms' section displays at least 1 available room card
    And each displayed room card contains:
      | Element     | Expectation                          |
      | Image       | Visible                              |
      | Title       | Non-empty text                       |
      | Description | Non-empty text                       |
      | Price       | Matches format "£<amount> per night" |
      | Book button | Enabled "Book now" button            |
    # Action 3
    When the user scrolls down to the 'Our Location' section
    Then the 'Our Rooms' section is no longer visible in the viewport
    # Action 4
    When the user scrolls back up
    Then the 'Our Rooms' section is visible in the viewport again
    # Action 5
    When the user clicks 'Book now' on a randomly selected room card
    Then the browser remains in the same window/tab
    And the user is redirected to the reservation page with a room description and a reserve now button
    # Action 6
    When the user navigates back using the browser Back button
    Then the user returns to booking section of the main page
    And the 'Our Rooms' section remains available and visible
    # Action 7
    When the user clicks the 'Shady Meadows B&B' logo in the header
    Then the page state returns to the main page with its expected elements visible
    # Action 8
    When the user clicks 'Contact' in the top navigation menu
    Then the Contact form ('Send Us a Message') is visible
    # Action 9
    When the user clicks 'Submit' with all Contact form fields empty
    And the user scrolls down to the validation error alert
    Then the last displayed validation message is non-empty and belongs to the expected validation message set:
      | Message                                         |
      | Name may not be blank                           |
      | Email may not be blank                          |
      | Phone may not be blank                          |
      | Phone must be between 11 and 21 characters.     |
      | Subject may not be blank                        |
      | Subject must be between 5 and 100 characters.   |
      | Message may not be blank                        |
      | Message must be between 20 and 2000 characters. |
      | Message may not be blank                        |
    And 9 validation messages are displayed