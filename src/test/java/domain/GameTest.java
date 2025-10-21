package domain;

import domain.*;
import org.easymock.EasyMock;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.ValueSource;
import ui.GameUI;

import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.*;

import static org.easymock.EasyMock.*;
import static org.junit.jupiter.api.Assertions.*;


public class GameTest {
	@Test
	public void testPlayShuffle_zeroTimes_deckUnchanged() {
		final int maxDeckSize = 10;
		final int numberOfPlayers = 2;
		final int playerIndex = 1;

		// Cards
		Card cardA = EasyMock.createMock(Card.class);
		Card cardB = EasyMock.createMock(Card.class);
		Card cardC = EasyMock.createMock(Card.class);
		Card cardD = EasyMock.createMock(Card.class);
		List<Card> originalCards = new ArrayList<>(List.of(cardA, cardB, cardC, cardD));

		Random seededRandom = new Random(42L);
		Instantiator instantiator = EasyMock.createMock(Instantiator.class);
		Deck deck = new Deck(originalCards, seededRandom, maxDeckSize, instantiator);

		// Players
		Player mockPlayer = EasyMock.createMock(Player.class);
		expect(mockPlayer.getIndexOfCard(CardType.SHUFFLE)).andReturn(0);
		expect(mockPlayer.removeCardFromHandAtIndex(0)).
				andReturn(CardType.SHUFFLE);
		EasyMock.replay(instantiator, mockPlayer);

		Player[] players = new Player[]{
				EasyMock.createMock(Player.class), // dummy
				mockPlayer
		};

		Game game = new Game(numberOfPlayers, deck, players, seededRandom);

		game.playShuffle(0, playerIndex); // no shuffle

		assertEquals(cardA, deck.getCardAtIndex(0));
		assertEquals(cardB, deck.getCardAtIndex(1));
		assertEquals(cardC, deck.getCardAtIndex(2));
		assertEquals(cardD, deck.getCardAtIndex(3));

		EasyMock.verify(instantiator, mockPlayer);
	}


	@Test
	public void testPlayShuffle_fourTimes_deckOrderChanged_byCardType() {
		final int numPlayers = 2;
		final int maxDeckSize = 10;
		final int shuffleTimes = 4;
		final int playerIndex = 0;

		Random seededRandom = new Random(42L);
		Instantiator mockInstantiator = EasyMock.createMock(Instantiator.class);

		Card cardA = EasyMock.createMock(Card.class);
		Card cardB = EasyMock.createMock(Card.class);
		Card cardC = EasyMock.createMock(Card.class);

		expect(cardA.getCardType()).andReturn(CardType.ATTACK).anyTimes();
		expect(cardB.getCardType()).andReturn(CardType.SKIP).anyTimes();
		expect(cardC.getCardType()).andReturn(CardType.SHUFFLE).anyTimes();

		List<Card> originalCards = Arrays.asList(cardA, cardB, cardC);
		Deck realDeck = new Deck(originalCards,
				seededRandom, maxDeckSize, mockInstantiator);

		Player mockPlayer = EasyMock.createMock(Player.class);
		expect(mockPlayer.getIndexOfCard(CardType.SHUFFLE)).andReturn(2);
		expect(mockPlayer.removeCardFromHandAtIndex(2)).
				andReturn(CardType.SHUFFLE);

		EasyMock.replay(mockInstantiator, cardA, cardB, cardC, mockPlayer);

		Player[] players = new Player[]{
				mockPlayer,
				EasyMock.createMock(Player.class) // dummy
		};
		
		Game game = new Game(numPlayers, realDeck, players, seededRandom);

		List<CardType> beforeShuffle = new ArrayList<>();
		for (int i = 0; i < 3; i++) {
			beforeShuffle.add(game.getDeck().getCardAtIndex(i).getCardType());
		}

		game.playShuffle(shuffleTimes, playerIndex);

		List<CardType> afterShuffle = new ArrayList<>();
		for (int i = 0; i < 3; i++) {
			afterShuffle.add(game.getDeck().getCardAtIndex(i).getCardType());
		}

		System.out.println("Before: " + beforeShuffle);
		System.out.println("After:  " + afterShuffle);

		assertNotEquals(beforeShuffle, afterShuffle);

		EasyMock.verify(mockInstantiator, cardA, cardB, cardC, mockPlayer);
	}


	@Test
	public void testPlaySkipCard_validCase_shouldEndTurnAndRemoveCard() {
		//tc1
		Instantiator instantiator = new Instantiator();
		Player player1 = new Player(0, "Alice", instantiator);
		Player player2 = new Player(1, "Bob", instantiator);
		player1.addCardToHand(new Card(CardType.SKIP));

		Player[] players = {player1, player2};
		Deck deck = new Deck(new ArrayList<>(), new Random(42), 52, instantiator);
		Random rand = new Random(42);

		Game game = new Game(2, deck, players, rand);

		game.playSkipCard(0, 0);

		assertEquals(0, player1.getHandSize());
	}


	@Test
	public void testPlaySkipCard_invalidNegativeIndex_shouldThrowException() {
		//tc2
		Instantiator instantiator = new Instantiator();
		Player player1 = new Player(0, "Alice", instantiator);
		Player player2 = new Player(1, "Bob", instantiator);
		player1.addCardToHand(new Card(CardType.SKIP));

		Player[] players = {player1, player2};
		Deck deck = new Deck(new ArrayList<>(), new Random(42), 52, instantiator);
		Random rand = new Random(42);

		Game game = new Game(2, deck, players, rand);

		assertThrows(UnsupportedOperationException.class, () -> {
			game.playSkipCard(0, -1);
		});
	}


	@Test
	public void testPlaySkipCard_indexTooLarge_shouldThrowException() {
		//tc3
		Instantiator instantiator = new Instantiator();
		Player player1 = new Player(0, "Alice", instantiator);
		Player player2 = new Player(1, "Bob", instantiator);
		player1.addCardToHand(new Card(CardType.SKIP));

		Player[] players = {player1, player2};
		Deck deck = new Deck(new ArrayList<>(), new Random(42), 52, instantiator);
		Random rand = new Random(42);

		Game game = new Game(2, deck, players, rand);

		assertThrows(UnsupportedOperationException.class, () -> {
			game.playSkipCard(0, 10);
		});
	}

	@Test
	public void testPlaySkipCard_nextPlayerDead_shouldSkipToAlive() {
		//tc4
		Instantiator instantiator = new Instantiator();

		Player player0 = new Player(0, "Alice", instantiator);
		Player player1 = new Player(1, "Bob", instantiator);      //dead
		Player player2 = new Player(2, "Charlie", instantiator);  //alive

		// add skip card
		player0.addCardToHand(new Card(CardType.SKIP));

		// player1 dead
		player1.setIsDead();

		Player[] players = new Player[]{player0, player1, player2};
		Deck deck = new Deck(new ArrayList<>(), new Random(42), 52, instantiator);
		Game game = new Game(3, deck, players, new Random(42));

		// current player 0
		assertEquals(player0, game.getCurrentPlayer());

		// after skip
		game.playSkipCard(0, 0);

		// player 0 use skip card
		assertEquals(0, player0.getHandSize());
	}


	@Test
	public void testPlaySkipCard_multipleSkipCards_shouldRemoveCorrectIndex() {
		//tc5

		Instantiator instantiator = new Instantiator();
		Player player1 = new Player(0, "Alice", instantiator);
		Player player2 = new Player(1, "Bob", instantiator);

		// add 3 cards：Skip (0), Attack (1), Skip (2)
		player1.addCardToHand(new Card(CardType.SKIP));     // index 0
		player1.addCardToHand(new Card(CardType.ATTACK));   // index 1
		player1.addCardToHand(new Card(CardType.SKIP));     // index 2

		Player[] players = new Player[]{player1, player2};
		Deck deck = new Deck(new ArrayList<>(), new Random(42), 52, instantiator);
		Game game = new Game(2, deck, players, new Random(42));

		// when index = 2, use the second skip
		game.playSkipCard(0, 2);

		// remove the second skip
		assertEquals(2, player1.getHandSize());

		// remain Skip（index 0）and Attack（ index 1）
		List<Card> remaining = player1.getHand();
		assertEquals(CardType.SKIP, remaining.get(0).getCardType());
		assertEquals(CardType.ATTACK, remaining.get(1).getCardType());
	}

	@Test
	public void testPlaySkipCard_playerIndexNegative_throwsException() {
		//tc6
		int playerIndex = -1; // invalid
		int cardIndex = 0;

		Deck mockDeck = EasyMock.createMock(Deck.class);
		Random mockRandom = EasyMock.createMock(Random.class);
		Instantiator mockInstantiator = EasyMock.createMock(Instantiator.class);

		Player[] mockPlayers = new Player[2];
		for (int i = 0; i < 2; i++) {
			mockPlayers[i] = EasyMock.createMock(Player.class);
		}

		EasyMock.expect(mockRandom.nextLong()).andReturn(42L).anyTimes();

		EasyMock.replay(mockDeck, mockRandom, mockInstantiator);
		EasyMock.replay((Object[]) mockPlayers);

		Game game = new Game(2, mockDeck, mockPlayers, mockRandom);

		assertThrows(UnsupportedOperationException.class, () -> {
			game.playSkipCard(playerIndex, cardIndex);
		});

		EasyMock.verify(mockDeck, mockRandom, mockInstantiator);
		EasyMock.verify((Object[]) mockPlayers);
	}

	@Test
	public void testPlaySkipCard_playerIndexTooLarge_throwsException() {
		//tc7
		int playerIndex = 10; // invalid
		int cardIndex = 0;

		Deck mockDeck = EasyMock.createMock(Deck.class);
		Random mockRandom = EasyMock.createMock(Random.class);
		Instantiator mockInstantiator = EasyMock.createMock(Instantiator.class);

		Player[] mockPlayers = new Player[2];
		for (int i = 0; i < 2; i++) {
			mockPlayers[i] = EasyMock.createMock(Player.class);
		}

		EasyMock.expect(mockRandom.nextLong()).andReturn(42L).anyTimes();

		EasyMock.replay(mockDeck, mockRandom, mockInstantiator);
		EasyMock.replay((Object[]) mockPlayers);

		Game game = new Game(2, mockDeck, mockPlayers, mockRandom);

		assertThrows(UnsupportedOperationException.class, () -> {
			game.playSkipCard(playerIndex, cardIndex);
		});

		EasyMock.verify(mockDeck, mockRandom, mockInstantiator);
		EasyMock.verify((Object[]) mockPlayers);
	}

	@Test
	public void testPlaySkipCard_notASkipCard_throwsException() {
		//tc8
		int playerIndex = 0;
		int cardIndex = 0;

		Deck mockDeck = EasyMock.createMock(Deck.class);
		Random mockRandom = EasyMock.createMock(Random.class);
		Instantiator mockInstantiator = EasyMock.createMock(Instantiator.class);

		Player[] mockPlayers = new Player[2];
		for (int i = 0; i < 2; i++) {
			mockPlayers[i] = EasyMock.createMock(Player.class);
		}

		Card mockCard = EasyMock.createMock(Card.class);

		EasyMock.expect(mockRandom.nextLong()).andReturn(42L).anyTimes();

		//player0 has one card
		EasyMock.expect(mockPlayers[playerIndex].getHandSize()).andReturn(1).anyTimes();
		EasyMock.expect(mockPlayers[playerIndex].getCardAt(cardIndex)).andReturn(mockCard);
		EasyMock.expect(mockCard.getCardType()).andReturn(CardType.ATTACK); // 非 SKIP

		EasyMock.replay(mockDeck, mockRandom, mockInstantiator);
		EasyMock.replay(mockCard);
		EasyMock.replay((Object[]) mockPlayers);

		Game game = new Game(2, mockDeck, mockPlayers, mockRandom);

		assertThrows(UnsupportedOperationException.class, () -> {
			game.playSkipCard(playerIndex, cardIndex);
		});

		EasyMock.verify(mockDeck, mockRandom, mockInstantiator);
		EasyMock.verify(mockCard);
		EasyMock.verify((Object[]) mockPlayers);
	}


	// test for playExplodingKitten

	private static final int NUMBER_OF_PLAYERS = 4;
	private static final int SIZE_OF_DECK = 6;
	private static final int NUMBER_OF_CARDS_IN_HAND = 4;

	@ParameterizedTest
	@ValueSource(ints = {-1, NUMBER_OF_PLAYERS})
	public void testPlayExplodingKitten_invalidPlayerIndex(int invalidIndex) {
		// Setup
		Deck mockDeck = EasyMock.createMock(Deck.class);
		Random mockRandom = EasyMock.createMock(Random.class);
		Instantiator mockInstantiator = EasyMock.createMock(Instantiator.class);
		Player[] mockPlayers = new Player[NUMBER_OF_PLAYERS];

		for (int i = 0; i < NUMBER_OF_PLAYERS; i++) {
			mockPlayers[i] = EasyMock.createMock(Player.class);
		}

		expect(mockRandom.nextLong()).andReturn(42L);

		EasyMock.replay(mockDeck, mockRandom, mockInstantiator);
		EasyMock.replay((Object[]) mockPlayers);

		Game game = new Game(NUMBER_OF_PLAYERS,
				mockDeck, mockPlayers, mockRandom);

		// Execute and Verify
		assertThrows(UnsupportedOperationException.class, () -> {
			game.playExplodingKitten(invalidIndex);
		});

		EasyMock.verify(mockDeck, mockRandom, mockInstantiator);
		EasyMock.verify((Object[]) mockPlayers);
	}

	@Test
	public void testPlayExplodingKitten_hasDefuseNotDead() {
		// Setup
		Deck mockDeck = EasyMock.createMock(Deck.class);
		Random mockRandom = EasyMock.createMock(Random.class);
		Instantiator mockInstantiator = EasyMock.createMock(Instantiator.class);
		Player[] mockPlayers = new Player[NUMBER_OF_PLAYERS];

		for (int i = 0; i < NUMBER_OF_PLAYERS; i++) {
			mockPlayers[i] = EasyMock.createMock(Player.class);
		}

		// Setup mock expectations
		expect(mockRandom.nextLong()).andStubReturn(42L);
		expect(mockPlayers[3].hasCard(CardType.DEFUSE)).andReturn(true);
		EasyMock.replay(mockDeck, mockRandom, mockInstantiator);
		EasyMock.replay((Object[]) mockPlayers);

		Game game = new Game(NUMBER_OF_PLAYERS,
				mockDeck, mockPlayers, mockRandom);
		game.setCurPlayerNumOfTurns(2);


		boolean actual = game.playExplodingKitten(3);
		assertFalse(actual);

		EasyMock.verify(mockDeck, mockRandom, mockInstantiator);
		EasyMock.verify((Object[]) mockPlayers);
	}

	@Test
	public void testPlayExplodingKitten_noDefuseAndDead() {
		// Setup
		Deck mockDeck = EasyMock.createMock(Deck.class);
		Random mockRandom = EasyMock.createMock(Random.class);
		Instantiator mockInstantiator = EasyMock.createMock(Instantiator.class);
		Player[] mockPlayers = new Player[NUMBER_OF_PLAYERS];

		for (int i = 0; i < NUMBER_OF_PLAYERS; i++) {
			mockPlayers[i] = EasyMock.createMock(Player.class);
		}

		// Setup mock expectations
		expect(mockRandom.nextLong()).andStubReturn(42L);
		expect(mockPlayers[0].hasCard(CardType.DEFUSE)).andReturn(false);
		mockPlayers[0].setIsDead();
		expectLastCall().once();

		EasyMock.replay(mockDeck, mockRandom, mockInstantiator);
		EasyMock.replay((Object[]) mockPlayers);

		Game game = new Game(NUMBER_OF_PLAYERS, mockDeck, mockPlayers,
				mockRandom);

		game.setCurPlayerNumOfTurns(2);

		boolean actual = game.playExplodingKitten(0);
		assertTrue(actual);

		int expectedNumberOfTurns = 0;
		assertEquals(game.getCurPlayerNumOfTurns(), expectedNumberOfTurns);

		EasyMock.verify(mockDeck, mockRandom, mockInstantiator);
		EasyMock.verify((Object[]) mockPlayers);
	}


	@Test
	public void testPlayXRayCard_validCase_returnsFirstCard() {
		//TC1

		Instantiator instantiator = new Instantiator();
		Player player0 = new Player(0, "Alice", instantiator); //current player
		Player player1 = new Player(1, "Bob", instantiator);   //the target player

		// player0, X-ray, index = 0
		player0.addCardToHand(new Card(CardType.X_RAY));

		// player1, the first card is attack
		Card expectedCard = new Card(CardType.ATTACK);
		player1.addCardToHand(expectedCard);

		Player[] players = new Player[]{player0, player1};
		Deck deck = new Deck(new ArrayList<>(), new Random(42), 52, instantiator);
		Game game = new Game(2, deck, players, new Random(42));

		//current player play X-ray card
		Card revealed = game.playXRayCard(0, 0);

		//return the first card Attack of player1
		assertNotNull(revealed);
		assertEquals(CardType.ATTACK, revealed.getCardType());

		//check if player0 already use the X-ray card
		assertEquals(0, player0.getHandSize());

		//check that the first card of player1, only be seen, not removed
		assertEquals(1, player1.getHandSize());
		assertEquals(CardType.ATTACK, player1.getCardAt(0).getCardType());
	}


