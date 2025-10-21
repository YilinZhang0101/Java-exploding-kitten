package domain;

import domain.Card;
import domain.CardType;
import domain.Instantiator;
import org.junit.jupiter.api.Test;

import java.security.SecureRandom;
import java.util.Random;

import static org.junit.jupiter.api.Assertions.*;

public class InstantiatorTest {
	@Test
	void testCreateCard() {
		Instantiator inst = new Instantiator();
		Card card = inst.createCard(CardType.SKIP);
		assertNotNull(card);
		assertEquals(CardType.SKIP, card.getCardType());
	}

	@Test
	void testCreateRandom() {
		Instantiator inst = new Instantiator();
		Random rand = inst.createRandom();
		assertNotNull(rand);
		assertInstanceOf(SecureRandom.class, rand);
	}
}
