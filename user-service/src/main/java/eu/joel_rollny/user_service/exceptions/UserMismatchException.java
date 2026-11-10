package eu.joel_rollny.user_service.exceptions;

public class UserMismatchException extends RuntimeException {
    public UserMismatchException(String message) {
        super(message);
    }
}