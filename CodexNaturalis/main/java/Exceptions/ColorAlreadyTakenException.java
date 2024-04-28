package main.java.Exceptions;

public class ColorAlreadyTakenException extends Exception {
    public ColorAlreadyTakenException(String errorMessage) {
        super(errorMessage);
    }
}
