package main.java.Exceptions;

import java.security.PrivateKey;

public class CrashedPlayerReturnException extends Exception {

    private static final String DEFAULT_ERROR_MESSAGE = "User has already joined.";

    public CrashedPlayerReturnException() {
        super(DEFAULT_ERROR_MESSAGE);
    }
    public CrashedPlayerReturnException(String errorMessage) {
        super(errorMessage);
    }


    }

