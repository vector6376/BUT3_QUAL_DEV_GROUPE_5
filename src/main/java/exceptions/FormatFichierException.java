package exceptions;

public class FormatFichierException extends Exception {

    private static final long serialVersionUID = 1L;

    public FormatFichierException(String message) {
        super(message);
    }

    public FormatFichierException(String message, Throwable cause) {
        super(message, cause);
    }
}
