package testdata.models.invalidloginscenarios;

import com.fasterxml.jackson.annotation.JsonProperty;

public class InvalidLoginScenario {
    public String title;

    public String email;

    public String password;

    @JsonProperty("email_error")
    public String emailError;

    @JsonProperty("password_error")
    public String passwordError;

    @JsonProperty("login_error")
    public String loginError;

    @JsonProperty("response_code")
    public Integer responseCode;

    @Override
    public String toString() {
        return title != null ? title : "Unnamed Scenario";
    }
}
