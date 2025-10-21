package domain;
import java.util.Arrays;
import java.util.List;
import java.util.Random;

public class Game {
	private static final String INVALID_PLAYER_INDEX_EXCEPTION
			= "The player's index is out of range.";
	private static final String INVALID_CHANGED_PLAYER_INDEX_EXCEPTION
			= "The changed player's index is out of range.";
	private static final String SELECTED_PLAYER_IS_DEAD_EXCEPTION
			= "The changed player is not alive.";
	//NAME
	private static final String INVALID_NAME_LENGTH_EXCEPTION
			= "Name cannot be empty or too long (max 10 characters).";
	private static final String NAME_CANNOT_CONTAIN_SPACES_EXCEPTION
			= "Name cannot contain spaces.";
	private static final String INVALID_NAME_EXCEPTION
			= "Name can only contain letters and numbers.";
	//NOPE
	private static final String NO_NOPE_CARD_IN_HAND_EXCEPTION
			= "The player doesn't have NOPE card.";

	//Super
	private static final String INVALID_CARD_INDEX_EXCEPTION
			= "Invalid card index for Super.";
	private static final String NO_SUPER_CARD_EXCEPTION
			= "Player does not have a Super card.";
	//CAT Card
	private static final String INVALID_CAT_CARD_INDEX_EXCEPTION
			= "Invalid card index for CAT.";
	private static final String NO_CAT_PAIR_IN_HAND_EXCEPTION
			= "The player doesn't have two matching Cat cards.";
	private static final String TARGET_INVALID_EXCEPTION
			= "Invalid target: player is dead or has no cards.";

	//REVERSE
	private static final String INVALID_REVERSE_CARD_INDEX_EXCEPTION
			= "Invalid card index for Reverse.";
	private static final String NOT_A_REVERSE_CARD_EXCEPTION
			= "The selected card is not a Reverse card.";
	//Skip
	private static final String INVALID_SKIP_CARD_INDEX_EXCEPTION
			= "Invalid card index for Skip.";
	private static final String NOT_A_SKIP_CARD_EXCEPTION
			= "The selected card is not a Skip card.";

	//Xray
	private static final String INVALID_XRAY_CARD_INDEX_EXCEPTION
			= "Invalid card index for Xray.";
	private static final String NOT_AN_XRAY_CARD_EXCEPTION
			= "The selected card is not a Xray card.";

	private static final List<CardType> SUPER_ALLOWED_TYPES = Arrays.asList(
			CardType.SHUFFLE,
			CardType.ATTACK,
			CardType.SKIP,
			CardType.SEE_THE_FUTURE,
			CardType.X_RAY,
			CardType.REVERSE,
			CardType.NAME_CAT
	);

	private int numberOfPlayers;
	private Deck deck;
	private Player[] players;
	private Random rand;
	private int curPlayerNumOfTurns;
	private int currentPlayerIndex = 0;

	private List<CardType> nopeStack = new java.util.ArrayList<>();


	private int currentPlayerTurn;
	private int currentPlayerNumberOfTurns;

	private int attackCounter;
	private int numberOfAttacks;
	private boolean attacked;


	public Game(int numberOfPlayers, Deck deck, Player[] players, Random rand) {
		this.numberOfPlayers = numberOfPlayers;
		this.deck = new Deck(deck);
		this.players = new Player[numberOfPlayers];
		for (int i = 0; i < numberOfPlayers; i++) {
			this.players[i] = players[i];
		}
		this.rand = new Random(rand.nextLong());
		this.curPlayerNumOfTurns = 0;
		this.attackCounter = 0;
		this.numberOfAttacks = 0;
		this.attacked = false;
	}

	public Game(int numberOfPlayers, Deck deck, Player[] players,
				Random rand, boolean useRawDeck) {
		this.numberOfPlayers = numberOfPlayers;
		this.deck = useRawDeck ? deck : new Deck(deck);
		this.players = new Player[numberOfPlayers];
		for (int i = 0; i < numberOfPlayers; i++) {
			this.players[i] = players[i];
		}
		this.rand = new Random(rand.nextLong());
		this.curPlayerNumOfTurns = 0;
	}

