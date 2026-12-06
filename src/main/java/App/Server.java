package App;

import java.io.*;
import java.net.ServerSocket;
import java.net.Socket;
import java.net.SocketException;

/**
 * A Server application that accepts (then services) socket based connections from one or more remote clients via a specified port number.
 * <p>
 * This class can be extended to create custom server applications.
 *
 * @author mdixon
 */
public abstract class Server extends Application {

    /**
     * Flag used to indicate the server is running and accepting requests.
     */
    private volatile boolean running = false;

    /**
     * The socket on which the server accepts new connections.
     */
    private ServerSocket serverSocket;

    /**
     * Applies logic that echoes received text messages directly back to the client.
     * <p>
     * This is used as the default server application.
     * </p>
     */
    @Override
    public void applyLogic(DataChannel channel) throws IOException, ProtocolViolationException, ErrorReportException {

        // echo received messages back to the client
        // note: receiveString() throws an EOFException if the client closes the connection, breaking the loop

        while (true)
            channel.sendString(channel.receiveString());
    }

    /**
     * Starts the server accepting connection requests.
     * <p>
     * This waits for a connection request from clients. Communication to multiple clients is possible in parallel.
     * <p>
     * Once a request is received, a new thread is created to allow communication with that client, and a call is made to the provided {@link Application#applyLogic(DataChannel)} method.
     * <p>
     * Requests from clients are serviced until the {@link #stop()} method is called, which causes the server to close down.
     *
     * @param port the port on which to accept incoming client connections
     */
    private void acceptRequests(int port) {

        try {
            serverSocket = new ServerSocket(port);

            outputln("Server: started on port " + port);

            running = true; // indicate the server has started to accept requests

            while (true) {

                // wait for connection from the client, which returns a new socket ready for communication
                Socket socket = serverSocket.accept();

                // create a new thread to communicate with the client
                new Thread(() -> {

                    try (socket) {

                        // create a data channel to allow communication with the client.
                        DataChannel channel = new DataChannel(this.getClass().getName(), socket.getInputStream(), socket.getOutputStream());

                        try {
                            // hand-over processing to the server application
                            applyLogic(channel);

                        } catch (ProtocolViolationException | ErrorReportException e) {

                            // this exception indicates an unexpected message type or error condition was received
                            outputln("Server: " + e.getMessage());
                        }

                        // server application has returned, so has now completed.
                        channel.closeStreams();

                    } catch (EOFException e) {

                        outputln("Server: connection closed by client");

                    } catch (IOException e) {

                        throw new RuntimeException(e);
                    }

                }).start();
            }

        } catch (SocketException e) {
            // got signal while waiting for connection request (server socket probably closed)
            outputln("Server: stopped");

        } catch (IOException e) {

            throw new RuntimeException(e);
        }
    }

    /**
     * Starts a server accepting connections from, and servicing, multiple clients.
     * <p>
     * Upon accepting a connection, the server-side application logic is handled by the {@link Application#applyLogic(DataChannel)} method implemented by the concrete server class being instantiated.
     * <p>
     * If the server is started in asynchronous mode, then this returns immediately and serves requests until {@link #stop()} is called.
     *
     * @param port  the port on which to accept incoming client connections.
     * @param async true to start the server in asynchronous mode (non-blocking)
     * @return the Server instance
     */
    public Server start(int port, boolean async) {

        if (async) {
            // create a new thread to start the server accepting connection requests
            // this allows this method to return immediately while the new thread continues to accept connections
            new Thread(() -> acceptRequests(port)).start();

            // wait until server thread is actually running before returning
            while (!running) Thread.onSpinWait();

        } else {
            // start accepting requests on the current thread, this will block until finished.
            acceptRequests(port);
        }

        return this;
    }

    /**
     * Stops the server accepting connections from clients
     *
     * @throws IOException if an IO error occurs
     */
    public void stop() throws IOException {

        if (serverSocket != null && !serverSocket.isClosed()) {

            // close the server socket, this will cause accept() to throw a SocketException
            serverSocket.close();
            serverSocket = null;
        }

        running = false;
    }

}
