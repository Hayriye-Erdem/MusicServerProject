import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;

public class Playlist implements Serializable {
    private static final long serialVersionUID = 1L;

    private String name;
    private List<Song> songs = new ArrayList<>();

    public Playlist(String name) {
        this.name = name;
    }

    public String getName() {
        return name;
    }

    public void addSong(Song song) {
        this.songs.add(song);
    }

    public String listSongs() {
        if (songs.isEmpty()) {
            return "Playlist '" + name + "' is empty.";
        }

        StringBuilder sb = new StringBuilder();
        sb.append("--- Playlist: ").append(name).append(" ---\n");
        for (int i = 0; i < songs.size(); i++) {
            sb.append(i + 1).append(". ").append(songs.get(i).toString()).append("\n");
        }
        return sb.toString().trim();
    }
}