import java.io.*;
import java.util.*;

class BeatQueue {

    static class Song {
        String id;
        String title;
        String artist;
        String genre;
        int durationSeconds;
        int playCount;

        Song(String id, String title, String artist, String genre, int durationSeconds, int playCount) {
            this.id = id;
            this.title = title;
            this.artist = artist;
            this.genre = genre;
            this.durationSeconds = durationSeconds;
            this.playCount = playCount;
        }

        String getFormattedDuration() {
            int mins = durationSeconds / 60;
            int secs = durationSeconds % 60;
            return String.format("%d:%02d", mins, secs);
        }
    }

    static class Playlist {
        String name;
        List<Song> songs = new ArrayList<>();

        Playlist(String name) {
            this.name = name;
        }

        int getTotalDurationSeconds() {
            int total = 0;
            for (Song s : songs) {
                total += s.durationSeconds;
            }
            return total;
        }
    }

    static final String LIBRARY_CSV = "beatqueue_library.csv";
    static final String PLAYLIST_CSV = "beatqueue_playlists.csv";
    static final String ANALYTICS_CSV = "beatqueue_analytics.csv";

    static List<Song> songLibrary = new ArrayList<>();
    static List<Playlist> playlists = new ArrayList<>();
    static Scanner sc = new Scanner(System.in);

    public static void main(String[] args) {
        if (!loadDataFromCSV()) {
            loadSampleData();
            saveAllCSV();
        }

        while (true) {
            System.out.println("\n=======================================================");
            System.out.println("   BEATQUEUE: PLAYLIST & SMART SHUFFLE ENGINE");
            System.out.println("=======================================================");
            System.out.println("1.  Add Song to Library (Core 1)");
            System.out.println("2.  View or Delete Songs in Library (Core 1)");
            System.out.println("3.  Create or Delete a Playlist (Core 2)");
            System.out.println("4.  Add or Remove Song in a Playlist (Core 2)");
            System.out.println("5.  View All Playlists & Total Duration (Core 2 & 5)");
            System.out.println("6.  Play Playlist in Order [Next / Previous] (Core 3)");
            System.out.println("7.  Smart Shuffle Play [No Repeats Until Cycle Ends] (Core 4)");
            System.out.println("8.  Show Most Played Songs & Duration Analytics (Core 5)");
            System.out.println("9.  Generate Smart Playlist by Genre & Max Duration (Stretch 1)");
            System.out.println("10. Remove Duplicate Songs Across Playlists (Stretch 2)");
            System.out.println("11. Export All Data & Analytics to CSV Files (Stretch)");
            System.out.println("12. Reload Data from CSV Files (Stretch)");
            System.out.println("0.  Exit");

            int choice = readIntInRange("Enter your choice (0-12): ", 0, 12);
            switch (choice) {
                case 1 -> addSongMenu();
                case 2 -> manageLibraryMenu();
                case 3 -> createOrDeletePlaylistMenu();
                case 4 -> modifyPlaylistMenu();
                case 5 -> viewPlaylistsAndDuration();
                case 6 -> playPlaylistMenu(false);
                case 7 -> playPlaylistMenu(true);
                case 8 -> showMostPlayedSongs();
                case 9 -> generateSmartPlaylistMenu();
                case 10 -> removeDuplicatesAcrossPlaylists();
                case 11 -> {
                    saveAllCSV();
                    System.out.println("[SUCCESS] All CSV files exported successfully.");
                }
                case 12 -> {
                    if (loadDataFromCSV()) {
                        System.out.println("[SUCCESS] Library and playlists reloaded from CSV files.");
                    } else {
                        System.out.println("[ERROR] Could not reload CSV files (missing or invalid).");
                    }
                }
                case 0 -> {
                    saveAllCSV();
                    System.out.println("All changes saved to CSV. Exiting BeatQueue. Goodbye!");
                    return;
                }
            }
        }
    }

