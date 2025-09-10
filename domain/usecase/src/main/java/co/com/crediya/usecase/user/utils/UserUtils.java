package co.com.crediya.usecase.user.utils;

import co.com.crediya.model.constants.BusinessLogicConstants.DefaultValues;
import co.com.crediya.model.exceptions.BusinessLogicException;
import co.com.crediya.model.user.User;
import co.com.crediya.usecase.utils.ValidationUtils;
import reactor.core.publisher.Mono;

import java.math.RoundingMode;

public class UserUtils {

    private UserUtils(){}

    public static Mono<User> trim(User user) {
        return Mono.fromCallable(() -> user.toBuilder()
                .firstName(user.getFirstName() != null ? user.getFirstName().trim() : null)
                .lastName(user.getLastName() != null ? user.getLastName().trim() : null)
                .email(user.getEmail() != null ? user.getEmail().trim() : null)
                .phoneNumber(user.getPhoneNumber() != null ? user.getPhoneNumber().trim() : null)
                .address(user.getAddress() != null ? user.getAddress().trim() : null)
                .baseSalary(user.getBaseSalary() != null ? user.getBaseSalary().setScale(2, RoundingMode.HALF_UP) : null)
                .build());
    }

    public static Mono<User> verifyUserData(User user) {
        if (user == null) {
            return Mono.error(BusinessLogicException.userNull());
        }

        return verifyUserBlankFields(user)
                .then(Mono.defer(() -> verifyUserFieldsBounds(user)))
                .then(Mono.defer(() -> verifyEmailFormat(user)))
                .thenReturn(user);
    }

    private static Mono<Void> verifyUserBlankFields(User user) {
        return ValidationUtils.validateCondition(user.getFirstName() != null && !user.getFirstName().isBlank(),
                        () -> BusinessLogicException.fieldBlank(DefaultValues.NAME_FIELD))
                .then(ValidationUtils.validateCondition(user.getLastName() != null && !user.getLastName().isBlank(),
                        () -> BusinessLogicException.fieldBlank(DefaultValues.LAST_NAME_FIELD)))
                .then(ValidationUtils.validateCondition(user.getEmail() != null && !user.getEmail().isBlank(),
                        () -> BusinessLogicException.fieldBlank(DefaultValues.EMAIL_FIELD)))
                .then(ValidationUtils.validateCondition(user.getBaseSalary() != null,
                        () -> BusinessLogicException.fieldBlank(DefaultValues.SALARY_FIELD)));
    }

    private static Mono<Void> verifyUserFieldsBounds(User user) {
        return ValidationUtils.validateCondition(user.getFirstName().length() <= DefaultValues.MAX_LENGTH_NAME,
                        () -> BusinessLogicException.fieldSizeOutOfBounds(DefaultValues.NAME_FIELD))
                .then(ValidationUtils.validateCondition(user.getLastName().length() <= DefaultValues.MAX_LENGTH_LAST_NAME,
                        () -> BusinessLogicException.fieldSizeOutOfBounds(DefaultValues.LAST_NAME_FIELD)))
                .then(ValidationUtils.validateCondition(user.getEmail().length() <= DefaultValues.MAX_LENGTH_EMAIL,
                        () -> BusinessLogicException.fieldSizeOutOfBounds(DefaultValues.EMAIL_FIELD)))
                .then(ValidationUtils.validateCondition(user.getPhoneNumber() == null || user.getPhoneNumber().length() <= DefaultValues.MAX_LENGTH_PHONE,
                        () -> BusinessLogicException.fieldSizeOutOfBounds(DefaultValues.PHONE_FIELD)))
                .then(ValidationUtils.validateCondition(user.getAddress() == null || user.getAddress().length() <= DefaultValues.MAX_LENGTH_ADDRESS,
                        () -> BusinessLogicException.fieldSizeOutOfBounds(DefaultValues.ADDRESS_FIELD)))
                .then(ValidationUtils.validateCondition(user.getBaseSalary().compareTo(DefaultValues.MIN_SALARY) >= 0,
                        BusinessLogicException::salaryUnbound))
                .then(ValidationUtils.validateCondition(user.getBaseSalary().compareTo(DefaultValues.MAX_SALARY) <= 0,
                        BusinessLogicException::salaryUnbound));
    }

    private static Mono<Void> verifyEmailFormat(User user) {
        return ValidationUtils.validateCondition(user.getEmail().matches(DefaultValues.EMAIL_REGEX),
                BusinessLogicException::emailFormat);
    }
}
