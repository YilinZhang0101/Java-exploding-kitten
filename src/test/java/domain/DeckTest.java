package domain;

import domain.*;
import org.easymock.EasyMock;
import org.junit.jupiter.api.Test;

import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.lang.reflect.Field;
import java.util.*;
import java.nio.charset.StandardCharsets;


import static org.easymock.EasyMock.*;
import static org.junit.jupiter.api.Assertions.*;

public class DeckTest {
	@Test
	public void testShuffleEmptyDeck_shouldRemainEmpty() {
		final int maxDeckSize = 5;
		final int numPlayers = 0;

		Random seededRandom = new Random(42L); // Using True Random
		Instantiator mockInstantiator = createMock(Instantiator.class);
		List<Card> emptyDeckList = new ArrayList<>();

		EasyMock.replay(mockInstantiator);

		Deck deck = new Deck(emptyDeckList, seededRandom, maxDeckSize, mockInstantiator);
		deck.shuffleDeck();

		assertEquals(0, deck.getDeckSize());
		EasyMock.verify(mockInstantiator);
	}


	@Test
	public void testShuffleDeck_withControlledOrder_CAB() {
		final int maxDeckSize = 10;

		Random seededRandom = new Random(42L);
		Instantiator mockInstantiator = createMock(Instantiator.class);
		EasyMock.replay(mockInstantiator);

		Card cardA = new Card(CardType.SHUFFLE);
		Card cardB = new Card(CardType.ATTACK);
		Card cardC = new Card(CardType.SKIP);

		List<Card> originalList = Arrays.asList(cardA, cardB, cardC);
		Deck deck = new Deck(originalList, seededRandom, maxDeckSize, mockInstantiator);

		deck.shuffleDeck();

		List<CardType> shuffled = new ArrayList<>();
		for (int i = 0; i < 3; i++) {
			shuffled.add(deck.getCardAtIndex(i).getCardType());
		}
		System.out.println("Shuffled order: " + shuffled);

		assertEquals(CardType.SKIP, deck.getCardAtIndex(0).getCardType());	 // cardC
		assertEquals(CardType.ATTACK, deck.getCardAtIndex(1).getCardType());   // cardB
		assertEquals(CardType.SHUFFLE, deck.getCardAtIndex(2).getCardType());  // cardA

		EasyMock.verify(mockInstantiator);
	}




	@Test
	public void testShuffleDeck_withTwoCards_shouldSwap() {
		final int maxDeckSize = 3;
		Random seededRandom = new Random(42L);
		Instantiator mockInstantiator = createMock(Instantiator.class);

		Card card1 = new Card(CardType.SHUFFLE);
		Card card2 = new Card(CardType.ATTACK);
		List<Card> originalDeck = new ArrayList<>(Arrays.asList(card1, card2));


		EasyMock.replay(mockInstantiator);

		Deck deck = new Deck(originalDeck, seededRandom, maxDeckSize, mockInstantiator);
		deck.shuffleDeck();


		assertEquals(CardType.ATTACK, deck.getCardAtIndex(0).getCardType());
		assertEquals(CardType.SHUFFLE, deck.getCardAtIndex(1).getCardType());

		EasyMock.verify(mockInstantiator);
	}

	@Test
	public void shuffleDeck_shouldNotCallRand_whenDeckSizeIsOne() throws Exception {
		//Create a Deck via the copy-constructor on null
		//(initializes an empty deckPile)
		Deck deck = new Deck(null);

		//Replace deckPile with a list of exactly one Card via reflection
		Field pileField = Deck.class.getDeclaredField("deckPile");
		pileField.setAccessible(true);
		List<Card> oneCard = new ArrayList<>();
		oneCard.add(new Card(CardType.SKIP));  //any card
		pileField.set(deck, oneCard);

		//Create a strict mock Random that does not allow any nextInt() calls
		Random strictRand = EasyMock.createStrictMock(Random.class);
		EasyMock.replay(strictRand);

		//Inject the mock Random into the Deck instance
		Field randField = Deck.class.getDeclaredField("rand");
		randField.setAccessible(true);
		randField.set(deck, strictRand);

		//Call shuffleDeck(): original logic never calls nextInt() for size==1
		deck.shuffleDeck();

		//Verify: if the boundary was mutated to >=1,
		//one unexpected nextInt() would occur and cause this to fail
		EasyMock.verify(strictRand);
	}



	@Test
	void testDeckConstructor_withNull_shouldPrintWarning() {
		// Redirect System.err
		PrintStream originalErr = System.err;
		ByteArrayOutputStream errContent = new ByteArrayOutputStream();
		System.setErr(new PrintStream(errContent, true, StandardCharsets.UTF_8));

		try {
			// Trigger the constructor with null
			Deck deck = new Deck(null);

			// Verify that the println line ran
			String output = errContent.toString(StandardCharsets.UTF_8);
			assertTrue(output.contains("Warning: Attempted to copy null Deck."),
					"Expected warning" +
							" message was not printed to System.err");

			// Additional sanity checks
			assertEquals(0, deck.getDeckSize());
		} finally {
			// Restore System.err
			System.setErr(originalErr);
		}
	}


