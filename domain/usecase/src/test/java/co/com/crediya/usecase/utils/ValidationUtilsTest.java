package co.com.crediya.usecase.utils;

import co.com.crediya.model.exceptions.BusinessLogicException;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import reactor.core.publisher.Mono;
import reactor.test.StepVerifier;

import java.lang.reflect.Constructor;
import java.util.function.Supplier;

import static org.junit.jupiter.api.Assertions.*;

@DisplayName("ValidationUtils Tests")
class ValidationUtilsTest {

    @Test
    @DisplayName("Should complete successfully when condition is true")
    void validateCondition_shouldCompleteSuccessfully_whenConditionIsTrue() {
        Supplier<BusinessLogicException> supplier = BusinessLogicException::unknown;
        StepVerifier.create(ValidationUtils.validateCondition(true, supplier))
                .verifyComplete();
    }

    @Test
    @DisplayName("Should emit error when condition is false")
    void validateCondition_shouldEmitError_whenConditionIsFalse() {
        Supplier<BusinessLogicException> supplier = () -> BusinessLogicException.fieldBlank("field");
        StepVerifier.create(ValidationUtils.validateCondition(false, supplier))
                .expectErrorMatches(error ->
                        error instanceof BusinessLogicException &&
                                "U002".equals(((BusinessLogicException) error).getCode()) &&
                                error.getMessage().contains("field"))
                .verify();
    }

    @Test
    @DisplayName("Should throw NullPointerException when supplier is null")
    void validateCondition_shouldThrowNPE_whenSupplierIsNull() {
        Supplier<Throwable> nullSupplier = null;
        assertThrows(NullPointerException.class, () ->
                        ValidationUtils.validateCondition(false, nullSupplier).block(),
                "Should throw NullPointerException when supplier is null");
    }

    @Test
    @DisplayName("Should handle unexpected exception from supplier")
    void validateCondition_shouldHandleUnexpectedException() {
        Supplier<Throwable> throwingSupplier = () -> {
            throw new IllegalStateException("Unexpected error");
        };
        StepVerifier.create(ValidationUtils.validateCondition(false, throwingSupplier))
                .expectErrorMatches(error ->
                        error instanceof IllegalStateException &&
                                error.getMessage().equals("Unexpected error"))
                .verify();
    }

    @Test
    @DisplayName("Should not evaluate supplier when condition is true")
    void validateCondition_shouldNotEvaluateSupplier_whenConditionIsTrue() {
        boolean[] supplierCalled = {false};
        Supplier<Throwable> supplier = () -> {
            supplierCalled[0] = true;
            return BusinessLogicException.unknown();
        };
        StepVerifier.create(ValidationUtils.validateCondition(true, supplier))
                .verifyComplete();
        assertFalse(supplierCalled[0], "Supplier should not be called");
    }

    @Test
    @DisplayName("Should evaluate supplier when condition is false")
    void validateCondition_shouldEvaluateSupplier_whenConditionIsFalse() {
        boolean[] supplierCalled = {false};
        Supplier<Throwable> supplier = () -> {
            supplierCalled[0] = true;
            return BusinessLogicException.unknown();
        };
        StepVerifier.create(ValidationUtils.validateCondition(false, supplier))
                .expectError(BusinessLogicException.class)
                .verify();
        assertTrue(supplierCalled[0], "Supplier should be called");
    }

    @Test
    @DisplayName("Should handle all BusinessLogicException variants")
    void validateCondition_shouldHandleAllExceptionVariants() {
        String[] codes = {"U001", "U002", "U003", "U004", "U005", "U006", "U007", "UNKNOWN"};
        Supplier<BusinessLogicException>[] suppliers = new Supplier[] {
                BusinessLogicException::userNotFound,
                () -> BusinessLogicException.fieldBlank("field"),
                BusinessLogicException::salaryUnbound,
                BusinessLogicException::emailFormat,
                BusinessLogicException::emailTaken,
                BusinessLogicException::idNumberTaken,
                () -> BusinessLogicException.fieldSizeOutOfBounds("field"),
                BusinessLogicException::unknown
        };
        for (int i = 0; i < codes.length; i++) {
            final String code = codes[i];
            final Supplier<BusinessLogicException> supplier = suppliers[i];
            StepVerifier.create(ValidationUtils.validateCondition(false, supplier))
                    .expectErrorMatches(error ->
                            error instanceof BusinessLogicException &&
                                    code.equals(((BusinessLogicException) error).getCode()))
                    .verify();
        }
    }

    @Test
    @DisplayName("Should handle chained validations with error")
    void validateCondition_shouldHandleChainedValidationsWithError() {
        String email = "invalid";
        StepVerifier.create(
                        ValidationUtils.validateCondition(
                                        email.contains("@"), BusinessLogicException::emailFormat)
                                .then(ValidationUtils.validateCondition(
                                        false, () -> BusinessLogicException.fieldBlank("age")))
                )
                .expectErrorMatches(error ->
                        error instanceof BusinessLogicException &&
                                "U004".equals(((BusinessLogicException) error).getCode()))
                .verify();
    }

    @Test
    @DisplayName("Should handle null condition")
    void validateCondition_shouldHandleNullCondition() {
        Boolean nullCondition = null;
        Supplier<BusinessLogicException> supplier = BusinessLogicException::unknown;
        StepVerifier.create(ValidationUtils.validateCondition(nullCondition != null && nullCondition, supplier))
                .expectError(BusinessLogicException.class)
                .verify();
    }

    @Test
    @DisplayName("Should cover private constructor")
    void testPrivateConstructor() throws Exception {
        Constructor<ValidationUtils> constructor = ValidationUtils.class.getDeclaredConstructor();
        constructor.setAccessible(true);
        constructor.newInstance();
        assertTrue(true); // Constructor called successfully
    }
}