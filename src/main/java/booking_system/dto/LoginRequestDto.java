package booking_system.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class LoginRequestDto {

    @NotBlank(message = "username is Required")
    private String username;

    @NotBlank(message = "Password is Required")
    private String password;

}
