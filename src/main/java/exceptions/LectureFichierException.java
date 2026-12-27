package exceptions;

public class LectureFichierException extends Exception {

    private static final long serialVersionUID = 1L;

    public LectureFichierException(String message) {
        super(message);
    }

    public LectureFichierException(String message, Throwable cause) {
        super(message, cause);
    }
}