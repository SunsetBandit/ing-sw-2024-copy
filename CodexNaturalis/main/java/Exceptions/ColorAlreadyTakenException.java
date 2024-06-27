package main.java.Exceptions;

/**
 * The public class Color Already Exception is an exception and it's thrown when the color selected has already been chosen
 * */

public class ColorAlreadyTakenException extends Exception {

    public ColorAlreadyTakenException(String errorMessage) {
        super(errorMessage);
    }
}
