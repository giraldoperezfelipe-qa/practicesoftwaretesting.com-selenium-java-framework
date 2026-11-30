package dataproviders;

import java.util.List;
import java.util.Objects;
import java.util.stream.Stream;

import testdata.models.invalidloginscenarios.InvalidLoginScenario;
import testdata.models.invalidloginscenarios.InvalidLoginScenariosListWrapper;
import utils.JsonDataReader;

public final class InvalidLoginDataProviders {
    private static final String RESOURCE_PATH =
            "testdata/invalid_credentials_login_form.json";
    private static final InvalidLoginScenariosListWrapper SCENARIOS =
            JsonDataReader.readFromResource(RESOURCE_PATH, InvalidLoginScenariosListWrapper.class);

    private static Stream<InvalidLoginScenario> streamOf(List<InvalidLoginScenario> scenarios) {
        Objects.requireNonNull(scenarios, "Scenario list cannot be null in " + RESOURCE_PATH);
        return scenarios.stream();
    }

    public static Stream<InvalidLoginScenario> onlyEmailScenarios() {
        return streamOf(SCENARIOS.onlyEmailScenarios);
    }

    public static Stream<InvalidLoginScenario> onlyPasswordScenarios() {
        return streamOf(SCENARIOS.onlyPasswordScenarios);
    }

    public static Stream<InvalidLoginScenario> sharedScenarios() {
        return streamOf(SCENARIOS.sharedScenarios);
    }
}