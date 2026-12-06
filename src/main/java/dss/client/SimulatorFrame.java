package dss.client;

import dss.protocol.SimulationStep;

import javax.swing.*;
import java.awt.*;
import java.util.Collections;
import java.util.List;

/**
 * Role 3 (Client-Side Programmer) Java Swing UI shell.
 * Provides structure selection, step-by-step playback controls (Next Step, Prev Step, Play/Pause),
 * and a {@link SimulatorCanvas} panel for custom {@link Graphics2D} rendering.
 *
 * @author Sudan Pudasaini (SSD Helper Template)
 */
public class SimulatorFrame extends JFrame {

    private List<SimulationStep> currentTrace = Collections.emptyList();
    private int currentStepIdx = 0;
    private Timer playTimer;

    private final JLabel statusLabel = new JLabel("Ready. Connect and run an operation.");
    private final SimulatorCanvas canvas = new SimulatorCanvas();

    /**
     * Builds the main Data Structure Simulator Swing window.
     */
    public SimulatorFrame() {
        super("SSD Data Structure Simulator (Java Swing + SSDFramework)");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(980, 640);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout(8, 8));

        // Top control bar (TODO Role 3: add structure tabs + Push/Pop/Enqueue/Insert/Search inputs)
        JPanel topControls = new JPanel(new FlowLayout(FlowLayout.LEFT));
        topControls.add(new JLabel("Structure:"));
        topControls.add(new JComboBox<>(new String[]{"Stack", "Queue", "Singly Linked List", "Binary Search Tree"}));
        add(topControls, BorderLayout.NORTH);

        // Center custom drawing canvas
        add(canvas, BorderLayout.CENTER);

        // Bottom playback bar (Next Step / Prev Step / Play-Pause)
        JPanel playbackBar = new JPanel(new FlowLayout(FlowLayout.CENTER, 10, 6));
        JButton btnPrev = new JButton("◀ Prev Step");
        JButton btnNext = new JButton("Next Step ▶");
        JButton btnPlay = new JButton("▶ Play");

        btnPrev.addActionListener(e -> stepBackward());
        btnNext.addActionListener(e -> stepForward());
        btnPlay.addActionListener(e -> togglePlay(btnPlay));

        playbackBar.add(btnPrev);
        playbackBar.add(btnPlay);
        playbackBar.add(btnNext);
        playbackBar.add(statusLabel);
        add(playbackBar, BorderLayout.SOUTH);
    }

    /**
     * Loads a new trace of {@link SimulationStep} frames and resets playback to step 0.
     *
     * @param trace list of simulation steps from {@link SimulatorClient}
     */
    public void loadTrace(List<SimulationStep> trace) {
        this.currentTrace = trace == null ? Collections.emptyList() : trace;
        this.currentStepIdx = 0;
        refreshView();
    }

    private void stepForward() {
        if (currentStepIdx < currentTrace.size() - 1) {
            currentStepIdx++;
            refreshView();
        } else if (playTimer != null && playTimer.isRunning()) {
            playTimer.stop();
        }
    }

    private void stepBackward() {
        if (currentStepIdx > 0) {
            currentStepIdx--;
            refreshView();
        }
    }

    private void togglePlay(JButton btnPlay) {
        if (playTimer != null && playTimer.isRunning()) {
            playTimer.stop();
            btnPlay.setText("▶ Play");
            return;
        }
        playTimer = new Timer(700, e -> stepForward());
        playTimer.start();
        btnPlay.setText("⏸ Pause");
    }

    private void refreshView() {
        if (currentTrace.isEmpty()) {
            statusLabel.setText("No steps loaded.");
            canvas.setCurrentStep(null);
        } else {
            SimulationStep step = currentTrace.get(currentStepIdx);
            statusLabel.setText("Step " + (currentStepIdx + 1) + "/" + currentTrace.size()
                    + " [" + step.getActionType() + "]: " + step.getDescription());
            canvas.setCurrentStep(step);
        }
    }

    /**
     * Custom {@link JPanel} responsible for rendering linear structures and BST nodes/arrows.
     */
    public static class SimulatorCanvas extends JPanel {
        private SimulationStep currentStep;

        /**
         * Updates the active step and repaints the canvas.
         *
         * @param step active {@link SimulationStep}
         */
        public void setCurrentStep(SimulationStep step) {
            this.currentStep = step;
            repaint();
        }

        @Override
        protected void paintComponent(Graphics g) {
            super.paintComponent(g);
            Graphics2D g2 = (Graphics2D) g;
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

            if (currentStep == null) {
                g2.drawString("Execute an operation to begin step-by-step visualization.", 30, 40);
                return;
            }

            // TODO (Role 3):
            // 1. Render Stack / Queue boxes with TOP, FRONT, REAR pointers
            // 2. Render Singly Linked List split [data | next] rectangles with arrows & null
            // 3. Render BST nodes using recursive (x, y) depth layout & highlighted traversal paths
            g2.drawString("Rendering state: " + currentStep.getStateSnapshot(), 30, 40);
        }
    }
}
