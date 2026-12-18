package pages.components;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.support.ui.ExpectedConditions;
import pages.BasePage;

public class NavigationMenu extends BasePage {
    private final By loginButton = By.cssSelector("[data-test='nav-sign-in']");
    private final By usernameInMenu = By.cssSelector("[data-test='nav-menu']");
    private final By homeTab = By.cssSelector("[data-test='nav-home']");

    public NavigationMenu(WebDriver driver) {
        super(driver);
    }

    public void waitForUsernameInMenuToBeVisible() {
        waitForElementToBeVisible(usernameInMenu);
    }

    public String retrieveUsernameInMenu() {
        return getTextFromElement(usernameInMenu);
    }

    public void clickLoginButton() {
        explicitWaitTime().until(ExpectedConditions.visibilityOfElementLocated(loginButton));
        clickElement(loginButton);
    }

    public void clickHomeTab() {
        clickElement(homeTab);
    }
}
