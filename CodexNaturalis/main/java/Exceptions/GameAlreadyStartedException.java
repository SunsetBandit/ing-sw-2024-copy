package main.java.Exceptions;

public class GameAlreadyStartedException extends Exception {
    public GameAlreadyStartedException(String errorMessage) {
        super(errorMessage);
    }

}
