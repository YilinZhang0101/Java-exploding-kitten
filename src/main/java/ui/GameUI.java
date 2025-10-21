package ui;
import domain.*;
import java.util.ArrayList;
import java.util.List;
import java.text.MessageFormat;
import java.util.ResourceBundle;
import java.util.Scanner;
import java.nio.charset.StandardCharsets;


public class GameUI {
	private final Game game;
	private final ResourceBundle messages;
	private final Scanner scanner;

	public GameUI(Game game, ResourceBundle messages) {
		this.game = new Game(game);
		this.messages = ResourceBundle.getBundle(messages.
				getBaseBundleName(), messages.getLocale());
		this.scanner = new Scanner(System.in, StandardCharsets.UTF_8);
	}

	public void startGame() {
		while (game.getCurNumOfAlivePlayers() > 1) {
			int currentPlayerIdx = game.getPlayerTurn();
			Player currentPlayer = game.getPlayerAtIndex(currentPlayerIdx);

			if (currentPlayer.getIsDead()) {
				game.incrementPlayerTurn();
				continue;
			}

			System.out.println("\n" +
					MessageFormat.format(messages.getString("turnBanner"),
							currentPlayer.getPlayerName()));

			if (game.getAttacked() && game.getNumberOfAttacks() > 0) {
				boolean playedAttack = false;
				// Attack phase: player must play numberOfAttacks turns,
				// or play Attack card to pass
				while (game.getNumberOfAttacks() > 0
						&& !currentPlayer.getIsDead()) {
					boolean endTurnNoDraw = false;
					showHand(currentPlayer);
					System.out.println(messages.getString("enterCardIndex"));
					int cardIdx = getIntInput("") - 1;
					if (cardIdx == -1) {
						if (game.getNumberOfAttacks() == 0) {
							break;
						} else {
							System.out.println(
								messages.getString(
										"mustFinishAttacks"
								));
							continue;
						}
					}
					if (cardIdx < 0
							|| cardIdx >= currentPlayer.getHandSize()) {
						System.out.println(
							messages.getString("invalidCardIndex"));
						continue;
					}
					CardType cardType = currentPlayer
							.getCardAt(cardIdx).getCardType();
					if (cardType == CardType.ATTACK) {
						boolean wasNoped = !resolveNope(currentPlayerIdx);
						if (wasNoped) {
							currentPlayer
								.removeCardFromHandAtIndex(cardIdx);
							System.out.println(
								messages.getString("actionNoped"));
							continue;
						} else {
							// Attack was successful
							playCardMenu(currentPlayerIdx,
									cardIdx, cardType);
							playedAttack = true;
							game
							.setTurnToTargetedIndexIfAttackOccurred();
							break;
						}
					} else {
						playCardMenu(currentPlayerIdx, cardIdx, cardType);
						if (currentPlayer.getIsDead()) break;
						// After playing a card,
						// draw a card for this attack turn
						boolean exploded = drawCardPhase(currentPlayerIdx);
						if (exploded) {
							if (game.getCurNumOfAlivePlayers() == 1) {
								announceWinner();
								return;
							}
							continue;
						}
						// Reduce attack turns
						handleAttackTurnReduction();
					}
				}
				if (!playedAttack && !currentPlayer.getIsDead()) {
					if (game.getNumberOfAttacks() == 0) {
						game.incrementPlayerTurn();
					}
				}
				continue;
			} else {
				// Normal turn
				boolean endTurnNoDraw = false;
				boolean playerWantsToEnd = false;
				while (!playerWantsToEnd) {
					showHand(currentPlayer);
					System.out.println(messages.getString("enterCardIndex"));
					int cardIdx = getIntInput("") - 1;
					if (cardIdx == -1) { // user entered 0
						playerWantsToEnd = true;
						break;
					}
					if (cardIdx < 0 || cardIdx >= currentPlayer.getHandSize()) {
						System.out.println(
							messages.getString("invalidCardIndex"));
						continue;
					}
					CardType cardType = currentPlayer
							.getCardAt(cardIdx).getCardType();
					
					// Handle Skip and Attack cards
					if (cardType == CardType.SKIP
							|| cardType == CardType.ATTACK) {
						boolean wasNoped
								= !resolveNope(currentPlayerIdx);
						if (wasNoped) {
							currentPlayer
								.removeCardFromHandAtIndex(cardIdx);
							System.out.println(
								messages.getString("actionNoped"));
							String another = getStringInput(
								messages.getString(
										"playAnotherCard"));
							if (!another.trim()
									.equalsIgnoreCase("y")) {
								playerWantsToEnd = true;
							}
							continue;
						} else {
							// Card was successful
							playCardMenu(currentPlayerIdx,
								cardIdx, cardType);
							if (cardType == CardType.ATTACK) {
								game
							.setTurnToTargetedIndexIfAttackOccurred();
							} else { // Skip
								game.incrementPlayerTurn();
							}
							endTurnNoDraw = true;
							break;
						}
					} else {
						// Handle all other cards normally
						playCardMenu(currentPlayerIdx, cardIdx, cardType);
						if (currentPlayer.getIsDead()) {
							endTurnNoDraw = true;
							break;
						}
						String another = getStringInput(
							messages.getString("playAnotherCard"));
						if (!another.trim()
								.equalsIgnoreCase("y")) {
							playerWantsToEnd = true;
						}
					}
				}
				// If turn not ended by Attack/Skip, draw a card
				if (!endTurnNoDraw && !currentPlayer.getIsDead()) {
					boolean exploded = drawCardPhase(currentPlayerIdx);
					if (exploded) {
						if (game.getCurNumOfAlivePlayers() == 1) {
							announceWinner();
							return;
						}
						continue;
					}
				}
				if (!currentPlayer.getIsDead() && !endTurnNoDraw) {
					game.incrementPlayerTurn();
				}
			}
		}
		announceWinner();
	}

