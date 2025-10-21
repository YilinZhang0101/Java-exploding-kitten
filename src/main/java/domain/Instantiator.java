package domain;

import java.security.SecureRandom;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;

public class Instantiator {
	public Card createCard(CardType cardType) {
		return new Card(cardType);
	}

	public Random createRandom() {
		return new SecureRandom();
	}

	public List<Card> createCardList() {
		return new ArrayList<Card>();
	}

}
