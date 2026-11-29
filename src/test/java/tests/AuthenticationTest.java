package tests;

import driver.BaseTest;
import models.User;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import pages.AuthenticationPage;
import pages.HomePage;
import pages.components.NavigationMenu;
import testdata.models.invalidloginscenarios.InvalidLoginScenario;

import java.util.stream.Stream;

import static assertions.Assertions.assertStringContainsOtherString;
import static assertions.Assertions.assertStringEqualsOtherString;
import static constants.Constants.*;
import static helpers.GetUser.*;
import static constants.Constants.INVALID_FORM_LOGIN_DATA_PROVIDERS_PATH;
import static org.junit.jupiter.api.Assertions.assertTrue;

public class AuthenticationTest extends BaseTest {
    static Stream<Arguments> usersToTest() {
        return Stream.of(
                Arguments.of(adminCredentials(), ADMIN_DASHBOARD_PATH),
                Arguments.of(customerCredentials(), CUSTOMER_ACCOUNT_PATH)
        );
    }

    public AuthenticationPage goToLoginFormAndFillIt(String email, String password) {
        HomePage homePage = new HomePage(driver);
        AuthenticationPage authenticationPage = new AuthenticationPage(driver);
        NavigationMenu navigationMenu = new NavigationMenu(driver);

        homePage.goToHomePage();
        navigationMenu.clickLoginButton();

        assertStringContainsOtherString(
                getCurrentURL(),
                AUTH_LOGIN_PATH,
                "Expected URL to be present, but was: " + getCurrentURL()
        );

        authenticationPage.waitForLoginFormToBeVisible();
        authenticationPage.fillAndSendLoginForm(email, password);

        return authenticationPage;
    }


    //Run tests for each position of the stream
    @ParameterizedTest(name = "Login as {0}")
    //Receive the test data from the previous stream
    @MethodSource("usersToTest")
    public void doLoginProcessWithUsers(User user, String expectedPath) {
        HomePage homePage = new HomePage(driver);
        NavigationMenu navigationMenu = new NavigationMenu(driver);

        String token = homePage.loginByAPIAndRetrieveSessionToken(user);
        homePage.goToHomePage();
        homePage.setSessionTokenInBrowser(token);
        homePage.goToBasePageWithPath(expectedPath);

        assertStringContainsOtherString(
                getCurrentURL(),
                expectedPath,
                "Expected URL to be present, but was: " + getCurrentURL()
        );
        assertStringEqualsOtherString(
                user.name(),
                navigationMenu.retrieveUsernameInMenu(),
                "Expected username doesn't match, it was: "
        );
    }


    @ParameterizedTest(name = "{0}")
    @MethodSource(INVALID_FORM_LOGIN_DATA_PROVIDERS_PATH + "onlyEmailScenarios")
    void checkLoginFormWithOnlyEmailScenarios(InvalidLoginScenario invalidLoginScenario) {
        AuthenticationPage authenticationPage =
                goToLoginFormAndFillIt(invalidLoginScenario.email, invalidLoginScenario.password);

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

    @ParameterizedTest(name = "{0}")
    @MethodSource(INVALID_FORM_LOGIN_DATA_PROVIDERS_PATH + "onlyPasswordScenarios")
    void checkLoginFormWithOnlyPasswordScenarios(InvalidLoginScenario invalidLoginScenario) {
        AuthenticationPage authenticationPage =
                goToLoginFormAndFillIt(invalidLoginScenario.email, invalidLoginScenario.password);

        authenticationPage.waitForPasswordErrorMessageToBeVisible();

        assertTrue(
                authenticationPage.compareErrorMessageForEmailOrPasswordOrBothError(
                        null,
                        invalidLoginScenario.passwordError,
                        null,
                        "email"
                ),
                "Password error message is not okay or written as it should, it was: "
                        + authenticationPage.getPasswordErrorMessage()
        );
    }


    @ParameterizedTest(name = "{0}")
    @MethodSource(INVALID_FORM_LOGIN_DATA_PROVIDERS_PATH + "sharedScenarios")
    void checkLoginFormWithSharedScenarios(InvalidLoginScenario scenario) {
        AuthenticationPage authenticationPage =
                goToLoginFormAndFillIt(scenario.email, scenario.password);

        authenticationPage.syncLoginErrorStates(
                scenario.emailError != null,
                scenario.passwordError != null,
                scenario.loginError != null
        );

        assertTrue(
                authenticationPage.compareErrorMessageForEmailOrPasswordOrBothError(
                        scenario.emailError,
                        scenario.passwordError,
                        scenario.loginError,
                        "login"
                ),
                "Unexpected error message state for scenario: " + scenario.title
        );
    }

}
