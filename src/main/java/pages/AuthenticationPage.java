package pages;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;

public class AuthenticationPage extends BasePage {
    private final By loginForm = By.className("auth-container");
    private final By emailInput = By.cssSelector("[data-test='email']");
    private final By passwordInput = By.cssSelector("[data-test='password']");
    private final By emailErrorMessage = By.cssSelector("[data-test='email-error']");
    private final By passwordErrorMessage = By.cssSelector("[data-test='password-error']");
    private final By loginErrorMessage = By.cssSelector("[data-test='login-error']");
    private final By loginButton = By.cssSelector("[data-test='login-submit']");

    public AuthenticationPage(WebDriver driver) {
        super(driver);
    }

    public String getEmailErrorMessage() {
        return getTextFromElement(emailErrorMessage);
    }

    public String getPasswordErrorMessage() {
        return getTextFromElement(passwordErrorMessage);
    }

    public String getLoginErrorMessage() {
        return getTextFromElement(loginErrorMessage);
    }

    public By getEmailErrorLocator() {
        return emailErrorMessage;
    }

    public By getPasswordErrorLocator() {
        return passwordErrorMessage;
    }

    public By getLoginErrorLocator() {
        return loginErrorMessage;
    }

    public void waitForLoginFormToBeVisible() {
        waitForElementToBeVisible(loginForm);
    }

    public void waitForEmailErrorMessageToBeVisible() {
        waitForElementToBeVisible(emailErrorMessage);
    }

    public void waitForPasswordErrorMessageToBeVisible() {
        waitForElementToBeVisible(passwordErrorMessage);
    }

    public void waitForLoginErrorMessageToBeVisible() {
        waitForElementToBeVisible(loginErrorMessage);
    }

    public void fillAndSendLoginForm(String email, String password) {
        waitForElementToBeVisible(emailInput);
        waitForElementToBeVisible(passwordInput);
        driver.findElement(emailInput).clear();
        driver.findElement(passwordInput).clear();
        driver.findElement(emailInput).sendKeys(email);
        driver.findElement(passwordInput).sendKeys(password);
        driver.findElement(loginButton).click();
    }

    public boolean compareErrorMessageForEmailOrPasswordOrBothError(
            String emailError,
            String passwordError,
            String loginError,
            String errorScopeToCompare) {

        return switch (errorScopeToCompare) {
            case "email" -> emailError != null && emailError.equals(getEmailErrorMessage());
            case "password" -> passwordError != null && passwordError.equals(getPasswordErrorMessage());
            case "login" -> {
                boolean mustExpectError = false;

                if (emailError != null) {
                    mustExpectError = true;
                    if (!emailError.equals(getEmailErrorMessage())) {
                        yield false;
                    }
                }

                if (passwordError != null) {
                    mustExpectError = true;
                    if (!passwordError.equals(getPasswordErrorMessage())) {
                        yield false;
                    }
                }

                if (loginError != null) {
                    mustExpectError = true;
                    if (!loginError.equals(getLoginErrorMessage())) {
                        yield false;
                    }
                }

                yield mustExpectError;
            }
            default -> false;
        };
    }

    private void syncSingleErrorState(boolean expectedVisible, By locator, Runnable waitUntilVisible) {
        if (expectedVisible) {
            waitUntilVisible.run();
        } else if (!elementMustNotBeVisible(locator)) {
            throw new AssertionError(
                    "This element must not be visible, please check: " + locator
            );
        }
    }

    public void syncLoginErrorStates(
            boolean expectEmailError,
            boolean expectPasswordError,
            boolean expectLoginError) {
        //syncSingleErrorState only triggers the wait when 'expectedToBeVisible'
        //is true, instead of running before anything else.
        syncSingleErrorState(expectEmailError, emailErrorMessage, this::waitForEmailErrorMessageToBeVisible);
        syncSingleErrorState(expectPasswordError, passwordErrorMessage, this::waitForPasswordErrorMessageToBeVisible);
        syncSingleErrorState(expectLoginError, loginErrorMessage, this::waitForLoginErrorMessageToBeVisible);
    }
}