    static void loadSampleData() {
        Song s1 = new Song("S01", "Blinding Lights", "The Weeknd", "Pop", 200, 5);
        Song s2 = new Song("S02", "Believer", "Imagine Dragons", "Rock", 204, 8);
        Song s3 = new Song("S03", "Levitating", "Dua Lipa", "Pop", 203, 4);
        Song s4 = new Song("S04", "Numb", "Linkin Park", "Rock", 187, 9);
        Song s5 = new Song("S05", "Shape of You", "Ed Sheeran", "Pop", 233, 6);
        Song s6 = new Song("S06", "Starboy", "The Weeknd", "Pop", 230, 3);
        Song s7 = new Song("S07", "Lose Yourself", "Eminem", "Hip-Hop", 326, 7);
        Song s8 = new Song("S08", "Kesariya", "Arijit Singh", "Bollywood", 268, 10);

        songLibrary.addAll(Arrays.asList(s1, s2, s3, s4, s5, s6, s7, s8));

        Playlist p1 = new Playlist("Workout Mix");
        p1.songs.addAll(Arrays.asList(s2, s4, s7, s1));

        Playlist p2 = new Playlist("Pop Hits");
        p2.songs.addAll(Arrays.asList(s1, s3, s5, s6));

        playlists.addAll(Arrays.asList(p1, p2));
    }

    // CORE 1: Add song to library with strict validation
    static void addSongMenu() {
        String id = readValidId("Enter new Song ID (e.g., S09): ");
        if (findSongById(id) != null) {
            System.out.println("[ERROR] Song ID '" + id + "' already exists. IDs must be unique.");
            return;
        }

        String title = readCleanText("Enter Song Title: ", 40);
        String artist = readCleanText("Enter Artist Name: ", 35);
        String genre = readCleanText("Enter Genre (e.g., Pop, Rock, Hip-Hop, Bollywood): ", 25);
        int duration = readIntInRange("Enter Duration in seconds (10 to 3600): ", 10, 3600);

        Song song = new Song(id, title, artist, genre, duration, 0);
        songLibrary.add(song);
        saveAllCSV();
        System.out.println("[SUCCESS] Added '" + title + "' by " + artist + " (" + song.getFormattedDuration() + ") to library.");
    }

    // CORE 1: View or delete songs from library (safely cleaning up playlists)
    static void manageLibraryMenu() {
        viewLibrary();
        if (songLibrary.isEmpty()) return;

        System.out.println("\n1. Return to Main Menu");
        System.out.println("2. Delete a Song from Library");
        int opt = readIntInRange("Choose option (1-2): ", 1, 2);
        if (opt == 1) return;

        String id = readValidId("Enter Song ID to delete: ");
        Song target = findSongById(id);
        if (target == null) {
            System.out.println("[ERROR] Song ID '" + id + "' not found.");
            return;
        }

        songLibrary.remove(target);
        for (Playlist pl : playlists) {
            pl.songs.removeIf(s -> s.id.equalsIgnoreCase(id));
        }
        saveAllCSV();
        System.out.println("[SUCCESS] Deleted '" + target.title + "' from library and removed it from all playlists.");
    }

    static void viewLibrary() {
        if (songLibrary.isEmpty()) {
            System.out.println("[INFO] Song library is empty.");
            return;
        }
        System.out.println("\n---------------------------- SONG LIBRARY ----------------------------");
        System.out.printf("%-6s | %-22s | %-18s | %-10s | %-6s | %-5s%n",
                "ID", "Title", "Artist", "Genre", "Time", "Plays");
        System.out.println("----------------------------------------------------------------------");
        for (Song s : songLibrary) {
            System.out.printf("%-6s | %-22s | %-18s | %-10s | %-6s | %-5d%n",
                    s.id, trimText(s.title, 22), trimText(s.artist, 18), trimText(s.genre, 10),
                    s.getFormattedDuration(), s.playCount);
        }
    }