	@Test
	public void testInitializeDeck_shouldCallInsertCardAllExpectedTimes() {
		// Mock Instantiator to avoid real Card creation
		Instantiator mockInstantiator = createMock(Instantiator.class);
		expect(mockInstantiator.createCard(anyObject(CardType.class)))
				.andStubReturn(new Card(CardType.NOPE));  // just placeholder

		replay(mockInstantiator);

		// Create a spy Deck to intercept insertCard calls
		Map<CardType, Integer> callCounts = new HashMap<>();

		Deck deck = new Deck(new ArrayList<>(), new Random(),
				100, mockInstantiator) {
			@Override
			public void insertCard(CardType cardType,

			int numberOfCards, boolean bottom) {
			callCounts.put(cardType, callCounts.
			getOrDefault(cardType, 0) + numberOfCards);
			}
		};

		// Act: Call initializeDeck with 3 players
		deck.initializeDeck(3);

		// Assert: All expected card insertions occurred
		assertEquals(4, callCounts.get(CardType.NOPE));
		assertEquals(3, callCounts.get(CardType.ATTACK));
		assertEquals(3, callCounts.get(CardType.SHUFFLE));
		assertEquals(3, callCounts.get(CardType.SKIP));
		assertEquals(3, callCounts.get(CardType.SEE_THE_FUTURE));
		assertEquals(4, callCounts.get(CardType.CAT_ONE));
		assertEquals(4, callCounts.get(CardType.CAT_TWO));
		assertEquals(4, callCounts.get(CardType.CAT_THREE));
		assertEquals(4, callCounts.get(CardType.CAT_FOUR));
		assertEquals(3, callCounts.get(CardType.X_RAY));
		assertEquals(3, callCounts.get(CardType.NAME_CAT));
		assertEquals(2, callCounts.get(CardType.SUPER));
		assertEquals(3, callCounts.get(CardType.REVERSE));
		assertEquals(2, callCounts.get(CardType.DEFUSE));  // 5 - 3 players = 2

		// Verify mock interactions
		verify(mockInstantiator);
	}

	@Test
	void testInsertCard_shouldInsertAtTopAndBottom_correctly() {
		// Arrange
		Instantiator mockInstantiator = EasyMock.createMock(Instantiator.class);

		Card mockCardTop = new Card(CardType.SHUFFLE);
		Card mockCardBottom = new Card(CardType.ATTACK);

		// Expect 2 cards for top insert
		EasyMock.expect(mockInstantiator.createCard(CardType.SHUFFLE))
				.andReturn(mockCardTop).times(2);
		// Expect 2 cards for bottom insert
		EasyMock.expect(mockInstantiator.createCard(CardType.ATTACK))
				.andReturn(mockCardBottom).times(2);

		EasyMock.replay(mockInstantiator);

		Deck deck = new Deck(new ArrayList<>(), new Random(),
				10, mockInstantiator);

		// Act
		deck.insertCard(CardType.SHUFFLE, 2, false);  // Insert to top
		deck.insertCard(CardType.ATTACK, 2, true);   // Insert to bottom

		// Assert
		List<Card> cards = new ArrayList<>();
		for (int i = 0; i < deck.getDeckSize(); i++) {
			cards.add(deck.getCardAtIndex(i));
		}

		// Bottom inserts come first
		assertEquals(CardType.ATTACK, cards.get(0).getCardType());
		assertEquals(CardType.ATTACK, cards.get(1).getCardType());

		// Top inserts come later
		assertEquals(CardType.SHUFFLE, cards.get(2).getCardType());
		assertEquals(CardType.SHUFFLE, cards.get(3).getCardType());

		EasyMock.verify(mockInstantiator);
	}


	@Test
	public void testInsertCard_overCapacity_shouldThrowDeckFullException() {
		Instantiator mockInstantiator = EasyMock.createMock(Instantiator.class);
		EasyMock.replay(mockInstantiator);

		Deck deck = new Deck(new ArrayList<>(), new Random(0), 3, mockInstantiator);

		UnsupportedOperationException ex = assertThrows(
				UnsupportedOperationException.class,
				() -> deck.insertCard(CardType.SKIP, 4, false)
		);
		assertEquals("Deck is full, cannot insert more cards.", ex.getMessage());

		EasyMock.verify(mockInstantiator);
	}




	@Test
	void testDeckInternalLogic_shouldKillMutants() {
		// Arrange
		Instantiator mockInstantiator = EasyMock.
				createMock(Instantiator.class);

		// only NOPE uses instantiator
		EasyMock.expect(mockInstantiator.createCard(CardType.NOPE))
				.andReturn(new Card(CardType.NOPE)).times(2);

		EasyMock.replay(mockInstantiator);

		Deck deck = new Deck(new ArrayList<>(),
				new Random(), 10, mockInstantiator);

		// --- Line 163: checkIfExplodingKitten (indirectly
		// via removeExplodingKittens)
		Card kitten = new Card(CardType.EXPLODING_KITTEN);
		deck.insertExplodingKittenAtIndex(0, kitten);
		deck.insertExplodingKittenAtIndex(1, kitten);
		int removed = deck.removeExplodingKittens();
		assertEquals(2, removed);

		// --- Line 159, 168: addedOutOfBounds + checkIfIndexOutOfRange
		deck.insertCard(CardType.NOPE, 2, false);
		assertEquals(2, deck.getDeckSize());

		// --- Line 154: getCardTypeAtIndex
		assertEquals(CardType.NOPE, deck.getCardAtIndex(0).
				getCardType());

		EasyMock.verify(mockInstantiator);
	}

