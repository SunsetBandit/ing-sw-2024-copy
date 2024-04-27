package main.java.Exceptions;

public class GameIsFullException extends Error{
    public GameIsFullException(String errorMessage){
        super(errorMessage);
    }
}
