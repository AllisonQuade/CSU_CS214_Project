import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.IOException;
import java.util.List;

import org.junit.jupiter.api.Test;

public class Test_service_Clustering {
    
    @Test
    public void test_initializeKCentroids() throws IOException {
        service_UserSongCSVDataLoad userSongCSVDataLoadService = new service_UserSongCSVDataLoad();
        
        userSongCSVDataLoadService.processSongData("song1", 1);
        userSongCSVDataLoadService.processSongData("song1", 2);
        userSongCSVDataLoadService.processSongData("song2", 5);
        userSongCSVDataLoadService.processSongData("song3", 3);

        service_Clustering clusteringService = new service_Clustering(userSongCSVDataLoadService.getSongList());

        String[] selectionExample = { "song1", "song2" };
        clusteringService.initializeKCentroids(selectionExample);
        List<data_Cluster> clusterExample = clusteringService.getClusterList();
        assertEquals(2, clusterExample.size());
    }

    @Test
    public void test_UserChoiceValidationCheck() throws IOException {
        service_UserSongCSVDataLoad userSongCSVDataLoadService = new service_UserSongCSVDataLoad();

                  String userChoiceValidationCheckTest = 
                "song1,user1,3\r\n"
                + 
                "song2,user1,2\r\n"
                +
                "song1,user2,4\r\n"
                +
                "song2,user2,2\r\n"
                +
                "song3,user3,4\r\n";

        userSongCSVDataLoadService.loadAndCleanAndProcessStringData(userChoiceValidationCheckTest);
        
        service_Clustering clusterService = new service_Clustering(userSongCSVDataLoadService.getSongList());
  
        String[] selection = new String[] { "song1", "song2" };

        clusterService.initializeKCentroids(selection);
        data_Cluster choice = clusterService.getClusterList().get(0);
        data_Cluster choice1 = clusterService.getClusterList().get(1);

        choice.getSongs().add("song1");
        choice1.getSongs().add("song2");
        choice1.getSongs().add("song3");

        clusterService.UserChoiceValidationCheck(selection);
        assertTrue(choice.getSongs().isEmpty());
        assertEquals(2, choice1.getSongs().size());
    }

     @Test
    public void test_emptyClusterAndUserChoiceValidationCheck() throws IOException {
        service_UserSongCSVDataLoad userSongCSVDataLoadService = new service_UserSongCSVDataLoad();
        service_Clustering clusterService = new service_Clustering(userSongCSVDataLoadService.getSongList());
        SongUserServicePA5 songUserServicePA5 = new SongUserServicePA5();

        userSongCSVDataLoadService.processSongData("song1", 4);
        userSongCSVDataLoadService.processSongData("song2", 3);
        userSongCSVDataLoadService.processSongData("song3", 2);

        String[] userChoicesExample = { "song1", "song2" };

        songUserServicePA5.setUserSongNamesSelection(userChoicesExample);
        clusterService.initializeKCentroids(userChoicesExample);

        clusterService.getClusterList().get(0).getSongs().add("song1");
        clusterService.getClusterList().get(0).getSongs().add("song3");

        assertDoesNotThrow(() -> clusterService.emptyClusterAndUserChoiceValidationCheck(userChoicesExample));
    }

        @Test
    public void test_removeUserChoiceSongsFromRecommendation() throws IOException {
        service_UserSongCSVDataLoad userSongCSVDataLoadService = new service_UserSongCSVDataLoad();
        service_Clustering clusterService = new service_Clustering(userSongCSVDataLoadService.getSongList());
        SongUserServicePA5 songUserServicePA5 = new SongUserServicePA5();

        userSongCSVDataLoadService.processSongData("song1", 4);
        userSongCSVDataLoadService.processSongData("song2", 3);
        userSongCSVDataLoadService.processSongData("song3", 2);
        songUserServicePA5.setUserSongNamesSelection(new String[] { "song1", "song2" });
        clusterService.initializeKCentroids(new String[] { "song1", "song2" });
        data_Cluster cluster1 = clusterService.getClusterList().get(0);
        data_Cluster cluster2 = clusterService.getClusterList().get(1);
        cluster1.getSongs().add("song1");
        cluster1.getSongs().add("song3");
        cluster2.getSongs().add("song3");
        clusterService.removeUserChoiceSongsFromRecommendation();
        assertFalse(cluster1.getSongs().contains("song1"));
        assertTrue(cluster1.getSongs().contains("song3"));
        assertEquals(1, cluster1.getSongs().size());
        assertEquals(1, cluster2.getSongs().size());
    }
}
