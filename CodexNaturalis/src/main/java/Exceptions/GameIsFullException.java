package main.java.Exceptions;

/**
 * The public class Game is Full Exception is an exception and it's thrown when the game it's full
 * */

public class GameIsFullException extends Exception{

    public GameIsFullException(String errorMessage){
        super(errorMessage);
    }
}