	@Test
	public void testPlayXRayCard_negativeIndex_shouldThrowException() {
		//TC2

		Instantiator instantiator = new Instantiator();
		Player player0 = new Player(0, "Alice", instantiator); //current player
		Player player1 = new Player(1, "Bob", instantiator);   //the target player

		// player0, X-ray, index = 0
		player0.addCardToHand(new Card(CardType.X_RAY));

		// player1, the first card is attack
		Card expectedCard = new Card(CardType.ATTACK);
		player1.addCardToHand(expectedCard);

		Player[] players = new Player[]{player0, player1};
		Deck deck = new Deck(new ArrayList<>(), new Random(42), 52, instantiator);
		Game game = new Game(2, deck, players, new Random(42));

		//given index -1
		assertThrows(UnsupportedOperationException.class, () -> {
			game.playXRayCard(0, -1);
		});
	}

	@Test
	public void testPlayXRayCard_indexTooLarge_shouldThrowException() {
		//TC3

		Instantiator instantiator = new Instantiator();
		Player player0 = new Player(0, "Alice", instantiator); //current player
		Player player1 = new Player(1, "Bob", instantiator);   //the target player

		// player0, X-ray, index = 0
		player0.addCardToHand(new Card(CardType.X_RAY));

		// player1, the first card is attack
		Card expectedCard = new Card(CardType.ATTACK);
		player1.addCardToHand(expectedCard);

		Player[] players = new Player[]{player0, player1};
		Deck deck = new Deck(new ArrayList<>(), new Random(42), 52, instantiator);
		Game game = new Game(2, deck, players, new Random(42));

		//given index 10, larger than the size of hand (cards in hand)
		assertThrows(UnsupportedOperationException.class, () -> {
			game.playXRayCard(0, 10);
		});
	}


	@Test
	public void testPlayXRayCard_nextPlayerHasNoCards_returnsNull() {
		//TC4

		Instantiator instantiator = new Instantiator();
		Player player0 = new Player(0, "Alice", instantiator); //current player
		Player player1 = new Player(1, "Bob", instantiator);   //the target player

		// player0, X-ray, index = 0
		player0.addCardToHand(new Card(CardType.X_RAY));

		// player1, no card

		Player[] players = new Player[]{player0, player1};
		Deck deck = new Deck(new ArrayList<>(), new Random(42), 52, instantiator);
		Game game = new Game(2, deck, players, new Random(42));

		//player0 plays the X-ray card
		Card result = game.playXRayCard(0, 0);

		//return null (no card from player1)
		assertNull(result);

		//player0 X-ray has been moved
		assertEquals(0, player0.getHandSize());

		//player1 still has no card
		assertEquals(0, player1.getHandSize());
	}


	@Test
	public void testPlayXRayCard_nextPlayerDead_shouldRevealNextAlivePlayerCard() {
		//TC5

		Instantiator instantiator = new Instantiator();
		//current player
		Player player0 = new Player(0, "Alice", instantiator);
		//dead player
		Player player1 = new Player(1, "Bob", instantiator);
		//target player
		Player player2 = new Player(2, "Charlie", instantiator);

		// player0 has X-ray
		player0.addCardToHand(new Card(CardType.X_RAY));

		// player1 is dead
		Card randomCard = new Card(CardType.SKIP);
		player1.addCardToHand(randomCard);
		player1.setIsDead();

		// player2 has a SHUFFLE card
		Card expectedCard = new Card(CardType.SHUFFLE);
		player2.addCardToHand(expectedCard);

		Player[] players = new Player[]{player0, player1, player2};
		Deck deck = new Deck(new ArrayList<>(), new Random(42), 52, instantiator);
		Game game = new Game(3, deck, players, new Random(42));

		//player0 play X-ray
		Card result = game.playXRayCard(0, 0);

		//return the first card of player2 not player1
		assertNotNull(result);
		assertEquals(CardType.SHUFFLE, result.getCardType());

		//X-ray removed
		assertEquals(0, player0.getHandSize());
	}

	@Test
	public void testPlayXRayCard_invalidPlayerIndexLow_throwsException() {
		//tc6
		Deck mockDeck = EasyMock.createMock(Deck.class);
		Random mockRandom = EasyMock.createMock(Random.class);
		Player[] mockPlayers = new Player[] {
				EasyMock.createMock(Player.class),
				EasyMock.createMock(Player.class)
		};

		EasyMock.expect(mockRandom.nextLong()).andReturn(42L).anyTimes();
		EasyMock.replay(mockDeck, mockRandom);
		EasyMock.replay((Object[]) mockPlayers);

		Game game = new Game(2, mockDeck, mockPlayers, mockRandom);

		assertThrows(UnsupportedOperationException.class, () -> {
			game.playXRayCard(-1, 0);
		});

		EasyMock.verify(mockDeck, mockRandom);
		EasyMock.verify((Object[]) mockPlayers);
	}

	@Test
	public void testPlayXRayCard_invalidPlayerIndexHigh_throwsException() {
		//tc7
		Deck mockDeck = EasyMock.createMock(Deck.class);
		Random mockRandom = EasyMock.createMock(Random.class);
		Player[] mockPlayers = new Player[] {
				EasyMock.createMock(Player.class),
				EasyMock.createMock(Player.class)
		};

		EasyMock.expect(mockRandom.nextLong()).andReturn(42L).anyTimes();
		EasyMock.replay(mockDeck, mockRandom);
		EasyMock.replay((Object[]) mockPlayers);

		Game game = new Game(2, mockDeck, mockPlayers, mockRandom);

		assertThrows(UnsupportedOperationException.class, () -> {
			game.playXRayCard(10, 0); // index = 10 is out of bounds
		});

		EasyMock.verify(mockDeck, mockRandom);
		EasyMock.verify((Object[]) mockPlayers);
	}

	@Test
	public void testPlayXRayCard_notAnXRayCard_throwsException() {
		//tc8
		int playerIndex = 0;
		int cardIndex = 0;

		Deck mockDeck = EasyMock.createMock(Deck.class);
		Random mockRandom = EasyMock.createMock(Random.class);
		Player[] mockPlayers = new Player[] {
				EasyMock.createMock(Player.class),
				EasyMock.createMock(Player.class)
		};

		// Mock player has at least one card
		EasyMock.expect(mockPlayers[playerIndex].getHandSize()).andReturn(1).anyTimes();

		// Card is NOT X_RAY
		Card fakeCard = EasyMock.createMock(Card.class);
		EasyMock.expect(fakeCard.getCardType()).andReturn(CardType.SKIP); // not X_RAY
		EasyMock.expect(mockPlayers[playerIndex].getCardAt(cardIndex)).andReturn(fakeCard);

		EasyMock.expect(mockRandom.nextLong()).andReturn(42L).anyTimes();
		EasyMock.replay(mockDeck, mockRandom, fakeCard);
		EasyMock.replay((Object[]) mockPlayers);

		Game game = new Game(2, mockDeck, mockPlayers, mockRandom);

		assertThrows(UnsupportedOperationException.class, () -> {
			game.playXRayCard(playerIndex, cardIndex);
		});

		EasyMock.verify(mockDeck, mockRandom, fakeCard);
		EasyMock.verify((Object[]) mockPlayers);
	}

	@Test
	public void testPlayXRayCard_onlySelfAlive_throwsException() {
		// tc9
		int playerIndex = 0;
		int numOfPlayers = 3;
		int cardIndex = 0;

		Deck mockDeck = EasyMock.createMock(Deck.class);
		Random mockRandom = EasyMock.createMock(Random.class);
		Instantiator mockInstantiator = EasyMock.createMock(Instantiator.class);
		Player[] mockPlayers = new Player[numOfPlayers];

		for (int i = 0; i < numOfPlayers; i++) {
			mockPlayers[i] = EasyMock.createMock(Player.class);
		}

		//player 0 is alive and has X-RAY
		expect(mockPlayers[playerIndex].getCardAt(cardIndex))
				.andReturn(new Card(CardType.X_RAY));
		expect(mockPlayers[playerIndex].getHandSize()).andReturn(1);
		expect(mockPlayers[playerIndex].getIsDead()).andReturn(false).anyTimes();
		expect(mockPlayers[playerIndex].removeCardFromHandAtIndex(cardIndex))
				.andReturn(CardType.X_RAY);

		//other player are all dead
		expect(mockPlayers[1].getIsDead()).andReturn(true).anyTimes();
		expect(mockPlayers[2].getIsDead()).andReturn(true).anyTimes();

		expect(mockRandom.nextLong()).andReturn(42L);

		EasyMock.replay(mockDeck, mockRandom, mockInstantiator);
		EasyMock.replay((Object[]) mockPlayers);

		Game game = new Game(numOfPlayers, mockDeck, mockPlayers, mockRandom);

		// Execute and Verify
		IllegalStateException exception = assertThrows(
				IllegalStateException.class, () -> {
					game.playXRayCard(playerIndex, cardIndex);
				});

		assertEquals("No other alive players found.", exception.getMessage());

		EasyMock.verify(mockDeck, mockRandom, mockInstantiator);
		EasyMock.verify((Object[]) mockPlayers);
	}

	@Test
	public void testPlayXRayCard_invalidCardIndex_negativeIndex_throwsException() {
		//tc2
		int numPlayers = 2;
		int playerIndex = 0;
		int cardIndex = -1;

		Deck mockDeck = EasyMock.createMock(Deck.class);
		Random mockRandom = EasyMock.createMock(Random.class);
		Instantiator mockInstantiator = EasyMock.createMock(Instantiator.class);

		Player[] mockPlayers = new Player[numPlayers];
		for (int i = 0; i < numPlayers; i++) {
			mockPlayers[i] = EasyMock.createMock(Player.class);
		}

		expect(mockRandom.nextLong()).andReturn(42L);

		EasyMock.replay(mockDeck, mockRandom, mockInstantiator);
		EasyMock.replay((Object[]) mockPlayers);

		Game game = new Game(numPlayers, mockDeck, mockPlayers, mockRandom);

		UnsupportedOperationException ex = assertThrows(
				UnsupportedOperationException.class,
				() -> game.playXRayCard(playerIndex, cardIndex)
		);

		assertEquals("Invalid card index for Xray.", ex.getMessage());

		EasyMock.verify(mockDeck, mockRandom, mockInstantiator);
		EasyMock.verify((Object[]) mockPlayers);
	}

	@Test
	public void testPlayXRayCard_invalidCardIndex_exceedsHandSize_throwsException() {
		//tc3
		int numPlayers = 2;
		int playerIndex = 0;
		int cardIndex = 10; //cardIndex > handsize


		Deck mockDeck = EasyMock.createMock(Deck.class);
		Random mockRandom = EasyMock.createMock(Random.class);
		Instantiator mockInstantiator = EasyMock.createMock(Instantiator.class);

		Player[] mockPlayers = new Player[numPlayers];
		for (int i = 0; i < numPlayers; i++) {
			mockPlayers[i] = EasyMock.createMock(Player.class);
		}

		expect(mockRandom.nextLong()).andReturn(42L);

		// Mock hand size
		expect(mockPlayers[playerIndex].getHandSize()).andReturn(3);


		EasyMock.replay(mockDeck, mockRandom, mockInstantiator);
		EasyMock.replay((Object[]) mockPlayers);

		Game game = new Game(numPlayers, mockDeck, mockPlayers, mockRandom);

		UnsupportedOperationException ex = assertThrows(
				UnsupportedOperationException.class,
				() -> game.playXRayCard(playerIndex, cardIndex)
		);

		assertEquals("Invalid card index for Xray.", ex.getMessage());

		EasyMock.verify(mockDeck, mockRandom, mockInstantiator);
		EasyMock.verify((Object[]) mockPlayers);
	}

	//Tests for PlayReverseCard()

	@Test
	public void testPlayReverseCard_threePlayers_reversesPlayerArray() {
		Instantiator instantiator = EasyMock.createMock(Instantiator.class);
		Player player0 = EasyMock.createMock(Player.class);
		Player player1 = EasyMock.createMock(Player.class);
		Player player2 = EasyMock.createMock(Player.class);

		expect(player0.getIsDead()).andReturn(false).anyTimes();
		expect(player1.getIsDead()).andReturn(false).anyTimes();
		expect(player2.getIsDead()).andReturn(false).anyTimes();
		expect(player0.getHandSize()).andReturn(1).anyTimes();
		expect(player0.getCardAt(0)).andReturn(new Card(CardType.REVERSE)).anyTimes();
		expect(player0.removeCardFromHandAtIndex(0)).andReturn(CardType.REVERSE);
		expect(player0.getPlayerName()).andReturn("Alice").anyTimes();
		expect(player1.getPlayerName()).andReturn("Bob").anyTimes();
		expect(player2.getPlayerName()).andReturn("Charlie").anyTimes();

		Player[] players = new Player[]{player0, player1, player2};
		Deck deck = EasyMock.createMock(Deck.class);
		Random rand = new Random(42);

		EasyMock.replay(player0, player1, player2, instantiator, deck);

		Game game = new Game(3, deck, players, rand);

		// Before reverse: player0, player1, player2
		assertEquals("Alice", game.getPlayerAtIndex(0).getPlayerName());
		assertEquals("Bob", game.getPlayerAtIndex(1).getPlayerName());
		assertEquals("Charlie", game.getPlayerAtIndex(2).getPlayerName());

		// Play reverse
		game.playReverseCard(0, 0);

		// After reverse: player2, player1, player0
		assertEquals("Charlie", game.getPlayerAtIndex(0).getPlayerName());
		assertEquals("Bob", game.getPlayerAtIndex(1).getPlayerName());
		assertEquals("Alice", game.getPlayerAtIndex(2).getPlayerName());

		EasyMock.verify(player0, player1, player2, instantiator, deck);
	}

	@Test
	public void testPlayReverseCard_twoPlayers_reversesNotHappen() {
		Instantiator instantiator = EasyMock.createMock(Instantiator.class);
		Player player0 = EasyMock.createMock(Player.class);
		Player player1 = EasyMock.createMock(Player.class);

		expect(player0.getIsDead()).andReturn(false).anyTimes();
		expect(player1.getIsDead()).andReturn(false).anyTimes();
		expect(player0.getHandSize()).andReturn(1).anyTimes();
		expect(player0.getCardAt(0)).andReturn(new Card(CardType.REVERSE)).anyTimes();
		expect(player0.removeCardFromHandAtIndex(0)).andReturn(CardType.REVERSE);
		expect(player0.getPlayerName()).andReturn("Alice").anyTimes();
		expect(player1.getPlayerName()).andReturn("Bob").anyTimes();

		Player[] players = new Player[]{player0, player1};
		Deck deck = EasyMock.createMock(Deck.class);
		Random rand = new Random(42);

		EasyMock.replay(player0, player1, instantiator, deck);

		Game game = new Game(2, deck, players, rand);

		// Before reverse: player0, player1
		assertEquals("Alice", game.getPlayerAtIndex(0).getPlayerName());
		assertEquals("Bob", game.getPlayerAtIndex(1).getPlayerName());

		// Play reverse
		game.playReverseCard(0, 0);

		// After reverse: player1, player0
		assertEquals("Alice", game.getPlayerAtIndex(0).getPlayerName());
		assertEquals("Bob", game.getPlayerAtIndex(1).getPlayerName());

		EasyMock.verify(player0, player1, instantiator, deck);
	}

	@Test
	public void testPlayReverseCard_invalidCardIndexLow_throwsException() {
		// cardIndex < 0
		Deck mockDeck = EasyMock.createMock(Deck.class);
		Random mockRandom = EasyMock.createMock(Random.class);
		Player[] mockPlayers = new Player[] {
			EasyMock.createMock(Player.class),
			EasyMock.createMock(Player.class)
		};

		EasyMock.expect(mockRandom.nextLong()).andReturn(42L).anyTimes();
		// valid player, but invalid card index
		EasyMock.expect(mockPlayers[0].getHandSize()).andReturn(1).anyTimes();
		EasyMock.replay(mockDeck, mockRandom);
		EasyMock.replay((Object[]) mockPlayers);

		Game game = new Game(2, mockDeck, mockPlayers, mockRandom);

		assertThrows(UnsupportedOperationException.class, () -> {
			game.playReverseCard(0, -1);
		});

		EasyMock.verify(mockDeck, mockRandom);
		EasyMock.verify((Object[]) mockPlayers);
	}

	@Test
	public void testPlayReverseCard_invalidCardIndexHigh_throwsException() {
		// cardIndex >= handSize
		Deck mockDeck = EasyMock.createMock(Deck.class);
		Random mockRandom = EasyMock.createMock(Random.class);
		Player[] mockPlayers = new Player[] {
			EasyMock.createMock(Player.class),
			EasyMock.createMock(Player.class)
		};

		EasyMock.expect(mockRandom.nextLong()).andReturn(42L).anyTimes();
		// handSize is 1, so index 10 is out of bounds
		EasyMock.expect(mockPlayers[0].getHandSize()).andReturn(1).anyTimes();
		EasyMock.replay(mockDeck, mockRandom);
		EasyMock.replay((Object[]) mockPlayers);

		Game game = new Game(2, mockDeck, mockPlayers, mockRandom);

		assertThrows(UnsupportedOperationException.class, () -> {
			game.playReverseCard(0, 10);
		});

		EasyMock.verify(mockDeck, mockRandom);
		EasyMock.verify((Object[]) mockPlayers);
	}

