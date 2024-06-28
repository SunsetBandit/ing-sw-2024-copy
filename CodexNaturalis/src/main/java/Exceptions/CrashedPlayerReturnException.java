package main.java.Exceptions;

import java.security.PrivateKey;

/**
 * The public class Crashed Player Exception is an exception and it's thrown when a player crashed
 * */

public class CrashedPlayerReturnException extends Exception {

    private static final String DEFAULT_ERROR_MESSAGE = "A player crashed";

    public CrashedPlayerReturnException() {
        super(DEFAULT_ERROR_MESSAGE);
    }

    public CrashedPlayerReturnException(String errorMessage) {
        super(errorMessage);
    }


    }

