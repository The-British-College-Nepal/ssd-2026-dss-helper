package App;

import org.junit.jupiter.api.AfterAll;

import java.io.IOException;
import java.net.Socket;

/**
 * JUnit test class for a {@link Server}.
 * <p>
 * This provides support for setting up and closing down communications ready for a test, and should be extended by classes which perform the actual tests for a specific application.
 *
 * @author mdixon
 */
public abstract class ServerTest {

    /**
     * The data channel used to send and receive data, via the socket's streams.
     */
    protected static DataChannel channel;

    /**
     * The server being tested.
     */
    private static Server server;

    /**
     * The socket used to communicate with the server.
     */
    private static Socket socket;

    /**
     * Starts the server and sets up the communication channel ready for testing.
     *
     * @param server the server to be started and tested.
     * @throws IOException if an I/O error occurs when creating or using the socket.
     */
    protected static void startServer(Server server) throws IOException {

        ServerTest.server = server;

        // start the server in async mode
        server.start(Server.DEFAULT_PORT, true);

        // create a socket to communicate with the server (i.e. act as a client)
        socket = new Socket((String) null, Server.DEFAULT_PORT);

        // open a data channel using the socket's streams
        channel = new DataChannel(ServerTest.class.getName(), socket);
    }

    @AfterAll
    public static void afterAll() throws IOException {

        // tidy up any open connections and sockets, then stop the server.

        if (channel != null)
            channel.closeStreams();

        if (socket != null && !socket.isClosed())
            socket.close();

        if (server != null)
            server.stop();
    }

}