package App;

import java.io.*;
import java.util.Scanner;

/**
 * An abstract class representing communicating client and server applications.
 *
 * @author mdixon
 */
public abstract class Application {

    /*
     * The default network socket port number used for communicating clients and servers.
     */
    public static final int DEFAULT_PORT = 2048;

    /**
     * The default prompt character.
     */
    private final static String PROMPT = "> ";

    /**
     * Outputs the given message followed by a newline. The default implementation sends the message to standard out.
     *
     * @param msg the message to be output
     */
    protected void outputln(String msg) {

        System.out.println(msg);
    }

    /**
     * Outputs the given message. The default implementation sends the message to standard out.
     *
     * @param msg the message to be output
     */
    protected void output(String msg) {

        System.out.print(msg);
    }

    /**
     * Outputs a {@link #PROMPT} with no subsequent new-line
     */
    protected void outputPrompt() {

        output(PROMPT);
    }

    /**
     * Displays an options menu, then prompts for a selection.
     *
     * @param options the String of menu options to be displayed.
     * @return the selected option
     */
    protected int showMenu(String[] options) {

        outputln("---------------");
        outputln("Select option - ");
        outputln("---------------");

        // display the options, prefixed by a number
        for (int i = 0; i < options.length; i++)
            outputln((i + 1) + ". " + options[i]);

        // create a scanner to allow reading of text from the keyboard
        Scanner scanner = new Scanner(System.in);

        // prompt the user to select the options, validate, then return
        while (true) {

            outputPrompt();

            String line = scanner.nextLine();

            try {
                int selection = Integer.parseInt(line);

                if (selection >= 1 && selection <= options.length)
                    return selection;   // valid selection made

                output("Not a valid option: ");

            } catch (NumberFormatException e) {

                output("Not a valid number: ");
            }

            outputln("Reselect option - ");
        }
    }

    /**
     * Applies the application logic using the provided data channel for communication.
     * <p>
     * This method should be implemented by each specific client/server application pair.
     * </p>
     * <p>
     * Once this returns, the connection between the client and server will be closed.
     * </p>
     * <p>
     * Server type applications would normally catch and deal with {@link ProtocolViolationException} exceptions to allow them to continue serving a client.
     * </p>
     * <p>
     * Client type applications would normally catch and report {@link ErrorReportException} exceptions to the end user.
     * </p>
     *
     * @param channel the {@link DataChannel} to be used to send and receive data.
     * @throws IOException                if an IO error occurs
     * @throws ProtocolViolationException if a protocol error occurs between a client and server application.
     * @throws ErrorReportException       if an incoming message indicated an explicit error condition to be reported
     */
    public abstract void applyLogic(DataChannel channel) throws IOException, ProtocolViolationException, ErrorReportException;
}
