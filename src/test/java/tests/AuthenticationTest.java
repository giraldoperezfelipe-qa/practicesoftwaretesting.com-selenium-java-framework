package tests;

import driver.BaseTest;
import helpers.HttpResponseListener;
import models.User;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import pages.AuthenticationPage;
import pages.HomePage;
import pages.components.NavigationMenu;
import testdata.models.invalidloginscenarios.InvalidLoginScenario;

import static assertions.Assertions.*;
import static constants.Constants.*;
import static helpers.GetConfigProperties.getApiUrl;
import static org.junit.jupiter.api.Assertions.assertTrue;

public class AuthenticationTest extends BaseTest {
    private HomePage homePage;
    private AuthenticationPage authenticationPage;
    private NavigationMenu navigationMenu;

    @BeforeEach
    void initPages() {
        homePage = new HomePage(driver());
        authenticationPage = new AuthenticationPage(driver());
        navigationMenu = new NavigationMenu(driver());
    }

    private String loginUserUsingAPIAndRetrieveSessionToken
            (User user, String basePath) {
        String sessionToken = homePage.loginByAPIAndRetrieveSessionToken(user);
        homePage.goToHomePage();
        homePage.setSessionTokenInBrowser(sessionToken);
        homePage.goToBasePageWithPath(basePath);

        return sessionToken;
    }

    private HttpResponseListener goToLoginFormAndFillIt
            (InvalidLoginScenario invalidLoginScenario) {
        homePage.goToHomePage();
        navigationMenu.clickLoginButton();

        authenticationPage.waitForLoginFormToBeVisible();
        assertStringContainsOtherString(
                getCurrentURL(),
                AUTH_LOGIN_PATH,
                () -> URL_NOT_PRESENT_ERROR + getCurrentURL()
        );

        HttpResponseListener httpResponseListener = null;
        if (invalidLoginScenario.responseCode != null) {
            httpResponseListener =
                    new HttpResponseListener(driver(), getApiUrl() + USER_LOGIN_API_PATH);
        }

        authenticationPage.fillAndSendLoginForm(invalidLoginScenario.email, invalidLoginScenario.password);

        return httpResponseListener;
    }

    //Run tests for each position of the stream
    @DisplayName("Login process as: ")
    @ParameterizedTest(name = "{0}")
    //Receive the test data from the previous stream
    @MethodSource(USERS_TO_LOGIN_DATA_PROVIDERS_PATH + "getUsersToTestAndExpectedPath")
    public void doLoginProcessWithUsers(User user, String expectedPath) {
        loginUserUsingAPIAndRetrieveSessionToken(user, expectedPath);

        navigationMenu.waitForUsernameInMenuToBeVisible();
        String retrievedUsername = navigationMenu.retrieveUsernameInMenu();

        assertStringContainsOtherString(
                getCurrentURL(),
                expectedPath,
                () -> URL_NOT_PRESENT_ERROR + getCurrentURL()
        );

        assertEqualsValue(
                user.name(),
                retrievedUsername,
                () -> USERNAME_DOES_NOT_MATCH_ERROR + retrievedUsername
        );
    }

    @DisplayName("Invalid scenario: ")
    @ParameterizedTest(name = "{0}")
    @MethodSource(INVALID_FORM_LOGIN_DATA_PROVIDERS_PATH + "onlyEmailScenarios")
    public void checkLoginFormWithOnlyEmailScenarios(InvalidLoginScenario invalidLoginScenario) {
        goToLoginFormAndFillIt(invalidLoginScenario);

        authenticationPage.waitForEmailErrorMessageToBeVisible();

        assertTrue(
                authenticationPage.compareErrorMessageForEmailOrPasswordOrBothError(
                        invalidLoginScenario.emailError,
                        null,
                        null,
                        "email"
                ), () ->
                        "Email" + ERROR_MESSAGE_NOT_OKAY + authenticationPage.getEmailErrorMessage()
        );
    }

    @DisplayName("Invalid scenario: ")
    @ParameterizedTest(name = "{0}")
    @MethodSource(INVALID_FORM_LOGIN_DATA_PROVIDERS_PATH + "onlyPasswordScenarios")
    public void checkLoginFormWithOnlyPasswordScenarios(InvalidLoginScenario invalidLoginScenario) {
        goToLoginFormAndFillIt(invalidLoginScenario);

        authenticationPage.waitForPasswordErrorMessageToBeVisible();

        assertTrue(
                authenticationPage.compareErrorMessageForEmailOrPasswordOrBothError(
                        null,
                        invalidLoginScenario.passwordError,
                        null,
                        "password"
                ), () ->
                        "Password" + ERROR_MESSAGE_NOT_OKAY + authenticationPage.getPasswordErrorMessage()
        );
    }

    @DisplayName("Invalid scenario: ")
    @ParameterizedTest(name = "{0}")
    @MethodSource(INVALID_FORM_LOGIN_DATA_PROVIDERS_PATH + "sharedScenarios")
    public void checkLoginFormWithSharedScenarios(InvalidLoginScenario invalidLoginScenario) {
        HttpResponseListener httpResponseListener =
                goToLoginFormAndFillIt(invalidLoginScenario);

        authenticationPage.syncLoginErrorStates(
                invalidLoginScenario.emailError != null,
                invalidLoginScenario.passwordError != null,
                invalidLoginScenario.loginError != null
        );

        if (httpResponseListener != null) {
            int responseCode = httpResponseListener.getStatusCode();
            String responseBody = httpResponseListener.getResponseBody();
            assertEqualsValue(
                    invalidLoginScenario.responseCode,
                    responseCode,
                    () -> "Expected login to fail with code 401, actual was: " + responseCode
                            + ". Please check the request for: " + USER_LOGIN_API_PATH
            );
            assertEqualsValue(
                    "{\"error\":\"Unauthorized\"}",
                    responseBody,
                    () -> RESPONSE_BODY_DOES_NOT_MATCH_ERROR + responseBody
            );
        }

        assertTrue(
                authenticationPage.compareErrorMessageForEmailOrPasswordOrBothError(
                        invalidLoginScenario.emailError,
                        invalidLoginScenario.passwordError,
                        invalidLoginScenario.loginError,
                        "login"
                ), () ->
                        UNEXPECTED_ERROR_MESSAGE + invalidLoginScenario.title
        );
    }

    @DisplayName("Going to the home tab maintains the session: ")
    @ParameterizedTest(name = "{0}")
    @MethodSource(USERS_TO_LOGIN_DATA_PROVIDERS_PATH + "getUsersToTestAndExpectedPath")
    public void goingToHomeTabMaintainsTheSession(User user, String expectedPath) {
        String loginSessionToken = loginUserUsingAPIAndRetrieveSessionToken(user, expectedPath);
        navigationMenu.clickHomeTab();

        navigationMenu.waitForUsernameInMenuToBeVisible();
        String retrievedSessionToken = homePage.getSessionTokenFromBrowser();
        String retrievedUsername = navigationMenu.retrieveUsernameInMenu();

        assertEqualsValue(
                BASE_PATH,
                getCurrentURL(),
                () -> EXPECTED_URL_TO_BE_HOME_PAGE_ERROR + getCurrentURL()
        );

        assertEqualsValue(
                loginSessionToken,
                retrievedSessionToken,
                () -> SESSION_DOES_NOT_MATCH_WITH_LOGIN_ERROR
        );

        assertEqualsValue(
                user.name(),
                retrievedUsername,
                () -> USERNAME_DOES_NOT_MATCH_ERROR + retrievedUsername
        );
    }
}