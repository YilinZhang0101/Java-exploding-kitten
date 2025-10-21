package domain;

public class Card {
	private CardType cardType;
	private boolean isFacedUp;

	public Card(domain.CardType cardType) {
		this.cardType = cardType;
		this.isFacedUp = false;
	}

	public domain.CardType getCardType() {
		return cardType;
	}

	public void setFacedUp() {
		isFacedUp = true;
	}

	public boolean checkIfFacedUp() {
		return isFacedUp;
	}

}

