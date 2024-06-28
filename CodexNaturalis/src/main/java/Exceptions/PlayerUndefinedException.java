package main.java.Exceptions;

/**
 * The public class  Player Undefined Exception is an exception and it's thrown when the chosen player has not been defined
 * */

public class PlayerUndefinedException extends Exception {

    public PlayerUndefinedException(String errorMessage) {
        super(errorMessage);
    }
}