	private void showHand(Player player) {
		System.out.println(messages.getString("yourHand"));
		List<Card> hand = player.getHand();
		for (int i = 0; i < hand.size(); i++) {
			System.out.println((i + 1) + ". "
					+ getLocalizedCardType(hand.get(i).getCardType()));
		}
	}

	private int getIntInput(String prompt) {
		while (true) {
			System.out.print(prompt);
			try {
				String input = scanner.nextLine().trim();
				if (input.isEmpty()) {
					System.out.println(messages.getString("pleaseEnterNumber"));
					continue;
				}
				return Integer.parseInt(input);
			} catch (NumberFormatException e) {
				System.out.println(messages.getString("pleaseEnterNumber"));
			}
		}
	}

	private String getStringInput(String prompt) {
		System.out.print(prompt);
		return scanner.nextLine();
	}

	private boolean resolveNope(int initiatorIdx) {
		int nopeCount = 0;
		int numPlayers = game.getNumberOfPlayers();

		while (true) {
			boolean nopePlayed = false;
			int startIdx = (initiatorIdx + 1) % numPlayers;
			int prompted = 0;
			int checked = 0;
			while (prompted < numPlayers - 1 && checked < numPlayers - 1) {
				// only check numPlayers-1 others
				int playerIdx = (startIdx + checked) % numPlayers;
				checked++;
				if (playerIdx == initiatorIdx) continue;
				Player p = game.getPlayerAtIndex(playerIdx);
				if (!p.getIsDead() && p.hasCard(CardType.NOPE)) {
					String ans = getStringInput(MessageFormat.format(
						messages.getString("hasNope"),
						p.getPlayerName()));
					if (ans.equalsIgnoreCase("y")) {
						try {
							game.playNope(playerIdx);
							System.out.println(MessageFormat.format(
								messages.getString("playedNope"),
								p.getPlayerName()));
							nopeCount++;
							nopePlayed = true;
							break;
						} catch (Exception e) {
							System.out.println(MessageFormat.format(
								messages.getString("error"),
								e.getMessage()));
						}
					}
				}
				prompted++;
			}
			if (!nopePlayed) break;
		}
		return nopeCount % 2 == 0;
	}