	@Test
	public void testDrawCard_emptyDeck_shouldThrowDrawFromEmptyDeckException() {
		Instantiator mockInstantiator = EasyMock.createMock(Instantiator.class);
		EasyMock.replay(mockInstantiator);

		Deck deck = new Deck(new ArrayList<>(), new Random(0), 5, mockInstantiator);

		UnsupportedOperationException ex = assertThrows(
				UnsupportedOperationException.class,
				deck::drawCard
		);
		assertEquals("Cannot draw card from empty deck.", ex.getMessage());

		EasyMock.verify(mockInstantiator);
	}


	@Test
	public void testRemoveExplodingKittens_noExplodingKitten_shouldReturnZero() {
		// Arrange: deckPile without EK
		List<Card> pile = new ArrayList<>(Arrays.asList(
				new Card(CardType.SKIP),
				new Card(CardType.ATTACK),
				new Card(CardType.NOPE)
		));

		Instantiator mockInstantiator = EasyMock.createMock(Instantiator.class);
		EasyMock.replay(mockInstantiator);

		Deck deck = new Deck(pile, new Random(0), 10, mockInstantiator);

		// Act
		int removed = deck.removeExplodingKittens();

		// Assert
		assertEquals(0, removed);  // nothing removed
		assertEquals(3, deck.getDeckSize());
		assertEquals(CardType.SKIP, deck.getCardAtIndex(0).getCardType());
		assertEquals(CardType.ATTACK, deck.getCardAtIndex(1).getCardType());
		assertEquals(CardType.NOPE, deck.getCardAtIndex(2).getCardType());

		EasyMock.verify(mockInstantiator);
	}

	@Test
	public void testInsertCard_atExactCapacity_shouldSucceed() {
		//Arrange：deckPile empty，maxDeckSize = 3
		List<Card> pile = new ArrayList<>();
		Instantiator mockInstantiator = EasyMock.createMock(Instantiator.class);
		//createCard, called 3 times
		EasyMock.expect(mockInstantiator.createCard(CardType.NOPE))
				.andReturn(new Card(CardType.NOPE))
				.times(3);
		EasyMock.replay(mockInstantiator);

		Deck deck = new Deck(pile, new Random(0), /*maxDeckSize=*/3, mockInstantiator);

		// Act：insert 3
		deck.insertCard(CardType.NOPE, 3, false);

		// Assert：no exception，pile size is 3
		assertEquals(3, deck.getDeckSize());

		EasyMock.verify(mockInstantiator);
	}

	//Helper method: set a private field on a Deck instance via reflection
	private void setField(Object target, String fieldName, Object value)
			throws Exception {
		Field f = Deck.class.getDeclaredField(fieldName);
		f.setAccessible(true);
		f.set(target, value);
	}
	//Helper method: read a private field from a Deck instance via reflection
	@SuppressWarnings("unchecked")
	private <T> T getField(Object target, String fieldName) throws Exception {
		Field f = Deck.class.getDeclaredField(fieldName);
		f.setAccessible(true);
		return (T) f.get(target);
	}

	@Test
	public void copyConstructor_nonNullBranch_reusesInstances() throws Exception {
		//Construct an original Deck and set rand/instantiator to known instances
		Deck original = new Deck((Deck) null); //create an empty deck
		Random knownRand = new Random(12345L);
		Instantiator knownInst = new Instantiator();
		setField(original, "rand", knownRand);
		setField(original, "instantiator", knownInst);

		//Invoke the copy constructor
		Deck copy = new Deck(original);

		//Verify: the same instances should be reused
		Random copyRand = getField(copy, "rand");
		Instantiator copyInst = getField(copy, "instantiator");
		assertSame(knownRand, copyRand, "rand should be reused, not newly created");
		assertSame(knownInst, copyInst, "instantiator should be reused, not newly created");
	}

	@Test
	public void copyConstructor_nullBranch_createsDefaults() throws Exception {
		//Construct an original Deck and force rand/instantiator to null
		Deck original = new Deck((Deck) null);
		setField(original, "rand", null);
		setField(original, "instantiator", null);

		//Invoke the copy constructor
		Deck copy = new Deck(original);

		//Verify: copy.rand and copy.instantiator should not be null
		Random copyRand = getField(copy, "rand");
		Instantiator copyInst = getField(copy, "instantiator");
		assertNotNull(copyRand, "when other.rand is null," +
				" copy.rand should be newly created, not null");
		assertNotNull(copyInst, "when other.instantiator is null," +
				" copy.instantiator should be newly created, not null");
	}





}
