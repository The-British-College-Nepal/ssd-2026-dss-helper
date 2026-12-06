package App;

/**
 * An exception which is thrown to indicate a protocol error between a client and server application has occurred.
 *
 * @author mdixon
 */
public class ProtocolViolationException extends Exception {
    public ProtocolViolationException(String message) {
        super("Protocol violation - " + message);
    }
}