	private void playCardMenu(int playerIdx, int cardIdx, CardType cardType) {
		Player player = game.getPlayerAtIndex(playerIdx);
		boolean canBeNoped = cardType != CardType.EXPLODING_KITTEN
				&& cardType != CardType.DEFUSE;
		if (canBeNoped && cardType != CardType.SKIP && cardType != CardType.ATTACK) { 
			// Skip and Attack are handled separately in main loop
			if (!resolveNope(playerIdx)) {
				System.out.println(messages.getString("actionNoped"));
				player.removeCardFromHandAtIndex(cardIdx);
				return;
			}
		}
		boolean validPlay = false;
		while (!validPlay) {
			try {
				switch (cardType) {
					case ATTACK:
						game.playAttackCard(cardIdx);
						System.out.println(
							messages.getString("playedAttack"));
						validPlay = true;
						break;
					case SKIP:
						game.playSkipCard(playerIdx, cardIdx);
						System.out.println(
							messages.getString("playedSkip"));
						validPlay = true;
						break;
					case SHUFFLE:
						game.playShuffle(1, playerIdx);
						System.out.println(
							messages.getString("playedShuffle"));
						validPlay = true;
						break;
					case SEE_THE_FUTURE:
						playSeeTheFuture(playerIdx);
						System.out.println(
							messages.getString("playedSeeFuture"));
						validPlay = true;
						break;
					case REVERSE:
						game.playReverseCard(playerIdx, cardIdx);
						System.out.println(
							messages.getString("playedReverse"));
						validPlay = true;
						break;
					case X_RAY:
						playXRay(playerIdx, cardIdx);
						System.out.println(
							messages.getString("playedXRay"));
						validPlay = true;
						break;
					case NAME_CAT:
						playNameCat(playerIdx, cardIdx);
						System.out.println(
							messages.getString("playedNameCat"));
						validPlay = true;
						break;
					case SUPER:
						playSuper(playerIdx, cardIdx);
						System.out.println(
							messages.getString("playedSuper"));
						validPlay = true;
						break;
					case CAT_ONE: case CAT_TWO: case CAT_THREE: case CAT_FOUR:
						playCatCombo(playerIdx, cardIdx, cardType);
						validPlay = true;
						break;
					default:
						System.out.println(
							messages.getString("cannotPlayDirectly"));
						validPlay = true;
				}
			} catch (Exception e) {
				System.out.println(e.getMessage());
				// validPlay remains false, so the user can retry
			}
		}
		
		handleAttackTurnReduction();
	}

	private void playXRay(int playerIdx, int cardIdx) {
		Card revealed = game.playXRayCard(playerIdx, cardIdx);
		if (revealed != null) {
			System.out.println(MessageFormat.format(
					messages.getString("revealedCard"),
				getLocalizedCardType(revealed.getCardType())));
		} else {
			System.out.println(messages.getString("targetNoCards"));
		}
	}

