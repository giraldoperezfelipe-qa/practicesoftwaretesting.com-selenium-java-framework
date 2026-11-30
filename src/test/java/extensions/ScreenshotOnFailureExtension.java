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
        attachScreenshot(context);
    }

    private void attachScreenshot(ExtensionContext context) {
        WebDriver driver = extractDriver(context);
        if (driver instanceof TakesScreenshot takesScreenshot) {
            try {
                byte[] screenshotBytes = takesScreenshot.getScreenshotAs(OutputType.BYTES);
                if (screenshotBytes.length > 0) {
                    Allure.attachment(
                            "Failure Screenshot - " + context.getDisplayName(),
                            "image/png",
                            new ByteArrayInputStream(screenshotBytes),
                            AttachmentOptions.withFileExtension(".png")
                    );
                }
            } catch (Exception ignored) {
                // Avoid masking the original test failure if browser capture fails
            }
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