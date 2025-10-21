Feature: Use X-ray and then attempt to steal a card with Cat Pair

  Scenario: A player uses X-ray and then Cat Pair to gain strategic info and steal
    Given player0 has an X-ray card and two CAT_ONE cards
    And player1 has cards ATTACK, SKIP, and SHUFFLE
    When player0 uses X-ray on player1
    Then player0 sees that the first card is ATTACK
    When player0 plays Cat Pair to steal a card from player1
    Then player0 should have one more card in hand
    And the stolen card should be one of ATTACK, SKIP, or SHUFFLE
    And player1 should have one fewer card