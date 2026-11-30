package testdata.models.invalidloginscenarios;

import java.util.List;

import com.fasterxml.jackson.annotation.JsonProperty;

public class InvalidLoginScenariosListWrapper {
    @JsonProperty("only_email_scenarios")
    public List<InvalidLoginScenario> onlyEmailScenarios;

    @JsonProperty("only_password_scenarios")
    public List<InvalidLoginScenario> onlyPasswordScenarios;

    @JsonProperty("shared_scenarios")
    public List<InvalidLoginScenario> sharedScenarios;
}