	@Test
	public void testPlayReverseCard_twice_flipsArrayBack() {
		Instantiator instantiator = EasyMock.createMock(Instantiator.class);
		Player player0 = EasyMock.createMock(Player.class);
		Player player1 = EasyMock.createMock(Player.class);
		Player player2 = EasyMock.createMock(Player.class);

		expect(player0.getIsDead()).andReturn(false).anyTimes();
		expect(player1.getIsDead()).andReturn(false).anyTimes();
		expect(player2.getIsDead()).andReturn(false).anyTimes();
		expect(player0.getHandSize()).andReturn(2).anyTimes();
		expect(player0.getCardAt(0)).andReturn(new Card(CardType.REVERSE)).anyTimes();
		expect(player0.getCardAt(1)).andReturn(new Card(CardType.REVERSE)).anyTimes();
		expect(player0.removeCardFromHandAtIndex(0)).andReturn(CardType.REVERSE);
		expect(player0.removeCardFromHandAtIndex(0)).andReturn(CardType.REVERSE);
		expect(player0.getPlayerName()).andReturn("Alice").anyTimes();
		expect(player1.getPlayerName()).andReturn("Bob").anyTimes();
		expect(player2.getPlayerName()).andReturn("Charlie").anyTimes();

		Player[] players = new Player[]{player0, player1, player2};
		Deck deck = EasyMock.createMock(Deck.class);
		Random rand = new Random(42);

		EasyMock.replay(player0, player1, player2, instantiator, deck);

		Game game = new Game(3, deck, players, rand);

		// First reverse
		game.playReverseCard(0, 0);
		// After first reverse: player2, player1, player0
		assertEquals("Charlie", game.getPlayerAtIndex(0).getPlayerName());
		assertEquals("Bob", game.getPlayerAtIndex(1).getPlayerName());
		assertEquals("Alice", game.getPlayerAtIndex(2).getPlayerName());

		// Second reverse
		game.playReverseCard(2, 0); // player0 is now at index 2
		// After second reverse: player0, player1, player2
		assertEquals("Alice", game.getPlayerAtIndex(0).getPlayerName());
		assertEquals("Bob", game.getPlayerAtIndex(1).getPlayerName());
		assertEquals("Charlie", game.getPlayerAtIndex(2).getPlayerName());

		EasyMock.verify(player0, player1, player2, instantiator, deck);
	}

	@Test
	public void testPlayReverseCard_invalidPlayerIndexLow_throwsException() {
		//tc6: playerIndex < 0
		Deck mockDeck = EasyMock.createMock(Deck.class);
		Random mockRandom = EasyMock.createMock(Random.class);
		Player[] mockPlayers = new Player[] {
				EasyMock.createMock(Player.class),
				EasyMock.createMock(Player.class)
		};

		EasyMock.expect(mockRandom.nextLong()).andReturn(42L).anyTimes();
		EasyMock.replay(mockDeck, mockRandom);
		EasyMock.replay((Object[]) mockPlayers);

		Game game = new Game(2, mockDeck, mockPlayers, mockRandom);

		assertThrows(UnsupportedOperationException.class, () -> {
			game.playReverseCard(-1, 0);
		});

		EasyMock.verify(mockDeck, mockRandom);
		EasyMock.verify((Object[]) mockPlayers);
	}

	@Test
	public void testPlayReverseCard_invalidPlayerIndexHigh_throwsException() {
		// tc7: playerIndex >= numPlayers
		Deck mockDeck = EasyMock.createMock(Deck.class);
		Random mockRandom = EasyMock.createMock(Random.class);
		Player[] mockPlayers = new Player[] {
				EasyMock.createMock(Player.class),
				EasyMock.createMock(Player.class)
		};

		EasyMock.expect(mockRandom.nextLong()).andReturn(42L).anyTimes();
		EasyMock.replay(mockDeck, mockRandom);
		EasyMock.replay((Object[]) mockPlayers);

		Game game = new Game(2, mockDeck, mockPlayers, mockRandom);

		assertThrows(UnsupportedOperationException.class, () -> {
			game.playReverseCard(10, 0);
		});

		EasyMock.verify(mockDeck, mockRandom);
		EasyMock.verify((Object[]) mockPlayers);
	}

	@Test
	public void testPlayReverseCard_notAReverseCard_throwsException() {
		//tc8
		int playerIndex = 0;
		int cardIndex = 0;

		Deck mockDeck = EasyMock.createMock(Deck.class);
		Random mockRandom = EasyMock.createMock(Random.class);
		Instantiator mockInstantiator = EasyMock.createMock(Instantiator.class);

		Player[] mockPlayers = new Player[2];
		for (int i = 0; i < 2; i++) {
			mockPlayers[i] = EasyMock.createMock(Player.class);
		}

		EasyMock.expect(mockRandom.nextLong()).andReturn(42L).anyTimes();

		// handsize 1
		EasyMock.expect(mockPlayers[playerIndex].getHandSize()).andReturn(1).anyTimes();

		// getCardAt return non reserve
		Card mockCard = EasyMock.createMock(Card.class);
		EasyMock.expect(mockCard.getCardType()).andReturn(CardType.ATTACK);
		EasyMock.expect(mockPlayers[playerIndex].getCardAt(cardIndex)).andReturn(mockCard);

		EasyMock.replay(mockDeck, mockRandom, mockInstantiator);
		EasyMock.replay(mockCard);
		EasyMock.replay((Object[]) mockPlayers);

		Game game = new Game(2, mockDeck, mockPlayers, mockRandom);

		assertThrows(UnsupportedOperationException.class, () -> {
			game.playReverseCard(playerIndex, cardIndex);
		});

		EasyMock.verify(mockDeck, mockRandom, mockInstantiator);
		EasyMock.verify(mockCard);
		EasyMock.verify((Object[]) mockPlayers);
	}
	
	@Test
	public void testReversePlayerList_updatesCurrentPlayerIndexAndTurn() throws Exception {
		// Setup
		Instantiator inst = new Instantiator();
		Player[] players = new Player[] {
				new Player(0, "A", inst),
				new Player(1, "B", inst),
				new Player(2, "C", inst),
				new Player(3, "D", inst)
		};
		Deck deck = new Deck(new ArrayList<>(), new Random(), 10, inst);
		Game game = new Game(4, deck, players, new Random());
		
		// Set currentPlayerIndex and currentPlayerTurn to 1 (B)
		java.lang.reflect.Field idxField
				= Game.class.getDeclaredField("currentPlayerIndex");
		idxField.setAccessible(true);
		idxField.setInt(game, 1);
		java.lang.reflect.Field turnField
				= Game.class.getDeclaredField("currentPlayerTurn");
		turnField.setAccessible(true);
		turnField.setInt(game, 1);
		
		// Call reversePlayerList
		game.reversePlayerList();
		
		// After reverse, index and turn should be 2 (B is now at index 2)
		assertEquals(2, idxField.getInt(game));
		assertEquals(2, turnField.getInt(game));
		// The player at index 2 should be B
		assertEquals("B", game.getPlayerAtIndex(2).getPlayerName());
	}

	@ParameterizedTest
	@ValueSource(ints = {-1, NUMBER_OF_PLAYERS})
	public void testPlayDefuse_InvalidPlayerIndex(int invalidPlayerIndex) {
		// Setup
		Deck mockDeck = EasyMock.createMock(Deck.class);
		Random mockRandom = EasyMock.createMock(Random.class);
		Instantiator mockInstantiator = EasyMock.createMock(Instantiator.class);
		Player[] mockPlayers = new Player[NUMBER_OF_PLAYERS];

		for (int i = 0; i < NUMBER_OF_PLAYERS; i++) {
			mockPlayers[i] = EasyMock.createMock(Player.class);
		}
		// Setup mock expectations
		expect(mockRandom.nextLong()).andReturn(42L);

		EasyMock.replay(mockDeck, mockRandom, mockInstantiator);
		EasyMock.replay((Object[]) mockPlayers);

		Game game = new Game(NUMBER_OF_PLAYERS, mockDeck,
				mockPlayers, mockRandom);
		Card explodingKitten = new Card(CardType.EXPLODING_KITTEN);

		// Execute and Verify
		assertThrows(UnsupportedOperationException.class, () -> {
			game.playDefuse(0, invalidPlayerIndex, explodingKitten);
		});

		EasyMock.verify(mockDeck, mockRandom, mockInstantiator);
		EasyMock.verify((Object[]) mockPlayers);
	}


	@ParameterizedTest
	@ValueSource(ints = {-1, SIZE_OF_DECK + 1})
	public void testPlayDefuse_InvalidInsertIndex(int invalidIndex) {
		// Setup
		Deck mockDeck = EasyMock.createMock(Deck.class);
		Random mockRandom = EasyMock.createMock(Random.class);
		Instantiator mockInstantiator = EasyMock.createMock(Instantiator.class);
		Player[] mockPlayers = new Player[NUMBER_OF_PLAYERS];

		for (int i = 0; i < NUMBER_OF_PLAYERS; i++) {
			mockPlayers[i] = EasyMock.createMock(Player.class);
		}

		expect(mockDeck.getDeckSize()).andStubReturn(SIZE_OF_DECK);
		expect(mockRandom.nextLong()).andReturn(42L);
		expect(mockPlayers[0].hasCard(CardType.DEFUSE)).andStubReturn(true);

		expect(mockPlayers[0].getIndexOfCard(CardType.DEFUSE)).andStubReturn(0);

		// Deck throws exception for invalid index
		mockDeck.insertExplodingKittenAtIndex(EasyMock.eq(invalidIndex),
				anyObject(Card.class));
		expectLastCall()
				.andThrow(new UnsupportedOperationException("Invalid index"));


		EasyMock.replay(mockDeck, mockRandom, mockInstantiator);
		EasyMock.replay((Object[]) mockPlayers);

		Game game = new Game(NUMBER_OF_PLAYERS,
				mockDeck, mockPlayers, mockRandom);
		Card explodingKitten = new Card(CardType.EXPLODING_KITTEN);

		// The exception should propagate directly
		Assertions.assertThrows(UnsupportedOperationException.class,
				() -> {
					game.playDefuse(invalidIndex, 0,
							explodingKitten);
				}, 
		"Should throw UnsupportedOperationException for invalid insert index");
	}

	@Test
	public void testPlayDefuse_playerZeroInsertZero() {
		final int playerIndex = 0;
		final int defuseIdx = 0;
		final int explodingKittenIdx = 0;
		final int numOfCards = 5;

		Deck mockDeck = EasyMock.createMock(Deck.class);
		Player[] players = new Player[5];
		for (int i = 0; i < 5; i++) {
			players[i] = EasyMock.createMock(Player.class);
		}
		Random mockRandom = EasyMock.createMock(Random.class);
		Card mockExplodingKittenCard = EasyMock.createMock(Card.class);

		// Set up expectations
		mockDeck.insertExplodingKittenAtIndex(explodingKittenIdx, mockExplodingKittenCard);
		expectLastCall().once();
		expect(players[playerIndex].getIndexOfCard(CardType.DEFUSE)).
				andStubReturn(defuseIdx);
		expect(players[playerIndex].removeCardFromHandAtIndex(defuseIdx)).
				andReturn(CardType.DEFUSE);
		expect(players[playerIndex].getHandSize()).andStubReturn(numOfCards - 1);
		expect(mockRandom.nextLong()).andReturn(42L);

		EasyMock.replay(mockDeck, mockRandom, mockExplodingKittenCard);
		for (Player p : players) {
			EasyMock.replay(p);
		}

		Game game = new Game(NUMBER_OF_PLAYERS, mockDeck, players, mockRandom, true);
		game.setCurPlayerNumOfTurns(1);

		game.playDefuse(explodingKittenIdx, playerIndex, mockExplodingKittenCard);

		EasyMock.verify(mockDeck, mockRandom, mockExplodingKittenCard);
		for (Player p : players) {
			EasyMock.verify(p);
		}
	}


	@Test
	public void testPlayDefuse_playerThreeInsertFive() {
		final int playerIndex = 3;
		final int defuseIdx = 0;
		final int explodingKittenIdx = 6;
		final int numOfCards = 7;

		Deck mockDeck = EasyMock.createMock(Deck.class);
		Player[] players = new Player[5];
		for (int i = 0; i < 5; i++) {
			players[i] = EasyMock.createMock(Player.class);
		}
		Random mockRandom = EasyMock.createMock(Random.class);
		Card mockExplodingKittenCard = EasyMock.createMock(Card.class);

		// Set up expectations
		mockDeck.insertExplodingKittenAtIndex(explodingKittenIdx, mockExplodingKittenCard);
		expectLastCall().once();
		expect(players[playerIndex].hasCard(CardType.DEFUSE)).
				andStubReturn(true);
		expect(players[playerIndex].getIndexOfCard(CardType.DEFUSE)).
				andStubReturn(defuseIdx);
		expect(players[playerIndex].removeCardFromHandAtIndex(defuseIdx)).
				andReturn(CardType.DEFUSE);
		expect(players[playerIndex].getHandSize()).andStubReturn(numOfCards - 1);
		expect(mockRandom.nextLong()).andReturn(42L);

		EasyMock.replay(mockDeck, mockRandom, mockExplodingKittenCard);
		for (Player p : players) {
			EasyMock.replay(p);
		}

		Game game = new Game(NUMBER_OF_PLAYERS, mockDeck, players, mockRandom, true);
		game.setCurPlayerNumOfTurns(1);

		game.playDefuse(explodingKittenIdx, playerIndex, mockExplodingKittenCard);

		EasyMock.verify(mockDeck, mockRandom, mockExplodingKittenCard);
		for (Player p : players) {
			EasyMock.verify(p);
		}
	}


	// Add test cases for playNameChange function

	private static final String INVALID_PLAYER_INDEX_EXCEPTION
			= "The player's index is out of range.";
	private static final String INVALID_CHANGED_PLAYER_INDEX_EXCEPTION
			= "The changed player's index is out of range.";
	private static final String SELECTED_PLAYER_IS_DEAD_EXCEPTION
			= "The changed player is not alive.";
	private static final String INVALID_NAME_LENGTH_EXCEPTION
			= "Name cannot be empty or too long (max 10 characters).";
	private static final String NAME_CANNOT_CONTAIN_SPACES_EXCEPTION
			= "Name cannot contain spaces.";
	private static final String INVALID_NAME_EXCEPTION
			= "Name can only contain letters and numbers.";

	@ParameterizedTest
	@ValueSource(ints = {-1, NUMBER_OF_PLAYERS})
	public void testPlayNameChange_invalidPlayerIndex(int invalidIndex) {
		// Setup
		int nameChangedPlayerIndex = 0;
		String newName = "aaa";
		int numOfPlayers = 4;

		Deck mockDeck = EasyMock.createMock(Deck.class);
		Random mockRandom = EasyMock.createMock(Random.class);
		Instantiator mockInstantiator = EasyMock.createMock(Instantiator.class);
		Player[] mockPlayers = new Player[numOfPlayers];

		for (int i = 0; i < numOfPlayers; i++) {
			mockPlayers[i] = EasyMock.createMock(Player.class);
		}

		expect(mockRandom.nextLong()).andReturn(42L);

		EasyMock.replay(mockDeck, mockRandom, mockInstantiator);
		EasyMock.replay((Object[]) mockPlayers);

		Game game = new Game(numOfPlayers, mockDeck,
				mockPlayers, mockRandom);

		UnsupportedOperationException exception = assertThrows(
				UnsupportedOperationException.class, () -> {
					game.playNameChange(invalidIndex,
							nameChangedPlayerIndex, newName);
				});

		// Verify the exception message
		assertEquals(INVALID_PLAYER_INDEX_EXCEPTION, exception.getMessage());

		EasyMock.verify(mockDeck, mockRandom, mockInstantiator);
		EasyMock.verify((Object[]) mockPlayers);
	}

	@ParameterizedTest
	@ValueSource(ints = {-1, NUMBER_OF_PLAYERS})
	public void testPlayNameChange_invalidNameChangedPlayerIndex(
			int invalidNameChangedPlayerIndex) {
		// Setup
		int playerIndex = 0;
		String newName = "aaa";
		int numOfPlayers = 4;

		Deck mockDeck = EasyMock.createMock(Deck.class);
		Random mockRandom = EasyMock.createMock(Random.class);
		Instantiator mockInstantiator = EasyMock.createMock(Instantiator.class);
		Player[] mockPlayers = new Player[numOfPlayers];

		for (int i = 0; i < numOfPlayers; i++) {
			mockPlayers[i] = EasyMock.createMock(Player.class);
		}

		expect(mockRandom.nextLong()).andReturn(42L);

		EasyMock.replay(mockDeck, mockRandom, mockInstantiator);
		EasyMock.replay((Object[]) mockPlayers);

		Game game = new Game(numOfPlayers, mockDeck,
				mockPlayers, mockRandom);

		// Execute and Verify

		UnsupportedOperationException exception = assertThrows(
				UnsupportedOperationException.class, () -> {
					game.playNameChange(playerIndex,
							invalidNameChangedPlayerIndex, newName);
				});

		// Verify the exception message
		assertEquals(INVALID_CHANGED_PLAYER_INDEX_EXCEPTION, exception.getMessage());

		EasyMock.verify(mockDeck, mockRandom, mockInstantiator);
		EasyMock.verify((Object[]) mockPlayers);
	}

