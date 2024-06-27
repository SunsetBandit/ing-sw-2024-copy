package main.java.Exceptions;

/**
 * The public class Game Already Started Exception is an exception and it's thrown when the game has already been started
 * */

public class GameAlreadyStartedException extends Exception {

    public GameAlreadyStartedException(String errorMessage) {
        super(errorMessage);
    }

}