    // CORE 2: Create or delete a playlist
    static void createOrDeletePlaylistMenu() {
        System.out.println("1. Create New Playlist");
        System.out.println("2. Delete an Existing Playlist");
        int opt = readIntInRange("Choose option (1-2): ", 1, 2);

        if (opt == 1) {
            String name = readCleanText("Enter New Playlist Name: ", 30);
            if (findPlaylistByName(name) != null) {
                System.out.println("[ERROR] A playlist named '" + name + "' already exists.");
                return;
            }
            playlists.add(new Playlist(name));
            saveAllCSV();
            System.out.println("[SUCCESS] Playlist '" + name + "' created.");
        } else {
            Playlist pl = selectPlaylist();
            if (pl == null) return;
            playlists.remove(pl);
            saveAllCSV();
            System.out.println("[SUCCESS] Playlist '" + pl.name + "' deleted.");
        }
    }

    // CORE 2: Add or remove songs in a playlist
    static void modifyPlaylistMenu() {
        Playlist pl = selectPlaylist();
        if (pl == null) return;

        System.out.println("1. Add a Song to '" + pl.name + "'");
        System.out.println("2. Remove a Song from '" + pl.name + "'");
        int action = readIntInRange("Choose action (1-2): ", 1, 2);

        if (action == 1) {
            if (songLibrary.isEmpty()) {
                System.out.println("[ERROR] Song library is empty. Add songs first (Option 1).");
                return;
            }
            viewLibrary();
            String songId = readValidId("Enter Song ID to add: ");
            Song song = findSongById(songId);
            if (song == null) {
                System.out.println("[ERROR] Song ID '" + songId + "' not found in library.");
                return;
            }
            pl.songs.add(song);
            saveAllCSV();
            System.out.println("[SUCCESS] Added '" + song.title + "' to playlist '" + pl.name + "'.");
        } else {
            if (pl.songs.isEmpty()) {
                System.out.println("[ERROR] Playlist '" + pl.name + "' has no songs to remove.");
                return;
            }
            printSinglePlaylist(pl);
            int idx = readIntInRange("Enter track number to remove (1-" + pl.songs.size() + "): ", 1, pl.songs.size());
            Song removed = pl.songs.remove(idx - 1);
            saveAllCSV();
            System.out.println("[SUCCESS] Removed '" + removed.title + "' from '" + pl.name + "'.");
        }
    }

    // CORE 2 & CORE 5: View playlists and total duration
    static void viewPlaylistsAndDuration() {
        if (playlists.isEmpty()) {
            System.out.println("[INFO] No playlists created yet.");
            return;
        }
        System.out.println("\n================ ALL PLAYLISTS & DURATIONS ================");
        for (Playlist pl : playlists) {
            printSinglePlaylist(pl);
        }
    }

    static void printSinglePlaylist(Playlist pl) {
        int totalSecs = pl.getTotalDurationSeconds();
        int mins = totalSecs / 60;
        int secs = totalSecs % 60;
        System.out.printf("%nPlaylist: %s | Tracks: %d | Total Duration: %d mins %02d secs%n",
                pl.name, pl.songs.size(), mins, secs);
        if (pl.songs.isEmpty()) {
            System.out.println("  (Empty playlist)");
            return;
        }
        for (int i = 0; i < pl.songs.size(); i++) {
            Song s = pl.songs.get(i);
            System.out.printf("  %2d. [%s] %s - %s (%s) [%s]%n",
                    i + 1, s.id, s.title, s.artist, s.genre, s.getFormattedDuration());
        }
    }

