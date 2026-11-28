import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;

import java.io.IOException;

import org.junit.jupiter.api.Test;

public class Test_service_UserSimilarity {
    @Test
    public void test_calcSimilarity() throws IOException {
        service_UserSongCSVDataLoad userSongCSVDataLoadService = new service_UserSongCSVDataLoad();
        service_UserSimilarity userSimilarityService = new service_UserSimilarity();

        userSongCSVDataLoadService.processUserData("song1", "user1", 5);
        userSongCSVDataLoadService.processUserData("song2", "user1", 2);
        userSongCSVDataLoadService.processUserData("song1", "user2", 1);
        userSongCSVDataLoadService.processUserData("song2", "user2", 4);

        userSongCSVDataLoadService.getMasterSongNameList().add("song1");
        userSongCSVDataLoadService.getMasterSongNameList().add("song2");

        userSimilarityService.calcUserSimilarity(userSongCSVDataLoadService.getUserList(),
                userSongCSVDataLoadService.getMasterSongNameList());

        Double[][] exampleMatrix = userSimilarityService.getUserSimilarityMatrix();

        assertEquals(2, exampleMatrix.length);
        assertEquals(2, exampleMatrix[0].length);
        assertNotNull(exampleMatrix[0][1]);
    }

    // @Test
    // public void test_initilizeSimilarUserListKey_noUser() {
    // service_UserSongCSVDataLoad userSongCSVDataLoadService = new
    // service_UserSongCSVDataLoad();
    // service_UserSimilarity userSimilarityService = new service_UserSimilarity();

    // userSimilarityService.initilizeSimilarUserListKey(userSongCSVDataLoadService.getUserList());

    // assertNotNull(userSongCSVDataLoadService.getUserList());
    // assertTrue(userSongCSVDataLoadService.getUserList().isEmpty());
    // }
}
