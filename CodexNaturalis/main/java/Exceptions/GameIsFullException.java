package main.java.Exceptions;

public class GameIsFullException extends Exception{
    public GameIsFullException(String errorMessage){
        super(errorMessage);
    }
}