    // CORE 3 (In-Order Play with Next/Previous) & CORE 4 (Smart Shuffle without repeats until all played)
    static void playPlaylistMenu(boolean shuffleMode) {
        Playlist pl = selectPlaylist();
        if (pl == null) return;

        if (pl.songs.isEmpty()) {
            System.out.println("[ERROR] Playlist '" + pl.name + "' is empty. Add songs first (Option 4).");
            return;
        }

        // Deduplicate queue in shuffle mode so every unique song plays once before repeating
        List<Song> playQueue = new ArrayList<>();
        if (shuffleMode) {
            Set<String> seen = new HashSet<>();
            for (Song s : pl.songs) {
                if (seen.add(s.id.toUpperCase())) {
                    playQueue.add(s);
                }
            }
            Collections.shuffle(playQueue);
            System.out.println("\n[SMART SHUFFLE ACTIVE] " + playQueue.size()
                    + " unique song(s) queued in random order — no song will repeat until all have played.");
        } else {
            playQueue.addAll(pl.songs);
            System.out.println("\n[IN-ORDER PLAYBACK] Playing '" + pl.name + "' in sequence.");
        }

        int currentIndex = 0;
        Set<Integer> playedIndicesInCycle = new HashSet<>();

        while (true) {
            Song current = playQueue.get(currentIndex);
            current.playCount++;
            playedIndicesInCycle.add(currentIndex);

            System.out.println("\n-------------------------------------------------------");
            System.out.printf("NOW PLAYING (Track %d of %d) [%s]%n",
                    currentIndex + 1, playQueue.size(), shuffleMode ? "SMART SHUFFLE" : "IN-ORDER");
            System.out.printf("  Title   : %s (%s)%n", current.title, current.id);
            System.out.printf("  Artist  : %s | Genre: %s%n", current.artist, current.genre);
            System.out.printf("  Duration: %s | Total Plays: %d%n", current.getFormattedDuration(), current.playCount);
            if (shuffleMode) {
                System.out.printf("  Cycle Progress: %d/%d unique tracks played in this round%n",
                        playedIndicesInCycle.size(), playQueue.size());
            }
            System.out.println("-------------------------------------------------------");
            System.out.println("Controls: [1] Next Song   [2] Previous Song   [0] Stop Playback");

            int ctrl = readIntInRange("Enter control (0-2): ", 0, 2);
            if (ctrl == 0) {
                saveAllCSV();
                System.out.println("Playback stopped. Play counts saved.");
                return;
            } else if (ctrl == 1) {
                if (currentIndex + 1 < playQueue.size()) {
                    currentIndex++;
                } else {
                    if (shuffleMode) {
                        System.out.println("\n[CYCLE COMPLETE] All songs in '" + pl.name
                                + "' have played once without repetition! Reshuffling for next round...");
                        Song lastPlayed = current;
                        Collections.shuffle(playQueue);
                        if (playQueue.size() > 1 && playQueue.get(0) == lastPlayed) {
                            Collections.swap(playQueue, 0, 1);
                        }
                        playedIndicesInCycle.clear();
                        currentIndex = 0;
                    } else {
                        System.out.println("[INFO] End of playlist reached. Restarting from Track 1.");
                        currentIndex = 0;
                    }
                }
            } else {
                if (currentIndex - 1 >= 0) {
                    currentIndex--;
                } else {
                    System.out.println("[INFO] Already at the first track of the queue.");
                }
            }
        }
    }

    // CORE 5: Total duration and most played songs
    static void showMostPlayedSongs() {
        if (songLibrary.isEmpty()) {
            System.out.println("[INFO] No songs in library.");
            return;
        }

        int totalLibrarySecs = 0;
        for (Song s : songLibrary) {
            totalLibrarySecs += s.durationSeconds;
        }

        List<Song> sorted = new ArrayList<>(songLibrary);
        sorted.sort((a, b) -> {
            int cmp = Integer.compare(b.playCount, a.playCount);
            return (cmp != 0) ? cmp : a.title.compareToIgnoreCase(b.title);
        });

        System.out.println("\n================ PLAYBACK & DURATION ANALYTICS ================");
        System.out.printf("Total Songs in Library : %d%n", songLibrary.size());
        System.out.printf("Total Library Duration : %d mins %02d secs%n", totalLibrarySecs / 60, totalLibrarySecs % 60);
        System.out.println("\n--- Most Played Songs Leaderboard ---");
        System.out.printf("%-5s | %-22s | %-18s | %-10s | %-6s%n",
                "Rank", "Title", "Artist", "Genre", "Plays");
        System.out.println("------------------------------------------------------------------");

        for (int i = 0; i < sorted.size(); i++) {
            Song s = sorted.get(i);
            System.out.printf("#%-4d | %-22s | %-18s | %-10s | %-6d%n",
                    i + 1, trimText(s.title, 22), trimText(s.artist, 18), trimText(s.genre, 10), s.playCount);
        }
    }

