package assertions;

import java.util.Objects;
import java.util.function.Supplier;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

public final class Assertions {
    public static void assertStringContainsOtherString
            (String stringThatContains, String stringToCompare, Supplier<String> errorMessage) {
        assertTrue(
                Objects
                        .requireNonNull(stringThatContains)
                        .contains(stringToCompare),
                errorMessage
        );
    }

    //Use generic types in order to compare anything equal: String, int, etc
    public static <T> void assertEqualsValue
    (T expected, T actual, Supplier<String> errorMessage) {
        assertEquals(Objects.requireNonNull(expected), actual, errorMessage);
    }
}
