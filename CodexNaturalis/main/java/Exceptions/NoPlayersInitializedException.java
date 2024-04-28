package main.java.Exceptions;

public class NoPlayersInitializedException extends Exception {
    public NoPlayersInitializedException(String errorMessage) {
        super(errorMessage);
    }
}
