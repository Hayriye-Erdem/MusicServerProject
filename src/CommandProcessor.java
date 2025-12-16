import java.util.Map;

public class CommandProcessor {

    public static class Result {
        public String response;
        public boolean stateChanged = false;
        public Playlist newActivePlaylist = null;

        public Result(String response) {
            this.response = response;
        }
    }

    public static Result processCommand(String commandLine, Map<String, Playlist> playlists, Playlist activePlaylist) {

        String[] parts = commandLine.trim().toUpperCase().split(" ", 2);
        String command = parts[0];
        String args = parts.length > 1 ? parts[1] : "";

        Result result = new Result("");

        switch (command) {
            case "CREATE":
                if (args.isEmpty()) {
                    result.response = "Error: CREATE requires a name. Example: CREATE My Jams";
                    return result;
                }
                String newName = args.trim();

                if (playlists.containsKey(newName)) {
                    result.response = "Error: Playlist '" + newName + "' already exists.";
                    return result;
                }

                Playlist newPlaylist = new Playlist(newName);
                playlists.put(newName, newPlaylist);

                result.newActivePlaylist = newPlaylist;
                result.stateChanged = true;
                result.response = "New playlist '" + newName + "' created and set as active.";
                return result;

            case "SELECT":
                if (args.isEmpty()) {
                    result.response = "Error: SELECT requires a playlist name.";
                    return result;
                }
                String selectName = args.trim();

                Playlist selected = playlists.get(selectName);
                if (selected == null) {
                    result.response = "Error: Playlist '" + selectName + "' not found.";
                    return result;
                }

                result.newActivePlaylist = selected;
                result.response = "Playlist selected: " + selectName;
                return result;

            case "ADD":
                if (activePlaylist == null) {
                    result.response = "Error: No active playlist selected. Use CREATE or SELECT.";
                    return result;
                }

                String[] songParts = args.split(" BY ");
                if (songParts.length == 2) {
                    String title = songParts[0].trim();
                    String artist = songParts[1].trim();
                    Song newSong = new Song(title, artist);
                    activePlaylist.addSong(newSong);
                    result.stateChanged = true;
                    result.response = "Song added to " + activePlaylist.getName() + ": " + newSong.toString();
                } else {
                    result.response = "Error: Invalid ADD format. Use 'ADD Title BY Artist'.";
                }
                return result;

            case "LIST":
                if (!args.isEmpty()) {
                    String listName = args.trim();
                    Playlist targetList = playlists.get(listName);

                    if (targetList == null) {
                        result.response = "Error: Playlist '" + listName + "' not found.";
                        return result;
                    }
                    result.response = targetList.listSongs();
                    return result;
                }
                else {
                    if (activePlaylist == null) {
                        result.response = "Error: No active playlist selected. Use CREATE or SELECT.";
                        return result;
                    }
                    result.response = activePlaylist.listSongs();
                    return result;
                }

            case "LISTALL":
                if (playlists.isEmpty()) {
                    result.response = "No playlists found.";
                    return result;
                }
                StringBuilder sb = new StringBuilder();
                sb.append("--- Available Playlists ---\n");
                for (String name : playlists.keySet()) {
                    String status = name.equals(activePlaylist.getName()) ? " (ACTIVE)" : "";
                    sb.append("- ").append(name).append(status).append("\n");
                }
                result.response = sb.toString().trim();
                return result;

            default:
                result.response = "Error: Unknown command. Available: CREATE, SELECT, ADD, LIST, LISTALL, QUIT";
                return result;
        }
    }
}