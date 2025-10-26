package musimsa.ratingservice.exception;

public class CustomIOException extends RuntimeException{
    public CustomIOException(String message) {
        super(message);
    }

    public CustomIOException(String message,Throwable e) {
        super(message,e);
    }
}
