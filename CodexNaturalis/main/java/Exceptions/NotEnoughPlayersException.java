package main.java.Exceptions;

/**
 * The public class Not Enough Players Exception is an exception and it's thrown when there aren't enough players to play
 * */

public class NotEnoughPlayersException extends Exception{

    public NotEnoughPlayersException(String errorMessage){
        super(errorMessage);
    }
}
