package helpers;

import java.util.Optional;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.atomic.AtomicReference;

import org.openqa.selenium.WebDriver;
import org.openqa.selenium.devtools.DevTools;
import org.openqa.selenium.devtools.HasDevTools;
import org.openqa.selenium.devtools.v157.network.Network;
import org.openqa.selenium.devtools.v157.network.model.RequestId;

public class HttpRequestsListener {

    private final AtomicInteger statusCode = new AtomicInteger(-1);
    private final AtomicReference<String> responseBody = new AtomicReference<>();

    public HttpRequestsListener(WebDriver driver, String endpointSubstring) {
        if (driver instanceof HasDevTools hasDevTools) {
            DevTools devTools = hasDevTools.getDevTools();
            devTools.createSession();
            devTools.send(Network.enable(
                    Optional.empty(),
                    Optional.empty(),
                    Optional.empty(),
                    Optional.empty(),
                    Optional.empty()
            ));
            devTools.addListener(Network.responseReceived(), event -> {
                String url = event.getResponse().getUrl();
                if (url != null && url.contains(endpointSubstring)) {
                    statusCode.set(event.getResponse().getStatus());
                    RequestId requestId = event.getRequestId();
                    try {
                        String body = devTools.send(Network.getResponseBody(requestId)).getBody();
                        responseBody.set(body);
                    } catch (Exception ignored) {
                        // Response may not have a body
                    }
                }
            });
        }
    }

    public int getStatusCode() {
        return statusCode.get();
    }

    public String getResponseBody() {
        return responseBody.get();
    }
}