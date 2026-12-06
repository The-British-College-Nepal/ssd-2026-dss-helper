package App;

import java.io.*;
import java.net.Socket;
import java.util.Scanner;

/**
 * A Client application which connects to a server (via a socket) running on a specified host and port number.
 * <p>
 * This class can be extended to create custom client applications.
 *
 * @author mdixon
 */
public class Client extends Application {

    /**
     * Applies logic that sends input text to the server, then displays any response received from the server, until an empty string is input.
     * <p>
     * This is used as the default client application.
     * </p>
     */
    @Override
    public void applyLogic(DataChannel channel) throws IOException, ProtocolViolationException, ErrorReportException {

        // create a scanner to allow reading of text from the keyboard
        Scanner scanner = new Scanner(System.in);

        outputln("Type commands here, return to exit");
        outputPrompt();

        String input;

        // read input and send to the server unless an empty string is entered
        while ((input = scanner.nextLine()) != null && !input.isEmpty()) {

            // send the input text to the server
            channel.sendString(input);

            // output the response received from the server
            outputln(channel.receiveString());

            outputPrompt();
        }
    }

    /**
     * Starts a client which communicates with a server.
     * <p>
     * The client-side application logic is handled by the {@link Application#applyLogic(DataChannel)} method implemented by the concrete client class being instantiated. Once that method
     * returns the client closes connections to the server and this method returns.
     *
     * @param host the host name of the server, or null for the loopback address (i.e. the localhost).
     * @param port the port number of the server
     * @throws IOException is an IO error occurs
     */
    public void start(String host, int port) throws IOException {

        DataChannel channel = null;

        // Create a socket to allow communication with the server
        try (Socket socket = new Socket(host, port)) {

            outputln("Client: connected to server - " + ((host == null) ? "local host" : host) + ":" + port);

            // create a data channel to allow communication with the server.
            channel = new DataChannel(this.getClass().getName(), socket.getInputStream(), socket.getOutputStream());

            // hand-over processing to the client specific application
            applyLogic(channel);

            // client application has returned, so has now completed.

        } catch (ProtocolViolationException | ErrorReportException e) {

            // this exception indicates an unexpected message type or error condition was received
            outputln("Client: " + e.getMessage());

        } catch (EOFException e) {

            outputln("Client: connection closed by server");

        } finally {
            if (channel != null)
                channel.closeStreams();
        }
    }
}
