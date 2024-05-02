package main.java.Exceptions;

public class NotEnoughPlayersException extends Exception{
    public NotEnoughPlayersException(String errorMessage){
        super(errorMessage);
    }
}
