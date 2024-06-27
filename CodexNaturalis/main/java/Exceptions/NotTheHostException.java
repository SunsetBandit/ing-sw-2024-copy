package main.java.Exceptions;

/**
 * The public class Not The Host Exception is an exception and it's thrown when the player ,that is not the host,
 * want to do something that only the host has the power to do
 * */

public class NotTheHostException extends Exception{

    public NotTheHostException(String errorMessage){
        super(errorMessage);
    }
}
