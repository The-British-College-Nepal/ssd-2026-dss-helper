package App;

import java.io.*;
import java.net.Socket;

/**
 * Defines a communication channel allowing reading and writing of data via input and output streams.
 *
 * @author mdixon
 */
public class DataChannel {

    /**
     * The buffer size used for data transfers
     */
    private final static int DATA_BUFFER_SIZE = 8192;

    /**
     * The type of messages exchanged through the channel.
     */
    private enum MESSAGE_KIND {
        ERROR_STRING,
        STRING,
        INTEGER,
        DOUBLE,
        ENUM,
        DATA,
    }

    /**
     * The name of the application using the channel
     */
    private final String appName;

    /**
     * The data input stream used to receive data through the channel.
     */
    private DataInputStream dataIn;

    /**
     * The data output stream used to send data through the channel.
     */
    private DataOutputStream dataOut;

    /**
     * Flag indicating whether logging is enabled.
     */
    private boolean logging = false;

    /**
     * Logs the given sending message (if logging is enabled)
     *
     * @param msg the message
     */
    private void logSend(String msg) {

        if (logging) {
            System.out.println(msg + " <------------ " + appName);
        }
    }

    /**
     * Logs the given receiving message (if logging is enabled)
     *
     * @param msg     the message
     * @param purpose a description of the purpose of the message, can bel null
     */
    private void logReceive(String msg, String purpose) {

        if (logging) {
            if (purpose != null)
                System.out.println(msg + " ------------> " + appName + "   (" + purpose + ")");
            else
                System.out.println(msg + " ------------> " + appName);
        }
    }

    /**
     * Receives then checks the type of incoming message, against the expected type.
     * <p>
     * This throws a {@link ProtocolViolationException} if the type of the incoming message does not match that expected. Any data associated with the unexpected message is also consumed
     * to allow for recovery.
     * <p>
     * if the incoming message indicates an explicit error, then the provided message is wrapped and thrown as a {@link ErrorReportException}.
     *
     * @param expected the type of message expected.
     * @param msg      the message to be used to describe the purpose of the expected type (used to report protocol violations)
     * @throws IOException                if an IO error occurs during reading of the type
     * @throws ProtocolViolationException if the type of the incoming message does not match that expected
     * @throws ErrorReportException       if the type of the incoming message indicates an explicit error condition to be reported
     */
    private void validateMessageType(MESSAGE_KIND expected, String msg) throws IOException, ProtocolViolationException, ErrorReportException {

        int type = dataIn.readInt();

        if (type == expected.ordinal()) {
            // the message type matches that expected.
            // so send an empty string in response, indicating to the sender that the message was of the expected type
            dataOut.writeUTF("");
            return;
        }

        String typeName;

        // the message type does not match that expected.

        if (type >= 0 && type < MESSAGE_KIND.values().length) {

            // message type is known value
            MESSAGE_KIND msgType = MESSAGE_KIND.values()[type];

            // consume the data normally provided for the actual message type provided.
            switch (msgType) {
                case MESSAGE_KIND.ERROR_STRING:
                    // if the message was an explicit error, report using the provided message
                    throw new ErrorReportException(dataIn.readUTF());

                case MESSAGE_KIND.STRING:
                    dataIn.readUTF();
                    break;

                case MESSAGE_KIND.INTEGER, MESSAGE_KIND.ENUM:
                    dataIn.readInt();
                    break;

                case MESSAGE_KIND.DOUBLE:
                    dataIn.readDouble();
                    break;

                case MESSAGE_KIND.DATA:
                    dataIn.skipNBytes(dataIn.readInt());
                    break;
            }

            typeName = msgType.name();

        } else {
            // message type itself is not known
            typeName = "<unknown>";
        }

        String response = "Unexpected message type '" + typeName + "', expected '" + expected.name() + "'";

        if (msg != null)
            response += " for \"" + msg + "\"";

        // send an error string in response, indicating to the sender that the message was not of the expected type
        dataOut.writeUTF(response);

        // then report to the caller also
        throw new ProtocolViolationException("in '" + appName + "' : " + response);
    }