    // STRETCH 1: Generate a smart playlist of a chosen genre under a chosen total duration
    static void generateSmartPlaylistMenu() {
        if (songLibrary.isEmpty()) {
            System.out.println("[ERROR] Song library is empty.");
            return;
        }

        String genre = readCleanText("Enter target Genre (e.g., Pop, Rock, Hip-Hop, Bollywood): ", 25);
        int maxMinutes = readIntInRange("Enter maximum total duration in minutes (1 to 180): ", 1, 180);
        int maxSeconds = maxMinutes * 60;

        List<Song> matching = new ArrayList<>();
        for (Song s : songLibrary) {
            if (s.genre.equalsIgnoreCase(genre)) {
                matching.add(s);
            }
        }

        if (matching.isEmpty()) {
            System.out.println("[INFO] No songs found matching genre '" + genre + "'.");
            return;
        }

        // Sort by most played first to build the best smart playlist under the duration cap
        matching.sort((a, b) -> Integer.compare(b.playCount, a.playCount));

        String smartName = "Smart-" + genre + "-" + maxMinutes + "m";
        Playlist existing = findPlaylistByName(smartName);
        if (existing != null) {
            playlists.remove(existing);
        }

        Playlist smartPl = new Playlist(smartName);
        int usedSeconds = 0;
        for (Song s : matching) {
            if (usedSeconds + s.durationSeconds <= maxSeconds) {
                smartPl.songs.add(s);
                usedSeconds += s.durationSeconds;
            }
        }

        if (smartPl.songs.isEmpty()) {
            System.out.println("[INFO] Every '" + genre + "' song exceeds the " + maxMinutes + "-minute limit.");
            return;
        }

        playlists.add(smartPl);
        saveAllCSV();
        System.out.println("\n[SUCCESS] Smart Playlist '" + smartName + "' generated!");
        printSinglePlaylist(smartPl);
    }

    // STRETCH 2: Remove duplicate songs across playlists
    static void removeDuplicatesAcrossPlaylists() {
        if (playlists.isEmpty()) {
            System.out.println("[INFO] No playlists available.");
            return;
        }

        int totalRemoved = 0;
        for (Playlist pl : playlists) {
            Set<String> seenSongIds = new HashSet<>();
            Iterator<Song> it = pl.songs.iterator();
            while (it.hasNext()) {
                Song s = it.next();
                if (!seenSongIds.add(s.id.toUpperCase())) {
                    it.remove();
                    totalRemoved++;
                }
            }
        }

        if (totalRemoved > 0) {
            saveAllCSV();
            System.out.println("[SUCCESS] Removed " + totalRemoved + " duplicate song entr"
                    + (totalRemoved == 1 ? "y" : "ies") + " across playlists.");
        } else {
            System.out.println("[INFO] No duplicate songs found in any playlist.");
        }
    }

    // ==================== COMPLETE CSV PERSISTENCE & EXPORT ====================

    static void saveAllCSV() {
        saveLibraryCSV();
        savePlaylistsCSV();
        exportAnalyticsCSV();
    }

