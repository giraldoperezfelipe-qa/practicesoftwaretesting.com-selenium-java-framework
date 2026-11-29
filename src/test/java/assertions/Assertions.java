package assertions;

import java.util.Objects;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

public final class Assertions {
    public static void assertStringContainsOtherString
            (String stringThatContains, String stringToCompare, String errorMessage) {
        assertTrue(
                Objects
                        .requireNonNull(stringThatContains)
                        .contains(stringToCompare),
                errorMessage
        );
    }

    public static void assertStringEqualsOtherString(
            String firstString, String secondString, String errorMessage) {
        assertEquals(Objects.requireNonNull(firstString), secondString, errorMessage);
    }
}
