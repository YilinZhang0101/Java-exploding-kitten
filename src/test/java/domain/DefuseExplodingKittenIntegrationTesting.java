package domain;

import domain.*;
import io.cucumber.java.en.*;

import static org.junit.jupiter.api.Assertions.*;

import java.util.*;

public class DefuseExplodingKittenIntegrationTesting {
	private Player[] players;
	private Deck deck;
	private Game game;
	private Card drawnCard;
	private int playerIdx;

	@Given("player{int} has a DEFUSE card")
	public void player_has_a_defuse_card(Integer idx) {
		playerIdx = idx;
		Instantiator instantiator = new Instantiator();
		players = new Player[]{
				new Player(0, "Player0", instantiator),
				new Player(1, "Player1", instantiator),
				new Player(2, "Player2", instantiator),
				new Player(3, "Player3", instantiator)
		};
		players[idx].addCardToHand(new Card(CardType.DEFUSE));
	}

	@Given("the top card of the deck is an EXPLODING_KITTEN with deck size {int}")
	public void top_card_is_ek_with_deck_size(Integer deckSize) {
		List<Card> cards = new ArrayList<>();
		cards.add(new Card(CardType.EXPLODING_KITTEN));  // top of deck
		for (int i = 1; i < deckSize; i++) {
			cards.add(new Card(CardType.SHUFFLE));  // filler
		}
		deck = new Deck(cards, new Random(42), deckSize, new Instantiator());
		game = new Game(4, deck, players, new Random(42));
	}

	@When("player{int} draws the EXPLODING_KITTEN")
	public void player_draws_ek(Integer idx) {
		drawnCard = game.drawCard();
		assertEquals(CardType.EXPLODING_KITTEN, drawnCard.getCardType());
	}

	@When("player{int} plays the DEFUSE card " +
			"and chooses to insert it at position {int} in the deck")
	public void player_plays_defuse_and_inserts(Integer idx, Integer insertIdx) {
		game.playDefuse(insertIdx, idx, drawnCard);
	}

	@Then("the EXPLODING_KITTEN should be placed at position {int}")
	public void ek_should_be_inserted_at_position(Integer expectedIdx) {
		assertEquals(CardType.EXPLODING_KITTEN,
				game.getCardAtIndex(expectedIdx).getCardType());
	}

	@Then("player{int} should no longer have a DEFUSE card")
	public void player_should_not_have_defuse(Integer idx) {
		boolean hasDefuse = players[idx].getHand().stream()
				.anyMatch(c -> c.getCardType() == CardType.DEFUSE);
		assertFalse(hasDefuse);
	}

	@Then("player{int} should remain alive")
	public void player_should_be_alive(Integer idx) {
		assertFalse(players[idx].getIsDead());
	}


	//invalid insert index
	@When("plays the DEFUSE card and insert the EXPLODING_KITTEN " +
			"at position {int} should throw an exception")
	public void defuse_insert_throws_exception(Integer insertIdx) {
		assertThrows(UnsupportedOperationException.class, () -> {
			game.playDefuse(insertIdx, playerIdx, drawnCard);
		});
	}


	//Scenario: A player draws an Exploding Kitten without a DEFUSE card

	@Given("player0 has no DEFUSE card")
	public void player0_has_no_defuse_card() {
		Instantiator instantiator = new Instantiator();
		players = new Player[]{
				new Player(0, "Player0", instantiator),
				new Player(1, "Player1", instantiator)
		};
	}

	@Given("the top card of the deck is an EXPLODING_KITTEN")
	public void the_top_card_of_the_deck_is_an_exploding_kitten() {
		List<Card> cards = new ArrayList<>();
		cards.add(new Card(CardType.EXPLODING_KITTEN));  // top card is EK
		deck = new Deck(cards, new Random(42), 1, new Instantiator());
		game = new Game(2, deck, players, new Random(42));
	}

	@When("player0 draws the EXPLODING_KITTEN and cannot use DEFUSE")
	public void player0_draws_the_exploding_kitten() {
		Card drawn = game.drawCard();
		assertEquals(CardType.EXPLODING_KITTEN, drawn.getCardType());
		game.playExplodingKitten(0);  // player0 is index 0
	}

	@Then("player0 should die")
	public void player0_should_die() {
		assertTrue(players[0].getIsDead());
	}


}
