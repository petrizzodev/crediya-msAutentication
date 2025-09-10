package co.com.crediya.usecase.utils;

import co.com.crediya.model.exceptions.BusinessLogicException;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import reactor.core.publisher.Mono;
import reactor.test.StepVerifier;

import java.util.function.Supplier;
import java.util.stream.Stream;

import static org.junit.jupiter.api.Assertions.*;

@DisplayName("ValidationUtils Tests")
class ValidationUtilsTest {

    @Test
    @DisplayName("Debe completar exitosamente cuando la condición es verdadera")
    void validateCondition_shouldCompleteSuccessfully_whenConditionIsTrue() {
        // Given
        boolean trueCondition = true;
        Supplier<BusinessLogicException> exceptionSupplier = BusinessLogicException::unknown;

        // When & Then
        StepVerifier.create(ValidationUtils.validateCondition(trueCondition, exceptionSupplier))
                .verifyComplete();
    }

    @Test
    @DisplayName("Debe emitir error cuando la condición es falsa")
    void validateCondition_shouldEmitError_whenConditionIsFalse() {
        // Given
        boolean falseCondition = false;
        Supplier<BusinessLogicException> exceptionSupplier = () -> BusinessLogicException.fieldBlank("testField");

        // When & Then
        StepVerifier.create(ValidationUtils.validateCondition(falseCondition, exceptionSupplier))
                .expectErrorMatches(error ->
                        error instanceof BusinessLogicException &&
                                error.getMessage().contains("testField")
                )
                .verify();
    }

    // ===============================
    // TESTS PARAMETRIZADOS
    // ===============================

    static Stream<Arguments> conditionTestCases() {
        return Stream.of(
                Arguments.of(true, "condición verdadera simple"),
                Arguments.of(1 > 0, "comparación numérica verdadera"),
                Arguments.of("test".equals("test"), "comparación de strings verdadera"),
                Arguments.of(!false, "negación de falso"),
                Arguments.of(5 == 5, "igualdad verdadera")
        );
    }

    @ParameterizedTest
    @MethodSource("conditionTestCases")
    @DisplayName("Debe completar exitosamente para diferentes condiciones verdaderas")
    void validateCondition_shouldCompleteSuccessfully_forVariousTrueConditions(boolean condition, String description) {
        // When & Then
        StepVerifier.create(ValidationUtils.validateCondition(condition, BusinessLogicException::unknown))
                .verifyComplete();
    }

    static Stream<Arguments> falseConditionTestCases() {
        return Stream.of(
                Arguments.of(false, "condición falsa simple"),
                Arguments.of(1 < 0, "comparación numérica falsa"),
                Arguments.of("test".equals("different"), "comparación de strings falsa"),
                Arguments.of(!true, "negación de verdadero"),
                Arguments.of(5 == 3, "igualdad falsa")
        );
    }

    @ParameterizedTest
    @MethodSource("falseConditionTestCases")
    @DisplayName("Debe emitir error para diferentes condiciones falsas")
    void validateCondition_shouldEmitError_forVariousFalseConditions(boolean condition, String description) {
        // When & Then
        StepVerifier.create(ValidationUtils.validateCondition(condition, BusinessLogicException::unknown))
                .expectError(BusinessLogicException.class)
                .verify();
    }

    // ===============================
    // TESTS CON DIFERENTES TIPOS DE EXCEPCIONES
    // ===============================

    @Test
    @DisplayName("Debe emitir la excepción específica proporcionada - emailFormat")
    void validateCondition_shouldEmitSpecificException_emailFormat() {
        StepVerifier.create(ValidationUtils.validateCondition(false, BusinessLogicException::emailFormat))
                .expectErrorMatches(error ->
                        error instanceof BusinessLogicException &&
                                "U004".equals(((BusinessLogicException) error).getCode())
                )
                .verify();
    }

    @Test
    @DisplayName("Debe emitir la excepción específica proporcionada - emailTaken")
    void validateCondition_shouldEmitSpecificException_emailTaken() {
        StepVerifier.create(ValidationUtils.validateCondition(false, BusinessLogicException::emailTaken))
                .expectErrorMatches(error ->
                        error instanceof BusinessLogicException &&
                                "U005".equals(((BusinessLogicException) error).getCode())
                )
                .verify();
    }

    @Test
    @DisplayName("Debe emitir la excepción específica proporcionada - salaryUnbound")
    void validateCondition_shouldEmitSpecificException_salaryUnbound() {
        StepVerifier.create(ValidationUtils.validateCondition(false, BusinessLogicException::salaryUnbound))
                .expectErrorMatches(error ->
                        error instanceof BusinessLogicException &&
                                "U003".equals(((BusinessLogicException) error).getCode())
                )
                .verify();
    }

    @Test
    @DisplayName("Debe emitir la excepción específica proporcionada - fieldBlank")
    void validateCondition_shouldEmitSpecificException_fieldBlank() {
        String fieldName = "Email";
        StepVerifier.create(ValidationUtils.validateCondition(false, () -> BusinessLogicException.fieldBlank(fieldName)))
                .expectErrorMatches(error ->
                        error instanceof BusinessLogicException &&
                                "U002".equals(((BusinessLogicException) error).getCode()) &&
                                error.getMessage().contains(fieldName)
                )
                .verify();
    }

