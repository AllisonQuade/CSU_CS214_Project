import java.io.IOException;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.NoSuchElementException;
import java.util.Set;
import java.util.TreeMap;
import java.util.TreeSet;

public class SongUserServicePA6 {
    service_UserSongCSVDataLoad fileService;
    service_SongSimilarity songSimilarityService;
    service_UserSimilarity userSimilarityService;
    service_UserRatingsAndPrediction userRatingsAndPredictionService;
    service_Clustering clusteringService;

    private String[] userSongNamesSelection;
    private int kNumberOfCentroids;

    private TreeMap<String, Double> candidateSongsWithBestDistance; // key = song name, value = best euclidean distance
    ArrayList<Map.Entry<String, Double>> sortByDistanceList;

    private void loadAndProcessDataPrediction(String inputFile, boolean dontAllowEmptyUserSongPredictionRatings)
            throws IOException {
        fileService = new service_UserSongCSVDataLoad();
        songSimilarityService = new service_SongSimilarity();
        userSimilarityService = new service_UserSimilarity();
        userRatingsAndPredictionService = new service_UserRatingsAndPrediction();

        fileService.loadAndCleanAndProcessFileData(inputFile);

        userSimilarityService.calcUserSimilarity(fileService.getUserList(), fileService.getMasterSongNameList());

        userRatingsAndPredictionService.predictMissingUserSongRating(dontAllowEmptyUserSongPredictionRatings,
                userSimilarityService.getSimilarUserList());
        userRatingsAndPredictionService.populateMissingRatingsWithPredictions(fileService.getUserList());
    }

    public void loadAndProcessDataUserClustering(String inputFile, String[] userSongSelection, int kNumOfCentorids)
            throws IOException { // PA5
        this.userSongNamesSelection = userSongSelection;

        validatekNumOfCentroids(kNumOfCentorids);
        this.kNumberOfCentroids = kNumOfCentorids;

        validateUserSongSelection();

        validateDuplicateUserSelection();

        loadAndProcessDataPrediction(inputFile, false);

        fileService.assertLoadedSongListContainsSongs(this.userSongNamesSelection);
        userRatingsAndPredictionService.replaceNaNWithWeightedAverageRating(fileService.getUserList(),
                fileService.getSongList());

        // Up until this point, I have only been working with users and song lists in
        // the userList tree map
        // Now move all data from userList.songList treemap into the
        // songList.songEnrichedRatings ArrayList
        userRatingsAndPredictionService.populateSongListRatingsFromUserSongList(fileService.getUserList(),
                fileService.getSongList());

        userRatingsAndPredictionService.removeOneDistinctRating(fileService.getUserList(), fileService.getSongList());
        fileService.assertLoadedSongListContainsEnoughSongs(this.userSongNamesSelection);
        userRatingsAndPredictionService.updateRunningMeanStandardDeviation(fileService.getSongList());
        userRatingsAndPredictionService.normalizeRatingWithSongs(fileService.getUserList(), fileService.getSongList());

        clusteringService = new service_Clustering(fileService.getSongList());
        clusteringService.proccessingClustering(userSongSelection, kNumberOfCentroids, false);
        findSimilarSongsToUserSelectionSongs();
    }

    private void validateUserSongSelection() {
        if (this.userSongNamesSelection.length < kNumberOfCentroids) {
            throw new IllegalArgumentException("Number of userSongNamesSelection (" + userSongNamesSelection.length
                    + ") needs to be greater than or equal to kNumberOfCentroids (" + kNumberOfCentroids + ").");
        }
    }

    public void validateDuplicateUserSelection() {
        Set<String> tempSet = new TreeSet<>(Arrays.asList(this.userSongNamesSelection));
        if (tempSet.size() != this.userSongNamesSelection.length) {
            throw new IllegalArgumentException("User choice song selections must be unique.");
        }
    }

    private void validatekNumOfCentroids(int kNumOfCentorids) {
        if (kNumOfCentorids < 1) {
            throw new IllegalArgumentException(
                    "kNumOfCentorids needs to be greater than 1. kNumOfCentorids = " + kNumOfCentorids);
        }
    }

    public void initializeSongsForDistances() {
        candidateSongsWithBestDistance = new TreeMap<>();
        for (String song : fileService.getMasterSongNameList()) {
            candidateSongsWithBestDistance.put(song, 0.0);
        }
    }

    public void findSimilarSongsToUserSelectionSongs() {
        initializeSongsForDistances();
        findCandidateSongWithBestDistance();

        List<String> songsToRemove = Arrays.asList(this.userSongNamesSelection);
        candidateSongsWithBestDistance.keySet().removeAll(songsToRemove);

        candidateSongsWithBestDistance.values().removeIf(value -> value == 0.0);

        populateBestSongDistances();
    }

    private void findCandidateSongWithBestDistance() {
        for (String userLikedSong : this.userSongNamesSelection) {
            data_Cluster cluster = findClusterForSong(userLikedSong);

            getDistanceOfAllSongsInCluster(userLikedSong, cluster);
        }
    }

    private void getDistanceOfAllSongsInCluster(String userLikedSong, data_Cluster cluster) {
        data_Song userLikedSongObject = fileService.getSongList().get(userLikedSong);
        ArrayList<Double> userLikedSongObjectNormRating = userLikedSongObject.getNormalizedRatings();

        for (String clusterSong : cluster.getSongs()) {
            if (!clusterSong.equals(userLikedSong)) {
                data_Song clusterSongObject = fileService.getSongList().get(clusterSong);

                double distance = 1.0 / songSimilarityService.calcEuclideanDistance(
                        clusterSongObject.getNormalizedRatings(), userLikedSongObjectNormRating);

                if (distance > candidateSongsWithBestDistance.get(clusterSong)) {
                    candidateSongsWithBestDistance.replace(clusterSong, distance);
                }
            }
        }
    }

    private void populateBestSongDistances() {
        // https://sentry.io/answers/how-to-sort-a-map-key-value-by-values-in-java/

        sortByDistanceList = new ArrayList<>(candidateSongsWithBestDistance.entrySet());
        sortByDistanceList.sort(Map.Entry.comparingByValue(Comparator.reverseOrder()));
    }

    private data_Cluster findClusterForSong(String userLikedSong) {
        for (data_Cluster cluster : clusteringService.getClusterList()) {
            if (cluster.getSongs().contains(userLikedSong)) {
                return cluster;
            }
        }
        throw new NoSuchElementException("No cluster contains song \"" + userLikedSong + "\"");
    }

    /**
     * Validate output arguments.
     * 
     * @param outputFile Output CSV file path.
     */
    public void validateArguments(String outputFile) {
        if (util_FormatOutput.isNullOrEmpty(outputFile)) {
            throw new IllegalArgumentException("Output file is required and must contain a file name.");
        }

        if (fileService.getUserList() == null) {
            throw new IllegalArgumentException("songs parameter required.");
        }
    }

    public void outputUserChoiceRecommendations(String outputFile) throws IOException {
        validateArguments(outputFile);
        service_CSVPrinter printerService = null;

        try {
            printerService = new service_CSVPrinter(outputFile);
            int songPrintCount = 0;
            for (Map.Entry<String, Double> song : this.sortByDistanceList) {
                if (songPrintCount++ > 20) {
                    break;
                }

                Object[] values = { song.getKey() };
                printerService.printRecord(values);
            }
        } finally {
            if (printerService != null) {
                printerService.closeCSVFile();
            }
        }
    }
}