package dss.server;

import App.DataChannel;
import App.ErrorReportException;
import App.ProtocolViolationException;
import App.Server;
import dss.protocol.SimulationStep;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

/**
 * Role 2 (Server-Side Programmer) starting point.
 * Extends {@link App.Server} to execute Stack, Queue, Singly Linked List, and BST operations
 * and stream {@link SimulationStep} traces back to clients over {@link App.DataChannel}.
 *
 * @author Sudan Pudasaini (SSD Helper Template)
 */
public class DataStructureServer extends Server {

    /**
     * Constructs the DataStructureServer.
     */
    public DataStructureServer() {
        // TODO (Role 2): Initialize StackModel, QueueModel, SinglyLinkedListModel, BinarySearchTreeModel
    }

    @Override
    public void applyLogic(DataChannel channel) throws IOException, ErrorReportException {
        while (true) {
            try {
                String command = channel.receiveString("command from client");
                try {
                    List<SimulationStep> trace = handleCommand(command);

                    // Protocol: first send "OK|<stepCount>", then each serialized SimulationStep
                    channel.sendString("OK|" + trace.size());
                    for (SimulationStep step : trace) {
                        channel.sendString(step.serialize());
                    }
                } catch (IllegalArgumentException e) {
                    channel.sendString("ERR|" + e.getMessage());
                }
            } catch (ProtocolViolationException e) {
                outputln("Protocol violation: " + e.getMessage());
                // Keep server thread alive for valid subsequent requests
            }
        }
    }

    /**
     * Dispatches a wire command and returns the recorded step-by-step execution trace.
     *
     * @param command e.g., "PING", "STACK:PUSH:10", "QUEUE:ENQUEUE:20", "LL:INSERT_AT:0:5", "BST:INSERT:40"
     * @return list of {@link SimulationStep} frames
     */
    protected List<SimulationStep> handleCommand(String command) {
        if (command == null || command.trim().isEmpty()) {
            throw new IllegalArgumentException("Empty command");
        }

        List<SimulationStep> steps = new ArrayList<>();
        String trimmed = command.trim();

        if ("PING".equalsIgnoreCase(trimmed)) {
            steps.add(new SimulationStep(0, "DONE", "Server is online and ready.", "", ""));
            return steps;
        }

        // TODO (Role 2): Route STACK:*, QUEUE:*, LL:*, BST:* commands to your data-structure models
        throw new IllegalArgumentException("Unsupported command: " + trimmed);
    }
}