    @Test
    @DisplayName("Debe emitir la excepción específica proporcionada - fieldSizeOutOfBounds")
    void validateCondition_shouldEmitSpecificException_fieldSizeOutOfBounds() {
        String fieldName = "Name";
        StepVerifier.create(ValidationUtils.validateCondition(false, () -> BusinessLogicException.fieldSizeOutOfBounds(fieldName)))
                .expectErrorMatches(error ->
                        error instanceof BusinessLogicException &&
                                "U007".equals(((BusinessLogicException) error).getCode()) &&
                                error.getMessage().contains(fieldName)
                )
                .verify();
    }

    // ===============================
    // TESTS DE EVALUACIÓN LAZY
    // ===============================

    @Test
    @DisplayName("No debe evaluar el supplier cuando la condición es verdadera")
    void validateCondition_shouldNotEvaluateSupplier_whenConditionIsTrue() {
        // Given
        boolean[] supplierCalled = {false};
        Supplier<BusinessLogicException> exceptionSupplier = () -> {
            supplierCalled[0] = true;
            return BusinessLogicException.unknown();
        };

        // When
        StepVerifier.create(ValidationUtils.validateCondition(true, exceptionSupplier))
                .verifyComplete();

        // Then
        assertFalse(supplierCalled[0], "El supplier no debería haber sido llamado cuando la condición es verdadera");
    }

    @Test
    @DisplayName("Debe evaluar el supplier solo cuando la condición es falsa")
    void validateCondition_shouldEvaluateSupplier_whenConditionIsFalse() {
        // Given
        boolean[] supplierCalled = {false};
        Supplier<BusinessLogicException> exceptionSupplier = () -> {
            supplierCalled[0] = true;
            return BusinessLogicException.unknown();
        };

        // When
        StepVerifier.create(ValidationUtils.validateCondition(false, exceptionSupplier))
                .expectError(BusinessLogicException.class)
                .verify();

        // Then
        assertTrue(supplierCalled[0], "El supplier debería haber sido llamado cuando la condición es falsa");
    }

    // ===============================
    // TESTS DE INTEGRACIÓN REACTIVA
    // ===============================

    @Test
    @DisplayName("Debe funcionar correctamente en cadena reactiva")
    void validateCondition_shouldWorkInReactiveChain() {
        // Given
        String testValue = "validValue";

        // When & Then
        StepVerifier.create(
                        Mono.just(testValue)
                                .flatMap(value -> ValidationUtils.validateCondition(
                                        value != null && !value.isEmpty(),
                                        () -> BusinessLogicException.fieldBlank("testField")
                                ))
                                .then(ValidationUtils.validateCondition(
                                        testValue.length() <= 50,
                                        () -> BusinessLogicException.fieldSizeOutOfBounds("testField")
                                ))
                                .thenReturn(testValue)
                )
                .expectNext(testValue)
                .verifyComplete();
    }

    @Test
    @DisplayName("Debe fallar correctamente en cadena reactiva cuando alguna validación falla")
    void validateCondition_shouldFailInReactiveChain_whenValidationFails() {
        // Given
        String testValue = ""; // Valor vacío que fallará la primera validación

        // When & Then
        StepVerifier.create(
                        Mono.just(testValue)
                                .flatMap(value -> ValidationUtils.validateCondition(
                                        value != null && !value.isEmpty(),
                                        () -> BusinessLogicException.fieldBlank("testField")
                                ))
                                .then(ValidationUtils.validateCondition(
                                        testValue.length() <= 50,
                                        () -> BusinessLogicException.fieldSizeOutOfBounds("testField")
                                ))
                                .thenReturn(testValue)
                )
                .expectErrorMatches(error ->
                        error instanceof BusinessLogicException &&
                                error.getMessage().contains("testField")
                )
                .verify();
    }

    // ===============================
    // TESTS DE CASOS EXTREMOS
    // ===============================

    @Test
    @DisplayName("Debe manejar supplier que retorna RuntimeException")
    void validateCondition_shouldHandleRuntimeExceptionSupplier() {
        StepVerifier.create(ValidationUtils.validateCondition(false, () -> new RuntimeException("Test error")))
                .expectError(RuntimeException.class)
                .verify();
    }

    @Test
    @DisplayName("Debe manejar múltiples validaciones consecutivas exitosas")
    void validateCondition_shouldHandleMultipleSuccessfulValidations() {
        StepVerifier.create(
                        ValidationUtils.validateCondition(true, BusinessLogicException::unknown)
                                .then(ValidationUtils.validateCondition(5 > 3, BusinessLogicException::emailFormat))
                                .then(ValidationUtils.validateCondition("test".equals("test"), BusinessLogicException::salaryUnbound))
                )
                .verifyComplete();
    }

    @Test
    @DisplayName("Debe manejar validación con condiciones complejas")
    void validateCondition_shouldHandleComplexConditions() {
        // Given
        String email = "test@example.com";
        int age = 25;
        double salary = 2500000.0;

        // When & Then
        StepVerifier.create(
                        ValidationUtils.validateCondition(
                                        email != null && email.contains("@") && email.length() > 5,
                                        BusinessLogicException::emailFormat
                                )
                                .then(ValidationUtils.validateCondition(
                                        age >= 18 && age <= 65,
                                        () -> BusinessLogicException.fieldBlank("age")
                                ))
                                .then(ValidationUtils.validateCondition(
                                        salary > 0 && salary <= 15000000,
                                        BusinessLogicException::salaryUnbound
                                ))
                )
                .verifyComplete();
    }
}