	@Test
	public void testPlayNameChange_nameChangedPlayerNotAlive() {
		// Setup
		int playerIndex = 0;
		String newName = "aaa";
		int numOfPlayers = 4;
		int notAlivePlayerIndex = 3;

		Deck mockDeck = EasyMock.createMock(Deck.class);
		Random mockRandom = EasyMock.createMock(Random.class);
		Instantiator mockInstantiator = EasyMock.createMock(Instantiator.class);
		Player[] mockPlayers = new Player[numOfPlayers];

		for (int i = 0; i < numOfPlayers; i++) {
			mockPlayers[i] = EasyMock.createMock(Player.class);
			// Set up expectation for all players to be alive by default
			if (i == notAlivePlayerIndex) {
				expect(mockPlayers[i].getIsDead()).andReturn(false);
			}
		}

		// Override the expectation for the dead player
		expect(mockPlayers[notAlivePlayerIndex].getIsDead()).andReturn(true);
		expect(mockRandom.nextLong()).andReturn(42L);

		// Set strict expectations - no other method calls should be made
		EasyMock.replay(mockDeck, mockRandom, mockInstantiator);
		EasyMock.replay((Object[]) mockPlayers);

		Game game = new Game(numOfPlayers, mockDeck,
				mockPlayers, mockRandom);
		assertFalse(mockPlayers[notAlivePlayerIndex].getIsDead());

		// Execute and Verify
		UnsupportedOperationException exception = assertThrows(
				UnsupportedOperationException.class, () -> {
					game.playNameChange(playerIndex,
							notAlivePlayerIndex, newName);
				});

		// Verify the exception message
		assertEquals(SELECTED_PLAYER_IS_DEAD_EXCEPTION, exception.getMessage());

		EasyMock.verify(mockDeck, mockRandom, mockInstantiator);
		EasyMock.verify((Object[]) mockPlayers);
	}

	@ParameterizedTest
	@ValueSource(strings = {"", "\t\n\r", "ABCDabcd0123", "null"})
	public void testPlayNameChange_invalidNameLength(String invalidName) {
		// Setup
		int playerIndex = 3;
		int numOfPlayers = 4;
		int nameChangedPlayerIndex = 1;

		Deck mockDeck = EasyMock.createMock(Deck.class);
		Random mockRandom = EasyMock.createMock(Random.class);
		Instantiator mockInstantiator = EasyMock.createMock(Instantiator.class);
		Player[] mockPlayers = new Player[numOfPlayers];

		for (int i = 0; i < numOfPlayers; i++) {
			mockPlayers[i] = EasyMock.createMock(Player.class);
		}

		// Set up expectation for alive player
		expect(mockPlayers[nameChangedPlayerIndex].getIsDead()).andReturn(false);
		expect(mockRandom.nextLong()).andReturn(42L);

		EasyMock.replay(mockDeck, mockRandom, mockInstantiator);
		EasyMock.replay((Object[]) mockPlayers);

		Game game = new Game(numOfPlayers, mockDeck,
				mockPlayers, mockRandom);

		// Execute and Verify
		UnsupportedOperationException exception = assertThrows(
				UnsupportedOperationException.class, () -> {
					game.playNameChange(playerIndex, nameChangedPlayerIndex,
			"null".equals(invalidName) ? null : invalidName);
				});

		// Verify the exception message
		assertEquals(INVALID_NAME_LENGTH_EXCEPTION, exception.getMessage());

		EasyMock.verify(mockDeck, mockRandom, mockInstantiator);
		EasyMock.verify((Object[]) mockPlayers);
	}

	@Test
	public void testPlayNameChange_invalidStringWithSpace() {
		// Setup
		int playerIndex = 1;
		int numOfPlayers = 4;
		int nameChangedPlayerIndex = 1;
		String invalidName = "ABab01 986";

		Deck mockDeck = EasyMock.createMock(Deck.class);
		Random mockRandom = EasyMock.createMock(Random.class);
		Instantiator mockInstantiator = EasyMock.createMock(Instantiator.class);
		Player[] mockPlayers = new Player[numOfPlayers];

		for (int i = 0; i < numOfPlayers; i++) {
			mockPlayers[i] = EasyMock.createMock(Player.class);
		}

		// Set up expectation for alive player
		expect(mockPlayers[nameChangedPlayerIndex].getIsDead()).andReturn(false);
		expect(mockRandom.nextLong()).andReturn(42L);

		EasyMock.replay(mockDeck, mockRandom,
				mockInstantiator);
		EasyMock.replay((Object[]) mockPlayers);

		Game game = new Game(numOfPlayers, mockDeck,
				mockPlayers, mockRandom);

		// Execute and Verify
		UnsupportedOperationException exception = assertThrows(
				UnsupportedOperationException.class, () -> {
					game.playNameChange(playerIndex, nameChangedPlayerIndex,
							invalidName);
				});

		// Verify the exception message
		assertEquals(NAME_CANNOT_CONTAIN_SPACES_EXCEPTION, exception.getMessage());

		EasyMock.verify(mockDeck, mockRandom, mockInstantiator);
		EasyMock.verify((Object[]) mockPlayers);
	}

	@ParameterizedTest
	@ValueSource(strings = {"ABab01_2", "ABab01/!"})
	public void testPlayNameChange_invalidNameCharacters(String invalidName) {
		// Setup
		int playerIndex = 1;
		int numOfPlayers = 4;
		int nameChangedPlayerIndex = 0;

		Deck mockDeck = EasyMock.createMock(Deck.class);
		Random mockRandom = EasyMock.createMock(Random.class);
		Instantiator mockInstantiator = EasyMock.createMock(Instantiator.class);
		Player[] mockPlayers = new Player[numOfPlayers];

		for (int i = 0; i < numOfPlayers; i++) {
			mockPlayers[i] = EasyMock.createMock(Player.class);
		}

		// Set up expectation for alive player
		expect(mockPlayers[nameChangedPlayerIndex].getIsDead()).andReturn(false);
		expect(mockRandom.nextLong()).andReturn(42L);

		EasyMock.replay(mockDeck, mockRandom, mockInstantiator);
		EasyMock.replay((Object[]) mockPlayers);

		Game game = new Game(numOfPlayers, mockDeck,
				mockPlayers, mockRandom);

		// Execute and Verify
		UnsupportedOperationException exception = assertThrows(
				UnsupportedOperationException.class, () -> {
					game.playNameChange(playerIndex, nameChangedPlayerIndex,
							invalidName);
				});

		// Verify the exception message
		assertEquals(INVALID_NAME_EXCEPTION, exception.getMessage());

		EasyMock.verify(mockDeck, mockRandom, mockInstantiator);
		EasyMock.verify((Object[]) mockPlayers);
	}

	@ParameterizedTest
	@CsvSource({
			"1, 0, ABCabc012",  // Player 1 changes Player 0's name
			"0, 3, Player123",  // Player 0 changes Player 2's name
			"3, 1, NewName456", // Player 3 changes Player 1's name
	})
	public void testPlayNameChange_validNameChangeOtherName(int playerIndex,
		int nameChangedPlayerIndex, String newName) {
		// Setup
		int numOfPlayers = 4;
		int deadPlayerIndex = 2;

		Deck mockDeck = EasyMock.createMock(Deck.class);
		Random mockRandom = EasyMock.createMock(Random.class);
		Instantiator mockInstantiator = EasyMock.createMock(Instantiator.class);
		Player[] mockPlayers = new Player[numOfPlayers];

		for (int i = 0; i < numOfPlayers; i++) {
			mockPlayers[i] = EasyMock.createMock(Player.class);
			if (i == nameChangedPlayerIndex) {
				if (i == deadPlayerIndex) {
					expect(mockPlayers[i].getIsDead()).andReturn(true);
				} else {
					expect(mockPlayers[i].getIsDead())
							.andReturn(false);
				}
			}
		}

		// Set up expectations
		mockPlayers[nameChangedPlayerIndex].setPlayerName(newName);
		expectLastCall().once();
		expect(mockRandom.nextLong()).andReturn(42L);

		EasyMock.replay(mockDeck, mockRandom, mockInstantiator);
		EasyMock.replay((Object[]) mockPlayers);

		Game game = new Game(numOfPlayers, mockDeck,
				mockPlayers, mockRandom);

		// Execute
		game.playNameChange(playerIndex, nameChangedPlayerIndex, newName);

		// Verify
		EasyMock.verify(mockDeck, mockRandom, mockInstantiator);
		EasyMock.verify((Object[]) mockPlayers);
	}

	@ParameterizedTest
	@CsvSource({
			"1, 1, ABCabc012",  // Player 1 changes Player 0's name
			"0, 0, Player123",  // Player 0 changes Player 2's name
			"3, 3, NewName456", // Player 3 changes Player 1's name
	})
	public void testPlayNameChange_validNameChangeThemselvesNames(
			int playerIndex, int nameChangedPlayerIndex, String newName) {
		// Setup
		int numOfPlayers = 4;
		int deadPlayerIndex = 2;

		Deck mockDeck = EasyMock.createMock(Deck.class);
		Random mockRandom = EasyMock.createMock(Random.class);
		Instantiator mockInstantiator = EasyMock.createMock(Instantiator.class);
		Player[] mockPlayers = new Player[numOfPlayers];

		for (int i = 0; i < numOfPlayers; i++) {
			mockPlayers[i] = EasyMock.createMock(Player.class);
			if (i == nameChangedPlayerIndex) {
				if (i == deadPlayerIndex) {
					expect(mockPlayers[i].getIsDead()).andReturn(true);
				} else {
					expect(mockPlayers[i].getIsDead())
							.andReturn(false);
				}
			}
		}

		// Set up expectations
		mockPlayers[nameChangedPlayerIndex].setPlayerName(newName);
		expectLastCall().once();
		expect(mockRandom.nextLong()).andReturn(42L);

		EasyMock.replay(mockDeck, mockRandom, mockInstantiator);
		EasyMock.replay((Object[]) mockPlayers);

		Game game = new Game(numOfPlayers, mockDeck,
				mockPlayers, mockRandom);

		// Execute
		game.playNameChange(playerIndex, nameChangedPlayerIndex, newName);

		// Verify
		EasyMock.verify(mockDeck, mockRandom, mockInstantiator);
		EasyMock.verify((Object[]) mockPlayers);
	}

	@Test
	public void testPlaySeeTheFuture_deckEmpty_returnsEmptyList() {
		int playerIndex = 0;

		List<Card> deckPile = new ArrayList<>();
		Instantiator instantiator = new Instantiator();
		Deck realDeck = new Deck(deckPile, new Random(42),
				52, instantiator);

		Player realPlayer = new Player(0, "TestPlayer", instantiator);
		realPlayer.addCardToHand(new Card(CardType.SEE_THE_FUTURE));

		Player[] players = new Player[]{realPlayer};
		Game realGame = new Game(1, realDeck, players, new Random(42));

		ResourceBundle messages = ResourceBundle.getBundle("message", Locale.ENGLISH);
		GameUI ui = new GameUI(realGame, messages);

		List<CardType> result = ui.playSeeTheFuture(playerIndex);
		Assertions.assertTrue(result.isEmpty());
		Assertions.assertFalse(realPlayer.getHand().stream()
				.anyMatch(card -> card.getCardType() == CardType.SEE_THE_FUTURE));
	}


	@Test
	public void testPlaySeeTheFuture_deckFiveCards_returnsTopTwoCardTypes() {
		int playerIndex = 0;

		List<Card> deckPile = new ArrayList<>(List.of(
				new Card(CardType.SKIP),
				new Card(CardType.SKIP),
				new Card(CardType.SHUFFLE),
				new Card(CardType.ATTACK),  // second top
				new Card(CardType.NOPE)     // top
		));
		
		Instantiator instantiator = new Instantiator();
		Deck deck = new Deck(deckPile, new Random(42), 52, instantiator);

		Player player = new Player(0, "TestPlayer", instantiator);
		player.addCardToHand(new Card(CardType.SEE_THE_FUTURE));

		Player[] players = new Player[]{player};
		Game game = new Game(1, deck, players, new Random(42));

		ResourceBundle messages = ResourceBundle.getBundle("message", Locale.ENGLISH);
		GameUI ui = new GameUI(game, messages);

		List<CardType> result = ui.playSeeTheFuture(playerIndex);

		Assertions.assertEquals(List.of(CardType.SKIP, CardType.SKIP), result);
		Assertions.assertFalse(player.getHand().stream()
				.anyMatch(card -> card.getCardType() == CardType.SEE_THE_FUTURE));
	}


	@Test
	public void testPlaySeeTheFuture_deckOneCard_returnsOneCardType() {
		int playerIndex = 0;

		List<Card> deckPile = new ArrayList<>(List.of(
				new Card(CardType.ATTACK) // top = index 0
		));

		Instantiator instantiator = new Instantiator();
		Deck deck = new Deck(deckPile, new Random(42), 52, instantiator);

		Player player = new Player(0, "TestPlayer", instantiator);
		player.addCardToHand(new Card(CardType.SEE_THE_FUTURE));

		Player[] players = new Player[]{player};
		Game game = new Game(1, deck, players, new Random(42));

		ResourceBundle messages = ResourceBundle.getBundle("message", Locale.ENGLISH);
		GameUI ui = new GameUI(game, messages);

		List<CardType> result = ui.playSeeTheFuture(playerIndex);

		Assertions.assertEquals(List.of(CardType.ATTACK), result);
		Assertions.assertFalse(player.getHand().stream()
				.anyMatch(card -> card.getCardType() == CardType.SEE_THE_FUTURE));
	}


	@Test
	public void testPlaySeeTheFuture_deckTwoCards_returnsTwoCardTypes() {
		int playerIndex = 0;

		Card card1 = new Card(CardType.SHUFFLE);
		Card card2 = new Card(CardType.SKIP);
		List<Card> deckPile = new ArrayList<>(List.of(card2, card1)); // index: 0, 1

		Instantiator instantiator = new Instantiator();
		Deck realDeck = new Deck(deckPile, new Random(42), 52, instantiator);

		Player realPlayer = new Player(0, "TestPlayer", instantiator);
		realPlayer.addCardToHand(new Card(CardType.SEE_THE_FUTURE));

		Player[] players = new Player[]{realPlayer};

		Game realGame = new Game(1, realDeck, players, new Random(42));

		// messages
		ResourceBundle messages = ResourceBundle.getBundle("message", Locale.ENGLISH);

		GameUI ui = new GameUI(realGame, messages);

		List<CardType> result = ui.playSeeTheFuture(playerIndex);

		Assertions.assertEquals(List.of(CardType.SKIP, CardType.SKIP), result);
		Assertions.assertFalse(realPlayer.getHand().stream()
				.anyMatch(card -> card.getCardType() == CardType.SEE_THE_FUTURE));
	}


	private static final String NO_NOPE_CARD_IN_HAND
			= "The player doesn't have NOPE card.";

	@ParameterizedTest
	@ValueSource(ints = {-1, NUMBER_OF_PLAYERS})
	public void testPlayNope_invalidPlayerIndex(int invalidIndex) {
		int numOfPlayers = 4;

		Deck mockDeck = EasyMock.createMock(Deck.class);
		Random mockRandom = EasyMock.createMock(Random.class);
		Instantiator mockInstantiator = EasyMock.createMock(Instantiator.class);
		Player[] mockPlayers = new Player[numOfPlayers];

		for (int i = 0; i < numOfPlayers; i++) {
			mockPlayers[i] = EasyMock.createMock(Player.class);
		}


		expect(mockRandom.nextLong()).andReturn(42L);

		EasyMock.replay(mockDeck, mockRandom, mockInstantiator);
		EasyMock.replay((Object[]) mockPlayers);

		Game game = new Game(numOfPlayers, mockDeck,
				mockPlayers, mockRandom);

		UnsupportedOperationException exception = assertThrows(
				UnsupportedOperationException.class, () -> {
					game.playNope(invalidIndex);
				});

		// Verify the exception message
		assertEquals(INVALID_PLAYER_INDEX_EXCEPTION, exception.getMessage());

		EasyMock.verify(mockDeck, mockRandom, mockInstantiator);
		EasyMock.verify((Object[]) mockPlayers);
	}

	@Test
	public void testPlayNope_noNopeInHand() {
		int numOfPlayers = 4;
		int playerIndex = 0;

		Deck mockDeck = EasyMock.createMock(Deck.class);
		Random mockRandom = EasyMock.createMock(Random.class);
		Instantiator mockInstantiator = EasyMock.createMock(Instantiator.class);
		Player[] mockPlayers = new Player[numOfPlayers];

		for (int i = 0; i < numOfPlayers; i++) {
			mockPlayers[i] = EasyMock.createMock(Player.class);
		}

		expect(mockRandom.nextLong()).andReturn(42L);
		expect(mockPlayers[playerIndex].
				hasCard(CardType.NOPE)).andReturn(false);

		EasyMock.replay(mockDeck, mockRandom, mockInstantiator);
		EasyMock.replay((Object[]) mockPlayers);

		Game game = new Game(numOfPlayers, mockDeck, mockPlayers, mockRandom);

		UnsupportedOperationException exception = assertThrows(
				UnsupportedOperationException.class, () -> {
					game.playNope(playerIndex);
				});

		// Verify the exception message
		assertEquals(NO_NOPE_CARD_IN_HAND, exception.getMessage());

		EasyMock.verify(mockDeck, mockRandom, mockInstantiator);
		EasyMock.verify((Object[]) mockPlayers);
	}

