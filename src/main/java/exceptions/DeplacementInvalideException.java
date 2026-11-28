package exceptions;

public class DeplacementInvalideException extends Exception {

    private static final long serialVersionUID = 1L;

    public DeplacementInvalideException(String message) {
        super(message);
    }

    public DeplacementInvalideException(String message, Throwable cause) {
        super(message, cause);
    }
}