	public Game(Game other) {
		this.numberOfPlayers = other.numberOfPlayers;
		this.deck = new Deck(other.deck);
		this.players = Arrays.copyOf(other.players,
				other.players.length);
		this.rand = new Random(other.rand.nextLong());
		this.currentPlayerIndex = other.currentPlayerIndex;
	}


	public Deck getDeck() {
		return new Deck(this.deck);
	}


	public int getPlayerNumOfCards(int playerIndex) {
		return players[playerIndex].getHandSize();
	}


	public void playShuffle(int numberOfShuffles, int playerIndex) {
		if (checkUserOutOfBounds(playerIndex)) {
			throw new UnsupportedOperationException(INVALID_PLAYER_INDEX_EXCEPTION);
		}
		Player currentPlayer = players[playerIndex];
		for (int i = 0; i < numberOfShuffles; i++) {
			deck.shuffleDeck();
		}
		int shuffleIdx = currentPlayer.getIndexOfCard(CardType.SHUFFLE);
		currentPlayer.removeCardFromHandAtIndex(shuffleIdx);
	}

	public int getDeckSize() {
		return deck.getDeckSize();
	}
	public void startAttackPhase() {

		int victimIndex = currentPlayerTurn;

		if (numberOfAttacks > 0) {
			do {
				victimIndex = (victimIndex + 1) % numberOfPlayers;
			} while (players[victimIndex].getIsDead());

			currentPlayerTurn = victimIndex;
			currentPlayerNumberOfTurns = numberOfAttacks;

			numberOfAttacks = 0;
			attacked = false;

		} else {

			currentPlayerNumberOfTurns = 1;

			if (players[currentPlayerTurn].getIsDead()) {
				incrementPlayerTurn();
			}
		}
	}




	private boolean checkUserOutOfBounds(int userIndex) {
		return userIndex < 0 || userIndex >= getNumberOfPlayers();
	}

	public int getNumberOfPlayers() {
		return numberOfPlayers;
	}

	public Random getRand() {
		return new Random(rand.nextLong());
	}

	public Card drawCard() {
		return deck.drawCard();
	}

	public Card getCardAtIndex(int cardIndex) {
		return deck.getCardAtIndex(cardIndex);
	}

	private boolean checkIfPlayerHasCard(Player player, CardType cardType) {
		return player.hasCard(cardType);
	}

	private void insertExplodingKittenToDeckAtIndex(int insertIndex, Card explodingKittenCard) {
		deck.insertExplodingKittenAtIndex(insertIndex, explodingKittenCard);
	}

	private void removeCardFromPlayerHand(Player player, int cardIndex) {
		player.removeCardFromHandAtIndex(cardIndex);
	}

	public void setCurPlayerNumOfTurns(int numberOfTurns) {
		this.curPlayerNumOfTurns = numberOfTurns;
	}

	public int getCurPlayerNumOfTurns() {
		return curPlayerNumOfTurns;
	}

	public int getCurNumOfAlivePlayers() {
		int count = 0;
		for (Player p : players) {
			if (!p.getIsDead()) count++;
		}
		return count;
	}

	public boolean playExplodingKitten(int playerIndex) {
		if (checkUserOutOfBounds(playerIndex)) {
			throw new UnsupportedOperationException(INVALID_PLAYER_INDEX_EXCEPTION);
		}
		Player player = players[playerIndex];
		if (checkIfPlayerHasCard(player, CardType.DEFUSE)) {
			return false;
		}
		player.setIsDead();
		setCurPlayerNumOfTurns(0);
		return true;
	}
	public void playDefuse(int idxToInsertExplodingKitten, int playerIndex,
	Card explodingKittenCard) {

		if (checkUserOutOfBounds(playerIndex)) {
			throw new UnsupportedOperationException(INVALID_PLAYER_INDEX_EXCEPTION);
		}
		// Let any exception from insertExplodingKittenToDeckAtIndex propagate naturally
		insertExplodingKittenToDeckAtIndex(idxToInsertExplodingKitten, explodingKittenCard);

		Player player = players[playerIndex];
		int defuseIdx = player.getIndexOfCard(CardType.DEFUSE);
		removeCardFromPlayerHand(player, defuseIdx);
	}

