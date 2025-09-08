package co.com.crediya.api.dto;

import co.com.crediya.api.constants.ApiConstants;
import com.fasterxml.jackson.annotation.JsonInclude;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDate;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@JsonInclude(JsonInclude.Include.NON_NULL)
@Schema(name = "User Response", description = "User Data Response.")
public class UserResponseDTO {
    @Schema(description = ApiConstants.User.DESCRIPTION_USER_ID, example = ApiConstants.User.EXAMPLE_USER_ID)
    private Integer userId;

    @Schema(description = ApiConstants.User.DESCRIPTION_NAME, example = ApiConstants.User.EXAMPLE_NAME)
    private String firstName;

    @Schema(description = ApiConstants.User.DESCRIPTION_LAST_NAME, example = ApiConstants.User.EXAMPLE_LAST_NAME)
    private String lastName;

    @Schema(description = ApiConstants.User.DESCRIPTION_EMAIL, example = ApiConstants.User.EXAMPLE_EMAIL)
    private String email;

    @Schema(description = ApiConstants.User.DESCRIPTION_BASE_SALARY, example = ApiConstants.User.EXAMPLE_BASE_SALARY)
    private BigDecimal baseSalary;

    @Schema(description = ApiConstants.User.DESCRIPTION_PHONE, example = ApiConstants.User.EXAMPLE_PHONE)
    private String phoneNumber;

    @Schema(description = ApiConstants.User.DESCRIPTION_ADDRESS, example = ApiConstants.User.EXAMPLE_ADDRESS)
    private String address;

    @Schema(description = ApiConstants.User.DESCRIPTION_BIRTH_DATE, example = ApiConstants.User.EXAMPLE_BIRTH_DATE)
    private LocalDate birthdayDate;
}
