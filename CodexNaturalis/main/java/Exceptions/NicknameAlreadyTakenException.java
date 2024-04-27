package main.java.Exceptions;

public class NicknameAlreadyTakenException extends Exception{
    public NicknameAlreadyTakenException(String errorMessage){
        super(errorMessage);
    }
}
