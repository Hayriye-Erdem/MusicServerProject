import java.net.*;
import java.io.*;

public class Client {
    private static final String SERVER_ADDRESS = "localhost";
    private static final int PORT = 12345;

    public static void main(String[] args) {
        try (Socket socket = new Socket(SERVER_ADDRESS, PORT);
             PrintWriter out = new PrintWriter(socket.getOutputStream(), true);
             BufferedReader in = new BufferedReader(new InputStreamReader(socket.getInputStream()));
             BufferedReader stdIn = new BufferedReader(new InputStreamReader(System.in))) {

            readServerResponse(in, false);

            String userInput;
            System.out.print("> ");

            while ((userInput = stdIn.readLine()) != null) {
                out.println(userInput);

                if (userInput.trim().equalsIgnoreCase("QUIT")) {
                    break;
                }

                readServerResponse(in, true);

                System.out.print("> ");
            }

        } catch (UnknownHostException e) {
            System.err.println("Host unknown: " + SERVER_ADDRESS);
        } catch (ConnectException e) {
            System.err.println("Error: Server is not running. Please start Server.java first.");
        } catch (IOException e) {
            System.err.println("I/O Error: " + e.getMessage());
        }
    }

    private static void readServerResponse(BufferedReader in, boolean printPrefix) throws IOException {
        String line;
        while ((line = in.readLine()) != null && !line.trim().isEmpty()) {
            if (printPrefix) {
                System.out.print("SERVER: ");
            }
            System.out.println(line);
        }
    }
}