	public domain.Player getPlayerAtIndex(int playerIndex) {
		return players[playerIndex];
	}


	public Player getCurrentPlayer() {
		return players[currentPlayerIndex];
	}


	public void playSkipCard(int playerIndex, int cardIndex) {
		if (checkUserOutOfBounds(playerIndex)) {
			throw new UnsupportedOperationException(INVALID_PLAYER_INDEX_EXCEPTION);
		}
		Player player = players[playerIndex];

		if (!isValidCardIndex(player, cardIndex)) {
			throw new UnsupportedOperationException(INVALID_SKIP_CARD_INDEX_EXCEPTION);
		}

		Card card = player.getCardAt(cardIndex);
		if (card.getCardType() != CardType.SKIP) {
			throw new UnsupportedOperationException(NOT_A_SKIP_CARD_EXCEPTION);
		}

		player.removeCardFromHandAtIndex(cardIndex);
	}

	// name change
	public void playNameChange(int playerIndex, int nameChangedPlayerIndex, String newName) {
		if (checkUserOutOfBounds(playerIndex)) {
			throw new UnsupportedOperationException(
					INVALID_PLAYER_INDEX_EXCEPTION
			);
		}

		if (checkUserOutOfBounds(nameChangedPlayerIndex)) {
			throw new UnsupportedOperationException(
					INVALID_CHANGED_PLAYER_INDEX_EXCEPTION
			);
		}
		Player playerToRename = players[nameChangedPlayerIndex];
		if (playerToRename.getIsDead()) {
			throw new UnsupportedOperationException(SELECTED_PLAYER_IS_DEAD_EXCEPTION);
		}

		// Validate name format
		if (newName == null || newName.isBlank()) {
			throw new UnsupportedOperationException(INVALID_NAME_LENGTH_EXCEPTION);
		}
		if (newName.length() > 10) {
			throw new UnsupportedOperationException(INVALID_NAME_LENGTH_EXCEPTION);
		}

		if (newName.contains(" ")) {
			throw new UnsupportedOperationException(
					NAME_CANNOT_CONTAIN_SPACES_EXCEPTION
			);
		}

		if (!newName.matches("^[A-Za-z0-9]+$")) {
			throw new UnsupportedOperationException(INVALID_NAME_EXCEPTION);
		}

		// Change the player's name
		changePlayerName(nameChangedPlayerIndex, newName);
	}

	public void changePlayerName(int changedPlayerIndex, String newName) {
		players[changedPlayerIndex].setPlayerName(newName);
	}



	private int getNextAlivePlayerIndex() {
		int nextIndex = currentPlayerIndex;
		int count = 0;

		do {
			nextIndex = (nextIndex + 1) % numberOfPlayers;
			count++;
			if (count >= numberOfPlayers) {
				//When all other player are dead
				throw new IllegalStateException("No other alive players found.");
			}
		} while (players[nextIndex].getIsDead());

		return nextIndex;
	}


	public Card playXRayCard(int playerIndex, int cardIndex) {
		if (checkUserOutOfBounds(playerIndex)) {
			throw new UnsupportedOperationException(INVALID_PLAYER_INDEX_EXCEPTION);
		}

		Player player = players[playerIndex];

		if (!isValidCardIndex(player, cardIndex)) {
			throw new UnsupportedOperationException(INVALID_XRAY_CARD_INDEX_EXCEPTION);
		}

		Card card = player.getCardAt(cardIndex);
		if (card.getCardType() != CardType.X_RAY) {
			throw new UnsupportedOperationException(NOT_AN_XRAY_CARD_EXCEPTION);
		}

		player.removeCardFromHandAtIndex(cardIndex);

		//find next alive player
		int targetIndex = getNextAlivePlayerIndex();
		Player targetPlayer = players[targetIndex];

		if (targetPlayer.getHandSize() == 0) {
			return null;
			//if return null,
			//UI should tell player the target player has no card
		}

		return targetPlayer.getCardAt(0); //return first card of next player
	}