	@Test
	public void testPlayNope_nopeStackOdd_returnsFalse() {
		int numOfPlayers = 4;
		int playerIndex = 0;

		Deck mockDeck = EasyMock.createMock(Deck.class);
		Random mockRandom = EasyMock.createMock(Random.class);
		Instantiator mockInstantiator = EasyMock.createMock(Instantiator.class);
		Player[] mockPlayers = new Player[numOfPlayers];

		for (int i = 0; i < numOfPlayers; i++) {
			mockPlayers[i] = EasyMock.createMock(Player.class);
		}

		expect(mockRandom.nextLong()).andReturn(42L);
		// First playNope: set up for the first NOPE (to make stack odd)
		expect(mockPlayers[playerIndex].hasCard(CardType.NOPE)).andReturn(true);
		expect(mockPlayers[playerIndex]
				.getIndexOfCard(CardType.NOPE)).andReturn(0);
		expect(mockPlayers[playerIndex]
				.removeCardFromHandAtIndex(0)).andReturn(CardType.NOPE);
		// Second playNope: set up for the second NOPE (main test)
		// nopestack will always keep in this test
		expect(mockPlayers[playerIndex].hasCard(CardType.NOPE)).andReturn(true);
		expect(mockPlayers[playerIndex]
				.getIndexOfCard(CardType.NOPE)).andReturn(0);
		expect(mockPlayers[playerIndex]
				.removeCardFromHandAtIndex(0)).andReturn(CardType.NOPE);

		EasyMock.replay(mockDeck, mockRandom, mockInstantiator);
		EasyMock.replay((Object[]) mockPlayers);

		Game game = new Game(numOfPlayers, mockDeck,
				mockPlayers, mockRandom);

		// Make the stack odd
		game.playNope(playerIndex);

		// Now the global nopeStack size is 1 (odd). Main test logic:
		boolean result = game.playNope(playerIndex); // stack size now 2 (even)
		assertFalse(result);

		EasyMock.verify(mockDeck, mockRandom, mockInstantiator);
		EasyMock.verify((Object[]) mockPlayers);
	}

	@Test
	public void testPlayNope_nopeStackEven_returnsTrue() {
		int numOfPlayers = 4;
		int playerIndex0 = 0;
		int playerIndex1 = 1;
		int playerIndex3 = 3;

		Deck mockDeck = EasyMock.createMock(Deck.class);
		Random mockRandom = EasyMock.createMock(Random.class);
		Instantiator mockInstantiator = EasyMock.createMock(Instantiator.class);
		Player[] mockPlayers = new Player[numOfPlayers];

		for (int i = 0; i < numOfPlayers; i++) {
			mockPlayers[i] = EasyMock.createMock(Player.class);
		}

		expect(mockRandom.nextLong()).andReturn(42L);
		// First playNope: player 0
		expect(mockPlayers[playerIndex0].hasCard(CardType.NOPE)).andReturn(true);
		expect(mockPlayers[playerIndex0]
				.getIndexOfCard(CardType.NOPE)).andReturn(0);
		expect(mockPlayers[playerIndex0]
				.removeCardFromHandAtIndex(0)).andReturn(CardType.NOPE);
		// Second playNope: player 1
		expect(mockPlayers[playerIndex1].hasCard(CardType.NOPE)).andReturn(true);
		expect(mockPlayers[playerIndex1]
				.getIndexOfCard(CardType.NOPE)).andReturn(0);
		expect(mockPlayers[playerIndex1]
				.removeCardFromHandAtIndex(0)).andReturn(CardType.NOPE);
		// Third playNope: player 3 (main test)
		expect(mockPlayers[playerIndex3].hasCard(CardType.NOPE)).andReturn(true);
		expect(mockPlayers[playerIndex3]
				.getIndexOfCard(CardType.NOPE)).andReturn(0);
		expect(mockPlayers[playerIndex3]
				.removeCardFromHandAtIndex(0)).andReturn(CardType.NOPE);

		EasyMock.replay(mockDeck, mockRandom, mockInstantiator);
		EasyMock.replay((Object[]) mockPlayers);
		Game game = new Game(numOfPlayers, mockDeck,
				mockPlayers, mockRandom);


		// Make the stack even (size 2)
		game.playNope(playerIndex0); // stack size 1 (odd)
		game.playNope(playerIndex1); // stack size 2 (even)

		// Now the global nopeStack size is 2 (even). Main test logic:
		boolean result = game.playNope(playerIndex3); // stack size now 3 (odd)
		assertTrue(result);

		EasyMock.verify(mockDeck, mockRandom, mockInstantiator);
		EasyMock.verify((Object[]) mockPlayers);
	}

	@Test
	public void testPlayAttackCardWithTwoPlayers() {
		final int numPlayers = 2;

		Deck mockDeck = EasyMock.createMock(Deck.class);
		Random mockRand = EasyMock.createMock(Random.class);
		expect(mockRand.nextLong()).andReturn(42L);


		Player p0 = EasyMock.createMock(Player.class);
		Player p1 = EasyMock.createMock(Player.class);
		Player[] players = {p0, p1};


		expect(p0.getIsDead()).andReturn(false).anyTimes();
		expect(p1.getIsDead()).andReturn(false).anyTimes();


		expect(p0.removeCardFromHandAtIndex(0)).andReturn(CardType.ATTACK);

		EasyMock.replay(mockDeck, mockRand, p0, p1);


		Game game = new Game(numPlayers, mockDeck, players, mockRand);
		game.setCurrentPlayerTurn(0);
		game.setCurrentPlayerNumberOfTurns(0);

		// use playAttackCard
		game.playAttackCard(0);


		assertEquals(2, game.getNumberOfAttacks());
		assertTrue(game.getAttacked());
		assertEquals(1, game.getAttackCounter());

		EasyMock.verify(mockDeck, mockRand, p0, p1);
	}


	@Test
	public void testPlayAttackInvalidPlayerCount_shouldThrowException() {
		int numPlayers = 1;
		Deck mockDeck = EasyMock.createMock(Deck.class);
		Player mockPlayer = EasyMock.createMock(Player.class);
		Random mockRandom = EasyMock.createMock(Random.class);

		expect(mockRandom.nextLong()).
				andReturn(42L); // rand.nextLong() needs preivous recording
		expect(mockPlayer.removeCardFromHandAtIndex(0))
				.andThrow(new IllegalArgumentException("No attack card"));

		EasyMock.replay(mockDeck, mockPlayer, mockRandom);

		Player[] players = new Player[]{mockPlayer};
		Game game = new Game(numPlayers, mockDeck, players, mockRandom);

		game.setCurrentPlayerTurn(0);
		game.setCurrentPlayerNumberOfTurns(1);

		assertThrows(IllegalArgumentException.class, () -> {
			game.playAttackCard(0);
		});

		EasyMock.verify(mockDeck, mockPlayer, mockRandom);
	}

	@Test
	public void testPlayAttackCardTargetsNextPlayer_whenCurrentIsZero() {
		int numPlayers = 3;
		Deck mockDeck = EasyMock.createMock(Deck.class);
		Random mockRand = EasyMock.createMock(Random.class);
		expect(mockRand.nextLong()).andReturn(42L);

		Player p0 = EasyMock.createMock(Player.class); // currentPlayer
		Player p1 = EasyMock.createMock(Player.class); // expected target
		Player p2 = EasyMock.createMock(Player.class); // unused


		expect(p0.getIsDead()).andReturn(false).anyTimes();
		expect(p1.getIsDead()).andReturn(false).anyTimes();
		expect(p2.getIsDead()).andReturn(false).anyTimes();


		expect(p0.removeCardFromHandAtIndex(0))
				.andReturn(CardType.ATTACK);

		EasyMock.replay(mockDeck, mockRand, p0, p1, p2);

		Player[] players = new Player[]{p0, p1, p2};
		Game game = new Game(numPlayers, mockDeck, players, mockRand);

		game.setCurrentPlayerTurn(0);
		game.setCurrentPlayerNumberOfTurns(0);

		game.playAttackCard(0);
		game.setTurnToTargetedIndexIfAttackOccurred();


		assertEquals(1, game.getPlayerTurn());
		assertEquals(2, game.getNumberOfTurns());

		EasyMock.verify(mockDeck, mockRand, p0, p1, p2);
	}


	@Test
	public void testPlayAttackWrapAroundGoesToZero() {
		int numPlayers = 3;
		Random rand = EasyMock.createMock(Random.class);
		Deck deck = EasyMock.createMock(Deck.class);

		Player p0 = EasyMock.createMock(Player.class);
		Player p1 = EasyMock.createMock(Player.class);
		Player p2 = EasyMock.createMock(Player.class);

		expect(rand.nextLong()).andReturn(42L);
		expect(p0.getIsDead()).andReturn(false).anyTimes();
		expect(p1.getIsDead()).andReturn(false).anyTimes();
		expect(p2.getIsDead()).andReturn(false).anyTimes();

		EasyMock.replay(rand, deck, p0, p1, p2);

		Player[] players = {p0, p1, p2};
		Game game = new Game(numPlayers, deck, players, rand);
		game.setCurrentPlayerTurn(numPlayers - 1);
		game.setCurrentPlayerNumberOfTurns(0);
		game.playAttack();

		assertEquals(0, game.getAttackCounter());
		assertEquals(2, game.getNumberOfAttacks());

		EasyMock.verify(rand, deck, p0, p1, p2);
	}

	@Test
	public void testPlayAttackSetCurrentPlayerTurnNegative_shouldThrow() {
		int numPlayers = 2;
		Deck deck = EasyMock.createMock(Deck.class);
		Player p1 = EasyMock.createMock(Player.class);
		Player p2 = EasyMock.createMock(Player.class);
		Random rand = EasyMock.createMock(Random.class);
		expect(rand.nextLong()).andReturn(42L);

		EasyMock.replay(deck, p1, p2, rand);

		Game game = new Game(numPlayers, deck,
				new Player[]{p1, p2}, rand);

		assertThrows(IllegalArgumentException.class, () -> {
			game.setCurrentPlayerTurn(-1);
		});

		EasyMock.verify(deck, p1, p2, rand);
	}

	@Test
	public void testPlayAttackDouble_addsUpToFourAttacks() {
		int numPlayers = 3;
		Deck deck = EasyMock.createMock(Deck.class);
		Player p1 = EasyMock.createMock(Player.class);
		Player p2 = EasyMock.createMock(Player.class);
		Player p3 = EasyMock.createMock(Player.class);
		Random rand = EasyMock.createMock(Random.class);

		expect(rand.nextLong()).andReturn(42L);

		expect(p1.getIsDead()).andReturn(false).anyTimes();
		expect(p2.getIsDead()).andReturn(false).anyTimes();
		expect(p3.getIsDead()).andReturn(false).anyTimes();

		EasyMock.replay(deck, p1, p2, p3, rand);

		Player[] players = {p1, p2, p3};
		Game game = new Game(numPlayers, deck, players, rand);

		game.setCurrentPlayerTurn(0);
		game.setCurrentPlayerNumberOfTurns(0);

		game.playAttack(); // +2
		game.playAttack(); // +2

		assertEquals(4, game.getNumberOfAttacks());
		assertTrue(game.getAttacked());

		EasyMock.verify(deck, p1, p2, p3, rand);
	}

	@Test
	public void testPlayAttackSkipsMiddleDeadPlayer() {
		int numPlayers = 3;
		Deck deck = EasyMock.createMock(Deck.class);
		Player p0 = EasyMock.createMock(Player.class);
		Player p1 = EasyMock.createMock(Player.class);
		Player p2 = EasyMock.createMock(Player.class);
		Random rand = EasyMock.createMock(Random.class);

		expect(rand.nextLong()).andReturn(42L);

		expect(p1.getIsDead()).andReturn(true).anyTimes();
		expect(p2.getIsDead()).andReturn(false).anyTimes();

		EasyMock.replay(deck, p0, p1, p2, rand);

		Player[] players = {p0, p1, p2};
		Game game = new Game(numPlayers, deck, players, rand);
		game.setCurrentPlayerTurn(0);
		game.setCurrentPlayerNumberOfTurns(0);

		game.playAttack();

		assertEquals(2, game.getAttackCounter());
		assertEquals(2, game.getNumberOfAttacks());

		EasyMock.verify(deck, p0, p1, p2, rand);
	}

	@Test
	public void testPlayAttackWhenAllOthersDead_shouldStillWork() {
		int numPlayers = 3;
		Deck deck = EasyMock.createMock(Deck.class);
		Player p0 = EasyMock.createMock(Player.class); // alive
		Player p1 = EasyMock.createMock(Player.class); // dead
		Player p2 = EasyMock.createMock(Player.class); // dead
		Random rand = EasyMock.createMock(Random.class);

		expect(rand.nextLong()).andReturn(42L);

		expect(p0.getIsDead()).andReturn(false).anyTimes();
		expect(p1.getIsDead()).andReturn(true).anyTimes();
		expect(p2.getIsDead()).andReturn(true).anyTimes();

		EasyMock.replay(deck, p0, p1, p2, rand);

		Player[] players = {p0, p1, p2};
		Game game = new Game(numPlayers, deck, players, rand);
		game.setCurrentPlayerTurn(0);
		game.setCurrentPlayerNumberOfTurns(0);

		game.playAttack();

		assertEquals(0, game.getAttackCounter());
		assertEquals(2, game.getNumberOfAttacks());

		EasyMock.verify(deck, p0, p1, p2, rand);
	}


	@Test
	public void testPlayAttackTransferUpdatesTurnsCorrectly() {
		int numPlayers = 3;
		Deck deck = EasyMock.createMock(Deck.class);
		Player p0 = EasyMock.createMock(Player.class);
		Player p1 = EasyMock.createMock(Player.class);
		Player p2 = EasyMock.createMock(Player.class);
		Random rand = EasyMock.createMock(Random.class);

		expect(rand.nextLong()).andReturn(42L);
		expect(p1.getIsDead()).andReturn(false).anyTimes();

		EasyMock.replay(deck, p0, p1, p2, rand);

		Player[] players = {p0, p1, p2};
		Game game = new Game(numPlayers, deck, players, rand);

		game.setCurrentPlayerTurn(0);
		game.setCurrentPlayerNumberOfTurns(0);
		game.setNumberOfAttacks(0);

		game.playAttack(); // now attacked = true, attackCounter set to 1
		game.setTurnToTargetedIndexIfAttackOccurred(); // transfers attack

		assertEquals(1, game.getPlayerTurn()); // target
		assertEquals(2, game.getNumberOfTurns()); // got 2 turns from attack
		assertEquals(0, game.getNumberOfAttacks()); // reset

		EasyMock.verify(deck, p0, p1, p2, rand);
	}


	@Test
	void testPlayAttackCard_withNonAttackCard_throwsException() {
		// Arrange
		Deck dummyDeck = EasyMock.createMock(Deck.class);
		Player mockPlayer = EasyMock.createMock(Player.class);

		// Expect: removeCardFromHandAtIndex returns a non-ATTACK card type
		EasyMock.expect(mockPlayer.removeCardFromHandAtIndex(0))
				.andReturn(CardType.SKIP);  // not an ATTACK card

		EasyMock.replay(dummyDeck, mockPlayer);

		Game game = new Game(1, dummyDeck, new Player[]{ mockPlayer }, new Random(), true);

		// Act & Assert
		IllegalArgumentException ex = assertThrows(
				IllegalArgumentException.class,
				() -> game.playAttackCard(0)
		);
		assertEquals("Not an Attack card", ex.getMessage());

		EasyMock.verify(mockPlayer);
	}

	
	@Test
	public void testPlayCatCard_validPair_stealsCard() {
		//TC1
		int numPlayers = 2;
		int actorIndex = 0;// current player
		int targetIndex = 1;//target player

		Deck mockDeck = EasyMock.createMock(Deck.class);
		Random mockRandom = EasyMock.createMock(Random.class);
		Instantiator mockInstantiator = EasyMock.createMock(Instantiator.class);

		Player[] mockPlayers = new Player[numPlayers];
		for (int i = 0; i < numPlayers; i++) {
			mockPlayers[i] = EasyMock.createMock(Player.class);
		}

		expect(mockRandom.nextLong()).andReturn(42L);

		//current plyer has two card
		expect(mockPlayers[actorIndex].getHandSize())
				.andReturn(2).times(2);

		//mock cat card and the stolen card
		CardType catType = CardType.CAT_ONE;
		CardType stolenType = CardType.SKIP;

		Card mockCat = EasyMock.createMock(Card.class);

		expect(mockCat.getCardType()).andReturn(catType).anyTimes();
		EasyMock.replay(mockCat);

		//current player has two CAT_ONE card
		expect(mockPlayers[actorIndex].getCardAt(0))
				.andReturn(mockCat);
		expect(mockPlayers[actorIndex].getCardAt(1))
				.andReturn(mockCat);

		// remove two CAT_ONE from current player
		expect(mockPlayers[actorIndex].removeCardFromHandAtIndex(1))
				.andReturn(catType);
		expect(mockPlayers[actorIndex].removeCardFromHandAtIndex(0))
				.andReturn(catType);

		//get the card from the target player
		mockPlayers[actorIndex].addCardToHand(EasyMock.isA(Card.class));
		expectLastCall();

		//Mock target is alive and has a card
		expect(mockPlayers[targetIndex].getIsDead()).andReturn(false);
		expect(mockPlayers[targetIndex].getHandSize()).andReturn(1).times(2);
		;

		// remove SKIP card
		expect(mockPlayers[targetIndex].removeCardFromHandAtIndex(0))
				.andReturn(stolenType);

		//replay mock
		EasyMock.replay(mockDeck, mockRandom, mockInstantiator);
		EasyMock.replay((Object[]) mockPlayers);

		Game game = new Game(
				numPlayers,
				mockDeck,
				mockPlayers,
				mockRandom);

		//current player index, index of first cat card,
		//index of first cat card, target player index
		game.playCatCard(actorIndex, 0, 1, targetIndex);

		//verify
		EasyMock.verify(mockDeck, mockRandom, mockInstantiator);
		EasyMock.verify((Object[]) mockPlayers);
	}

