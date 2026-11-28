import java.io.IOException;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.TreeMap;
import java.util.TreeSet;

import org.apache.commons.csv.CSVRecord;

public class service_UserSongCSVDataLoad {
    public TreeMap<String, data_Song> songList = new TreeMap<>();
    public TreeMap<String, data_User> userList = new TreeMap<>();
    public List<String> masterSongNameList = new ArrayList<>();

    public List<String> getMasterSongNameList() {
        return this.masterSongNameList;
    }

    public TreeMap<String, data_User> getUserList() {
        return this.userList;
    }

    public TreeMap<String, data_Song> getSongList() {
        return this.songList;
    }

    // PA1
    public void loadFileData(String inputFile) throws IOException {
        if (util_FormatOutput.isNullOrEmpty(inputFile)) {
            throw new IllegalArgumentException(
                    "Input file is required and must contain a file path and file name.");
        }
        service_CSVParseFile parserService = new service_CSVParseFile(inputFile,
                false);
        loadSongsandUsersFromCSV(parserService);
    }

    // PA2
    public void loadAndCleanFileData(String inputFile) throws IOException {
        loadFileData(inputFile);
        dataUserCleaner();
    }

    // PA3
    public void loadAndCleanAndProcessFileData(String inputFile) throws IOException {
        loadAndCleanFileData(inputFile);
        populateRatingPlaceHolderData();
    }

    // PA1
    public void loadStringData(String inputData) throws IOException {
        if (util_FormatOutput.isNullOrEmpty(inputData)) {
            throw new IllegalArgumentException("inputData parameter is required.");
        }
        service_CSVParseString parserService = new service_CSVParseString(inputData,
                false);
        loadSongsandUsersFromCSV(parserService);
    }

    // PA2
    public void loadAndCleanStringData(String inputData) throws IOException {
        loadStringData(inputData);
        dataUserCleaner();
    }

    // PA3
    public void loadAndCleanAndProcessStringData(String inputData) throws IOException {
        loadAndCleanStringData(inputData);
        populateRatingPlaceHolderData();
    }

    /**
     * Parse through CSV input file.
     * 
     * @param inputFile Input CSV file path.
     * @return song list and user list.
     * @throws IOException If input file null or empty.
     */
    private void loadSongsandUsersFromCSV(interface_CSVParser parserService) throws IOException {

        this.songList = new TreeMap<>();
        this.userList = new TreeMap<>();

        this.masterSongNameList = new ArrayList<>();

        for (CSVRecord record : parserService.getParser()) {
            if (record.size() != 3) {
                throw new IllegalArgumentException("Expected 3 fields but got " + record.size()
                        + " at record number " + record.getRecordNumber());
            }

            String songName = record.get(0); // Gets Song name from CSV
            String userName = record.get(1); // Gets User name from CSV
            double rating = Integer.parseInt(record.get(2));

            if (!masterSongNameList.contains(songName)) {
                masterSongNameList.add(songName);
            }

            processSongData(songName, rating);

            processUserData(songName, userName, rating);

            Collections.sort(masterSongNameList);
        }

        parserService.closeCSVFile();
    }

    /**
     * Process user data.
     * 
     * @param songName Song name of song for user.
     * @param userName User name for user.
     * @param rating   Numeric rating of users song.
     */
    public void processUserData(String songName, String userName, double rating) {
        data_User currentUser;
        // If the user list already contains that user grab the user
        if (userList.containsKey(userName)) {
            currentUser = userList.get(userName);
        } // Otherwise add user
        else {
            currentUser = new data_User(userName);

            userList.put(userName, currentUser);
        }

        currentUser.addUserSongAndRating(songName, rating);

        currentUser.calculateRunningMeanAndStandardDeviation(new ArrayList<>(currentUser.getUserSongList().values()));

        currentUser.incrementUserCount();
    }

    /**
     * Process song data.
     * 
     * @param songName Song name of song.
     * @param rating   Numeric rating of users song.
     */
    public void processSongData(String songName, double rating) throws IOException {
        data_Song currentSong;
        // If the song list already contains that song grab the song
        if (songList.containsKey(songName)) {
            currentSong = songList.get(songName);
        } // Otherwise add song
        else {
            currentSong = new data_Song(songName);
            songList.put(songName, currentSong);
        }
        currentSong.addRating(rating);
    }

    // #region userService
    /**
     * Removes invalid users from data.
     * Removes invalid user song from master song lsit if song only belonged to
     * invalid user.
     * 
     * @throws IOException If unable to clean data.
     */
    public void dataUserCleaner() throws IOException {
        List<String> invalidUsers = new ArrayList<>();

        Set<String> validUserSongs = new TreeSet<>();
        Set<String> invalidUserSongs = new TreeSet<>();

        for (Map.Entry<String, data_User> userEntry : this.userList.entrySet()) { // stepthrough users
            TreeMap<String, Double> userSongList = userEntry.getValue().getUserSongList();

            Boolean invalidUser = isInvalidUser(userSongList);

            if (invalidUser) { // invalid user
                invalidUserSongs.addAll(userSongList.keySet()); // merge all user songs into invalid user songs list
                invalidUsers.add(userEntry.getKey()); // add current invalid user name to invalidUsers list
            } else {
                validUserSongs.addAll(userSongList.keySet());
            }
        }

        invalidUserSongs.removeAll(validUserSongs);
        this.masterSongNameList.removeAll(invalidUserSongs);

        for (String user : invalidUsers) {
            this.userList.remove(user);
        }

        validateCooperativeUsers();
    }

    /**
     * Determines if a user is invalid or valid.
     * 
     * @param userSongList     Used to stepthrough user's songs and ratings.
     * @param currentUserSongs List of all current user songs.
     * @param firstRating      Users first rating.
     * @param invalidUser      Status if user invalid or valid.
     * @return true if invalid user, false if valid.
     */
    private Boolean isInvalidUser(TreeMap<String, Double> userSongList) {
        Set<Double> tempSet = new TreeSet<>(userSongList.values());
        return tempSet.size() <= 1;
    }

    /**
     * Used to require two cooperative user to compute user similarity.
     */
    public void validateCooperativeUsers() {
        if (this.userList.size() <= 1) {
            throw new IllegalArgumentException("at least two cooperative users are required for song similarity");
        }
    }
    // #endregion userService

    /**
     * Puts missing song from user into song list with NaN.
     */
    private void populateRatingPlaceHolderData() { // puts missing song from user into songList with NaN
        for (String currentSongName : this.masterSongNameList) {
            for (Map.Entry<String, data_User> userEntry : this.userList.entrySet()) {
                TreeMap<String, Double> songNameRating = userEntry.getValue().getUserSongList();
                if (!songNameRating.containsKey(currentSongName)) {
                    songNameRating.put(currentSongName, Double.NaN);
                }
            }
        }
    }

    public void assertLoadedSongListContainsSongs(String[] selectedSongNames) {
        for (String userChoice : selectedSongNames) {
            if (!this.songList.containsKey(userChoice)) {
                throw new IllegalArgumentException("userChoice song must exist in input file.");
            }
        }
    }

    public void assertLoadedSongListContainsEnoughSongs(String[] userSongNamesSelection) {
        if (this.getSongList().size() < (userSongNamesSelection.length + 1)) {
            throw new IllegalArgumentException("Number of songs in the dataset is less than user choice size + 1");
        }
    }
}
