package dss;

import App.ErrorReportException;
import App.ProtocolViolationException;
import App.ServerTest;
import dss.protocol.SimulationStep;
import dss.server.DataStructureServer;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.io.IOException;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Role 4 (QA / Test Engineer) dummy-client socket test suite extending {@link App.ServerTest}.
 *
 * @author Sudan Pudasaini (SSD Helper Template)
 */
@DisplayName("DSS Server Socket & Protocol Tests")
class DataStructureServerTest extends ServerTest {

    @BeforeAll
    static void startDssServer() throws IOException {
        startServer(new DataStructureServer());
    }

    @Test
    @DisplayName("PING returns OK|1 and valid DONE SimulationStep")
    void testPing() throws IOException, ProtocolViolationException, ErrorReportException {
        channel.sendString("PING");

        String header = channel.receiveString("response header");
        assertEquals("OK|1", header);

        String stepLine = channel.receiveString("step frame");
        SimulationStep step = SimulationStep.deserialize(stepLine);
        assertEquals("DONE", step.getActionType());
    }

    @Test
    @DisplayName("Sending unexpected numeric type triggers ProtocolViolationException")
    void testProtocolViolationOnWrongType() {
        assertThrows(ProtocolViolationException.class, () -> {
            channel.sendDouble(42.0);
            channel.receiveString("response header");
        });
    }

    // TODO (Role 4): Add comprehensive socket tests for:
    // - Stack (PUSH, POP, PEEK, Underflow ERR)
    // - Queue (ENQUEUE, DEQUEUE, Underflow ERR)
    // - SinglyLinkedList (INSERT_AT, DELETE, Step Trace order)
    // - BinarySearchTree (INSERT, SEARCH, INORDER, PREORDER)
}
