package dss.protocol;

/**
 * Represents a single micro-step frame emitted by the server during a data-structure operation.
 * Allows the Java Swing client to replay operations step-by-step (Next Step / Play / Pause).
 *
 * <p>Wire format (pipe-delimited):</p>
 * <pre>
 * STEP|stepIndex|actionType|description|stateSnapshot|highlightIndices
 * </pre>
 *
 * @author Sudan Pudasaini (SSD Helper Template)
 */
public class SimulationStep {

    private final int stepIndex;
    private final String actionType;
    private final String description;
    private final String stateSnapshot;
    private final String highlightIndices;

    /**
     * Constructs a SimulationStep frame.
     *
     * @param stepIndex        0-based sequence number of this step
     * @param actionType       e.g., COMPARE, PUSH, POP, REWIRE_NEXT, GO_LEFT, VISIT, DONE
     * @param description      human-readable narration for the Step Log panel
     * @param stateSnapshot    comma-separated node values (or serialized structure)
     * @param highlightIndices comma-separated indices/node IDs to highlight on the canvas
     */
    public SimulationStep(int stepIndex, String actionType, String description,
                          String stateSnapshot, String highlightIndices) {
        this.stepIndex = stepIndex;
        this.actionType = actionType;
        this.description = description;
        this.stateSnapshot = stateSnapshot;
        this.highlightIndices = highlightIndices;
    }

    /** @return 0-based step index */
    public int getStepIndex() { return stepIndex; }

    /** @return action type identifier */
    public String getActionType() { return actionType; }

    /** @return narration message for this step */
    public String getDescription() { return description; }

    /** @return serialized snapshot of the data structure */
    public String getStateSnapshot() { return stateSnapshot; }

    /** @return highlighted indices or node IDs */
    public String getHighlightIndices() { return highlightIndices; }

    /**
     * Serializes this step into a single line suitable for {@link App.DataChannel#sendString(String)}.
     *
     * @return pipe-delimited step frame
     */
    public String serialize() {
        return "STEP|" + stepIndex + "|" + actionType + "|" + description
                + "|" + stateSnapshot + "|" + highlightIndices;
    }

    /**
     * Parses a serialized step frame received from the server.
     *
     * @param line raw line from {@link App.DataChannel#receiveString(String)}
     * @return parsed {@link SimulationStep}
     * @throws IllegalArgumentException if the frame does not match expected format
     */
    public static SimulationStep deserialize(String line) {
        if (line == null || !line.startsWith("STEP|")) {
            throw new IllegalArgumentException("Invalid step frame: " + line);
        }
        String[] parts = line.split("\\|", 6);
        if (parts.length < 6) {
            throw new IllegalArgumentException("Incomplete step frame: " + line);
        }
        return new SimulationStep(
                Integer.parseInt(parts[1]),
                parts[2],
                parts[3],
                parts[4],
                parts[5]
        );
    }
}
