Feature: Defuse an Exploding Kitten

  Scenario Outline: A player draws an Exploding Kitten and successfully defuses it
    Given player<playerIdx> has a DEFUSE card
    And the top card of the deck is an EXPLODING_KITTEN with deck size <deckSize>
    When player<playerIdx> draws the EXPLODING_KITTEN
    And player<playerIdx> plays the DEFUSE card and chooses to insert it at position <insertIndex> in the deck
    Then the EXPLODING_KITTEN should be placed at position <insertIndex>
    And player<playerIdx> should no longer have a DEFUSE card
    And player<playerIdx> should remain alive

    Examples:
      | deckSize | playerIdx | insertIndex  |
      | 20       | 0         | 0            |
      | 10       | 1         | 9            |
      | 10       | 2         | 1            |



  Scenario: A player draws an Exploding Kitten without a DEFUSE card
    Given player0 has no DEFUSE card
    And the top card of the deck is an EXPLODING_KITTEN
    When player0 draws the EXPLODING_KITTEN and cannot use DEFUSE
    Then player0 should die


  Scenario Outline:Inserting Exploding Kitten at invalid index should throw exception
    Given player<playerIdx> has a DEFUSE card
    And the top card of the deck is an EXPLODING_KITTEN with deck size <deckSize>
    When player<playerIdx> draws the EXPLODING_KITTEN
    And plays the DEFUSE card and insert the EXPLODING_KITTEN at position <insertIndex> should throw an exception

    Examples:
      | playerIdx | deckSize | insertIndex |
      | 0         | 10       | 10          |
      | 0         | 10       | -1          |
      | 1         | 5        | 6           |
      | 2         | 7        | -3          |