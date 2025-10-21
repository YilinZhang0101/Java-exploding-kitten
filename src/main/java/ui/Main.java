package ui;

import domain.*;

import java.nio.charset.StandardCharsets;
import java.util.*;
import java.text.MessageFormat;

public class Main {
	private static int getIntInput(Scanner scanner, ResourceBundle messages, int min, int max) {
		while (true) {
			try {
				String input = scanner.nextLine().trim();
				if (input.isEmpty()) {
					System.out.println(messages.getString("pleaseEnterNumber"));
					continue;
				}
				int value = Integer.parseInt(input);
				if (value >= min && value <= max) {
					return value;
				}
				System.out.println(MessageFormat.format(
					messages.getString("invalidNumberRange"), min, max));
			} catch (NumberFormatException e) {
				System.out.println(messages.getString("pleaseEnterNumber"));
			}
		}
	}

	private static String getValidPlayerName(Scanner scanner,
					ResourceBundle messages, int playerNumber) {
		while (true) {
			System.out.print(MessageFormat.format(
				messages.getString("enterPlayerName"), playerNumber));
			String name = scanner.nextLine().trim();
			
			// Check if name is empty or too long
			if (name.isEmpty() || name.length() > 10) {
				System.out.println(messages.getString("invalidNameLength"));
				continue;
			}
			
			// Check if name contains spaces
			if (name.contains(" ")) {
				System.out.println(messages.getString("nameCannotContainSpaces"));
				continue;
			}
			
			// Check if name contains only letters and numbers
			if (!name.matches("^[A-Za-z0-9]+$")) {
				System.out.println(messages.getString("invalidNameFormat"));
				continue;
			}
			
			return name;
		}
	}

	public static void main(String[] args) {
		Scanner scanner = new Scanner(System.in, StandardCharsets.UTF_8);
		Instantiator instantiator = new Instantiator();
		
		// Language selection
		System.out.println("Select language / 选择语言:");
		System.out.println("1. English");
		System.out.println("2. 中文");
		System.out.print("Enter choice (1-2) / 输入选择(1-2): ");
		int langChoice = getIntInput(scanner, ResourceBundle.getBundle("message"), 1, 2);
		Locale locale = langChoice == 1 ? Locale.ENGLISH : Locale.CHINESE;
		ResourceBundle messages = ResourceBundle.getBundle("message", locale);
		
		System.out.println(messages.getString("welcome"));
		System.out.print(messages.getString("enterPlayers"));
		int numOfPlayers = getIntInput(scanner, messages, 2, 4);

		// Create players list
		Player[] players = new Player[numOfPlayers];
		for (int i = 0; i < numOfPlayers; i++) {
			String name = getValidPlayerName(scanner, messages, i + 1);
			players[i] = new Player(i, name, instantiator);
		}

		// Create and initialize deck
		List<Card> emptyDeck = new ArrayList<>();
		Deck deck = new Deck(emptyDeck, instantiator.createRandom(), 52, instantiator);
		deck.initializeDeck(numOfPlayers);
		deck.shuffleDeck();

		// Deal 5 cards to each player
		for (int i = 0; i < numOfPlayers; i++) {
			for (int j = 0; j < 5; j++) {
				players[i].addCardToHand(deck.drawCard());
			}
		}
		// Give each player 1 Defuse card
		for (int i = 0; i < numOfPlayers; i++) {
			players[i].addDefuse(instantiator.createCard(CardType.DEFUSE));
		}
		// Add (numOfPlayers-1) Exploding Kittens back
		for (int i = 0; i < numOfPlayers - 1; i++) {
			deck.insertExplodingKittenAtIndex(
					deck.getDeckSize(),
					instantiator.createCard(CardType.EXPLODING_KITTEN)
			);
		}
		deck.shuffleDeck();

		System.out.println(messages.getString("setupComplete"));

		// Start the game using GameUI
		Random rand = new Random();
		Game game = new Game(numOfPlayers, deck, players, rand);
		GameUI gameUI = new GameUI(game, messages);
		gameUI.startGame();
	}
}