    /**
     * Confirms that a sent message was of the type expected by the recipient.
     * <p>
     * This allows a protocol violation to be reported, if the sent and expected message types differ.
     *
     * @throws IOException                if an IO error occurs during reading of the response
     * @throws ProtocolViolationException if a sent message was not of the type expected by the recipient
     */
    private void confirmResponse() throws IOException, ProtocolViolationException {
        // wait for response (sent from recipient when any message is received).
        String response = dataIn.readUTF();

        // a non-empty response indicates an unexpected type was received, so use the message to report a protocol violation
        if (!response.isEmpty())
            throw new ProtocolViolationException("in '" + appName + "' : " + response);
    }

    /**
     * Closes the channel's open streams
     *
     * @throws IOException if an IO error occurs
     */
    public void closeStreams() throws IOException {

        if (dataIn != null) {
            dataIn.close();
            dataIn = null;
        }

        if (dataOut != null) {
            dataOut.close();
            dataOut = null;
        }
    }

    /**
     * Sets flag indicating whether logging is enabled.
     *
     * @param logging true to enable logging, false to disable logging
     */
    public void enableLogging(boolean logging) {

        this.logging = logging;
    }

    /**
     * Sends an error type message to the channel's output stream.
     *
     * @param msg the error message to be sent.
     * @throws IOException if an IO error occurs during writing of the value
     */
    public void sendErrorMessage(String msg) throws IOException {

        dataOut.writeInt(MESSAGE_KIND.ERROR_STRING.ordinal());
        dataOut.writeUTF(msg);

        logSend("Error : \"" + msg + "\"");
    }

    /**
     * Sends a string type message to the channel's output stream.
     *
     * @param str the message to be sent
     * @throws IOException                if an IO error occurs during writing of the value
     * @throws ProtocolViolationException if the sent message was not of the type expected by the recipient
     */
    public void sendString(String str) throws IOException, ProtocolViolationException {

        dataOut.writeInt(MESSAGE_KIND.STRING.ordinal());
        dataOut.writeUTF(str);

        logSend("\"" + str + "\"");

        confirmResponse();
    }

    /**
     * Sends an integer type message to the channel's output stream.
     *
     * @param i the value to be sent
     * @throws IOException                if an IO error occurs during writing of the value
     * @throws ProtocolViolationException if the sent message was not of the type expected by the recipient
     */
    public void sendInt(int i) throws IOException, ProtocolViolationException {

        dataOut.writeInt(MESSAGE_KIND.INTEGER.ordinal());
        dataOut.writeInt(i);

        logSend(Integer.toString(i));

        confirmResponse();
    }

    /**
     * Sends a double type message to the channel's output stream.
     *
     * @param d the value to be sent
     * @throws IOException                if an IO error occurs during writing of the value
     * @throws ProtocolViolationException if the sent message was not of the type expected by the recipient
     */
    public void sendDouble(double d) throws IOException, ProtocolViolationException {

        dataOut.writeInt(MESSAGE_KIND.DOUBLE.ordinal());
        dataOut.writeDouble(d);

        logSend(Double.toString(d));

        confirmResponse();
    }

    /**
     * Sends an enumeration type message to the channel's output stream.
     *
     * @param value the enumeration value to be sent
     * @throws IOException                if an IO error occurs during writing of the value
     * @throws ProtocolViolationException if the sent message was not of the type expected by the recipient
     */
    public  void sendEnum(Enum<?> value) throws IOException, ProtocolViolationException {

        dataOut.writeInt(MESSAGE_KIND.ENUM.ordinal());
        dataOut.writeInt(value.ordinal());

        logSend(value.toString());

        confirmResponse();
    }

