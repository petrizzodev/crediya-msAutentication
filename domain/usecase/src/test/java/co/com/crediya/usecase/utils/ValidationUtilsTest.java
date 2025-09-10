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
                                error.getMessage().contains("testField") &&
                                "U002".equals(((BusinessLogicException) error).getCode())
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
                Arguments.of(5 == 5, "igualdad verdadera"),
                Arguments.of((true || false) && true, "expresión lógica compleja")
        );
    }

    @ParameterizedTest
    @MethodSource("conditionTestCases")
    @DisplayName("Debe completar exitosamente para diferentes condiciones verdaderas")
    void validateCondition_shouldCompleteSuccessfully_forVariousTrueConditions(boolean condition, String description) {
        StepVerifier.create(ValidationUtils.validateCondition(condition, BusinessLogicException::unknown))
                .verifyComplete();
    }

    static Stream<Arguments> falseConditionTestCases() {
        return Stream.of(
                Arguments.of(false, "condición falsa simple"),
                Arguments.of(1 < 0, "comparación numérica falsa"),
                Arguments.of("test".equals("different"), "comparación de strings falsa"),
                Arguments.of(!true, "negación de verdadero"),
                Arguments.of(5 == 3, "igualdad falsa"),
                Arguments.of((false && true) || false, "expresión lógica compleja falsa")
        );
    }

    @ParameterizedTest
    @MethodSource("falseConditionTestCases")
    @DisplayName("Debe emitir error para diferentes condiciones falsas")
    void validateCondition_shouldEmitError_forVariousFalseConditions(boolean condition, String description) {
        StepVerifier.create(ValidationUtils.validateCondition(condition, BusinessLogicException::unknown))
                .expectErrorMatches(error ->
                        error instanceof BusinessLogicException &&
                                "UNKNOWN".equals(((BusinessLogicException) error).getCode())
                )
                .verify();
    }

    // ===============================
    // TESTS CON DIFERENTES TIPOS DE EXCEPCIONES
    // ===============================

    @Test
    @DisplayName("Debe emitir excepción específica - emailFormat")
    void validateCondition_shouldEmitSpecificException_emailFormat() {
        StepVerifier.create(ValidationUtils.validateCondition(false, BusinessLogicException::emailFormat))
                .expectErrorMatches(error ->
                        error instanceof BusinessLogicException &&
                                "U004".equals(((BusinessLogicException) error).getCode())
                )
                .verify();
    }

    @Test
    @DisplayName("Debe emitir excepción específica - emailTaken")
    void validateCondition_shouldEmitSpecificException_emailTaken() {
        StepVerifier.create(ValidationUtils.validateCondition(false, BusinessLogicException::emailTaken))
                .expectErrorMatches(error ->
                        error instanceof BusinessLogicException &&
                                "U005".equals(((BusinessLogicException) error).getCode())
                )
                .verify();
    }

    @Test
    @DisplayName("Debe emitir excepción específica - salaryUnbound")
    void validateCondition_shouldEmitSpecificException_salaryUnbound() {
        StepVerifier.create(ValidationUtils.validateCondition(false, BusinessLogicException::salaryUnbound))
                .expectErrorMatches(error ->
                        error instanceof BusinessLogicException &&
                                "U003".equals(((BusinessLogicException) error).getCode())
                )
                .verify();
    }

    @Test
    @DisplayName("Debe emitir excepción específica - fieldBlank")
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
    @DisplayName("Debe emitir excepción específica - fieldSizeOutOfBounds")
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

    @Test
    @DisplayName("Debe emitir excepción específica - userNotFound")
    void validateCondition_shouldEmitSpecificException_userNotFound() {
        StepVerifier.create(ValidationUtils.validateCondition(false, BusinessLogicException::userNotFound))
                .expectErrorMatches(error ->
                        error instanceof BusinessLogicException &&
                                "U001".equals(((BusinessLogicException) error).getCode())
                )
                .verify();
    }

    @Test
    @DisplayName("Debe emitir excepción específica - idNumberTaken")
    void validateCondition_shouldEmitSpecificException_idNumberTaken() {
        StepVerifier.create(ValidationUtils.validateCondition(false, BusinessLogicException::idNumberTaken))
                .expectErrorMatches(error ->
                        error instanceof BusinessLogicException &&
                                "U006".equals(((BusinessLogicException) error).getCode())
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
        Supplier<Throwable> exceptionSupplier = () -> {
            supplierCalled[0] = true;
            return BusinessLogicException.unknown();
        };

        // When & Then
        StepVerifier.create(ValidationUtils.validateCondition(true, exceptionSupplier))
                .verifyComplete();

        // Verify supplier not called
        assertFalse(supplierCalled[0], "Supplier should not be called when condition is true");
    }

    @Test
    @DisplayName("Debe evaluar el supplier solo cuando la condición es falsa")
    void validateCondition_shouldEvaluateSupplier_whenConditionIsFalse() {
        // Given
        boolean[] supplierCalled = {false};
        Supplier<Throwable> exceptionSupplier = () -> {
            supplierCalled[0] = true;
            return BusinessLogicException.unknown();
        };

        // When & Then
        StepVerifier.create(ValidationUtils.validateCondition(false, exceptionSupplier))
                .expectError(BusinessLogicException.class)
                .verify();

        // Verify supplier was called
        assertTrue(supplierCalled[0], "Supplier should be called when condition is false");
    }

    // ===============================
    // TESTS PARA CUBRIR MÁS CASOS
    // ===============================

    @Test
    @DisplayName("Debe lanzar NullPointerException si el supplier es null")
    void validateCondition_shouldThrowNPE_whenSupplierIsNull() {
        // Given
        Supplier<Throwable> nullSupplier = null;

        // When & Then
        assertThrows(NullPointerException.class, () ->
                        ValidationUtils.validateCondition(false, nullSupplier).block(),
                "Should throw NullPointerException when supplier is null"
        );
    }

    @Test
    @DisplayName("Debe manejar supplier que lanza excepción inesperada")
    void validateCondition_shouldHandleSupplierThrowingUnexpectedException() {
        // Given
        Supplier<Throwable> throwingSupplier = () -> {
            throw new IllegalStateException("Supplier failed");
        };

        // When & Then
        StepVerifier.create(ValidationUtils.validateCondition(false, throwingSupplier))
                .expectErrorMatches(error ->
                        error instanceof IllegalStateException &&
                                error.getMessage().equals("Supplier failed")
                )
                .verify();
    }

    @Test
    @DisplayName("Debe manejar cadena de validaciones con error en la tercera validación")
    void validateCondition_shouldHandleChainWithErrorInThirdValidation() {
        // Given
        String email = "test@example.com";
        int age = 25;
        double salary = -100.0; // Invalid salary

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
                .expectErrorMatches(error ->
                        error instanceof BusinessLogicException &&
                                "U003".equals(((BusinessLogicException) error).getCode())
                )
                .verify();
    }

    @Test
    @DisplayName("Debe completar cadena de validaciones complejas exitosamente")
    void validateCondition_shouldCompleteComplexChainSuccessfully() {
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

    @Test
    @DisplayName("Debe manejar condición que depende de cómputo dinámico")
    void validateCondition_shouldHandleDynamicCondition() {
        // Given
        boolean[] conditionComputed = {false};
        Supplier<Boolean> dynamicCondition = () -> {
            conditionComputed[0] = true;
            return true;
        };

        // When & Then
        StepVerifier.create(
                        ValidationUtils.validateCondition(dynamicCondition.get(), () -> {
                            conditionComputed[0] = true;
                            return BusinessLogicException.unknown();
                        })
                )
                .verifyComplete();

        // Verify supplier not called
        assertTrue(conditionComputed[0], "Condition should be computed");
    }

    @Test
    @DisplayName("Debe manejar condiciones con múltiples operadores lógicos")
    void validateCondition_shouldHandleMultipleLogicalOperators() {
        // Given
        boolean a = true;
        boolean b = false;
        boolean c = true;

        // When & Then
        StepVerifier.create(
                        ValidationUtils.validateCondition(
                                (a || b) && c && (!b || a),
                                BusinessLogicException::unknown
                        )
                )
                .verifyComplete();
    }

    @Test
    @DisplayName("Debe manejar condición nula")
    void validateCondition_shouldHandleNullCondition() {
        // Given
        Boolean nullCondition = null;
        Supplier<BusinessLogicException> exceptionSupplier = BusinessLogicException::unknown;

        // When & Then
        StepVerifier.create(ValidationUtils.validateCondition(nullCondition != null && nullCondition, exceptionSupplier))
                .expectError(BusinessLogicException.class)
                .verify();
    }
}