	@Test
	public void testPlayCatCard_invalidPlayerIndex_throwsException() {
		//TC2
		int numPlayers = 2;
		int actorIndex = -1;
		int targetIndex = 1;

		Deck mockDeck = EasyMock.createMock(Deck.class);
		Random mockRandom = EasyMock.createMock(Random.class);
		Instantiator mockInstantiator = EasyMock.createMock(Instantiator.class);

		Player[] mockPlayers = new Player[numPlayers];
		for (int i = 0; i < numPlayers; i++) {
			mockPlayers[i] = EasyMock.createMock(Player.class);
		}

		expect(mockRandom.nextLong()).andReturn(42L);

		EasyMock.replay(mockDeck, mockRandom, mockInstantiator);
		EasyMock.replay((Object[]) mockPlayers);

		Game game = new Game(numPlayers, mockDeck, mockPlayers, mockRandom);

		UnsupportedOperationException thrown = assertThrows(
				UnsupportedOperationException.class,
				() -> game.playCatCard(actorIndex, 0, 1, targetIndex)
		);
		assertEquals("The player's index is out of range.", thrown.getMessage());

		EasyMock.verify(mockDeck, mockRandom, mockInstantiator);
		EasyMock.verify((Object[]) mockPlayers);
	}

	@Test
	public void testPlayCatCard_sameIndex_shouldThrowNoCatPairException() throws Exception {
		//Tc3
		int numPlayers   = 2;
		int actorIndex   = 0;
		int targetIndex  = 1;
		int sameIndex    = 2;

		// --- Mocks ---
		Deck mockDeck     = EasyMock.createMock(Deck.class);
		Random mockRandom = EasyMock.createMock(Random.class);
		Player[] players  = new Player[numPlayers];
		for (int i = 0; i < numPlayers; i++) {
			players[i] = EasyMock.createMock(Player.class);
		}

		// Game constructor will call mockRandom.nextLong()
		EasyMock.expect(mockRandom.nextLong()).andReturn(123L);

		// isValidCardIndex(...) will call getHandSize()
		EasyMock.expect(players[actorIndex].getHandSize()).andReturn(3).anyTimes();

		// getCardAt(...) might be called before we hit the throw
		Card mockCat = EasyMock.createMock(Card.class);
		EasyMock.expect(players[actorIndex].getCardAt(sameIndex))
				.andReturn(mockCat).times(2);
		EasyMock.expect(mockCat.getCardType())
				.andReturn(CardType.CAT_ONE).anyTimes();
		EasyMock.replay(mockCat);

		// target checks (in case code goes that far)
		EasyMock.expect(players[targetIndex].getIsDead()).andReturn(false).anyTimes();
		EasyMock.expect(players[targetIndex].getHandSize()).andReturn(1).anyTimes();
		EasyMock.expect(players[targetIndex].removeCardFromHandAtIndex(EasyMock.anyInt()))
				.andReturn(CardType.SKIP).anyTimes();

		// --- Replay all ---
		EasyMock.replay(mockDeck, mockRandom);
		EasyMock.replay((Object[]) players);

		// --- Act ---
		Game game = new Game(numPlayers, mockDeck, players, mockRandom);
		UnsupportedOperationException ex = assertThrows(
				UnsupportedOperationException.class,
				() -> game.playCatCard(actorIndex, sameIndex,
						sameIndex, targetIndex)
		);

		// --- Assert ---
		assertEquals(
				"The player doesn't have two matching Cat cards.",
				ex.getMessage()
		);

		// --- Verify mocks ---
		EasyMock.verify(mockDeck, mockRandom);
		EasyMock.verify((Object[]) players);
	}

	@Test
	public void testPlayCatCard_differentCatTypes_throwsException() {
		//TC4
		int numPlayers = 2;
		int actorIndex = 0;
		int targetIndex = 1;

		Deck mockDeck = EasyMock.createMock(Deck.class);
		Random mockRandom = EasyMock.createMock(Random.class);
		Instantiator mockInstantiator = EasyMock.createMock(Instantiator.class);

		Player[] mockPlayers = new Player[numPlayers];
		for (int i = 0; i < numPlayers; i++) {
			mockPlayers[i] = EasyMock.createMock(Player.class);
		}

		expect(mockRandom.nextLong()).andReturn(42L);

		//current player has two card
		expect(mockPlayers[actorIndex].getHandSize())
				.andReturn(2).times(2);

		//mock two card with two different CAT card type
		Card mockCat1 = EasyMock.createMock(Card.class);
		Card mockCat2 = EasyMock.createMock(Card.class);

		expect(mockCat1.getCardType()).andReturn(CardType.CAT_ONE).anyTimes();
		expect(mockCat2.getCardType()).andReturn(CardType.CAT_TWO).anyTimes();
		EasyMock.replay(mockCat1, mockCat2);

		expect(mockPlayers[actorIndex].getCardAt(0)).andReturn(mockCat1);
		expect(mockPlayers[actorIndex].getCardAt(1)).andReturn(mockCat2);

		EasyMock.replay(mockDeck, mockRandom, mockInstantiator);
		EasyMock.replay((Object[]) mockPlayers);

		Game game = new Game(numPlayers, mockDeck, mockPlayers, mockRandom);

		UnsupportedOperationException ex = assertThrows(
				UnsupportedOperationException.class,
				() -> game.playCatCard(actorIndex, 0, 1, targetIndex)
		);

		assertEquals(
				"The player doesn't have two matching Cat cards."
				, ex.getMessage());

		EasyMock.verify(mockDeck, mockRandom, mockInstantiator);
		EasyMock.verify((Object[]) mockPlayers);
	}

	@Test
	public void testPlayCatCard_sameTypeButNotCat_throwsException() {
		//TC5
		int numPlayers = 2;
		int actorIndex = 0;
		int targetIndex = 1;

		Deck mockDeck = EasyMock.createMock(Deck.class);
		Random mockRandom = EasyMock.createMock(Random.class);
		Instantiator mockInstantiator = EasyMock.createMock(Instantiator.class);

		Player[] mockPlayers = new Player[numPlayers];
		for (int i = 0; i < numPlayers; i++) {
			mockPlayers[i] = EasyMock.createMock(Player.class);
		}

		expect(mockRandom.nextLong()).andReturn(42L);

		//mock two same card but not CAT card, SKIP and SKIP
		expect(mockPlayers[actorIndex].getHandSize()).andReturn(2).times(2);

		Card mockSkip1 = EasyMock.createMock(Card.class);
		Card mockSkip2 = EasyMock.createMock(Card.class);

		expect(mockSkip1.getCardType()).andReturn(CardType.SKIP).anyTimes();
		expect(mockSkip2.getCardType()).andReturn(CardType.SKIP).anyTimes();
		EasyMock.replay(mockSkip1, mockSkip2);

		expect(mockPlayers[actorIndex].getCardAt(0)).andReturn(mockSkip1);
		expect(mockPlayers[actorIndex].getCardAt(1)).andReturn(mockSkip2);

		EasyMock.replay(mockDeck, mockRandom, mockInstantiator);
		EasyMock.replay((Object[]) mockPlayers);

		Game game = new Game(numPlayers, mockDeck, mockPlayers, mockRandom);

		UnsupportedOperationException ex = assertThrows(
				UnsupportedOperationException.class,
				() -> game.playCatCard(actorIndex, 0, 1, targetIndex)
		);

		assertEquals(
				"The player doesn't have two matching Cat cards."
				, ex.getMessage());

		EasyMock.verify(mockDeck, mockRandom, mockInstantiator);
		EasyMock.verify((Object[]) mockPlayers);
	}

	@Test
	public void testPlayCatCard_targetPlayerDead_throwsException() {
		//TC6
		int numPlayers = 2;
		int actorIndex = 0;
		int targetIndex = 1;

		Deck mockDeck = EasyMock.createMock(Deck.class);
		Random mockRandom = EasyMock.createMock(Random.class);
		Instantiator mockInstantiator = EasyMock.createMock(Instantiator.class);

		Player[] mockPlayers = new Player[numPlayers];
		for (int i = 0; i < numPlayers; i++) {
			mockPlayers[i] = EasyMock.createMock(Player.class);
		}

		expect(mockRandom.nextLong()).andReturn(42L);

		// actor player has 2 cards
		expect(mockPlayers[actorIndex].getHandSize())
				.andReturn(2).times(2);

		// mock CAT cards
		Card mockCat = EasyMock.createMock(Card.class);
		expect(mockCat.getCardType()).andReturn(CardType.CAT_TWO).anyTimes();
		EasyMock.replay(mockCat);

		expect(mockPlayers[actorIndex].getCardAt(0))
				.andReturn(mockCat);
		expect(mockPlayers[actorIndex].getCardAt(1))
				.andReturn(mockCat);

		// target player is dead
		expect(mockPlayers[targetIndex].getIsDead()).andReturn(true);

		EasyMock.replay(mockDeck, mockRandom, mockInstantiator);
		EasyMock.replay((Object[]) mockPlayers);

		Game game = new Game(numPlayers, mockDeck, mockPlayers, mockRandom);

		UnsupportedOperationException ex = assertThrows(
				UnsupportedOperationException.class,
				() -> game.playCatCard(actorIndex, 0, 1, targetIndex)
		);

		assertEquals(
				"Invalid target: player is dead or has no cards."
				, ex.getMessage());

		EasyMock.verify(mockDeck, mockRandom, mockInstantiator);
		EasyMock.verify((Object[]) mockPlayers);
	}

	@Test
	public void testPlayCatCard_targetHasNoCards_throwsException() {
		//TC7
		int numPlayers = 2;
		int actorIndex = 0;
		int targetIndex = 1;

		Deck mockDeck = EasyMock.createMock(Deck.class);
		Random mockRandom = EasyMock.createMock(Random.class);
		Instantiator mockInstantiator = EasyMock.createMock(Instantiator.class);

		Player[] mockPlayers = new Player[numPlayers];
		for (int i = 0; i < numPlayers; i++) {
			mockPlayers[i] = EasyMock.createMock(Player.class);
		}

		expect(mockRandom.nextLong()).andReturn(42L);

		// actor player has 2 cards
		expect(mockPlayers[actorIndex].getHandSize()).andReturn(2).times(2);

		// mock valid CAT cards
		Card mockCat = EasyMock.createMock(Card.class);
		expect(mockCat.getCardType()).andReturn(CardType.CAT_THREE).anyTimes();
		EasyMock.replay(mockCat);

		expect(mockPlayers[actorIndex].getCardAt(0)).andReturn(mockCat);
		expect(mockPlayers[actorIndex].getCardAt(1)).andReturn(mockCat);

		// target player is alive but has no cards
		expect(mockPlayers[targetIndex].getIsDead()).andReturn(false);
		expect(mockPlayers[targetIndex].getHandSize()).andReturn(0);

		EasyMock.replay(mockDeck, mockRandom, mockInstantiator);
		EasyMock.replay((Object[]) mockPlayers);

		Game game = new Game(numPlayers, mockDeck, mockPlayers, mockRandom);

		UnsupportedOperationException ex = assertThrows(
				UnsupportedOperationException.class,
				() -> game.playCatCard(actorIndex, 0, 1, targetIndex)
		);

		assertEquals(
				"Invalid target: player is dead or has no cards."
				, ex.getMessage());

		EasyMock.verify(mockDeck, mockRandom, mockInstantiator);
		EasyMock.verify((Object[]) mockPlayers);
	}

	@Test
	public void testPlayCatCard_catCardsRemovedFromCurrentHand() {
		//TC8
		int numPlayers = 2;
		int actorIndex = 0;
		int targetIndex = 1;

		Deck mockDeck = EasyMock.createMock(Deck.class);
		Random mockRandom = EasyMock.createMock(Random.class);
		Instantiator mockInstantiator = EasyMock.createMock(Instantiator.class);

		Player[] mockPlayers = new Player[numPlayers];
		for (int i = 0; i < numPlayers; i++) {
			mockPlayers[i] = EasyMock.createMock(Player.class);
		}

		expect(mockRandom.nextLong()).andReturn(42L);

		// current player has 2 cards
		expect(mockPlayers[actorIndex].getHandSize()).andReturn(2).times(2);

		// Mock Cat cards at index 1 and 0 (reversed order)
		Card mockCat = EasyMock.createMock(Card.class);
		expect(mockCat.getCardType()).andReturn(CardType.CAT_ONE).anyTimes();
		EasyMock.replay(mockCat);

		expect(mockPlayers[actorIndex].getCardAt(1)).andReturn(mockCat);
		expect(mockPlayers[actorIndex].getCardAt(0)).andReturn(mockCat);

		// Expect removal in descending order
		expect(mockPlayers[actorIndex].removeCardFromHandAtIndex(1))
				.andReturn(CardType.CAT_ONE);
		expect(mockPlayers[actorIndex].removeCardFromHandAtIndex(0))
				.andReturn(CardType.CAT_ONE);

		// Target is alive and has a card
		expect(mockPlayers[targetIndex].getIsDead()).andReturn(false);
		expect(mockPlayers[targetIndex].getHandSize()).andReturn(1).times(2);

		// Steal one card
		expect(mockPlayers[targetIndex].removeCardFromHandAtIndex(0))
				.andReturn(CardType.SKIP);

		// Expect added back to current player
		mockPlayers[actorIndex].addCardToHand(EasyMock.isA(Card.class));
		expectLastCall();

		EasyMock.replay(mockDeck, mockRandom, mockInstantiator);
		EasyMock.replay((Object[]) mockPlayers);

		Game game = new Game(numPlayers, mockDeck, mockPlayers, mockRandom);

		game.playCatCard(actorIndex, 1, 0, targetIndex);

		EasyMock.verify(mockDeck, mockRandom, mockInstantiator);
		EasyMock.verify((Object[]) mockPlayers);
	}

	@Test
	public void testPlayCatCard_stolenCardAddedToCurrentHand() {
		//TC9
		int numPlayers = 2;
		int actorIndex = 0;
		int targetIndex = 1;

		Deck mockDeck = EasyMock.createMock(Deck.class);
		Random mockRandom = EasyMock.createMock(Random.class);
		Instantiator mockInstantiator = EasyMock.createMock(Instantiator.class);

		Player[] mockPlayers = new Player[numPlayers];
		for (int i = 0; i < numPlayers; i++) {
			mockPlayers[i] = EasyMock.createMock(Player.class);
		}

		expect(mockRandom.nextLong()).andReturn(42L);

		// current player has 2 cards
		expect(mockPlayers[actorIndex].getHandSize()).andReturn(2).times(2);

		// mock CAT cards
		Card mockCat = EasyMock.createMock(Card.class);
		expect(mockCat.getCardType()).andReturn(CardType.CAT_FOUR).anyTimes();
		EasyMock.replay(mockCat);

		expect(mockPlayers[actorIndex].getCardAt(0)).andReturn(mockCat);
		expect(mockPlayers[actorIndex].getCardAt(1)).andReturn(mockCat);

		// remove both Cat cards
		expect(mockPlayers[actorIndex].removeCardFromHandAtIndex(1))
				.andReturn(CardType.CAT_FOUR);
		expect(mockPlayers[actorIndex].removeCardFromHandAtIndex(0))
				.andReturn(CardType.CAT_FOUR);

		// target is alive and has 1 card
		expect(mockPlayers[targetIndex].getIsDead()).andReturn(false);
		expect(mockPlayers[targetIndex].getHandSize()).andReturn(1).times(2);

		// target card to be stolen
		CardType stolenType = CardType.SHUFFLE;
		expect(mockPlayers[targetIndex].removeCardFromHandAtIndex(0))
				.andReturn(stolenType);

		// ensure it gets added to current player hand
		mockPlayers[actorIndex].addCardToHand(EasyMock.isA(Card.class));
		expectLastCall();

		EasyMock.replay(mockDeck, mockRandom, mockInstantiator);
		EasyMock.replay((Object[]) mockPlayers);

		Game game = new Game(numPlayers, mockDeck, mockPlayers, mockRandom);

		game.playCatCard(actorIndex, 0, 1, targetIndex);

		EasyMock.verify(mockDeck, mockRandom, mockInstantiator);
		EasyMock.verify((Object[]) mockPlayers);
	}

