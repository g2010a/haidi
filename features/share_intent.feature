Feature: Share Intent Receiver
  As a user
  I want to share content from other apps to Haidi
  So that I can process it with my selected AI model

  Scenario: Share text from another app
    Given Haidi is installed on my device
    When I share text "Hello World" from another app
    Then Haidi appears in the share sheet
    And I can select Haidi as the share target
    And the ShareReceiverActivity displays the intent content
    And the action shows "android.intent.action.SEND"
    And the MIME type shows "text/plain"
    And the extras show "android.intent.extra.TEXT" = "Hello World"

  Scenario: Share image from Gallery
    Given Haidi is installed on my device
    When I share an image from Gallery
    Then Haidi appears in the share sheet
    And I can select Haidi as the share target
    And the ShareReceiverActivity displays the intent content
    And the action shows "android.intent.action.SEND"
    And the MIME type shows "image/*"
    And the clip data shows the image URI

  Scenario: Share multiple images
    Given Haidi is installed on my device
    When I share multiple images from Gallery
    Then Haidi appears in the share sheet
    And I can select Haidi as the share target
    And the ShareReceiverActivity displays the intent content
    And the action shows "android.intent.action.SEND_MULTIPLE"
    And the clip data shows all image URIs

  Scenario: View intent content as text dump
    Given I have shared content to Haidi
    When the ShareScreen is displayed
    Then I see the intent action as text
    And I see the intent MIME type as text
    And I see all intent extras as formatted key-value pairs
    And I see the clip data URIs if present
