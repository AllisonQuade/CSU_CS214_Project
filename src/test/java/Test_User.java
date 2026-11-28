import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.io.IOException;

import org.junit.jupiter.api.Test;

public class Test_User {
    @Test
    public void test_UserConstructorNullName() {
        IllegalArgumentException e = assertThrows(
                IllegalArgumentException.class,
                () -> new data_User(null), "test_UserConstructorNullName did not return expected exception.");

        util_FormatOutput.printError(e.getMessage());
    }

    @Test
    public void test_UserConstructorEmptyName() {
        IllegalArgumentException e = assertThrows(
                IllegalArgumentException.class,
                () -> new data_User(""), "test_UserConstructorEmptyName did not return expected exception.");

        util_FormatOutput.printError(e.getMessage());
    }

    @Test
    public void test_NullSongNameParameter() {
        IllegalArgumentException e = assertThrows(
                IllegalArgumentException.class,
                () -> new data_User("AQ").addUserSongAndRating(null, 5.0),
                "test_NullSongNameParameter did not return expected exception.");

        util_FormatOutput.printError(e.getMessage());
    }

    @Test
    public void test_EmptySongNameParameter() {
        IllegalArgumentException e = assertThrows(
                IllegalArgumentException.class,
                () -> new data_User("AQ").addUserSongAndRating("", 5.0),
                "test_EmptySongNameParameter did not return expected exception.");

        util_FormatOutput.printError(e.getMessage());
    }

    @Test
    public void test_SongNameDuplicate() throws IOException {
        data_User user = new data_User("Randy");
        user.addUserSongAndRating("Hello", 2.0);

        IllegalArgumentException e = assertThrows(
                IllegalArgumentException.class,
                () -> user.addUserSongAndRating("Hello", 5.0),
                "test_SongNameDuplicate did not return expected exception.");

        util_FormatOutput.printError(e.getMessage());
    }

    @Test
    public void test_UserRatingUpperOOB() {
        IllegalArgumentException e = assertThrows(
                IllegalArgumentException.class,
                () -> new data_User("UserName").addUserSongAndRating("SongName", 6.0),
                "test_UserRatingUpperOOB did not return expected exception.");

        util_FormatOutput.printError(e.getMessage());
    }

    @Test
    public void test_UserRatingLowerOOB() {
        IllegalArgumentException e = assertThrows(
                IllegalArgumentException.class,
                () -> new data_User("UserName").addUserSongAndRating("SongName", 0.0),
                "test_UserRatingLowerOOB did not return expected exception.");

        util_FormatOutput.printError(e.getMessage());
    }

    @Test
    public void test_UserNameValidate() {
        assertEquals("UserName", new data_User("UserName").getUserName(),
                "test_UserNameValidate did not return expected exception.");
    }

    @Test
    public void test_SongListValidate() throws IOException {
        data_User user = new data_User("UserName");
        user.addUserSongAndRating("Song1", 3.0);
        assertEquals("Song1", user.getUserSongList().firstKey(),
                "test_SongListValidate did not return expected exception.");
    }
}
