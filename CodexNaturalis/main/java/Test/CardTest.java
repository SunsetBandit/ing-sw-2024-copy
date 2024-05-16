package main.java.Test;

import main.java.server.model.card.Card;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;


class CardTest {
    Card card;
    int id = 1;

    @BeforeEach
    void setUp() {
        card = new Card();
    }

    @Test
    void testSetId() {
        card.setId(id);
        Assertions.assertEquals(id, card.getId(), "SetID not working");
    }


    @Test
    void testGetId() {
        card.setId(id);
        Assertions.assertEquals(id, card.getId(), "GetID not working");
    }



}