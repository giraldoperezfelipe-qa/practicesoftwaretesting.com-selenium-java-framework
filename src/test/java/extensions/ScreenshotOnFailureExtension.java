package extensions;

import driver.DriverFactory;
import io.qameta.allure.Allure;
import io.qameta.allure.AttachmentOptions;

import java.io.ByteArrayInputStream;
import java.util.Base64;
import java.util.Map;

import org.jspecify.annotations.NonNull;
import org.junit.jupiter.api.extension.ExtensionContext;
import org.junit.jupiter.api.extension.TestExecutionExceptionHandler;
import org.openqa.selenium.OutputType;
import org.openqa.selenium.TakesScreenshot;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.chromium.ChromiumDriver;
import org.openqa.selenium.firefox.FirefoxDriver;
import org.opentest4j.TestAbortedException;

public class ScreenshotOnFailureExtension implements TestExecutionExceptionHandler {

    @Override
    public void handleTestExecutionException(@NonNull ExtensionContext context, @NonNull Throwable throwable)
            throws Throwable {
        if (!(throwable instanceof TestAbortedException)) {
            attachScreenshot(context);
        }
        throw throwable;
    }

    //Depending on the browser, capture a full size failure screenshot
    private byte[] captureScreenshot(WebDriver driver) {
        if (driver instanceof FirefoxDriver firefox) {
            return firefox.getFullPageScreenshotAs(OutputType.BYTES);
        }
        if (driver instanceof ChromiumDriver chromium) {
            Map<String, Object> metrics = chromium.executeCdpCommand("Page.getLayoutMetrics", Map.of());
            @SuppressWarnings("unchecked")
            Map<String, Object> size = (Map<String, Object>) metrics.get("cssContentSize");
            Map<String, Object> shot = chromium.executeCdpCommand("Page.captureScreenshot", Map.of(
                    "format", "png",
                    "captureBeyondViewport", true,
                    "clip", Map.of(
                            "x", 0, "y", 0,
                            "width", ((Number) size.get("width")).doubleValue(),
                            "height", ((Number) size.get("height")).doubleValue(),
                            "scale", 1)));
            return Base64.getDecoder().decode((String) shot.get("data"));
        }
        return ((TakesScreenshot) driver).getScreenshotAs(OutputType.BYTES);
    }

    private void attachScreenshot(ExtensionContext context) {
        WebDriver driver = DriverFactory.getDriver();
        if (driver != null) {
            try {
                byte[] screenshotBytes = captureScreenshot(driver);
                if (screenshotBytes.length > 0) {
                    Allure.attachment(
                            "Failure Screenshot - " + context.getDisplayName(),
                            "image/png",
                            new ByteArrayInputStream(screenshotBytes),
                            AttachmentOptions.withFileExtension(".png")
                    );
                }
            } catch (Exception e) {
                System.err.println("Screenshot failed due to : " + e.getMessage());
            }
        }
    }
}