    static void saveLibraryCSV() {
        try (PrintWriter writer = new PrintWriter(new FileWriter(LIBRARY_CSV))) {
            writer.println("Song_ID,Title,Artist,Genre,Duration_Seconds,Play_Count");
            for (Song s : songLibrary) {
                writer.printf("%s,%s,%s,%s,%d,%d%n",
                        s.id, s.title, s.artist, s.genre, s.durationSeconds, s.playCount);
            }
        } catch (IOException e) {
            System.out.println("[ERROR] Could not save " + LIBRARY_CSV + ": " + e.getMessage());
        }
    }

    static void savePlaylistsCSV() {
        try (PrintWriter writer = new PrintWriter(new FileWriter(PLAYLIST_CSV))) {
            writer.println("Playlist_Name,Total_Duration_Formatted,Song_IDs_Pipe_Separated");
            for (Playlist pl : playlists) {
                List<String> ids = new ArrayList<>();
                for (Song s : pl.songs) {
                    ids.add(s.id);
                }
                int secs = pl.getTotalDurationSeconds();
                String formatted = String.format("%d:%02d", secs / 60, secs % 60);
                writer.printf("%s,%s,%s%n", pl.name, formatted, String.join("|", ids));
            }
        } catch (IOException e) {
            System.out.println("[ERROR] Could not save " + PLAYLIST_CSV + ": " + e.getMessage());
        }
    }

    static void exportAnalyticsCSV() {
        List<Song> sorted = new ArrayList<>(songLibrary);
        sorted.sort((a, b) -> Integer.compare(b.playCount, a.playCount));

        try (PrintWriter writer = new PrintWriter(new FileWriter(ANALYTICS_CSV))) {
            writer.println("Rank,Song_ID,Title,Artist,Genre,Duration,Play_Count");
            for (int i = 0; i < sorted.size(); i++) {
                Song s = sorted.get(i);
                writer.printf("%d,%s,%s,%s,%s,%s,%d%n",
                        i + 1, s.id, s.title, s.artist, s.genre, s.getFormattedDuration(), s.playCount);
            }
        } catch (IOException e) {
            System.out.println("[ERROR] Could not save " + ANALYTICS_CSV + ": " + e.getMessage());
        }
    }

    static boolean loadDataFromCSV() {
        File libFile = new File(LIBRARY_CSV);
        if (!libFile.exists()) return false;

        List<Song> loadedSongs = new ArrayList<>();
        Set<String> seenIds = new HashSet<>();

        try (BufferedReader br = new BufferedReader(new FileReader(libFile))) {
            String line = br.readLine(); // Skip header
            int lineNum = 1;
            while ((line = br.readLine()) != null) {
                lineNum++;
                if (line.trim().isEmpty()) continue;
                String[] parts = line.split(",");
                if (parts.length < 6) {
                    System.out.println("[WARNING] Skipping malformed library CSV row " + lineNum);
                    continue;
                }
                String id = parts[0].trim().toUpperCase();
                String title = parts[1].trim();
                String artist = parts[2].trim();
                String genre = parts[3].trim();
                int dur = Integer.parseInt(parts[4].trim());
                int plays = Integer.parseInt(parts[5].trim());

                if (id.isEmpty() || seenIds.contains(id) || dur <= 0 || plays < 0) {
                    System.out.println("[WARNING] Skipping invalid library record at row " + lineNum);
                    continue;
                }
                loadedSongs.add(new Song(id, title, artist, genre, dur, plays));
                seenIds.add(id);
            }
        } catch (Exception e) {
            System.out.println("[WARNING] Error reading " + LIBRARY_CSV + " (" + e.getMessage() + "). Loading sample data.");
            return false;
        }

        if (loadedSongs.isEmpty()) return false;
        songLibrary = loadedSongs;

        File plFile = new File(PLAYLIST_CSV);
        if (plFile.exists()) {
            List<Playlist> loadedPlaylists = new ArrayList<>();
            Set<String> seenPlNames = new HashSet<>();
            try (BufferedReader br = new BufferedReader(new FileReader(plFile))) {
                String line = br.readLine(); // Skip header
                while ((line = br.readLine()) != null) {
                    if (line.trim().isEmpty()) continue;
                    String[] parts = line.split(",", 3);
                    String plName = parts[0].trim();
                    if (plName.isEmpty() || !seenPlNames.add(plName.toLowerCase())) continue;

                    Playlist pl = new Playlist(plName);
                    if (parts.length == 3 && !parts[2].trim().isEmpty()) {
                        String[] songIds = parts[2].trim().split("\\|");
                        for (String sid : songIds) {
                            Song s = findSongById(sid.trim());
                            if (s != null) pl.songs.add(s);
                        }
                    }
                    loadedPlaylists.add(pl);
                }
                playlists = loadedPlaylists;
            } catch (Exception e) {
                System.out.println("[WARNING] Error reading " + PLAYLIST_CSV + ": " + e.getMessage());
            }
        }
        return true;
    }

