import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.IOException;
import java.util.ArrayList;
import org.junit.jupiter.api.Test;

public class Test_service_UserRatingsAndPredictions {
    @Test
    public void test_NaNReplace() throws IOException {
        service_UserSongCSVDataLoad userSongCSVDataLoadService = new service_UserSongCSVDataLoad();
        service_UserRatingsAndPrediction userRatingsAndPredictionService = new service_UserRatingsAndPrediction();

        userSongCSVDataLoadService.processSongData("song1", Double.NaN);
        userSongCSVDataLoadService.processSongData("song2", 3);
        userSongCSVDataLoadService.processUserData("song1", "user1", Double.NaN);
        userSongCSVDataLoadService.processUserData("song2", "user1", 3);

        userRatingsAndPredictionService.replaceNaNWithWeightedAverageRating(userSongCSVDataLoadService.getUserList(),
                userSongCSVDataLoadService.getSongList());
        data_User q = userSongCSVDataLoadService.getUserList().get("user1");
        Double newq = q.getUserSongList().get("song2");

        assertNotNull(newq);
    }

    @Test
    public void test_removeOneDistinctRating() throws IOException {
        service_UserSongCSVDataLoad userSongCSVDataLoadService = new service_UserSongCSVDataLoad();
        service_UserRatingsAndPrediction userRatingsAndPredictionService = new service_UserRatingsAndPrediction();
        SongUserServicePA5 PA5 = new SongUserServicePA5();

        userSongCSVDataLoadService.processSongData("song1", 3);
        userSongCSVDataLoadService.processSongData("song1", 3);
        userSongCSVDataLoadService.processSongData("song2", 1);
        userSongCSVDataLoadService.processSongData("song2", 2);
        userSongCSVDataLoadService.processSongData("song3", 4);
        userSongCSVDataLoadService.processSongData("song3", 3);

        userSongCSVDataLoadService.processUserData("song1", "user1", 3);
        userSongCSVDataLoadService.processUserData("song2", "user1", 1);
        userSongCSVDataLoadService.processUserData("song3", "user1", 4);
        userSongCSVDataLoadService.processUserData("song1", "user2", 3);
        userSongCSVDataLoadService.processUserData("song2", "user2", 2);
        userSongCSVDataLoadService.processUserData("song3", "user2", 3);

        userSongCSVDataLoadService.getSongList().get("song1").getSongEnrichedRatings().add(3.0);
        userSongCSVDataLoadService.getSongList().get("song1").getSongEnrichedRatings().add(3.0);
        userSongCSVDataLoadService.getSongList().get("song2").getSongEnrichedRatings().add(1.0);
        userSongCSVDataLoadService.getSongList().get("song2").getSongEnrichedRatings().add(2.0);
        userSongCSVDataLoadService.getSongList().get("song3").getSongEnrichedRatings().add(4.0);
        userSongCSVDataLoadService.getSongList().get("song3").getSongEnrichedRatings().add(3.0);

        PA5.setUserSongNamesSelection(new String[] { "song2" });
        userRatingsAndPredictionService.removeOneDistinctRating(userSongCSVDataLoadService.getUserList(),
                userSongCSVDataLoadService.getSongList());
        assertFalse(userSongCSVDataLoadService.getSongList().containsKey("song1"));
        assertTrue(userSongCSVDataLoadService.getSongList().containsKey("song2"));
        assertTrue(userSongCSVDataLoadService.getSongList().containsKey("song3"));
        assertFalse(userSongCSVDataLoadService.getUserList().get("user1").getUserSongList().containsKey("song1"));
        assertFalse(userSongCSVDataLoadService.getUserList().get("user2").getUserSongList().containsKey("song1"));
    }

    @Test
    public void test_updateRunningMeanStandardDeviation() throws IOException {
        service_UserSongCSVDataLoad userSongCSVDataLoadService = new service_UserSongCSVDataLoad();
        service_UserRatingsAndPrediction userRatingsAndPredictionService = new service_UserRatingsAndPrediction();

        userSongCSVDataLoadService.processSongData("song1", 2);
        userSongCSVDataLoadService.processSongData("song2", 5);

        userSongCSVDataLoadService.getSongList().get("song1").getSongEnrichedRatings().add(2.0);
        userSongCSVDataLoadService.getSongList().get("song1").getSongEnrichedRatings().add(3.0);
        userSongCSVDataLoadService.getSongList().get("song2").getSongEnrichedRatings().add(4.0);
        userSongCSVDataLoadService.getSongList().get("song2").getSongEnrichedRatings().add(4.0);

        userRatingsAndPredictionService.updateRunningMeanStandardDeviation(userSongCSVDataLoadService.getSongList());
        data_Song song1 = userSongCSVDataLoadService.getSongList().get("song1");
        data_Song song2 = userSongCSVDataLoadService.getSongList().get("song2");

        assertEquals(2.5, song1.getRunningMean());
        assertTrue(song1.getStandardDeviation() > 0);
        assertEquals(4.0, song2.getRunningMean());
        assertEquals(0.0, song2.getStandardDeviation());
    }

    @Test
    public void test_populateSongListRatingsFromUserSongList() throws IOException {
        service_UserSongCSVDataLoad userSongCSVDataLoadService = new service_UserSongCSVDataLoad();
        service_UserRatingsAndPrediction userRatingsAndPredictionService = new service_UserRatingsAndPrediction();

        userSongCSVDataLoadService.processSongData("song1", 4);
        userSongCSVDataLoadService.processSongData("song2", 2);
        userSongCSVDataLoadService.processUserData("song1", "user1", 4);
        userSongCSVDataLoadService.processUserData("song2", "user1", 2);
        userSongCSVDataLoadService.processUserData("song1", "user2", 3);
        userRatingsAndPredictionService.populateSongListRatingsFromUserSongList(userSongCSVDataLoadService.getUserList(), userSongCSVDataLoadService.getSongList());
        ArrayList<Double> song1 = userSongCSVDataLoadService.getSongList().get("song1").getSongEnrichedRatings();
        ArrayList<Double> song2 = userSongCSVDataLoadService.getSongList().get("song2").getSongEnrichedRatings();
        assertEquals(2, song1.size());
        assertTrue(song1.contains(4.0));
        assertTrue(song1.contains(3.0));
        assertEquals(1, song2.size());
        assertTrue(song2.contains(2.0));
    }
}
