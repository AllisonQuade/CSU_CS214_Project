import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.TreeMap;
import java.util.TreeSet;

public class service_UserRatingsAndPrediction {
    public TreeMap<String, Double> userSongRatingPredictions = new TreeMap<>();

    public TreeMap<String, Double> getUserSongRatingPredictions() {
        return userSongRatingPredictions;
    }

//#region userService
    /**
     * Removes invalid users from data.
     * Removes invalid user song from master song lsit if song only belonged to
     * invalid user.
     * 
     * @throws IOException If unable to clean data.
     */
    public void dataUserCleaner(TreeMap<String, data_User> userList, List<String> masterSongNameList) throws IOException {
        List<String> invalidUsers = new ArrayList<>();

        Set<String> validUserSongs = new TreeSet<>();
        Set<String> invalidUserSongs = new TreeSet<>();

        for (Map.Entry<String, data_User> userEntry : userList.entrySet()) { // stepthrough users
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
        masterSongNameList.removeAll(invalidUserSongs);

        for (String user : invalidUsers) {
            userList.remove(user);
        }

        validateCooperativeUsers(userList);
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
    public void validateCooperativeUsers(TreeMap<String, data_User> userList) {
        if (userList.size() <= 1) {
            throw new IllegalArgumentException("at least two cooperative users are required for song similarity");
        }
    }
//#endregion userService

    /**
     * Predict a target user's empty rating based on the most similar users rating
     */
    public void predictMissingUserSongRating(boolean dontAllowEmptyUserSongPredictionRatings,
            TreeMap<data_User, TreeMap<Double, data_User>> similarUserList) {

        this.userSongRatingPredictions = new TreeMap<>();

        // targetUser: User that is missing rating data.
        // otherUser: user that is the closest in similarity to targetUser.

        // Loop through all users as targets
        for (Map.Entry<data_User, TreeMap<Double, data_User>> userEntry : similarUserList.entrySet()) {
            TreeMap<String, Double> songListUser1 = userEntry.getKey().getUserSongList();

            predictTargetUserSongRatings(userEntry, songListUser1);

        }
        if (dontAllowEmptyUserSongPredictionRatings && userSongRatingPredictions.size() == 0) {
            throw new IllegalArgumentException("All users rated all songs. No predictions needed.");
        }
    }

    private void predictTargetUserSongRatings(Map.Entry<data_User, TreeMap<Double, data_User>> userEntry,
            TreeMap<String, Double> songListUser1) {
        // Loop through target users songs
        for (Map.Entry<String, Double> songEntry : songListUser1.entrySet()) {
            if (Double.isNaN(songEntry.getValue())) {
                String key = songEntry.getKey() + "," + userEntry.getKey().getUserName();

                double predictedRating = calculatePredictedRating(userEntry, songEntry);

                this.userSongRatingPredictions.put(key, predictedRating);
            }
        }
    }

    private double calculatePredictedRating(Map.Entry<data_User, TreeMap<Double, data_User>> userEntry,
            Map.Entry<String, Double> songEntry) {
        double predictedRating = Double.NaN;

        // Loop through target user similar user list
        for (Map.Entry<Double, data_User> similarUserEntry : userEntry.getValue().entrySet()) {
            // get most similar user (other user) and check to see if they rated
            // targetuser's song
            TreeMap<String, Double> songListUser2 = similarUserEntry.getValue().getUserSongList();
            Double user2SongRating = songListUser2.get(songEntry.getKey());

            if (!user2SongRating.isNaN()) { // checks if valid rating
                double otherUserNormalizedRating = similarUserEntry.getValue().getSongNormalizedRating(user2SongRating);

                // de-normalizing predicted rating
                predictedRating = otherUserNormalizedRating * userEntry.getKey().getStandardDeviation()
                        + userEntry.getKey().getRunningMean();

                predictedRating = Math.round(predictedRating);

                break;
            }
        }

        if (!Double.isNaN(predictedRating)) {
            predictedRating = Math.max(1.0, Math.min(5.0, predictedRating));
        }

        return predictedRating;
    }

    public void populateMissingRatingsWithPredictions(TreeMap<String, data_User> userList) {
        // Update user predicted ratings
        for (Map.Entry<String, Double> userPredictedEntry : this.getUserSongRatingPredictions()
                .entrySet()) {
            // go through each predicted rating, update actual user rating with predicted
            Double predictedRating = userPredictedEntry.getValue();
            String[] keys = userPredictedEntry.getKey().split(",");
            userList.get(keys[1]).getUserSongList().put(keys[0], predictedRating);

            // this.songList.get(keys[0]).addPredictedRating(predictedRating); // WRONG, is
            // adding rating then predicted
        }
    }

    public void replaceNaNWithWeightedAverageRating(TreeMap<String, data_User> userList,
            TreeMap<String, data_Song> songList) throws IOException {
        // update NaN ratings with weighted average ratings
        for (Map.Entry<String, data_User> aUserEntry : userList.entrySet()) {
            TreeMap<String, Double> userSongList = aUserEntry.getValue().getUserSongList();

            for (Map.Entry<String, Double> aSongEntry : userSongList.entrySet()) {
                if (aSongEntry.getValue().isNaN()) { // if predicted rating NaN, calculate weighted average
                    Double unpredicted = calculateWeightedAverage(aUserEntry.getValue(),
                            songList.get(aSongEntry.getKey()));

                    aSongEntry.setValue(unpredicted);
                }
            }
        }
    }

    public Double calculateWeightedAverage(data_User user, data_Song song) {
        double songMean = song.getRunningMean();
        double userMean = user.getRunningMean();
        int numSongRatings = song.getRatingsCount();
        int numUserRatings = user.getSongRatingCount();

        double unpredicted = Math
                .round((songMean * numSongRatings + userMean * numUserRatings) / (numSongRatings + numUserRatings));
        return unpredicted;
    }

    public void populateSongListRatingsFromUserSongList(TreeMap<String, data_User> userList,
            TreeMap<String, data_Song> songList) {
        for (Map.Entry<String, data_User> userEntry : userList.entrySet()) {
            TreeMap<String, Double> songUserList = userEntry.getValue().getUserSongList();
            for (Map.Entry<String, Double> songUserListEntry : songUserList.entrySet()) {
                ArrayList<Double> predictedRatings = songList.get(songUserListEntry.getKey())
                        .getSongEnrichedRatings();
                predictedRatings.add(songUserListEntry.getValue());
            }

        }
    }

    public void removeOneDistinctRating(TreeMap<String, data_User> userList, TreeMap<String, data_Song> songList) {
        ArrayList<String> removeSongs = new ArrayList<>();
        for (Map.Entry<String, data_Song> songListEntry : songList.entrySet()) {
            Set<Double> tempSet = new TreeSet<>(songListEntry.getValue().getSongEnrichedRatings());
            if (tempSet.size() == 1) {
                // this song has same rating across all users, remove from user songList
                for (Map.Entry<String, data_User> userListEntry : userList.entrySet()) {
                    userListEntry.getValue().getUserSongList().remove(songListEntry.getKey());
                    removeSongs.add(songListEntry.getKey());
                }
            }
        }
        for (String song : removeSongs) {
            songList.remove(song);
        }
    }

    public void updateRunningMeanStandardDeviation(TreeMap<String, data_Song> songList) {
        for (Map.Entry<String, data_Song> songEntry : songList.entrySet()) {
            songEntry.getValue().calculateRunningMeanAndStandardDeviation(
                    new ArrayList<>(songEntry.getValue().getSongEnrichedRatings()));
        }
    }

    // Updating songList ArrayList<Double> normalizedRating with all song ratings
    // normalized rating
    public void normalizeRatingWithSongs(TreeMap<String, data_User> userList, TreeMap<String, data_Song> songList)
            throws IOException {
        for (Map.Entry<String, data_Song> songEntry : songList.entrySet()) {
            data_Song song = songEntry.getValue();
            song.getNormalizedRatings().clear();

            for (Map.Entry<String, data_User> userEntry : userList.entrySet()) {
                Double rating = userEntry.getValue().getUserSongList().get(songEntry.getKey());
                if (rating == null || rating.isNaN()) {
                    rating = 0.0;
                }
                song.addNormalizedRatings(song.getSongNormalizedRating(rating));
            }
        }
    }
}
