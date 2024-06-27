package main.java.Exceptions;

/**
 * The public class Deck Is Finisched Exception is an exception and it's thrown when the deck is finisched
 * */

public class DeckIsFinishedException extends Exception {

    public DeckIsFinishedException(String errorMessage) {
        super(errorMessage);
    }

}
