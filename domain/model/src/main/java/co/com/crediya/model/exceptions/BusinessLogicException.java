package co.com.crediya.model.exceptions;

import co.com.crediya.model.constants.BusinessLogicConstants;
import lombok.Getter;

import java.time.Instant;

import static java.net.HttpURLConnection.*;

@Getter
public class BusinessLogicException extends RuntimeException {

    private final String code;
    private final int webStatus;
    private final Instant timestamp;
    private final String field;

    private BusinessLogicException(String message, String code, int webStatus, String field) {
        super(message);
        this.code = code;
        this.webStatus = webStatus;
        this.timestamp = Instant.now();
        this.field = field;
    }

    public static BusinessLogicException emailFormat() {
        return new BusinessLogicException(
                BusinessLogicConstants.ErrorMessage.EMAIL_FORMAT,
                BusinessLogicConstants.ErrorMessage.EMAIL_FORMAT_CODE,
                HTTP_BAD_REQUEST,
                null
        );
    }

    public static BusinessLogicException emailTaken() {
        return new BusinessLogicException(
                BusinessLogicConstants.ErrorMessage.EMAIL_TAKEN,
                BusinessLogicConstants.ErrorMessage.EMAIL_TAKEN_CODE,
                HTTP_CONFLICT,
                null
        );
    }

    public static BusinessLogicException idNumberTaken() {
        return new BusinessLogicException(
                BusinessLogicConstants.ErrorMessage.ID_NUMBER_TAKEN,
                BusinessLogicConstants.ErrorMessage.ID_NUMBER_TAKEN_CODE,
                HTTP_CONFLICT,
                null
        );
    }

    public static BusinessLogicException salaryUnbound() {
        return new BusinessLogicException(
                BusinessLogicConstants.ErrorMessage.SALARY_UNBOUND,
                BusinessLogicConstants.ErrorMessage.SALARY_UNBOUND_CODE,
                HTTP_BAD_REQUEST,
                null
        );
    }

    public static BusinessLogicException userNotFound() {
        return new BusinessLogicException(
                BusinessLogicConstants.ErrorMessage.USER_NOT_FOUND,
                BusinessLogicConstants.ErrorMessage.USER_NOT_FOUND_CODE,
                HTTP_BAD_REQUEST,
                null
        );
    }

    public static BusinessLogicException userNull() {
        return new BusinessLogicException(
                BusinessLogicConstants.ErrorMessage.USER_NULL,
                BusinessLogicConstants.ErrorMessage.USER_NULL_CODE,
                HTTP_BAD_REQUEST,
                null
        );
    }

    public static BusinessLogicException fieldBlank(String field) {
        return new BusinessLogicException(
                field + " " + BusinessLogicConstants.ErrorMessage.REQUIRED_FIELDS,
                BusinessLogicConstants.ErrorMessage.REQUIRED_FIELDS_CODE,
                HTTP_BAD_REQUEST,
                field
        );
    }

    public static BusinessLogicException fieldSizeOutOfBounds(String field) {
        return new BusinessLogicException(
                field + " " + BusinessLogicConstants.ErrorMessage.SIZE_OUT_OF_BOUNDS,
                BusinessLogicConstants.ErrorMessage.SIZE_OUT_OF_BOUNDS_CODE,
                HTTP_BAD_REQUEST,
                field
        );
    }

    public static BusinessLogicException unknown() {
        return new BusinessLogicException(
                BusinessLogicConstants.ErrorMessage.UNKNOWN_ERROR,
                BusinessLogicConstants.ErrorMessage.UNKNOWN_CODE,
                HTTP_INTERNAL_ERROR,
                null
        );
    }
}