	private int getAlivePlayerCount() {
		int count = 0;
		for (Player p : players) {
			if (!p.getIsDead()) count++;
		}
		return count;
	}

	public void shuffleDeck() {
		deck.shuffleDeck();
	}



	public void playReverseCard(int playerIndex, int cardIndex) {
		if (checkUserOutOfBounds(playerIndex)) {
			throw new UnsupportedOperationException(INVALID_PLAYER_INDEX_EXCEPTION);
		}
		Player player = players[playerIndex];

		if (!isValidCardIndex(player, cardIndex)) {
			throw new UnsupportedOperationException(
					INVALID_REVERSE_CARD_INDEX_EXCEPTION);
		}

		Card card = player.getCardAt(cardIndex);
		if (card.getCardType() != CardType.REVERSE) {
			throw new UnsupportedOperationException(NOT_A_REVERSE_CARD_EXCEPTION);
		}

		player.removeCardFromHandAtIndex(cardIndex);

		//when # of player >2, reverse the order
		if (getAlivePlayerCount() > 2) {
			reversePlayerList();
		}
	}
	
	public void reversePlayerList() {
		Player[] newPlayers = new Player[numberOfPlayers];
		for (int i = 0; i < numberOfPlayers; i++) {
			newPlayers[i] = players[numberOfPlayers - 1 - i];
		}
		players = newPlayers;
		// Update currentPlayerIndex and currentPlayerTurn
		currentPlayerIndex = numberOfPlayers - 1 - currentPlayerIndex;
		currentPlayerTurn = numberOfPlayers - 1 - currentPlayerTurn;
	}


	public boolean playNope(int playerIndex) {
		if (checkUserOutOfBounds(playerIndex)) {
			throw new UnsupportedOperationException(INVALID_PLAYER_INDEX_EXCEPTION);
		}
		Player player = players[playerIndex];
		if (!checkIfPlayerHasCard(player, CardType.NOPE)) {
			throw new UnsupportedOperationException(NO_NOPE_CARD_IN_HAND_EXCEPTION);
		}
		int nopeIdx = player.getIndexOfCard(CardType.NOPE);
		player.removeCardFromHandAtIndex(nopeIdx);
		nopeStack.add(CardType.NOPE);
		// Odd number of Nopes: action canceled; even: action goes through
		return nopeStack.size() % 2 == 1;
	}
	
	public void resetNopeStack() {
		nopeStack.clear();
	}

	//check if card index is valid
	private boolean isValidCardIndex(Player p, int idx) {
		return idx >= 0 && idx < p.getHandSize();
	}

	//check if the card type is CAT Card
	private boolean isCatCard(CardType type) {
		switch (type) {
			case CAT_ONE:
			case CAT_TWO:
			case CAT_THREE:
			case CAT_FOUR:
				return true;
			default:
				return false;
		}
	}

	public CardType  playCatCard(int playerIndex, int index1, int index2, int targetIndex) {

		if (checkUserOutOfBounds(playerIndex) || checkUserOutOfBounds(targetIndex)) {
			throw new UnsupportedOperationException(INVALID_PLAYER_INDEX_EXCEPTION);
		}

		Player player = players[playerIndex];
		Player target = players[targetIndex];
		
		if (!isValidCardIndex(player, index1) || !isValidCardIndex(player, index2)) {
			throw new UnsupportedOperationException(INVALID_CAT_CARD_INDEX_EXCEPTION);
		}

		//get two selected card
		Card card1 = player.getCardAt(index1);
		Card card2 = player.getCardAt(index2);

		//check if the same CAT card and both are CAT card
		if (card1.getCardType() != card2.getCardType()
				|| (!isCatCard(card1.getCardType())) ) {
			throw new UnsupportedOperationException(
					NO_CAT_PAIR_IN_HAND_EXCEPTION);
		}

		//target player must be alive and has card
		if (target.getIsDead() || target.getHandSize() == 0) {
			throw new UnsupportedOperationException(
					TARGET_INVALID_EXCEPTION);
		}


		if (index1 >= index2) {
			if (index1 == index2) {
				throw new UnsupportedOperationException(
						NO_CAT_PAIR_IN_HAND_EXCEPTION);
			}
			player.removeCardFromHandAtIndex(index1);
			player.removeCardFromHandAtIndex(index2);
		} else {
			player.removeCardFromHandAtIndex(index2);
			player.removeCardFromHandAtIndex(index1);
		}

		//random pick one card from target player
		int stealIdx = rand.nextInt(target.getHandSize());
		CardType stolenType = target.removeCardFromHandAtIndex(stealIdx);

		//add the stolen card into current player hand
		player.addCardToHand(new Card(stolenType));

		return stolenType;
	}
	
