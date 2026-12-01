package dataproviders;

import helpers.GetConfigProperties;
import models.User;
import org.junit.jupiter.params.provider.Arguments;

import java.util.stream.Stream;

import static constants.Constants.ADMIN_DASHBOARD_PATH;
import static constants.Constants.CUSTOMER_ACCOUNT_PATH;

public final class UsersToLogin {
    private UsersToLogin() {
    }

    private static User load(String alias) {
        String prefix = "user." + alias + ".";
        return new User(
                GetConfigProperties.get(prefix + "name"),
                GetConfigProperties.get(prefix + "role"),
                GetConfigProperties.get(prefix + "email"),
                GetConfigProperties.get(prefix + "password"));
    }

    public static User adminCredentials() {
        return load("admin");
    }

    public static User customerCredentials() {
        return load("customer");
    }

    public static Stream<Arguments> getUsersToTest() {
        return Stream.of(
                Arguments.of(adminCredentials()),
                Arguments.of(customerCredentials())
        );
    }

    public static Stream<Arguments> getUsersToTestAndExpectedPath() {
        return Stream.of(
                Arguments.of(adminCredentials(), ADMIN_DASHBOARD_PATH),
                Arguments.of(customerCredentials(), CUSTOMER_ACCOUNT_PATH)
        );
    }
}