    // ==================== BULLETPROOF INPUT & HELPER METHODS ====================

    static Playlist selectPlaylist() {
        if (playlists.isEmpty()) {
            System.out.println("[ERROR] No playlists exist. Create a playlist first (Option 3).");
            return null;
        }
        System.out.println("\nAvailable Playlists:");
        for (int i = 0; i < playlists.size(); i++) {
            Playlist pl = playlists.get(i);
            System.out.printf("  %d. %s (%d songs)%n", i + 1, pl.name, pl.songs.size());
        }
        int choice = readIntInRange("Select playlist number (1-" + playlists.size() + "): ", 1, playlists.size());
        return playlists.get(choice - 1);
    }

    static Song findSongById(String id) {
        for (Song s : songLibrary) {
            if (s.id.equalsIgnoreCase(id)) return s;
        }
        return null;
    }

    static Playlist findPlaylistByName(String name) {
        for (Playlist pl : playlists) {
            if (pl.name.equalsIgnoreCase(name)) return pl;
        }
        return null;
    }

    static String trimText(String text, int maxLen) {
        if (text.length() <= maxLen) return text;
        return text.substring(0, maxLen - 3) + "...";
    }

    static int readIntInRange(String prompt, int min, int max) {
        while (true) {
            System.out.print(prompt);
            try {
                if (!sc.hasNextLine()) {
                    System.out.println("\nInput stream closed. Exiting safely.");
                    System.exit(0);
                }
                String raw = sc.nextLine().trim();
                if (raw.isEmpty()) {
                    System.out.println("[INVALID] Input cannot be blank. Enter a number between " + min + " and " + max + ".");
                    continue;
                }
                int val = Integer.parseInt(raw);
                if (val < min || val > max) {
                    System.out.println("[INVALID] Please enter a number between " + min + " and " + max + ".");
                    continue;
                }
                return val;
            } catch (NumberFormatException e) {
                System.out.println("[INVALID] Digits only. Please enter a valid integer.");
            }
        }
    }

    static String readValidId(String prompt) {
        while (true) {
            System.out.print(prompt);
            if (!sc.hasNextLine()) System.exit(0);
            String id = sc.nextLine().trim().toUpperCase();
            if (id.matches("[A-Z0-9_-]{2,15}")) {
                return id;
            }
            System.out.println("[INVALID] ID must be 2-15 characters using letters, numbers, '-' or '_'.");
        }
    }

    static String readCleanText(String prompt, int maxLen) {
        while (true) {
            System.out.print(prompt);
            if (!sc.hasNextLine()) System.exit(0);
            String text = sc.nextLine().trim().replaceAll("\\s+", " ");
            if (text.isEmpty() || text.length() > maxLen) {
                System.out.println("[INVALID] Text must be between 1 and " + maxLen + " characters.");
                continue;
            }
            if (text.contains(",") || text.contains("|")) {
                System.out.println("[INVALID] Commas (,) and pipes (|) are not allowed.");
                continue;
            }
            return text;
        }
    }
}