    /**
     * Sends raw data to the channel's output stream, from the provided input stream.
     *
     * @param in    the input stream from which to send data
     * @param bytes the number of bytes to write
     * @return the number of bytes actually sent
     * @throws IOException                if an IO error occurs during writing of the value or accessing of the input stream
     * @throws ProtocolViolationException if the sent message was not of the type expected by the recipient
     */
    public int sendData(InputStream in, int bytes) throws IOException, ProtocolViolationException {

        dataOut.writeInt(MESSAGE_KIND.DATA.ordinal());

        // write the number of bytes to the output stream.
        dataOut.writeInt(bytes);

        byte[] buffer = new byte[DATA_BUFFER_SIZE];
        int count;

        bytes = 0;

        // read from the provided input stream, and write to the output stream
        while ((count = in.read(buffer)) > 0) {
            dataOut.write(buffer, 0, count);
            bytes += count;
        }

        logSend("Data : " + bytes + " bytes written");

        confirmResponse();

        return bytes;
    }

    /**
     * Receives a string type value from the channel's input stream.
     *
     * @param purpose a description of the purpose of the value, used to help report protocol violation exceptions
     * @return the received string value
     * @throws IOException                if an IO error occurs during reading of the value
     * @throws ProtocolViolationException if the type of the incoming message does not match that expected
     * @throws ErrorReportException       if the type of the incoming message indicates an explicit error condition to be reported
     */
    public String receiveString(String purpose) throws IOException, ProtocolViolationException, ErrorReportException {

        validateMessageType(MESSAGE_KIND.STRING, purpose);
        String str = dataIn.readUTF();

        logReceive("\"" + str + "\"", purpose);

        return str;
    }

    /**
     * Receives a string type value from the channel's input stream.
     *
     * @return the received string value
     * @throws IOException                if an IO error occurs during reading of the value
     * @throws ProtocolViolationException if the type of the incoming message does not match that expected
     * @throws ErrorReportException       if the type of the incoming message indicates an explicit error condition to be reported
     */
    public String receiveString() throws IOException, ProtocolViolationException, ErrorReportException {

        return receiveString(null);
    }

    /**
     * Receives an int type value from the channel's input stream.
     *
     * @param purpose a description of the purpose of the value, used to help report protocol violation exceptions
     * @return the received int value
     * @throws IOException                if an IO error occurs during reading of the value
     * @throws ProtocolViolationException if the type of the incoming message does not match that expected
     * @throws ErrorReportException       if the type of the incoming message indicates an explicit error condition to be reported
     */
    public int receiveInt(String purpose) throws IOException, ProtocolViolationException, ErrorReportException {

        validateMessageType(MESSAGE_KIND.INTEGER, purpose);
        int i = dataIn.readInt();
        logReceive(Integer.toString(i), purpose);
        return i;
    }

    /**
     * Receives an int type value from the channel's input stream.
     *
     * @return the received int value
     * @throws IOException                if an IO error occurs during reading of the value
     * @throws ProtocolViolationException if the type of the incoming message does not match that expected
     * @throws ErrorReportException       if the type of the incoming message indicates an explicit error condition to be reported
     */
    public int receiveInt() throws IOException, ProtocolViolationException, ErrorReportException {

        return receiveInt(null);
    }

    /**
     * Receives a double type value from the channel's input stream.
     *
     * @param purpose a description of the purpose of the value, used to help report protocol violation exceptions
     * @return the received double value
     * @throws IOException                if an IO error occurs during reading of the value
     * @throws ProtocolViolationException if the type of the incoming message does not match that expected
     * @throws ErrorReportException       if the type of the incoming message indicates an explicit error condition to be reported
     */
    public double receiveDouble(String purpose) throws IOException, ProtocolViolationException, ErrorReportException {

        validateMessageType(MESSAGE_KIND.DOUBLE, purpose);
        double d = dataIn.readDouble();
        logReceive(Double.toString(d), purpose);
        return d;
    }

    /**
     * Receives a double type value from the channel's input stream.
     *
     * @return the received double value
     * @throws IOException                if an IO error occurs during reading of the value
     * @throws ProtocolViolationException if the type of the incoming message does not match that expected
     * @throws ErrorReportException       if the type of the incoming message indicates an explicit error condition to be reported
     */
    public double receiveDouble() throws IOException, ProtocolViolationException, ErrorReportException {

        return receiveDouble(null);
    }

