package domain;

import domain.Card;
import domain.CardType;
import domain.Instantiator;
import domain.Player;
import org.easymock.EasyMock;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;
import static org.easymock.EasyMock.*;

import java.util.ArrayList;
import java.util.List;

public class PlayerTest {

	@Test
	public void testGetPlayerID_andName_shouldReturnCorrectValues() {
		// Arrange
		Instantiator mockInstantiator = createMock(Instantiator.class);
		expect(mockInstantiator.createCardList()).andReturn(new ArrayList<>());

		replay(mockInstantiator);

		Player player = new Player(7,
				"Alice", mockInstantiator);

		// Act & Assert
		assertEquals(7, player.getPlayerID());
		assertEquals("Alice", player.getPlayerName());

		verify(mockInstantiator);
	}


	@Test
	public void testGetHand_returnsCopyNotReference() {
		// Arrange
		List<Card> internalHand = new ArrayList<>();
		internalHand.add(new Card(CardType.SKIP));

		Instantiator mockInstantiator = createMock(Instantiator.class);
		expect(mockInstantiator.createCardList()).andReturn(internalHand);

		replay(mockInstantiator);

		Player player = new Player(1,
				"test", mockInstantiator);

		// Act
		List<Card> externalHand = player.getHand(); // Line 32
		externalHand.clear(); // Try to modify

		// Assert
		assertEquals(1, player.getHand().size(),
				"Internal list should be protected");

		verify(mockInstantiator);
	}

	@Test
	public void testAddDefuse_withNonDefuseCard_shouldThrow() {
		// Arrange
		Instantiator mockInstantiator = createMock(Instantiator.class);
		expect(mockInstantiator.createCardList()).andReturn(new ArrayList<>());

		replay(mockInstantiator);

		Player player = new Player(1,
				"name", mockInstantiator);
		Card wrongCard = new Card(CardType.SKIP); // Not DEFUSE

		// Act & Assert
		IllegalArgumentException ex =
				assertThrows(IllegalArgumentException.class, () -> {
			player.addDefuse(wrongCard); // Line 40
		});

		assertTrue(ex.getMessage().contains("Must Add Defuse Card"));

		verify(mockInstantiator);
	}

	@Test
	public void testAddDefuse_withValidCard_shouldSucceed() {
		// Arrange
		List<Card> hand = new ArrayList<>();
		Instantiator mockInstantiator = createMock(Instantiator.class);
		expect(mockInstantiator.createCardList()).
				andReturn(hand);

		replay(mockInstantiator);

		Player player = new Player(1,
				"name", mockInstantiator);
		Card defuseCard = new Card(CardType.DEFUSE);

		// Act
		player.addDefuse(defuseCard);

		// Assert
		assertEquals(1, player.getHandSize());
		assertEquals(CardType.DEFUSE, player.
				getCardAt(0).getCardType());

		verify(mockInstantiator);
	}

	@Test
	void testHasCard_shouldReturnFalseWhenCardIsNotPresent() {
		// Arrange
		List<Card> hand = new ArrayList<>();
		hand.add(new Card(CardType.ATTACK)); // not include DEFUSE

		Instantiator mockInstantiator = EasyMock.
				createMock(Instantiator.class);
		EasyMock.expect(mockInstantiator.
				createCardList()).andReturn(hand);
		EasyMock.replay(mockInstantiator);

		Player player = new Player(1,
				"test-player", mockInstantiator);

		// Act & Assert
		assertFalse(player.hasCard(CardType.DEFUSE));

		EasyMock.verify(mockInstantiator);
	}

	@Test
	public void testGetCardAt_shouldReturnCard_whenIndexValid() {
		Instantiator mockInstantiator = createMock(Instantiator.class);
		List<Card> hand = List.of(new Card(CardType.ATTACK),
				new Card(CardType.SHUFFLE));
		expect(mockInstantiator.createCardList()).
				andReturn(new ArrayList<>(hand));
		replay(mockInstantiator);

		Player player = new Player(5, "X", mockInstantiator);

		assertEquals(CardType.ATTACK, player.
				getCardAt(0).getCardType()); // Line 67
		assertEquals(CardType.SHUFFLE, player.
				getCardAt(1).getCardType()); // Line 67

		verify(mockInstantiator);
	}

	@Test
	public void testGetCardAt_shouldThrow_whenOutOfBounds() {
		Instantiator mockInstantiator = createMock(Instantiator.class);
		List<Card> hand = List.of(new Card(CardType.NOPE));
		expect(mockInstantiator.createCardList()).
				andReturn(new ArrayList<>(hand));
		replay(mockInstantiator);

		Player player = new Player(0,
				"FailCase", mockInstantiator);

		assertThrows(IllegalArgumentException.class, ()
				-> player.getCardAt(-1));
		assertThrows(IllegalArgumentException.class, ()
				-> player.getCardAt(1));  // Line 64

		verify(mockInstantiator);
	}

	@Test
	void testGetIndexOfCard_shouldReturnOrThrow() {
		Instantiator mock = createMock(Instantiator.class);
		List<Card> cards = new ArrayList<>(List.of(
				new Card(CardType.CAT_ONE),
				new Card(CardType.CAT_TWO),
				new Card(CardType.CAT_ONE)
		));
		expect(mock.createCardList()).andReturn(cards).once();
		replay(mock);

		Player player = new Player(5, "Eve", mock);
		assertEquals(0, player.getIndexOfCard(CardType.CAT_ONE));
		assertEquals(1, player.getIndexOfCard(CardType.CAT_TWO));
		assertThrows(IllegalArgumentException.class,
				() -> player.getIndexOfCard(CardType.SKIP));

		verify(mock);
	}
	@Test
	void testRemoveCardFromHandAtIndex_validAndInvalid() {
		Instantiator mockInstantiator = createMock(Instantiator.class);
		List<Card> hand = new ArrayList<>();
		hand.add(new Card(CardType.SKIP));
		expect(mockInstantiator.createCardList()).andReturn(hand);
		replay(mockInstantiator);

		Player player = new Player(1,
				"Grace", mockInstantiator);
		assertEquals(CardType.SKIP,
				player.removeCardFromHandAtIndex(0));

		assertThrows(IllegalArgumentException.class,
				() -> player.removeCardFromHandAtIndex(0));
		assertThrows(IllegalArgumentException.class,
				() -> player.removeCardFromHandAtIndex(-1));

		verify(mockInstantiator);
	}
	@Test
	void testCheckNumberOfCardsInHand_countsCorrectly() {
		Instantiator inst = new Instantiator();
		Player player = new Player(1, "Bob", inst);
		player.addCardToHand(new Card(CardType.CAT_ONE));
		player.addCardToHand(new Card(CardType.CAT_ONE));
		player.addCardToHand(new Card(CardType.CAT_TWO));

		assertEquals(2, player.
				checkNumberOfCardsInHand(CardType.CAT_ONE));
		assertEquals(1, player.
				checkNumberOfCardsInHand(CardType.CAT_TWO));
		assertEquals(0, player.
				checkNumberOfCardsInHand(CardType.NOPE));
	}

	@Test
	void testSetPlayerName_shouldUpdateNameCorrectly() {
		Instantiator inst = new Instantiator();
		Player player = new Player(1, "Original", inst);

		player.setPlayerName("Updated");
		assertEquals("Updated", player.getPlayerName());
	}

}
