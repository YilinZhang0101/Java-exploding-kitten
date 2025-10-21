package domain;

import domain.*;

import org.junit.jupiter.api.Test;



import static org.junit.jupiter.api.Assertions.*;

public class CardTest {

	@Test
	void testCardFacedUpFlag() {
		Card card = new Card(CardType.SKIP);
		assertFalse(card.checkIfFacedUp(), "Card should " +
				"be face down initially");

		card.setFacedUp();
		assertTrue(card.checkIfFacedUp(), "Card should" +
				"be face up after calling setFacedUp()");
	}




}
