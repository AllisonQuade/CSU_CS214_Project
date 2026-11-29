import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.IOException;

import org.junit.jupiter.api.Test;

public class Test_service_UserSongCSVDataLoad {
    @Test
    public void inputfileEmpty() throws IOException {
        service_UserSongCSVDataLoad service_UserSongCSVDataLoad = new service_UserSongCSVDataLoad();
        IllegalArgumentException e = assertThrows(
                IllegalArgumentException.class,
                () -> service_UserSongCSVDataLoad.loadAndCleanAndProcessStringData(""));
        util_FormatOutput.printError(e.getMessage());
    }

    @Test
    public void inputfileNull() throws IOException {
        service_UserSongCSVDataLoad service_UserSongCSVDataLoad = new service_UserSongCSVDataLoad();

        IllegalArgumentException e = assertThrows(
                IllegalArgumentException.class,
                () -> service_UserSongCSVDataLoad.loadAndCleanAndProcessStringData(null));

        util_FormatOutput.printError(e.getMessage());
    }

    @Test
    void test_ProcessUserData_Add() throws IOException {
        service_UserSongCSVDataLoad userSongCSVDataLoadService = new service_UserSongCSVDataLoad();

        userSongCSVDataLoadService.processUserData("song1", "user1", 2.0);
        assertTrue(userSongCSVDataLoadService.getUserList().containsKey("user1"));

        data_User currUser = userSongCSVDataLoadService.getUserList().get("user1");
        assertEquals(1, currUser.getUserCount());
    }

    @Test
    void test_ProcessSongData_Add() throws IOException {
        service_UserSongCSVDataLoad userSongCSVDataLoadService = new service_UserSongCSVDataLoad();
        // TreeMap<String, Cs214Song> songList = new TreeMap<>();
        userSongCSVDataLoadService.processSongData("song1", 5);
        assertTrue(userSongCSVDataLoadService.getSongList().containsKey("song1"));
        data_Song currSong = userSongCSVDataLoadService.getSongList().get("song1");
        assertEquals(1, currSong.getNumberSongsOccured());
    }

    @Test
    public void test_DataCleaner() throws IOException {
        service_UserSongCSVDataLoad service_UserSongCSVDataLoad = new service_UserSongCSVDataLoad();

        service_UserSongCSVDataLoad.processSongData("song1", 3);
        service_UserSongCSVDataLoad.processSongData("song2", 3);
        service_UserSongCSVDataLoad.processUserData("song1", "invalidUser", 3);
        service_UserSongCSVDataLoad.processUserData("song2", "invalidUser", 3);

        service_UserSongCSVDataLoad.processSongData("song3", 2);
        service_UserSongCSVDataLoad.processSongData("song4", 5);
        service_UserSongCSVDataLoad.processUserData("song3", "validUser1", 2);
        service_UserSongCSVDataLoad.processUserData("song4", "validUser1", 5);

        service_UserSongCSVDataLoad.processSongData("song3", 4);
        service_UserSongCSVDataLoad.processSongData("song4", 3);
        service_UserSongCSVDataLoad.processUserData("song3", "validUser2", 4);
        service_UserSongCSVDataLoad.processUserData("song4", "validUser2", 3);

        service_UserSongCSVDataLoad.dataUserCleaner();

        assertFalse(service_UserSongCSVDataLoad.getUserList().containsKey("invalidUser"));
        assertTrue(service_UserSongCSVDataLoad.getUserList().containsKey("validUser1"));
        assertTrue(service_UserSongCSVDataLoad.getUserList().containsKey("validUser2"));
    }
}