	@Test
	public void testPlayCatCard_invalidCardIndex_throwsException() {
		//tc10
		int numPlayers = 2;
		int actorIndex = 0;
		int targetIndex = 1;

		int index1 = -1; //invalid card index
		int index2 = 1;

		Deck mockDeck = EasyMock.createMock(Deck.class);
		Random mockRandom = EasyMock.createMock(Random.class);
		Instantiator mockInstantiator = EasyMock.createMock(Instantiator.class);

		Player[] mockPlayers = new Player[numPlayers];
		for (int i = 0; i < numPlayers; i++) {
			mockPlayers[i] = EasyMock.createMock(Player.class);
		}

		expect(mockRandom.nextLong()).andReturn(42L);

		expect(mockPlayers[actorIndex].getHandSize()).andReturn(1).anyTimes();

		EasyMock.replay(mockDeck, mockRandom, mockInstantiator);
		EasyMock.replay((Object[]) mockPlayers);

		Game game = new Game(numPlayers, mockDeck, mockPlayers, mockRandom);

		UnsupportedOperationException ex = assertThrows(
				UnsupportedOperationException.class,
				() -> game.playCatCard(actorIndex, index1, index2, targetIndex)
		);

		assertEquals("Invalid card index for CAT.", ex.getMessage());

		EasyMock.verify(mockDeck, mockRandom, mockInstantiator);
		EasyMock.verify((Object[]) mockPlayers);
	}

	@Test
	public void testPlayCatCard_cardIndexTooLarge_throwsException() {
		//tc11
		int numPlayers = 2;
		int actorIndex = 0;
		int targetIndex = 1;

		int index1 = 0;
		int index2 = 3; //invalid, handSize is 3

		Deck mockDeck = EasyMock.createMock(Deck.class);
		Random mockRandom = EasyMock.createMock(Random.class);
		Instantiator mockInstantiator = EasyMock.createMock(Instantiator.class);

		Player[] mockPlayers = new Player[numPlayers];
		for (int i = 0; i < numPlayers; i++) {
			mockPlayers[i] = EasyMock.createMock(Player.class);
		}

		// Mock random seed if Game constructor uses it
		expect(mockRandom.nextLong()).andReturn(42L);

		//handsize is 3，index2 == 3 invalid
		expect(mockPlayers[actorIndex].getHandSize()).andReturn(3).anyTimes();

		EasyMock.replay(mockDeck, mockRandom, mockInstantiator);
		EasyMock.replay((Object[]) mockPlayers);

		Game game = new Game(numPlayers, mockDeck, mockPlayers, mockRandom);

		UnsupportedOperationException ex = assertThrows(
				UnsupportedOperationException.class,
				() -> game.playCatCard(actorIndex, index1, index2, targetIndex)
		);

		assertEquals("Invalid card index for CAT.", ex.getMessage());

		EasyMock.verify(mockDeck, mockRandom, mockInstantiator);
		EasyMock.verify((Object[]) mockPlayers);
	}


	@Test
	public void testPlayCatCard_targetIndexOutOfBounds_throwsException() {
		//tc12
		int numPlayers = 2;
		int actorIndex = 0;
		int targetIndex = 2; // the max player index is 1

		int index1 = 0;
		int index2 = 1;

		Deck mockDeck = EasyMock.createMock(Deck.class);
		Random mockRandom = EasyMock.createMock(Random.class);
		Instantiator mockInstantiator = EasyMock.createMock(Instantiator.class);

		Player[] mockPlayers = new Player[numPlayers];
		for (int i = 0; i < numPlayers; i++) {
			mockPlayers[i] = EasyMock.createMock(Player.class);
		}

		expect(mockRandom.nextLong()).andReturn(42L);

		EasyMock.replay(mockDeck, mockRandom, mockInstantiator);
		EasyMock.replay((Object[]) mockPlayers);

		Game game = new Game(numPlayers, mockDeck, mockPlayers, mockRandom);

		UnsupportedOperationException ex = assertThrows(
				UnsupportedOperationException.class,
				() -> game.playCatCard(actorIndex, index1, index2, targetIndex)
		);

		assertEquals("The player's index is out of range.", ex.getMessage());

		EasyMock.verify(mockDeck, mockRandom, mockInstantiator);
		EasyMock.verify((Object[]) mockPlayers);
	}

	@Test
	public void testPlayCatCard_index1Greater_removesInOrder_withMockRandom() throws Exception {
		//tc13
		int numPlayers  = 2;
		int actorIndex  = 0;
		int targetIndex = 1;
		int index1      = 3;
		int index2      = 1;

		Deck mockDeck  = EasyMock.createMock(Deck.class);
		Random mockRand = EasyMock.createMock(Random.class);
		Player[] players = new Player[]{
				EasyMock.createMock(Player.class),
				EasyMock.createMock(Player.class)
		};

		// Game constructor seeds its own Random via nextLong()
		EasyMock.expect(mockRand.nextLong()).andReturn(123L);

		// isValidCardIndex calls getHandSize()
		EasyMock.expect(players[actorIndex].getHandSize()).andReturn(4).anyTimes();

		// actor has two identical CAT cards at index1 and index2
		Card catCard = new Card(CardType.CAT_ONE);
		EasyMock.expect(players[actorIndex].getCardAt(index1)).andReturn(catCard);
		EasyMock.expect(players[actorIndex].getCardAt(index2)).andReturn(catCard);

		// removal order: index1 first, then index2
		EasyMock.expect(players[actorIndex].removeCardFromHandAtIndex(index1))
				.andReturn(CardType.CAT_ONE);
		EasyMock.expect(players[actorIndex].removeCardFromHandAtIndex(index2))
				.andReturn(CardType.CAT_ONE);

		// target player is alive and has one card
		EasyMock.expect(players[targetIndex].getIsDead()).andReturn(false);
		EasyMock.expect(players[targetIndex].getHandSize()).andReturn(1).times(2);

		// stub nextInt(1) → 0
		EasyMock.expect(mockRand.nextInt(1)).andReturn(0);

		// target removes that card
		EasyMock.expect(players[targetIndex].removeCardFromHandAtIndex(0))
				.andReturn(CardType.SKIP);

		// stolen card is added
		players[actorIndex].addCardToHand(EasyMock.isA(Card.class));
		EasyMock.expectLastCall();

		// Replay all mocks
		EasyMock.replay(mockDeck, mockRand);
		EasyMock.replay((Object[]) players);

		// Act
		Game game = new Game(numPlayers, mockDeck, players, mockRand);

		// Replace internal 'rand' with our mock
		Field randField = Game.class.getDeclaredField("rand");
		randField.setAccessible(true);
		randField.set(game, mockRand);

		CardType result = game.playCatCard(actorIndex, index1, index2, targetIndex);

		// Assert
		assertEquals(CardType.SKIP, result);

		// Verify interactions
		EasyMock.verify(mockDeck, mockRand);
		EasyMock.verify((Object[]) players);
	}

	@Test
	public void testPlayCatCard_index1Less_removesInOrder_withMockRandom() throws Exception {
		//tc14
		int numPlayers  = 2;
		int actorIndex  = 0;
		int targetIndex = 1;
		int index1      = 1;
		int index2      = 3;

		Deck mockDeck   = EasyMock.createMock(Deck.class);
		Random mockRand = EasyMock.createMock(Random.class);
		Player[] players = new Player[]{
				EasyMock.createMock(Player.class),
				EasyMock.createMock(Player.class)
		};

		// Game constructor seeds its own Random via nextLong()
		EasyMock.expect(mockRand.nextLong()).andReturn(123L);

		// isValidCardIndex calls getHandSize()
		EasyMock.expect(players[actorIndex].getHandSize()).andReturn(5).anyTimes();

		// actor has two identical CAT cards at index1 and index2
		Card catCard = new Card(CardType.CAT_ONE);
		EasyMock.expect(players[actorIndex].getCardAt(index1)).andReturn(catCard);
		EasyMock.expect(players[actorIndex].getCardAt(index2)).andReturn(catCard);

		// removal order: index2 first (larger), then index1
		EasyMock.expect(players[actorIndex].removeCardFromHandAtIndex(index2))
				.andReturn(CardType.CAT_ONE);
		EasyMock.expect(players[actorIndex].removeCardFromHandAtIndex(index1))
				.andReturn(CardType.CAT_ONE);

		// target player is alive and has one card
		EasyMock.expect(players[targetIndex].getIsDead()).andReturn(false);
		EasyMock.expect(players[targetIndex].getHandSize()).andReturn(1).times(2);

		// stub nextInt(1) → 0
		EasyMock.expect(mockRand.nextInt(1)).andReturn(0);

		// target removes that card
		EasyMock.expect(players[targetIndex].removeCardFromHandAtIndex(0))
				.andReturn(CardType.SKIP);

		// stolen card is added
		players[actorIndex].addCardToHand(EasyMock.isA(Card.class));
		EasyMock.expectLastCall();

		// Replay all mocks
		EasyMock.replay(mockDeck, mockRand);
		EasyMock.replay((Object[]) players);

		// Act
		Game game = new Game(numPlayers, mockDeck, players, mockRand);

		// Replace internal 'rand' with our mock
		Field randField = Game.class.getDeclaredField("rand");
		randField.setAccessible(true);
		randField.set(game, mockRand);

		CardType result = game.playCatCard(actorIndex, index1, index2, targetIndex);

		// Assert
		assertEquals(CardType.SKIP, result);

		// Verify interactions
		EasyMock.verify(mockDeck, mockRand);
		EasyMock.verify((Object[]) players);
	}





	// EasyMock-based BVA tests for playSuper
	private static final String INVALID_CARD_INDEX_EXCEPTION
			= "Invalid card index for Super.";
	private static final String NO_SUPER_CARD_EXCEPTION
			= "Player does not have a Super card.";


	@ParameterizedTest
	@ValueSource(ints = {-1, NUMBER_OF_PLAYERS})
	public void testPlaySuper_invalidPlayerIndex(int invalidPlayerIndex) {
		int numOfPlayers = 4;
		int cardIndex = 0;

		Deck mockDeck = EasyMock.createMock(Deck.class);
		Random mockRandom = EasyMock.createMock(Random.class);
		Instantiator mockInstantiator = EasyMock.createMock(Instantiator.class);
		Player[] mockPlayers = new Player[numOfPlayers];

		for (int i = 0; i < numOfPlayers; i++) {
			mockPlayers[i] = EasyMock.createMock(Player.class);
		}

		expect(mockRandom.nextLong()).andReturn(42L);

		EasyMock.replay(mockDeck, mockRandom, mockInstantiator);
		EasyMock.replay((Object[]) mockPlayers);

		Game game = new Game(numOfPlayers, mockDeck, mockPlayers, mockRandom);

		UnsupportedOperationException exception = assertThrows(
				UnsupportedOperationException.class, () -> {
					game.playSuper(invalidPlayerIndex, cardIndex);
				});

		assertEquals(INVALID_PLAYER_INDEX_EXCEPTION, exception.getMessage());

		EasyMock.verify(mockDeck, mockRandom, mockInstantiator);
		EasyMock.verify((Object[]) mockPlayers);
	}

	@ParameterizedTest
	@ValueSource(ints = {-1, 7})
	public void testPlaySuper_invalidCardIndex(int invalidCardIndex) {
		int numOfPlayers = 4;
		int playerIndex = 0;

		Deck mockDeck = EasyMock.createMock(Deck.class);
		Random mockRandom = EasyMock.createMock(Random.class);
		Instantiator mockInstantiator = EasyMock.createMock(Instantiator.class);
		Player[] mockPlayers = new Player[numOfPlayers];

		for (int i = 0; i < numOfPlayers; i++) {
			mockPlayers[i] = EasyMock.createMock(Player.class);
		}

		expect(mockRandom.nextLong()).andReturn(42L);
		expect(mockPlayers[playerIndex]
				.hasCard(CardType.SUPER)).andReturn(true);

		EasyMock.replay(mockDeck, mockRandom, mockInstantiator);
		EasyMock.replay((Object[]) mockPlayers);

		Game game = new Game(numOfPlayers, mockDeck, mockPlayers, mockRandom);

		UnsupportedOperationException exception = assertThrows(
				UnsupportedOperationException.class, () -> {
					game.playSuper(playerIndex, invalidCardIndex);
				});

		assertEquals(INVALID_CARD_INDEX_EXCEPTION, exception.getMessage());

		EasyMock.verify(mockDeck, mockRandom, mockInstantiator);
		EasyMock.verify((Object[]) mockPlayers);
	}

	@Test
	public void testPlaySuper_noSuperInHand() {
		int numOfPlayers = 4;
		int playerIndex = 2;
		int cardIndex = 0;

		Deck mockDeck = EasyMock.createMock(Deck.class);
		Random mockRandom = EasyMock.createMock(Random.class);
		Instantiator mockInstantiator = EasyMock.createMock(Instantiator.class);
		Player[] mockPlayers = new Player[numOfPlayers];

		for (int i = 0; i < numOfPlayers; i++) {
			mockPlayers[i] = EasyMock.createMock(Player.class);
		}

		expect(mockRandom.nextLong()).andReturn(42L);
		expect(mockPlayers[playerIndex].hasCard(CardType.SUPER)).andReturn(false);

		EasyMock.replay(mockDeck, mockRandom, mockInstantiator);
		EasyMock.replay((Object[]) mockPlayers);

		Game game = new Game(numOfPlayers, mockDeck, mockPlayers, mockRandom);

		UnsupportedOperationException exception = assertThrows(
				UnsupportedOperationException.class, () -> {
					game.playSuper(playerIndex, cardIndex);
				});

		assertEquals(NO_SUPER_CARD_EXCEPTION, exception.getMessage());

		EasyMock.verify(mockDeck, mockRandom, mockInstantiator);
		EasyMock.verify((Object[]) mockPlayers);
	}

	@ParameterizedTest
	@CsvSource({
			"0, SHUFFLE",
			"1, ATTACK",
			"2, SKIP",
			"3, SEE_THE_FUTURE",
			"4, X_RAY",
			"5, REVERSE",
			"6, NAME_CAT"
	})
	public void testPlaySuper_validCardTypes(int cardIndex, CardType expectedType) {
		int numOfPlayers = 4;
		int playerIndex = 3;

		Deck mockDeck = EasyMock.createMock(Deck.class);
		Random mockRandom = EasyMock.createMock(Random.class);
		Instantiator mockInstantiator = EasyMock.createMock(Instantiator.class);
		Player[] mockPlayers = new Player[numOfPlayers];

		for (int i = 0; i < numOfPlayers; i++) {
			mockPlayers[i] = EasyMock.createMock(Player.class);
		}

		expect(mockRandom.nextLong()).andReturn(42L);
		expect(mockPlayers[playerIndex].hasCard(CardType.SUPER)).andReturn(true);
		expect(mockPlayers[playerIndex]
				.getIndexOfCard(CardType.SUPER)).andReturn(0);
		expect(mockPlayers[playerIndex]
				.removeCardFromHandAtIndex(0)).andReturn(CardType.SUPER);

		EasyMock.replay(mockDeck, mockRandom, mockInstantiator);
		EasyMock.replay((Object[]) mockPlayers);

		Game game = new Game(numOfPlayers, mockDeck, mockPlayers, mockRandom);

		CardType result = game.playSuper(playerIndex, cardIndex);
		assertEquals(expectedType, result);

		EasyMock.verify(mockDeck, mockRandom, mockInstantiator);
		EasyMock.verify((Object[]) mockPlayers);
	}

	@Test
	void testGetPlayerNumOfCards() {

		List<Card> cards = new ArrayList<>();
		Deck deck = new Deck(cards, new Random(), 100, new Instantiator());

		Player[] players = { new Player(0, "Alice", new Instantiator()) };
		players[0].addCardToHand(new Card(CardType.ATTACK));

		Game game = new Game(1, deck, players, new Random());

		int num = game.getPlayerNumOfCards(0);
		assertEquals(1, num);
	}

	@Test
	void testStartAttackPhase_withNumberOfAttacksAndAlivePlayers() {
		// Arrange
		Instantiator instantiator = new Instantiator();
		Player[] players = {
				new Player(0, "A", instantiator),
				new Player(1, "B", instantiator)
		};
		players[0].addCardToHand(new Card(CardType.ATTACK)); // attacker
		players[1].addCardToHand(new Card(CardType.SKIP));   // victim

		List<Card> initialPile = new ArrayList<>();
		initialPile.add(new Card(CardType.SHUFFLE));

		Deck deck = new Deck(initialPile, new Random(), 100, instantiator);

		Game game = new Game(2, deck, players, new Random());
		game.setCurrentPlayerTurn(0);
		game.setCurrentPlayerNumberOfTurns(1);

		game.playAttack();  // sets numberOfAttacks = 3 (1 + 2), attacked = true

		// Act
		game.startAttackPhase();

		// Assert
		assertEquals(1, game.getPlayerTurn()); // victim should be player 1
		assertEquals(3, game.getNumberOfTurns()); // attack gives 3 turns
	}

