package domain;

import domain.*;
import io.cucumber.java.en.Given;
import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;

import java.util.ArrayList;
import java.util.Random;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;

public class XrayCatPairIntegrationTesting {

	private Game game;
	private Player player0;
	private Player player1;
	private Card revealedCard;
	private CardType stolenCard;
	private Instantiator instantiator = new Instantiator();

	@Given("player0 has an X-ray card and two CAT_ONE cards")
	public void player0_has_an_x_ray_card_and_two_cat_one_cards() {
		player0 = new Player(0, "Alice", instantiator);
		player0.addCardToHand(new Card(CardType.X_RAY));
		player0.addCardToHand(new Card(CardType.CAT_ONE));
		player0.addCardToHand(new Card(CardType.CAT_ONE));
	}

	@Given("player1 has cards ATTACK, SKIP, and SHUFFLE")
	public void player1_has_cards_attack_skip_and_shuffle() {
		player1 = new Player(1, "Bob", instantiator);
		player1.addCardToHand(new Card(CardType.ATTACK));
		player1.addCardToHand(new Card(CardType.SKIP));
		player1.addCardToHand(new Card(CardType.SHUFFLE));

		Player[] players = new Player[]{player0, player1};
		Deck deck = new Deck(new ArrayList<>(), new Random(42), 52, instantiator);
		game = new Game(2, deck, players, new Random(42));

	}

	@When("player0 uses X-ray on player1")
	public void player0_uses_x_ray_on_player1() {
		//Xray index is 0
		revealedCard = game.playXRayCard(0, 0);
	}

	@Then("player0 sees that the first card is ATTACK")
	public void player0_sees_that_the_first_card_is_attack() {
		assertNotNull(revealedCard);
		assertEquals(CardType.ATTACK, revealedCard.getCardType());
	}

	@When("player0 plays Cat Pair to steal a card from player1")
	public void player0_plays_cat_pair_to_steal_a_card_from_player1() {

		//player index 1, cat pair at index 0,1,  target player index 1
		stolenCard = game.playCatCard(0, 0, 1, 1);
	}

	@Then("player0 should have one more card in hand")
	public void player0_should_have_one_more_card_in_hand() {
		assertEquals(1, player0.getHandSize());
		//player 0 originally had 3, after playing Skip and two Cat,
		//removed 3, gained 1 from player 1,
		//so only 1 in the end

	}

	@Then("the stolen card should be one of ATTACK, SKIP, or SHUFFLE")
	public void the_stolen_card_should_be_one_of_attack_skip_or_shuffle() {
		assertTrue(Set.of(CardType.ATTACK, CardType.SKIP, CardType.SHUFFLE)
				.contains(stolenCard));
		//since steal one card from target player is randomly pick,
		//so check if contain any of the three

	}

	@Then("player1 should have one fewer card")
	public void player1_should_have_one_fewer_card() {
		assertEquals(2, player1.getHandSize());
	}


}
