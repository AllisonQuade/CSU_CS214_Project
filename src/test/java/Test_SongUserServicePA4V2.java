import static org.junit.jupiter.api.Assertions.assertEquals;

import java.io.File;
import java.io.IOException;

import org.junit.jupiter.api.Test;

public class Test_SongUserServicePA4V2 {
    //This test was to test the PA4 -u option which is no longer called
    // @Test
    // public void test_OutputFileSuccess() throws IOException {
    // String outputFileName = "output.csv";
    // File file = new File(outputFileName);
    // if (file.exists()) { // Delete file if it exists
    // file.delete();
    // }
    // SongUserServicePA4V2 SongUserServicePA4V2 = new SongUserServicePA4V2();
    // SongUserServicePA4V2.outputUsersSongsRatingsCSV("database/files/testfiles/PA4tests/PA4_file4.csv");
    // SongUserServicePA4V2.outputUsersSongsRatingsCSV(outputFileName);
    // assertEquals(true, file.exists(), "test_OutputFileSuccess did not return
    // expected exception.");
    // }

    @Test
    public void test_OutputFileSuccess() throws IOException {
        SongUserServicePA4V2 SongUserServicePA4V2 = new SongUserServicePA4V2();

        String outputFileName = "database/files/testfiles/PA4tests/PA4OutputSuccess_output.csv";
        File file = new File(outputFileName);
        if (file.exists()) { // Delete file if it exists
            file.delete();
        }

        SongUserServicePA4V2.loadAndProcessDataPrediction("database/files/testfiles/PA4tests/PA4OutputSuccess_input.csv", false);
        SongUserServicePA4V2.outputUsersSongsRatingPredictionsCSV(outputFileName);
        assertEquals(true, file.exists(), "test_OutputFileSuccess did not return expected exception.");
    }
}
