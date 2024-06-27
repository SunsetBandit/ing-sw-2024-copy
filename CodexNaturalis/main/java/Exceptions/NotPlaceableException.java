package main.java.Exceptions;

/**
 * The public class Not Placeable Exception is an exception and it's thrown when the chosen is not placeable
 * in that point of the grid
 * */

public class NotPlaceableException extends Exception {

    public NotPlaceableException(String errorMessage) {
        super(errorMessage);
    }
}
