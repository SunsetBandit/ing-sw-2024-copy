package main.java.Exceptions;

/**
 * The public class Already joined Exception is an exception and it's thrown when a player has already joined
 * */

public class AlreadyJoinedException extends Exception {

    private static final String DEFAULT_ERROR_MESSAGE = "User has already joined.";

    public AlreadyJoinedException() {
        super(DEFAULT_ERROR_MESSAGE);
    }

    public AlreadyJoinedException(String errorMessage) {
        super(errorMessage);
    }

}
