package main.java.Exceptions;

import java.io.Serializable;

public class NicknameAlreadyTakenException extends Exception implements Serializable {
    public NicknameAlreadyTakenException(String errorMessage){
        super(errorMessage);
    }
}