	@Test
	void testStartAttackPhase_whenCurrentPlayerDead_shouldIncrementTurn() {
		// Arrange
		Instantiator instantiator = new Instantiator();
		Player[] players = {
				new Player(0, "A", instantiator),
				new Player(1, "B", instantiator)
		};
		players[0].setIsDead(); // dead player
		players[1].addCardToHand(new Card(CardType.SHUFFLE));

		List<Card> initialPile = new ArrayList<>();
		Deck deck = new Deck(initialPile, new Random(),
				100, instantiator);

		Game game = new Game(2, deck, players, new Random());
		game.setCurrentPlayerTurn(0); // dead

		// Act
		game.startAttackPhase(); // should skip to player 1

		// Assert
		assertEquals(1, game.getPlayerTurn()); // skips dead player
		assertEquals(1, game.getNumberOfTurns());
	}


	@Test
	void testGetRandNotNull() {
		Game game = new Game(1,
				new Deck(new ArrayList<>(), new Random(),
						10, new Instantiator()),
				new Player[]{new Player(0,
						"Alice", new Instantiator())}, new Random());
		assertNotNull(game.getRand(),
				"getRand() should not return null");
		assertInstanceOf(Random.class, game.getRand(),
				"getRand() should return a Random object");
	}

	@Test
	void testDrawCardReturnsCard() {
		List<Card> initialCards = Collections.
				singletonList(new Card(CardType.SKIP));
		Deck deck = new Deck(initialCards, new Random(),
				10, new Instantiator());
		Game game = new Game(1, deck,
				new Player[]{new Player(0, "Alice",
						new Instantiator())}, new Random());

		Card card = game.drawCard();
		assertNotNull(card, "drawCard() should not return null");
		assertEquals(CardType.SKIP, card.getCardType());
	}

	@Test
	void testGetCurPlayerNumOfTurns_nonZero() {
		Game game = new Game(1, new Deck(new ArrayList<>(),
				new Random(), 10, new Instantiator()),
				new Player[]{new Player(0, "Alice",
						new Instantiator())}, new Random());
		game.setCurPlayerNumOfTurns(2);
		assertEquals(2, game.getCurPlayerNumOfTurns());
	}

	@Test
	void testGetCurNumOfAlivePlayers_correctCount() {
		Player alive = new Player(0, "Alive",
				new Instantiator());
		Player dead = new Player(1, "Dead",
				new Instantiator());
		dead.setIsDead();

		Game game = new Game(2,
				new Deck(new ArrayList<>(), new Random(), 10,
						new Instantiator()),
				new Player[]{alive, dead}, new Random());

		assertEquals(1, game.getCurNumOfAlivePlayers());
	}
	@Test
	void testGetCurNumOfAlivePlayers_allDead() {
		Player deadPlayer1 = new Player(0, "A",
				new Instantiator());
		Player deadPlayer2 = new Player(1, "B",
				new Instantiator());
		deadPlayer1.setIsDead();
		deadPlayer2.setIsDead();

		Player[] players = new Player[]{deadPlayer1, deadPlayer2};
		Game game = new Game(2, new
				Deck(new ArrayList<>(), new Random(),
				10, new Instantiator()), players, new Random());

		int aliveCount = game.getCurNumOfAlivePlayers();

		assertEquals(0, aliveCount,
				"All players are dead so count should be 0");
	}


	@Test
	void testResetNopeStack_clearsTheNopeList() throws Exception {
		Instantiator inst = new Instantiator();
		Player p = new Player(0, "Tester", inst);
		p.addCardToHand(new Card(CardType.NOPE));

		Game game = new Game(1,
				new Deck(new ArrayList<>(), new Random(), 10, inst),
				new Player[]{p}, new Random());

		// Play one NOPE to fill the nopeStack
		game.playNope(0);

		// Access private field "nopeStack" via reflection
		Field nopeField = Game.class.getDeclaredField("nopeStack");
		nopeField.setAccessible(true);
		List<CardType> nopeStack = (List<CardType>) nopeField.get(game);

		assertEquals(1, nopeStack.size(),
				"Expected 1 NOPE in stack before reset");

		// Call method under test
		game.resetNopeStack();

		// Assert it's cleared
		assertEquals(0, nopeStack.size(),
				"Expected nopeStack to be 3cleared");
	}


	@Test
	void testIsValidCardIndex_indexEqualsHandSize_shouldReturnFalse() throws Exception {
		Instantiator inst = new Instantiator();
		Player p = new Player(0, "Player", inst);
		p.addCardToHand(new Card(CardType.SKIP)); // handSize == 1

		Game game = new Game(1,
				new Deck(new ArrayList<>(), new Random(), 10, inst),
				new Player[]{p}, new Random());

		Method method = Game.class.getDeclaredMethod("isValidCardIndex",
				Player.class, int.class);
		method.setAccessible(true); // 添加这行

		// Index == hand size → should return false
		boolean result = (boolean) method.invoke(game, p, 1);
		assertFalse(result, "Index equal to hand size should be invalid");
	}





	@Test
	void testGetAttacked_defaultShouldBeFalse() {
		Instantiator inst = new Instantiator();
		Player[] players = new Player[]{
				EasyMock.createMock(Player.class),
				EasyMock.createMock(Player.class)
		};
		Deck deck = new Deck(new ArrayList<>(), new Random(), 10, inst);

		Game game = new Game(2, deck, players, new Random());

		// No need to call setAttacked
		assertFalse(game.getAttacked(),
				"Default value of attacked should be false");
	}

	@Test
	void testSetTurnToTargetedIndexIfAttackOccurred_callsIncrementIfTargetDead() {
		Random rand = new Random(123);
		Instantiator inst = new Instantiator();

		// Create mocks
		Player mockDeadPlayer = EasyMock.createMock(Player.class);
		Player mockAlivePlayer = EasyMock.createMock(Player.class);

		expect(mockDeadPlayer.getIsDead()).andReturn(true).anyTimes();  // dead player
		expect(mockAlivePlayer.getIsDead()).andReturn(false).anyTimes(); // alive

		replay(mockDeadPlayer, mockAlivePlayer);

		Player[] players = new Player[] { mockDeadPlayer, mockAlivePlayer };
		Game game = new Game(2,
				new Deck(new ArrayList<>(), rand, 10, inst), players, rand);


		game.setNumberOfAttacks(2);
		game.setAttacked(true);

		try {
			Field attackCounterField = Game.class.
					getDeclaredField("attackCounter");
			attackCounterField.setAccessible(true);
			attackCounterField.set(game, 0); // dead player

			Field attackedField = Game.class.
					getDeclaredField("attacked");
			attackedField.setAccessible(true);
			attackedField.set(game, true);

			Method method = Game.class.
					getDeclaredMethod(
							"setTurnToTargetedIndexIfAttackOccurred");
			method.setAccessible(true);
			method.invoke(game);

			// verify that currentPlayerTurn == 1 (skip dead → goes to alive)
			assertEquals(1, game.getPlayerTurn(),
					"Should skip dead and point to alive player");

			verify(mockDeadPlayer, mockAlivePlayer);

		} catch (Exception e) {
			fail("Reflection failed: " + e.getMessage());
		}
	}
	@Test
	void testCheckIfPlayerDead_returnsTrueWhenDead() {
		// Arrange
		Player mockPlayer = EasyMock.createMock(Player.class);
		EasyMock.expect(mockPlayer.getIsDead()).andReturn(true);

		Player[] players = new Player[]{mockPlayer};
		Game game = new Game(1,
				new Deck(new ArrayList<>(),
						new Random(), 10,
						new Instantiator()), players, new Random());

		EasyMock.replay(mockPlayer);

		// Act + Assert
		assertTrue(game.checkIfPlayerDead(0),
				"Expected dead player to return true");

		EasyMock.verify(mockPlayer);
	}

	@Test
	void testCheckIfPlayerDead_returnsFalseWhenAlive() {
		// Arrange
		Player mockPlayer = EasyMock.createMock(Player.class);
		EasyMock.expect(mockPlayer.getIsDead()).andReturn(false);

		Player[] players = new Player[]{mockPlayer};
		Game game = new Game(1,
				new Deck(new ArrayList<>(),
						new Random(), 10,
						new Instantiator()), players, new Random());

		EasyMock.replay(mockPlayer);

		// Act + Assert
		assertFalse(game.checkIfPlayerDead(0),
				"Expected alive player to return false");

		EasyMock.verify(mockPlayer);
	}


	@Test
	void testPlayCatCard_removesCardsInCorrectOrder_andReturnsStolenCard() {
		Instantiator inst = new Instantiator();

		// Setup player with CAT cards
		Player player = new Player(0, "CatMaster", inst);
		player.addCardToHand(new Card(CardType.CAT_ONE));  // index 0
		player.addCardToHand(new Card(CardType.CAT_ONE));  // index 1

		// Setup target player with one card to be stolen
		Player target = new Player(1, "Target", inst);
		target.addCardToHand(new Card(CardType.SEE_THE_FUTURE)); // only card

		Game game = new Game(2,
				new Deck(new ArrayList<>(),
						new Random(42), 10, inst),
				new Player[]{player, target},
				new Random(42));
		// fixed seed for deterministic stealing

		// Case 1: index1 > index2, should trigger first if branch (line 478)
		CardType stolen = game.playCatCard(0,
				1, 0, 1);
		// CAT_ONE at index 1 and 0
		assertEquals(CardType.SEE_THE_FUTURE, stolen,
				"Expected to steal SEE_THE_FUTURE card");

		// Confirm player now has 1 card (the stolen one)
		assertEquals(1, player.getHandSize(),
				"Player should only have the stolen card");
		assertEquals(CardType.SEE_THE_FUTURE, player.getCardAt(0).
				getCardType(), "Card type must match stolen");

		// Confirm target has no cards
		assertEquals(0, target.getHandSize(),
				"Target should have no cards left");
	}

	public void testPlaySuper_cardIndexBelowZero_shouldThrow() {
		Instantiator instantiator = EasyMock.createMock(Instantiator.class);
		Player player = EasyMock.createMock(Player.class);
		Deck deck = EasyMock.createMock(Deck.class);
		Random rand = new Random(42);
		int numPlayers = 1;
		Player[] players = new Player[]{player};
		int playerIndex = 0;

		expect(player.getIsDead()).andReturn(false).anyTimes();
		expect(player.hasCard(CardType.SUPER)).andReturn(true).anyTimes();
		expect(player.getIndexOfCard(CardType.SUPER)).andReturn(0).anyTimes();
		expect(player.removeCardFromHandAtIndex(0)).andReturn(CardType.SUPER).anyTimes();
		EasyMock.replay(player, instantiator, deck);

		Game game = new Game(numPlayers, deck, players, rand);
		assertThrows(UnsupportedOperationException.class, () -> {
			game.playSuper(playerIndex, -1);
		});
		EasyMock.verify(player, instantiator, deck);
	}

	@Test
	public void testPlaySuper_cardIndexAtUpperBound_shouldThrow() {
		Instantiator instantiator = EasyMock.createMock(Instantiator.class);
		Player player = EasyMock.createMock(Player.class);
		Deck deck = EasyMock.createMock(Deck.class);
		Random rand = new Random(42);
		int numPlayers = 1;
		Player[] players = new Player[]{player};
		int playerIndex = 0;
		int upperBound = 7; // SUPER_ALLOWED_TYPES.size() == 7

		expect(player.getIsDead()).andReturn(false).anyTimes();
		expect(player.hasCard(CardType.SUPER)).andReturn(true).anyTimes();
		expect(player.getIndexOfCard(CardType.SUPER)).andReturn(0).anyTimes();
		expect(player.removeCardFromHandAtIndex(0)).andReturn(CardType.SUPER).anyTimes();
		EasyMock.replay(player, instantiator, deck);

		Game game = new Game(numPlayers, deck, players, rand);
		assertThrows(UnsupportedOperationException.class, () -> {
			game.playSuper(playerIndex, upperBound);
		});
		EasyMock.verify(player, instantiator, deck);
	}

	@Test
	void testSetCurrentPlayerTurn_throwsException_whenIndexEqualsNumberOfPlayers() {
		// Arrange
		Player mockPlayer = EasyMock.createMock(Player.class);
		Player[] players = new Player[]{mockPlayer, mockPlayer};

		Deck deck = new Deck(new ArrayList<>(),
				new Random(), 10, new Instantiator());
		Game game = new Game(2,
				deck, players, new Random());

		// Act + Assert
		IllegalArgumentException exception =
				assertThrows(IllegalArgumentException.class, () -> {
			game.setCurrentPlayerTurn(2); // == numberOfPlayers
		});

		assertEquals("Invalid player index.",
				exception.getMessage());
	}

	@Test
	void testPlayShuffle_twoShuffle_shouldCallShuffleDeckTwice() {
		Deck mockDeck = EasyMock.createStrictMock(Deck.class);
		Player mockPlayer = EasyMock.createMock(Player.class);

		mockDeck.shuffleDeck();
		expectLastCall().times(2);  // expect deck shuffled twice

		expect(mockPlayer.getIndexOfCard(CardType.SHUFFLE)).andReturn(0);
		expect(mockPlayer.removeCardFromHandAtIndex(0))
				.andReturn(CardType.SHUFFLE);  // Fix here

		replay(mockDeck, mockPlayer);

		Game game = new Game(1, mockDeck, new Player[]{mockPlayer}, new Random(), true);
		game.playShuffle(2, 0);

		verify(mockDeck, mockPlayer);
	}


	@Test
	void testGameShuffleDeck_shouldCallDeckShuffleDeck() {
		// Arrange
		Deck mockDeck = EasyMock.createMock(Deck.class);
		mockDeck.shuffleDeck(); // expect call
		EasyMock.expectLastCall().once();

		Player[] players = new Player[0];
		Random rand = new Random();

		Game game = new Game(0, mockDeck,
				players, rand, true);

		EasyMock.replay(mockDeck);

		// Act
		game.shuffleDeck();  // should delegate

		// Assert
		EasyMock.verify(mockDeck);  //  now it should PASS
	}

	@Test
	void testPlayShuffle_invalidPlayerIndex_throwsException() {
		// Arrange: one-player game so valid index is only 0
		Deck dummyDeck = EasyMock.createMock(Deck.class);
		EasyMock.replay(dummyDeck);

		Player[] players = new Player[]{ EasyMock.createMock(Player.class) };
		Game game = new Game(1, dummyDeck, players, new Random(), true);

		// Act & Assert: negative index
		UnsupportedOperationException exNeg = assertThrows(
				UnsupportedOperationException.class,
				() -> game.playShuffle(1, -1)
		);
		assertEquals("The player's index is out of range.", exNeg.getMessage());

		// Act & Assert: index out of upper bound
		UnsupportedOperationException exOob = assertThrows(
				UnsupportedOperationException.class,
				() -> game.playShuffle(1, 1)
		);
		assertEquals("The player's index is out of range.", exOob.getMessage());
	}




	@Test
	public void testPlaySuper_cardIndexAtZero_shouldSucceed() {
		Instantiator instantiator = EasyMock.createMock(Instantiator.class);
		Player player = EasyMock.createMock(Player.class);
		Deck deck = EasyMock.createMock(Deck.class);
		Random rand = new Random(42);
		int numPlayers = 1;
		Player[] players = new Player[]{player};
		int playerIndex = 0;

		expect(player.getIsDead()).andReturn(false).anyTimes();
		expect(player.hasCard(CardType.SUPER)).andReturn(true).anyTimes();
		expect(player.getIndexOfCard(CardType.SUPER)).andReturn(0).anyTimes();
		expect(player.removeCardFromHandAtIndex(0)).andReturn(CardType.SUPER).anyTimes();
		EasyMock.replay(player, instantiator, deck);

		Game game = new Game(numPlayers, deck, players, rand);
		assertDoesNotThrow(() -> {
			game.playSuper(playerIndex, 0);
		});
		EasyMock.verify(player, instantiator, deck);
	}

	@Test
	public void testPlaySuper_cardIndexAtUpperBoundMinusOne_shouldSucceed() {
		Instantiator instantiator = EasyMock.createMock(Instantiator.class);
		Player player = EasyMock.createMock(Player.class);
		Deck deck = EasyMock.createMock(Deck.class);
		Random rand = new Random(42);
		int numPlayers = 1;
		Player[] players = new Player[]{player};
		int playerIndex = 0;
		int upperBoundMinusOne = 6; // SUPER_ALLOWED_TYPES.size() - 1 == 6

		expect(player.getIsDead()).andReturn(false).anyTimes();
		expect(player.hasCard(CardType.SUPER)).andReturn(true).anyTimes();
		expect(player.getIndexOfCard(CardType.SUPER)).andReturn(0).anyTimes();
		expect(player.removeCardFromHandAtIndex(0)).andReturn(CardType.SUPER).anyTimes();
		EasyMock.replay(player, instantiator, deck);

		Game game = new Game(numPlayers, deck, players, rand);
		assertDoesNotThrow(() -> {
			game.playSuper(playerIndex, upperBoundMinusOne);
		});
		EasyMock.verify(player, instantiator, deck);
	}
}
