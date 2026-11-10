package eu.joel_rollny.review_service.exceptions;

public class UserMismatchException extends RuntimeException {
    public UserMismatchException(String message) {
        super(message);
    }
}