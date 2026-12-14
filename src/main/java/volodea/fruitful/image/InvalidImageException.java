package volodea.fruitful.image;

public class InvalidImageException extends RuntimeException {
    public InvalidImageException(String message) {
        super(message);
    }
    public InvalidImageException(String message, Throwable e) {
        super(message, e);
    }
}
