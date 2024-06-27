package main.java.Exceptions;

/**
 * The public class Invalid type Connection Exception is an exception and it's thrown when the chosen
 * type of connection is not valid
 **/

public class InvalidTypeOfConnection extends Exception{

    public InvalidTypeOfConnection(String errrorMessage) { super(errrorMessage);}
}
