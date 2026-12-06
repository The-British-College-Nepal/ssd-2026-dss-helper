package dss;

import App.Application;
import App.Server;
import dss.client.SimulatorFrame;
import dss.server.DataStructureServer;

import javax.swing.*;
import java.io.IOException;

/**
 * Application entry point launching the {@link DataStructureServer} and {@link SimulatorFrame}.
 *
 * @author Sudan Pudasaini (SSD Helper Template)
 */
public class Driver {

    /**
     * Launches the server in async mode and opens the Swing UI on the Event Dispatch Thread.
     *
     * @param args command-line arguments
     * @throws IOException if the server socket cannot bind to {@link Application#DEFAULT_PORT}
     */
    public static void main(String[] args) throws IOException {
        // Start server asynchronously on default SSD port (8080)
        @SuppressWarnings("unused")
        Server server = new DataStructureServer().start(Application.DEFAULT_PORT, true);

        // Launch Swing UI on Event Dispatch Thread
        SwingUtilities.invokeLater(() -> {
            SimulatorFrame frame = new SimulatorFrame();
            frame.setVisible(true);
        });
    }
}
