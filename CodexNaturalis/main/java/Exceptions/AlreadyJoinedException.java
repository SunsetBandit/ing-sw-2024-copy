package main.java.Exceptions;

public class AlreadyJoinedException extends Exception {

    private static final String DEFAULT_ERROR_MESSAGE = "User has already joined.";

    public AlreadyJoinedException() {
        super(DEFAULT_ERROR_MESSAGE);
    }
    public AlreadyJoinedException(String errorMessage) {
        super(errorMessage);
    }

}
