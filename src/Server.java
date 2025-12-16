import java.net.*;
import java.io.*;
import java.util.HashMap;
import java.util.Map;

public class Server {
    private static final int PORT = 12345;
    private Map<String, Playlist> playlists = new HashMap<>();
    private static final String STATE_FILE = "playlists.ser";

    private Playlist activePlaylist;

    public static void main(String[] args) {
        new Server().start();
    }

    public void start() {
        playlists = loadPlaylistsFromFile(STATE_FILE);

        if (playlists.isEmpty()) {
            activePlaylist = new Playlist("Default");
            playlists.put("Default", activePlaylist);
        } else {
            activePlaylist = playlists.values().iterator().next();
        }

        try (ServerSocket serverSocket = new ServerSocket(PORT)) {
            System.out.println("[SERVER] Server started and listening on port " + PORT);

            while (true) {
                Socket clientSocket = serverSocket.accept();
                System.out.println("[SERVER] New client connected: " + clientSocket.getInetAddress().getHostAddress());

                new Thread(() -> handleClient(clientSocket)).start();
            }
        } catch (IOException e) {
            System.err.println("[SERVER] Could not start server: " + e.getMessage());
        }
    }

    private void handleClient(Socket clientSocket) {
        try (BufferedReader in = new BufferedReader(new InputStreamReader(clientSocket.getInputStream()));
             PrintWriter out = new PrintWriter(clientSocket.getOutputStream(), true)) {

            out.println("Welcome! Active Playlist: " + activePlaylist.getName());
            out.println("Available commands: CREATE [Name], SELECT [Name], ADD, LIST [Name], LISTALL, QUIT");
            out.println("");

            String commandLine;
            while ((commandLine = in.readLine()) != null) {
                String trimmedCommand = commandLine.trim();
                System.out.println("[SERVER] Received command: " + trimmedCommand);

                if (trimmedCommand.equalsIgnoreCase("QUIT")) {
                    break;
                }

                CommandProcessor.Result result = CommandProcessor.processCommand(trimmedCommand, playlists, activePlaylist);

                if (result.newActivePlaylist != null) {
                    activePlaylist = result.newActivePlaylist;
                    out.println("Active Playlist switched to: " + activePlaylist.getName());
                }

                String[] responseLines = result.response.split("\n");
                for (String line : responseLines) {
                    out.println(line);
                }
                out.println("");

                if (result.stateChanged) {
                    savePlaylistsToFile(STATE_FILE, playlists);
                }
            }

        } catch (IOException e) {
            System.out.println("[SERVER] Client disconnected.");
        } finally {
            try { clientSocket.close(); } catch (IOException e) { /* Ignored */ }
            System.out.println("[SERVER] Client connection closed.");
        }
    }

    private void savePlaylistsToFile(String filename, Map<String, Playlist> map) {
        try (ObjectOutputStream oos = new ObjectOutputStream(new FileOutputStream(filename))) {
            oos.writeObject(map);
            System.out.println("[SERVER] All playlists state saved successfully to " + filename);
        } catch (IOException e) {
            System.err.println("[SERVER] Error saving playlists state: " + e.getMessage());
        }
    }

    private Map<String, Playlist> loadPlaylistsFromFile(String filename) {
        try (ObjectInputStream ois = new ObjectInputStream(new FileInputStream(filename))) {
            @SuppressWarnings("unchecked")
            Map<String, Playlist> loadedMap = (Map<String, Playlist>) ois.readObject();
            System.out.println("[SERVER] Existing playlists state loaded from " + filename);
            return loadedMap;
        } catch (FileNotFoundException e) {
            System.out.println("[SERVER] No existing state file found. Starting with a new map.");
            return new HashMap<>();
        } catch (IOException | ClassNotFoundException e) {
            System.err.println("[SERVER] Error loading playlists state. Starting with new map.");
            e.printStackTrace();
            return new HashMap<>();
        }
    }
}