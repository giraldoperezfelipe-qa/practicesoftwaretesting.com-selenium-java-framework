package extensions;

import io.qameta.allure.Allure;
import io.qameta.allure.AttachmentOptions;

import java.io.ByteArrayInputStream;

import org.jspecify.annotations.NonNull;
import org.junit.jupiter.api.extension.ExtensionContext;
import org.junit.jupiter.api.extension.TestWatcher;
import org.openqa.selenium.OutputType;
import org.openqa.selenium.TakesScreenshot;
import org.openqa.selenium.WebDriver;

public class ScreenshotOnFailureExtension implements TestWatcher {

    @Override
    public void testFailed(@NonNull ExtensionContext context, Throwable cause) {
        WebDriver driver = extractDriver(context);
        if (driver instanceof TakesScreenshot takesScreenshot) {
            byte[] screenshotBytes = takesScreenshot.getScreenshotAs(OutputType.BYTES);
            Allure.attachment(
                    "Failure Screenshot - " + context.getDisplayName(),
                    "image/png",
                    new ByteArrayInputStream(screenshotBytes),
                    AttachmentOptions.withFileExtension(".png")
            );
        }
    }

    private WebDriver extractDriver(ExtensionContext context) {
        return context.getTestInstance()
                .map(instance -> {
                    if (instance instanceof DriverProvider provider) {
                        return provider.getDriver();
                    }
                    return null;
                })
                .orElse(null);
    }

    public interface DriverProvider {
        WebDriver getDriver();
    }
}