	private void playSuper(int playerIdx, int cardIdx) {
		System.out.println(
				messages.getString("chooseFunctionCard"));
		CardType[] options = {
			CardType.SHUFFLE, CardType.ATTACK, CardType.SKIP,
			CardType.SEE_THE_FUTURE, CardType.X_RAY,
				CardType.REVERSE, CardType.NAME_CAT
		};
		for (int i = 0; i < options.length; i++) {
			System.out.println((i + 1) + ". "
					+ getLocalizedCardType(options[i]));
		}
		int choice = getIntInput("Your choice: ") - 1;
		if (choice < 0 || choice >= options.length) {
			System.out.println(messages.getString("invalidChoice"));
			return;
		}
		
		CardType mimickedType;
		try {
			mimickedType = game.playSuper(playerIdx, choice);
		} catch (Exception e) {
			System.out.println(MessageFormat.format(
				messages.getString("superCardFailed"), e.getMessage()));
			return;
		}
		Player player = game.getPlayerAtIndex(playerIdx);
		try {
			switch (mimickedType) {
				case SHUFFLE:
					player.addCardToHand(new Card(CardType.SHUFFLE));
					int shuffleIdx = player.getHandSize() - 1;
					game.playShuffle(shuffleIdx, playerIdx);
					System.out.println(
						messages.getString("superMimicsShuffle"));
					break;
				case ATTACK:
					player.addCardToHand(new Card(CardType.ATTACK));
					game.playAttackCard(player.getHandSize() - 1);
					System.out.println(
						messages.getString("superMimicsAttack"));
					break;
				case SKIP:
					player.addCardToHand(new Card(CardType.SKIP));
					game.playSkipCard(playerIdx, player.getHandSize() - 1);
					System.out.println(messages.getString("superMimicsSkip"));
					break;
				case SEE_THE_FUTURE:
					player.addCardToHand(new Card(CardType.SEE_THE_FUTURE));
					int seeIdx = player.getHandSize() - 1;
					playSeeTheFuture(playerIdx);
					System.out.println(
						messages.getString("superMimicsSeeTheFuture"));
					break;
				case X_RAY:
					player.addCardToHand(new Card(CardType.X_RAY));
					playXRay(playerIdx, player.getHandSize() - 1);
					System.out.println(
						messages.getString("superMimicsXRay"));
					break;
				case REVERSE:
					player.addCardToHand(new Card(CardType.REVERSE));
					game.playReverseCard(playerIdx, player.getHandSize() - 1);
					System.out.println(
						messages.getString("superMimicsReverse"));
					break;
				case NAME_CAT:
					player.addCardToHand(new Card(CardType.NAME_CAT));
					playNameCat(playerIdx, player.getHandSize() - 1);
					System.out.println(
						messages.getString("superMimicsNameCat"));
					break;
				default:
					System.out.println(messages.getString("superCannotMimic"));
			}
		} catch (Exception e) {
			int lastIdx = player.getHandSize() - 1;
			if (lastIdx >= 0
				&& player.getCardAt(lastIdx).getCardType() == mimickedType) {
				player.removeCardFromHandAtIndex(lastIdx);
			}
			System.out.println(MessageFormat.format(
					messages.getString("superMimicFailed"), e.getMessage()));
		}
	}

	private void playNameCat(int playerIdx, int cardIdx) {
		// Show all alive players
		System.out.println(messages.getString("choosePlayerToRename"));
		for (int i = 0; i < game.getNumberOfPlayers(); i++) {
			Player p = game.getPlayerAtIndex(i);
			if (!p.getIsDead()) {
				System.out.println((i + 1) + ". " + p.getPlayerName());
			}
		}
		int chosenIdx = getIntInput(
				messages.getString("enterPlayerNumberToRename")) - 1;
		if (chosenIdx < 0 || chosenIdx >= game.getNumberOfPlayers()
				|| game.getPlayerAtIndex(chosenIdx).getIsDead()) {
			System.out.println("Invalid player selection.");
			return;
		}
		String newName = getStringInput(
				messages.getString("enterNewNameForPlayer"));
		game.playNameChange(playerIdx, chosenIdx, newName);
		System.out.println(MessageFormat.format(
				messages.getString("changedName"),
			chosenIdx + 1, newName));
		game.getPlayerAtIndex(playerIdx).removeCardFromHandAtIndex(cardIdx);
	}

	private void playCatCombo(int playerIdx, int cardIdx, CardType catType) {
		Player player = game.getPlayerAtIndex(playerIdx);
		// Find another card of the same type
		int secondIdx = -1;
		for (int i = 0; i < player.getHandSize(); i++) {
			if (i != cardIdx && player.getCardAt(i).getCardType() == catType) {
				secondIdx = i;
				break;
			}
		}
		if (secondIdx == -1) {
			System.out.println(messages.getString("needTwoCats"));
			return;
		}
		
		// Show available players to steal from
		System.out.println("\n" + messages.getString("availablePlayersToSteal"));
		for (int i = 0; i < game.getNumberOfPlayers(); i++) {
			Player p = game.getPlayerAtIndex(i);
			if (!p.getIsDead() && i != playerIdx && p.getHandSize() > 0) {
				System.out.println(MessageFormat.format(
						messages.getString("playerCardCount"),
						i + 1,
						p.getPlayerName(),
						p.getHandSize()
				));
			}
		}
		
		int targetIdx = getIntInput(
				messages.getString("choosePlayerToSteal")) - 1;
		
		if (targetIdx < 0 || targetIdx >= game.getNumberOfPlayers()
				|| targetIdx == playerIdx) {
			System.out.println(messages.getString("invalidTarget"));
			return;
		}
		if (game.getPlayerAtIndex(targetIdx).getIsDead()
				|| game.getPlayerAtIndex(targetIdx).getHandSize() == 0) {
			System.out.println(messages.getString("targetDeadOrNoCards"));
			return;
		}
		CardType stolenType = game.playCatCard(
				playerIdx, cardIdx, secondIdx, targetIdx);
		System.out.println(MessageFormat.format(messages.getString("youStole"),
			getLocalizedCardType(stolenType),
			game.getPlayerAtIndex(targetIdx).getPlayerName()));
	}

