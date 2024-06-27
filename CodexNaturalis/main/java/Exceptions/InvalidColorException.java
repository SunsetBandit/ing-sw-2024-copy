package main.java.Exceptions;

/**
 * The public class Invalid Color Exception is an exception and it's thrown when the color that has been chosen isn't correct
 * */

public class InvalidColorException extends Exception{

    public InvalidColorException(String errorMessage){
        super(errorMessage);
    }
}
