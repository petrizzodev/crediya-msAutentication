package co.com.crediya.model.constants;

import java.math.BigDecimal;

public class BusinessLogicConstants {

    private BusinessLogicConstants() {}

    public static final class ErrorMessage {
        private ErrorMessage() {}

        public static final String USER_NOT_FOUND_CODE = "U001";
        public static final String USER_NOT_FOUND = "User not found.";

        public static final String REQUIRED_FIELDS_CODE = "U002";
        public static final String REQUIRED_FIELDS = "is a required field and must be provided.";

        public static final String SALARY_UNBOUND_CODE = "U003";
        public static final String SALARY_UNBOUND = "Base salary must be between 0 and $15,000,000.";

        public static final String EMAIL_FORMAT_CODE = "U004";
        public static final String EMAIL_FORMAT = "Invalid email format.";

        public static final String EMAIL_TAKEN_CODE = "U005";
        public static final String EMAIL_TAKEN = "Email is already taken.";

        public static final String ID_NUMBER_TAKEN_CODE = "U006";
        public static final String ID_NUMBER_TAKEN = "Id number is already taken.";

        public static final String SIZE_OUT_OF_BOUNDS_CODE = "U007";
        public static final String SIZE_OUT_OF_BOUNDS = "Size out of bounds.";

        public static final String USER_NULL_CODE = "U008";
        public static final String USER_NULL = "User is null.";

        public static final String ERROR_SAVING_USER_CODE = "U009";
        public static final String ERROR_SAVING_USER = "Error saving user.";

        public static final String USER_FIELD_ERROR_CODE = "U010";
        public static final String USER_FIELD_ERROR = "Error in user field.";

        public static final String ROL_NOT_FOUND_CODE = "R001";
        public static final String ROL_NOT_FOUND = "Rol not found.";

        public static final String FAIL_READ_REQUEST_CODE = "W001";
        public static final String FAIL_READ_REQUEST = "Failed to read HTTP message.";

        public static final String JSON_DECODING_ERROR_CODE = "J001";
        public static final String JSON_DECODING_ERROR = "Error decoding JSON.";

        public static final String UNKNOWN_CODE = "UNKNOWN";
        public static final String UNKNOWN_ERROR = "We are sorry, something went wrong. Please try again later.";
    }

    public static final class DefaultValues {
        private DefaultValues() {}

        public static final boolean ID_NUMBER_UNIQUE = true;

        public static final String DEFAULT_ROLE_NAME = "CLIENTE";
        public static final int DEFAULT_ROLE_ID = 3;
        public static final String DEFAULT_ROLE_DESCRIPTION = "Cliente Solicitante";

        public static final String EMAIL_REGEX = "^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+$";

        public static final BigDecimal MAX_SALARY = new BigDecimal(15000000);
        public static final BigDecimal MIN_SALARY = BigDecimal.ZERO;

        public static final int MAX_LENGTH_NAME = 50;
        public static final int MAX_LENGTH_LAST_NAME = 50;
        public static final int MAX_LENGTH_EMAIL = 100;
        public static final int MAX_LENGTH_ID_NUMBER = 50;
        public static final int MAX_LENGTH_PHONE = 20;
        public static final int MAX_LENGTH_ADDRESS = 255;

        public static final String NAME_FIELD = "Name";
        public static final String LAST_NAME_FIELD = "Last Name";
        public static final String EMAIL_FIELD = "Email";
        public static final String ID_NUMBER_FIELD = "Id Number";
        public static final String PHONE_FIELD = "Phone";
        public static final String ADDRESS_FIELD = "Address";
        public static final String SALARY_FIELD = "Salary";
        public static final String ROLE_FIELD = "Role";
    }

    public static final class LogMessages {
        private LogMessages() {}

        public static final String START_SAVING_USER_PROCESS = "Starting save process";
        public static final String INSERT_USER_DB = "Inserting user in database";
        public static final String SAVED_USER = "User saved successfully";
        public static final String GLOBAL_EXCEPTION_HANDLER_ERROR = "An error occurred for request [{}]:";
    }
}
