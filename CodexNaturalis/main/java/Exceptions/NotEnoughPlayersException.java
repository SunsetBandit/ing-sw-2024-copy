package main.java.Exceptions;

public class NotEnoughPlayersException extends Error{
    public NotEnoughPlayersException(String errorMessage){
        super(errorMessage);
    }
}
