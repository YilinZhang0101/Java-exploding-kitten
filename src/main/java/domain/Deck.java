package domain;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

public class Deck {
	private List<Card> deckPile;
	private Random rand;
	private int maxDeckSize;
	private Instantiator instantiator;

	private static final String DECK_FULL_EXCEPTION = "Deck is full, cannot insert more cards.";
	private static final String DRAW_FROM_EMPTY_DECK_EXCEPTION =
		"Cannot draw card from empty deck.";
	private static final String NEGATIVE_INDEX_EXCEPTION =
		"Invalid index. Cannot insert into negative index.";
	private static final String INDEX_GREATER_THAN_DECK_SIZE_EXCEPTION =
		"Invalid index. Cannot insert into index greater than deck size.";
	private static final String MISMATCH_ORDER_SIZE_EXCEPTION =
		"Mismatch: The number of indices (%d) does not match the number of cards (%d).";
	private static final String INDEX_OUT_OF_RANGE_EXCEPTION =
		"Index out of range: %d. Valid range is 0 to %d.";


	public Deck(List<Card> deckPile, Random rand, int maxDeckSize,
				Instantiator instantiator) {

		this.deckPile = new ArrayList<>(deckPile);

		this.rand = new Random(rand.nextLong());

		this.maxDeckSize = maxDeckSize;
		this.instantiator = instantiator;
	}


		public Deck(Deck other) {
		if (other == null) {
			System.err.println("Warning: Attempted to copy null Deck.");
			this.deckPile = new ArrayList<>();
			this.rand = new Random();
			this.maxDeckSize = 52;
			this.instantiator = new Instantiator();
			return;
		}
		this.deckPile = other.deckPile != null ?
				new ArrayList<>(other.deckPile) : new ArrayList<>();
		this.rand = other.rand != null ? other.rand : new Random();
		this.maxDeckSize = other.maxDeckSize;
		this.instantiator = other.instantiator
				!= null ? other.instantiator : new Instantiator();
	}





	public int getDeckSize() {
		return deckPile.size();
	}

	public Card getCardAtIndex(int index) {
		return deckPile.get(index);
	}

	public void initializeDeck(int numberOfPlayers) {
		final int cardAddedFiveTimes = 5;
		final int cardAddedFourTimes = 4;
		final int cardAddedThreeTimes = 3;
		final int cardAddedTwoTimes = 2;
		insertCard(CardType.NOPE, cardAddedFourTimes, false);
		insertCard(CardType.ATTACK, cardAddedThreeTimes, false);
		insertCard(CardType.SHUFFLE, cardAddedThreeTimes, false);
		insertCard(CardType.SKIP, cardAddedThreeTimes, false);
		insertCard(CardType.SEE_THE_FUTURE, cardAddedThreeTimes, false);
		insertCard(CardType.CAT_ONE, cardAddedFourTimes, false);
		insertCard(CardType.CAT_TWO, cardAddedFourTimes, false);
		insertCard(CardType.CAT_THREE, cardAddedFourTimes, false);
		insertCard(CardType.CAT_FOUR, cardAddedFourTimes, false);
		insertCard(CardType.X_RAY, cardAddedThreeTimes, false);
		insertCard(CardType.NAME_CAT, cardAddedThreeTimes, false);
		insertCard(CardType.SUPER, cardAddedTwoTimes, false);
		insertCard(CardType.REVERSE, cardAddedThreeTimes, false);
		insertCard(CardType.DEFUSE, cardAddedFiveTimes - numberOfPlayers, false);
	}


	public void shuffleDeck(){
		int totalCards = deckPile.size();
		while (totalCards > 1){
			totalCards--;
			int randomIndex = rand.nextInt(totalCards + 1);
			Card swapTemp = deckPile.get(totalCards);
			deckPile.set(totalCards, deckPile.get(randomIndex));
			deckPile.set(randomIndex, swapTemp);

		}
	}


	public void insertCard(CardType cardType, int numberOfCards, boolean bottom) {
		if (addedOutOfBounds(numberOfCards)) {
			throw new UnsupportedOperationException
			(DECK_FULL_EXCEPTION);
		}
		if (!bottom) {
			for (int i = 0; i < numberOfCards; i++) {
				deckPile.add(deckPile.size(), instantiator.createCard(cardType));
			}
		} else {
			for (int i = 0; i < numberOfCards; i++) {
				deckPile.add(0, instantiator.createCard(cardType));
			}
		}
	}

	public Card drawCard() {
		if (this.deckPile.isEmpty()) {
			throw new UnsupportedOperationException(DRAW_FROM_EMPTY_DECK_EXCEPTION);
		}
		else {
			return this.deckPile.remove(0);
		}
	}

	// for restarting the game, return the number of exploding kittens removed
	public int removeExplodingKittens() {
		int counter = 0;
		for (int index = 0; index < getDeckSize(); index++) {
			if (checkIfExplodingKitten(index)) {
				counter++;
				deckPile.remove(index);
				index--;
			}
		}
		return counter;
	}


	public void insertExplodingKittenAtIndex(int indexToInsert, Card explodingKittenCard) {
		if (indexToInsert < 0) {
			throw new UnsupportedOperationException
					(NEGATIVE_INDEX_EXCEPTION);
		} else if (indexToInsert > deckPile.size()) {
			throw new UnsupportedOperationException
					(INDEX_GREATER_THAN_DECK_SIZE_EXCEPTION);
		} else {
			deckPile.add(indexToInsert, explodingKittenCard);
		}
	}


	private boolean addedOutOfBounds(int numberOfCards) {
		return (deckPile.size() + numberOfCards) > maxDeckSize;
	}

	private boolean checkIfExplodingKitten(int index) {
		return deckPile.get(index).getCardType() == CardType.EXPLODING_KITTEN;
	}

}