    /**
     * Receives an enumeration type value from the channel's input stream.
     *
     * @param enumType the enum's class for which the value is required.
     * @param purpose  a description of the purpose of the value, used to help report protocol violation exceptions
     * @return the received enumeration value
     * @throws IOException                if an IO error occurs during reading of the value
     * @throws ProtocolViolationException if the type of the incoming message does not match that expected
     * @throws ErrorReportException       if the type of the incoming message indicates an explicit error condition to be reported
     */
    public <T extends Enum<T>> T receiveEnum(Class<T> enumType, String purpose) throws IOException, ProtocolViolationException, ErrorReportException {

        validateMessageType(MESSAGE_KIND.ENUM, purpose);
        int index = dataIn.readInt();
        T[] values = enumType.getEnumConstants();

        if (values == null || index < 0 || index >= values.length)
            throw new ProtocolViolationException("Invalid enumeration value");

        T e = values[index];

        logReceive("Enum : " + e.toString(), purpose);

        return e;
    }

    /**
     * Receives an enumeration type value from the channel's input stream.
     *
     * @param enumType the enum's class for which the value is required.
     * @return the received enumeration value
     * @throws IOException                if an IO error occurs during reading of the value
     * @throws ProtocolViolationException if the type of the incoming message does not match that expected
     * @throws ErrorReportException       if the type of the incoming message indicates an explicit error condition to be reported
     */
    public <T extends Enum<T>> T receiveEnum(Class<T> enumType) throws IOException, ProtocolViolationException, ErrorReportException {

        return receiveEnum(enumType, null);
    }

    /**
     * Receives raw data from the channel's input stream, and sends to the provided output stream.
     *
     * @param out     the output stream to which received data should be sent
     * @param purpose a description of the purpose of the value, used to help report protocol violation exceptions
     * @return the number of bytes actually received
     * @throws IOException                if an IO error occurs during reading of the value or writing to the output stream
     * @throws ProtocolViolationException if the type of the incoming message does not match that expected
     * @throws ErrorReportException       if the type of the incoming message indicates an explicit error condition to be reported
     */
    public int receiveData(OutputStream out, String purpose) throws IOException, ProtocolViolationException, ErrorReportException {

        validateMessageType(MESSAGE_KIND.DATA, purpose);

        // read the length of the incoming data
        int length = dataIn.readInt();
        int bytes = 0;

        byte[] buffer = new byte[DATA_BUFFER_SIZE];

        // read from the input stream, and write to the provided output stream
        int count;

        while ((count = dataIn.read(buffer, 0, Math.min(DATA_BUFFER_SIZE, length))) > 0) {
            out.write(buffer, 0, count);
            length -= count;
            bytes += count;
        }

        logReceive("Data : " + bytes + " bytes read", purpose);

        return bytes;
    }

    /**
     * Receives raw data from the channel's input stream, and sends to the provided output stream.
     *
     * @param out the output stream to which received data should be sent
     * @return the number of bytes actually received
     * @throws IOException                if an IO error occurs during reading of the value or writing to the output stream
     * @throws ProtocolViolationException if the type of the incoming message does not match that expected
     * @throws ErrorReportException       if the type of the incoming message indicates an explicit error condition to be reported
     */
    public int receiveData(OutputStream out) throws IOException, ProtocolViolationException, ErrorReportException {

        return receiveData(out, null);
    }

    /**
     * Creates new data channel based upon the given input and output streams
     *
     * @param appName the name of the application using the channel
     * @param in      the input stream
     * @param out     the output stream
     */
    public DataChannel(String appName, InputStream in, OutputStream out) {

        this.appName = appName;

        // Create 'Data' streams, which allow transfer of binary data
        dataIn = new DataInputStream(in);
        dataOut = new DataOutputStream(out);
    }

    /**
     * Creates new data channel based upon the given socket's input and output streams.
     *
     * @param appName the name of the application using the channel
     * @param socket  the socket
     * @throws IOException if an IO error occurs when accessing the socket's streams
     */
    public DataChannel(String appName, Socket socket) throws IOException {

        this(appName, socket.getInputStream(), socket.getOutputStream());
    }
}
