package main.java.Exceptions;

/**
 * The public class Gold Cost Exception is an exception and it's thrown when the player
 * hasn't reached the points to put the gold card on the field.
 * */

public class GoldCostException extends Exception {

    public GoldCostException(String errorMessage) {
        super(errorMessage);
    }
}
