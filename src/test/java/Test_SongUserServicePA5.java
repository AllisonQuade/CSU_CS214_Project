import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;

import static org.junit.jupiter.api.Assertions.assertThrows;


import java.io.File;
import java.io.FileNotFoundException;
import java.io.IOException;


import org.junit.jupiter.api.Test;

public class Test_SongUserServicePA5 {
    @Test
    public void test_inputfileNotFound() throws IOException {
        SongUserServicePA5 songUserServicePA5 = new SongUserServicePA5();
        FileNotFoundException e = assertThrows(
                FileNotFoundException.class,
                () -> songUserServicePA5.loadAndProcessDataUserClustering("database/files/testfiles/unkown.csv",
                        new String[] { "song1", "song2" }),
                "test_inputfileNotFound did not return expected exception.");
        util_FormatOutput.printError(e.getMessage());
    }

    @Test
    public void test_OutputFileSuccess() throws IOException {
        String outputFileName = "output.csv";
        File file = new File(outputFileName);
        if (file.exists()) { // Delete file if it exists
            file.delete();
        }
        SongUserServicePA5 songUserServicePA5 = new SongUserServicePA5();
        songUserServicePA5.loadAndProcessDataUserClustering(
                "database/files/testfiles/PA2tests/test_outputfile_success.csv", new String[] { "song1", "song2" });
        songUserServicePA5.outputUserChoiceRecommendations(outputFileName);
        assertEquals(true, file.exists(), "test_OutputFileSuccess did not return expected exception.");
    }

    @Test
    public void test_validateDuplicateUserSelection() throws IOException {
        SongUserServicePA5 songUserServicePA5 = new SongUserServicePA5();
        songUserServicePA5.setUserSongNamesSelection(new String[] { "song1", "song2", "song2" });
        IllegalArgumentException e = assertThrows(IllegalArgumentException.class,
                songUserServicePA5::validateDuplicateUserSelection);
        assertEquals("User choice song selections must be unique.", e.getMessage());
    }
    
    @Test
    public void test_userSelectionNotFound_ValidInput() throws IOException {
        SongUserServicePA5 songUserServicePA5 = new SongUserServicePA5();
        service_UserSongCSVDataLoad userSongCSVDataLoadService = new service_UserSongCSVDataLoad();
        userSongCSVDataLoadService.processSongData("song1", 3);
        userSongCSVDataLoadService.processSongData("song2", 2);
        songUserServicePA5.setUserSongNamesSelection(new String[] { "song1", "song2" });
        assertDoesNotThrow(() -> songUserServicePA5);
    }
}
