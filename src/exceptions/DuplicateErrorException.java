package exceptions;

public class DuplicateErrorException extends RuntimeException {
    public DuplicateErrorException(String message) {
        super(message);
    }
}
