package main.java.Exceptions;

/**
 * The public class Exception is an exception and it's thrown when*/

public class NoPlayersInitializedException extends Exception {

    public NoPlayersInitializedException(String errorMessage) {
        super(errorMessage);
    }
}
