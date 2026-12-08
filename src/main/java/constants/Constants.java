package constants;

public final class Constants {
    //Paths
    public static final String BASE_PATH = "https://practicesoftwaretesting.com/";
    public static final String AUTH_LOGIN_PATH = "/auth/login";
    public static final String ADMIN_DASHBOARD_PATH = "/admin/dashboard";
    public static final String CUSTOMER_ACCOUNT_PATH = "/account";
    public static final String USER_LOGIN_API_PATH = "/users/login";
    public static final String INVALID_FORM_LOGIN_DATA_PROVIDERS_PATH =
            "dataproviders.InvalidLoginData#";
    public static final String USERS_TO_LOGIN_DATA_PROVIDERS_PATH =
            "dataproviders.UsersToLogin#";

    //Errors
    public static final String USERNAME_DOES_NOT_MATCH_ERROR =
            "Expected username doesn't match, it was: ";
    public static final String SESSION_DOES_NOT_MATCH_WITH_LOGIN_ERROR =
            "Session doesn't match with the login, please check";
    public static final String EXPECTED_URL_TO_BE_HOME_PAGE_ERROR =
            "Expected URL to be home page, but was: ";
    public static final String UNEXPECTED_ERROR_MESSAGE =
            "Unexpected error message state for scenario: ";
    public static final String RESPONSE_BODY_DOES_NOT_MATCH_ERROR =
            "Expected response body doesn't match, actual was: ";
    public static final String URL_NOT_PRESENT_ERROR =
            "Expected URL to be present, but was: ";
    public static final String ERROR_MESSAGE_NOT_OKAY =
            " error message is not okay or written as it should, it was: ";
}