	public CardType playSuper(int playerIndex, int cardIndex) {
		if (checkUserOutOfBounds(playerIndex)) {
			throw new UnsupportedOperationException(INVALID_PLAYER_INDEX_EXCEPTION);
		}
		Player player = players[playerIndex];
		if (!checkIfPlayerHasCard(player, CardType.SUPER)) {
			throw new UnsupportedOperationException(NO_SUPER_CARD_EXCEPTION);
		}
		if (cardIndex < 0 || cardIndex >= SUPER_ALLOWED_TYPES.size()) {
			throw new UnsupportedOperationException(INVALID_CARD_INDEX_EXCEPTION);
		}
		// Remove Super card from hand
		int superIdx = player.getIndexOfCard(CardType.SUPER);
		player.removeCardFromHandAtIndex(superIdx);

		CardType cardType = SUPER_ALLOWED_TYPES.get(cardIndex);

		return cardType;
	}

	public void playAttackCard(int cardIndex) {
		Player player = getPlayerAtIndex(currentPlayerTurn);
		CardType type = player.removeCardFromHandAtIndex(cardIndex);
		if (type != CardType.ATTACK) {
			throw new IllegalArgumentException("Not an Attack card");
		}
		playAttack();
		currentPlayerNumberOfTurns = 0;
	}

	public boolean getAttacked() {
		return attacked;
	}

	public void setAttacked(boolean attacked) {
		this.attacked = attacked;
	}

	public void playAttack() {
		numberOfAttacks += currentPlayerNumberOfTurns + 2;
		currentPlayerNumberOfTurns = 0;

		attackCounter = currentPlayerTurn;
		do {
			attackCounter = (attackCounter + 1) % numberOfPlayers;
		} while (players[attackCounter].getIsDead());

		attacked = true;
	}

	public void setCurrentPlayerNumberOfTurns(int turns) {
		this.currentPlayerNumberOfTurns = turns;
	}

	public void setCurrentPlayerTurn(int i) {
		if (i < 0 || i >= numberOfPlayers) {
			throw new IllegalArgumentException("Invalid player index.");
		}
		this.currentPlayerTurn = i;
	}

	public void setTurnToTargetedIndexIfAttackOccurred() {
		if (attacked) {
			attacked = false;
			currentPlayerTurn = attackCounter;
			if (players[currentPlayerTurn].getIsDead()) {
				incrementPlayerTurn();
			}
			currentPlayerNumberOfTurns = numberOfAttacks;
			numberOfAttacks = 0;
		}
	}

	public boolean checkIfPlayerDead(int index) {
		return getPlayerAtIndex(index).getIsDead();
	}

	public void incrementPlayerTurn() {
		do {
			currentPlayerTurn = (currentPlayerTurn + 1) % numberOfPlayers;
		} while (checkIfPlayerDead(currentPlayerTurn));
	}
	
	public int getPlayerTurn() {
		return currentPlayerTurn;
	}

	public int getNumberOfTurns() {
		return currentPlayerNumberOfTurns;
	}

	public int getAttackCounter() {
		return attackCounter;
	}

	public int getNumberOfAttacks() {
		return numberOfAttacks;
	}

	public void setNumberOfAttacks(int numberOfAttacks) {
		this.numberOfAttacks = numberOfAttacks;
	}
}
