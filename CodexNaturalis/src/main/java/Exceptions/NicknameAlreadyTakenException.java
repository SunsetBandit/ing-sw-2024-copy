package main.java.Exceptions;

/**
 * The public class Nickname Already Taken Exception is an exception and it's thrown when the chosen nickname
 * has already been chosen
 * */

import java.io.Serializable;

public class NicknameAlreadyTakenException extends Exception implements Serializable {

    public NicknameAlreadyTakenException(String errorMessage){
        super(errorMessage);
    }
}
