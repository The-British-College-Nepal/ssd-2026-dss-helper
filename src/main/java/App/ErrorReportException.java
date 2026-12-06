package App;

/**
 * An exception which is thrown to indicate an error type message has being received.
 *
 * @author mdixon
 */
public class ErrorReportException extends Exception {
    public ErrorReportException(String message) {
        super(message);
    }
}
