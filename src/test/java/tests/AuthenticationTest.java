package tests;

import driver.BaseTest;
import helpers.HttpResponseListener;
import models.User;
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
import static constants.Constants.INVALID_FORM_LOGIN_DATA_PROVIDERS_PATH;
import static org.junit.jupiter.api.Assertions.assertTrue;

public class AuthenticationTest extends BaseTest {
    HttpResponseListener httpResponseListener = null;

    public String loginUserUsingAPIAndRetrieveSessionToken
            (HomePage homePage, User user, String basePath) {
        String sessionToken = homePage.loginByAPIAndRetrieveSessionToken(user);
        homePage.goToHomePage();
        homePage.setSessionTokenInBrowser(sessionToken);
        homePage.goToBasePageWithPath(basePath);

        return sessionToken;
    }

    public AuthenticationPage goToLoginFormAndFillIt
            (InvalidLoginScenario invalidLoginScenario) {
        HomePage homePage = new HomePage(driver);
        AuthenticationPage authenticationPage = new AuthenticationPage(driver);
        NavigationMenu navigationMenu = new NavigationMenu(driver);

        homePage.goToHomePage();
        navigationMenu.clickLoginButton();

        authenticationPage.waitForLoginFormToBeVisible();
        assertStringContainsOtherString(
                getCurrentURL(),
                AUTH_LOGIN_PATH,
                "Expected URL to be present, but was: " + getCurrentURL()
        );

        if (invalidLoginScenario.responseCode != null) {
            httpResponseListener =
                    new HttpResponseListener(driver, getApiUrl() + USER_LOGIN_API_PATH);
        }

        authenticationPage.fillAndSendLoginForm(invalidLoginScenario.email, invalidLoginScenario.password);

        return authenticationPage;
    }

    //Run tests for each position of the stream
    @DisplayName("Login process as: ")
    @ParameterizedTest(name = "{0}")
    //Receive the test data from the previous stream
    @MethodSource(USERS_TO_LOGIN_DATA_PROVIDERS_PATH + "getUsersToTestAndExpectedPath")
    public void doLoginProcessWithUsers(User user, String expectedPath) {
        HomePage homePage = new HomePage(driver);
        NavigationMenu navigationMenu = new NavigationMenu(driver);

        loginUserUsingAPIAndRetrieveSessionToken(homePage, user, expectedPath);

        String retrievedUsername = navigationMenu.retrieveUsernameInMenu();

        assertStringContainsOtherString(
                getCurrentURL(),
                expectedPath,
                "Expected URL to be present, but was: " + getCurrentURL()
        );

        assertEqualsValue(
                user.name(),
                navigationMenu.retrieveUsernameInMenu(),
                "Expected username doesn't match, it was: " + retrievedUsername
        );
    }

    @DisplayName("Invalid scenario: ")
    @ParameterizedTest(name = "{0}")
    @MethodSource(INVALID_FORM_LOGIN_DATA_PROVIDERS_PATH + "onlyEmailScenarios")
    void checkLoginFormWithOnlyEmailScenarios(InvalidLoginScenario invalidLoginScenario) {
        AuthenticationPage authenticationPage =
                goToLoginFormAndFillIt(invalidLoginScenario);

        authenticationPage.waitForEmailErrorMessageToBeVisible();

        assertTrue(
                authenticationPage.compareErrorMessageForEmailOrPasswordOrBothError(
                        invalidLoginScenario.emailError,
                        null,
                        null,
                        "email"
                ),
                "Email error message is not okay or written as it should, it was: "
                        + authenticationPage.getEmailErrorMessage()
        );
    }

    @DisplayName("Invalid scenario: ")
    @ParameterizedTest(name = "{0}")
    @MethodSource(INVALID_FORM_LOGIN_DATA_PROVIDERS_PATH + "onlyPasswordScenarios")
    void checkLoginFormWithOnlyPasswordScenarios(InvalidLoginScenario invalidLoginScenario) {
        AuthenticationPage authenticationPage =
                goToLoginFormAndFillIt(invalidLoginScenario);

        authenticationPage.waitForPasswordErrorMessageToBeVisible();

        assertTrue(
                authenticationPage.compareErrorMessageForEmailOrPasswordOrBothError(
                        null,
                        invalidLoginScenario.passwordError,
                        null,
                        "password"
                ),
                "Password error message is not okay or written as it should, it was: "
                        + authenticationPage.getPasswordErrorMessage()
        );
    }

    @DisplayName("Invalid scenario: ")
    @ParameterizedTest(name = "{0}")
    @MethodSource(INVALID_FORM_LOGIN_DATA_PROVIDERS_PATH + "sharedScenarios")
    void checkLoginFormWithSharedScenarios(InvalidLoginScenario invalidLoginScenario) {
        AuthenticationPage authenticationPage = goToLoginFormAndFillIt(invalidLoginScenario);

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
                    "Expected login to fail with code 401, actual was: " + responseCode
                            + ". Please check the request for: " + USER_LOGIN_API_PATH
            );
            assertEqualsValue(
                    "{\"error\":\"Unauthorized\"}",
                    responseBody,
                    "Expected response body doesn't match, actual was: " + responseBody
            );
        }

        assertTrue(
                authenticationPage.compareErrorMessageForEmailOrPasswordOrBothError(
                        invalidLoginScenario.emailError,
                        invalidLoginScenario.passwordError,
                        invalidLoginScenario.loginError,
                        "login"
                ),
                "Unexpected error message state for scenario: " + invalidLoginScenario.title
        );
    }

    @DisplayName("Going to the home tab maintains the session: ")
    @ParameterizedTest(name = "{0}")
    @MethodSource(USERS_TO_LOGIN_DATA_PROVIDERS_PATH + "getUsersToTestAndExpectedPath")
    void goingToHomeTabMaintainsTheSession(User user, String expectedPath) {
        HomePage homePage = new HomePage(driver);
        NavigationMenu navigationMenu = new NavigationMenu(driver);

        String loginSessionToken = loginUserUsingAPIAndRetrieveSessionToken(homePage, user, expectedPath);
        navigationMenu.clickHomeTab();

        String retrievedSessionToken = homePage.getSessionTokenFromBrowser();
        String retrievedUsername = navigationMenu.retrieveUsernameInMenu();

        assertEqualsValue(
                BASE_PATH,
                getCurrentURL(),
                "Expected URL to be home page, but was: " + getCurrentURL()
        );

        assertEqualsValue(
                loginSessionToken,
                retrievedSessionToken,
                "Session doesn't match with the login, please check"
        );

        assertEqualsValue(
                user.name(),
                navigationMenu.retrieveUsernameInMenu(),
                "Expected username doesn't match, it was: " + retrievedUsername
        );
    }
}