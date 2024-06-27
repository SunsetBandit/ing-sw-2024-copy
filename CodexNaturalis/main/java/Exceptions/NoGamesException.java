package main.java.Exceptions;

/**
 * The public class no Games Exception is an exception and it's thrown when there are no games
 * */

public class NoGamesException extends Exception{

    public NoGamesException(String errorMessage) {
        super(errorMessage);
    }
}
