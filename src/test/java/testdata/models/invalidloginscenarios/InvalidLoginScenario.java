package testdata.models.invalidloginscenarios;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.ToString;

@ToString(of = "title")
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
}
