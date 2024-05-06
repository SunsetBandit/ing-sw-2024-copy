package main.java.Exceptions;

public class InvalidColorException extends Exception{
    public InvalidColorException(String errorMessage){
        super(errorMessage);
    }
}