	private boolean drawCardPhase(int playerIdx) {
		Card drawn = game.drawCard();
		System.out.println(MessageFormat.format
				(messages.getString("youDrew"),
			getLocalizedCardType(drawn.getCardType())));
		if (drawn.getCardType() == CardType.EXPLODING_KITTEN) {
			Player player = game.getPlayerAtIndex(playerIdx);
			if (player.hasCard(CardType.DEFUSE)) {
				System.out.println(messages.getString("defusedKitten"));
				int deckSize = game.getDeckSize();
				boolean validInput = false;
				int insertIdx = -1;
				
				while (!validInput) {
					System.out.println(MessageFormat.format(
							messages.getString("maxInsertIndex"),
							deckSize));
					insertIdx = getIntInput(messages
							.getString("whereToPutKitten"));
					
					if (insertIdx >= 0 && insertIdx <= deckSize) {
						validInput = true;
					} else {
						System.out.println(MessageFormat.format(
							messages.getString("invalidInsertIndex"),
								deckSize));
					}
				}
				
				// Insert Exploding Kitten back
				game.playDefuse(insertIdx, playerIdx, drawn);
				return false; // Not dead
			} else {
				System.out.println(messages.getString("exploded"));
				player.setIsDead();
				return true; // Dead
			}
		}
		game.getPlayerAtIndex(playerIdx).addCardToHand(drawn);
		return false;
	}

	private void announceWinner() {
		for (int i = 0; i < game.getNumberOfPlayers(); i++) {
			if (!game.getPlayerAtIndex(i).getIsDead()) {
				System.out.println(MessageFormat.format(
						messages.getString("winnerIs"),
					game.getPlayerAtIndex(i).getPlayerName()));
				break;
			}
		}
	}


	public List<CardType> playSeeTheFuture(int playerIndex) {
		final int MAX_CARDS_TO_SEE = 2;

		Player currentPlayer = game.getPlayerAtIndex(playerIndex);

		String seeFuturePrompt = messages.getString("decidedSeeFuture");
		String seeFutureCountMsg = messages.getString("futureCards");

		System.out.println(seeFuturePrompt);

		int totalCards = getSizeOfDeck();
		int revealCount = Math.min(MAX_CARDS_TO_SEE, totalCards);

		System.out.println(MessageFormat.format(seeFutureCountMsg, revealCount));

		List<CardType> revealedTypes = new ArrayList<>();

		for (int offset = 0; offset < revealCount; offset++) {
			int indexFromTop = 0;
			Card cardToShow = game.getCardAtIndex(indexFromTop);
			CardType cardType = cardToShow.getCardType();
			revealedTypes.add(cardType);
			String cardTypeStr = getLocalizedCardType(cardToShow.getCardType());
			String cardInfo = MessageFormat.format(messages.
					getString("futureCard"), cardTypeStr);
			System.out.println(cardInfo);
		}
		int futureIdx = currentPlayer.getIndexOfCard(CardType.SEE_THE_FUTURE);
		currentPlayer.removeCardFromHandAtIndex(futureIdx);
		return revealedTypes;
	}

	private int getSizeOfDeck() {
		return game.getDeckSize();
	}

	private String getLocalizedCardType(CardType cardType) {
		return messages.getString("card." + cardType.name());
	}

	public void handleAttackTurnReduction() {
		if (game.getAttacked() && game.getNumberOfAttacks() > 0) {
			game.setNumberOfAttacks(game.getNumberOfAttacks() - 1);
			if (game.getNumberOfAttacks() == 0) {
				game.setAttacked(false);
			}
		}
	}
}
