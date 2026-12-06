package dss.client;

import App.Client;
import App.DataChannel;
import App.ErrorReportException;
import App.ProtocolViolationException;
import dss.protocol.SimulationStep;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

/**
 * Role 3 (Client-Side Programmer) socket adapter extending {@link App.Client}.
 * Sends data-structure commands over {@link App.DataChannel} and parses {@link SimulationStep} traces
 * for the Java Swing visualizer.
 *
 * @author Sudan Pudasaini (SSD Helper Template)
 */
public class SimulatorClient extends Client {

    private DataChannel activeChannel;

    /**
     * Constructs a SimulatorClient.
     */
    public SimulatorClient() {
        super();
    }

    @Override
    public void applyLogic(DataChannel channel) throws IOException, ErrorReportException {
        this.activeChannel = channel;
        // Swing UI drives requests interactively via sendCommand(...)
        outputln("Connected to DataStructureServer.");
    }

    /**
     * Sends a command to the server and collects all {@link SimulationStep} frames.
     *
     * @param command protocol command string (e.g. "STACK:PUSH:10")
     * @return list of simulation steps returned by the server
     * @throws IOException                on socket I/O failure
     * @throws ProtocolViolationException on unexpected response format
     * @throws ErrorReportException       on server-reported domain error
     */
    public List<SimulationStep> sendCommand(String command)
            throws IOException, ProtocolViolationException, ErrorReportException {
        if (activeChannel == null) {
            throw new IllegalStateException("Client is not connected to server.");
        }

        activeChannel.sendString(command);
        String header = activeChannel.receiveString("response header");

        if (header.startsWith("ERR|")) {
            throw new ErrorReportException(header.substring(4));
        }
        if (!header.startsWith("OK|")) {
            throw new ProtocolViolationException("Expected OK|<count>, got: " + header);
        }

        int count = Integer.parseInt(header.substring(3));
        List<SimulationStep> steps = new ArrayList<>(count);
        for (int i = 0; i < count; i++) {
            String rawStep = activeChannel.receiveString("step frame " + i);
            steps.add(SimulationStep.deserialize(rawStep));
        }
        return steps;
    }
}
