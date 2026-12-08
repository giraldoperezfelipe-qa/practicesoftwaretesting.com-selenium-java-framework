package pages;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;

public class HomePage extends BasePage {
    private final By productCard = By.className("card");

    public HomePage(WebDriver driver) {
        super(driver);
    }

    public void goToHomePage() {
        goToBasePageWithPath("");
    }
}
