package main.java.Exceptions;

/**
 * The public class Invalid Command Exception is an exception and it's thrown when the chosen command is not correct
 * */

public class InvalidCommandException extends Exception{

    public InvalidCommandException(String errorMessage){super(errorMessage);}
}
