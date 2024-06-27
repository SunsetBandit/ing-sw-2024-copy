package main.java.Exceptions;

/**
 * The public class Black Color Exception is an exception and it's thrown when the black color has already been chosen
 * */

public class BlackColorException extends Exception {

    public BlackColorException(String errorMessage) {
        super(errorMessage);
    }
}
