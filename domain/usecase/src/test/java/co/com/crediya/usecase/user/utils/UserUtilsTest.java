package co.com.crediya.usecase.user.utils;

import co.com.crediya.model.constants.BusinessLogicConstants;
import co.com.crediya.model.exceptions.BusinessLogicException;
import co.com.crediya.model.user.User;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.params.provider.NullAndEmptySource;
import org.junit.jupiter.params.provider.ValueSource;
import reactor.test.StepVerifier;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.util.stream.Stream;

import static org.junit.jupiter.api.Assertions.*;

@DisplayName("UserUtils Tests")
class UserUtilsTest {

    private User buildValidUser() {
        return User.builder()
                .firstName("Juan")
                .lastName("Pérez")
                .birthdayDate(LocalDate.of(1990, 1, 1))
                .address("Calle 123")
                .phoneNumber("3001234567")
                .email("juan.perez@test.com")
                .baseSalary(BigDecimal.valueOf(2500000))
                .build();
    }

    // ===============================
    // TESTS PARA trim()
    // ===============================

    @Test
    @DisplayName("Debe trimear todos los campos de texto correctamente")
    void trim_shouldTrimAllTextFields() {
        // Given
        User userWithWhitespace = User.builder()
                .firstName("  Juan  ")
                .lastName("  Pérez  ")
                .address("  Calle 123  ")
                .phoneNumber("  300123456  ")
                .email("  juan@test.com  ")
                .baseSalary(BigDecimal.valueOf(2500000.123))
                .birthdayDate(LocalDate.of(1990, 5, 15))
                .build();

        // When & Then
        StepVerifier.create(UserUtils.trim(userWithWhitespace))
                .assertNext(trimmedUser -> {
                    assertEquals("Juan", trimmedUser.getFirstName());
                    assertEquals("Pérez", trimmedUser.getLastName());
                    assertEquals("Calle 123", trimmedUser.getAddress());
                    assertEquals("300123456", trimmedUser.getPhoneNumber());
                    assertEquals("juan@test.com", trimmedUser.getEmail());
                    assertEquals(BigDecimal.valueOf(2500000.12).setScale(2, RoundingMode.HALF_UP),
                            trimmedUser.getBaseSalary());
                })
                .verifyComplete();
    }

    @Test
    @DisplayName("Debe manejar campos nulos sin errores en trim")
    void trim_shouldHandleNullFields() {
        // Given
        User userWithNulls = User.builder()
                .firstName("Juan")
                .lastName(null)
                .address(null)
                .phoneNumber(null)
                .email("juan@test.com")
                .baseSalary(null)
                .build();

        // When & Then
        StepVerifier.create(UserUtils.trim(userWithNulls))
                .assertNext(trimmedUser -> {
                    assertEquals("Juan", trimmedUser.getFirstName());
                    assertNull(trimmedUser.getLastName());
                    assertNull(trimmedUser.getAddress());
                    assertNull(trimmedUser.getPhoneNumber());
                    assertEquals("juan@test.com", trimmedUser.getEmail());
                    assertNull(trimmedUser.getBaseSalary());
                })
                .verifyComplete();
    }

    @Test
    @DisplayName("Debe redondear el salario correctamente")
    void trim_shouldRoundSalaryCorrectly() {
        // Given
        User user = User.builder()
                .firstName("Test")
                .lastName("User")
                .email("test@test.com")
                .baseSalary(BigDecimal.valueOf(1234567.899))
                .build();

        // When & Then
        StepVerifier.create(UserUtils.trim(user))
                .assertNext(trimmedUser -> {
                    assertEquals(BigDecimal.valueOf(1234567.90).setScale(2, RoundingMode.HALF_UP),
                            trimmedUser.getBaseSalary());
                })
                .verifyComplete();
    }

    @Test
    @DisplayName("Debe manejar strings vacíos después de trim")
    void trim_shouldHandleEmptyStringsAfterTrim() {
        // Given
        User user = User.builder()
                .firstName("   ")
                .lastName("   ")
                .email("   ")
                .phoneNumber("   ")
                .address("   ")
                .baseSalary(BigDecimal.valueOf(1000))
                .build();

        // When & Then
        StepVerifier.create(UserUtils.trim(user))
                .assertNext(trimmedUser -> {
                    assertEquals("", trimmedUser.getFirstName());
                    assertEquals("", trimmedUser.getLastName());
                    assertEquals("", trimmedUser.getEmail());
                    assertEquals("", trimmedUser.getPhoneNumber());
                    assertEquals("", trimmedUser.getAddress());
                    assertEquals(BigDecimal.valueOf(1000.00).setScale(2, RoundingMode.HALF_UP), trimmedUser.getBaseSalary());
                })
                .verifyComplete();
    }

    // ===============================
    // TESTS PARA verifyUserData()
    // ===============================

    @Test
    @DisplayName("Debe validar exitosamente un usuario con datos válidos")
    void verifyUserData_shouldPassWithValidUser() {
        // Given
        User validUser = buildValidUser();

        // When & Then
        StepVerifier.create(UserUtils.verifyUserData(validUser))
                .expectNext(validUser)
                .verifyComplete();
    }

    @Test
    @DisplayName("Debe fallar cuando el usuario es nulo")
    void verifyUserData_shouldFailWhenUserIsNull() {
        StepVerifier.create(UserUtils.verifyUserData(null))
                .expectErrorMatches(error ->
                        error instanceof BusinessLogicException &&
                                BusinessLogicConstants.ErrorMessage.USER_NULL_CODE.equals(((BusinessLogicException) error).getCode())
                )
                .verify();
    }

    // ===============================
    // TESTS PARA CAMPOS OBLIGATORIOS
    // ===============================

    @ParameterizedTest
    @NullAndEmptySource
    @ValueSource(strings = {"   ", "\t", "\n"})
    @DisplayName("Debe fallar cuando firstName está en blanco o es nulo")
    void verifyUserData_shouldFailWhenFirstNameIsBlankOrNull(String firstName) {
        // Given
        User user = buildValidUser().toBuilder().firstName(firstName).build();

        // When & Then
        StepVerifier.create(UserUtils.verifyUserData(user))
                .expectErrorMatches(error ->
                        error instanceof BusinessLogicException &&
                                BusinessLogicConstants.ErrorMessage.REQUIRED_FIELDS_CODE.equals(((BusinessLogicException) error).getCode()) &&
                                error.getMessage().contains(BusinessLogicConstants.DefaultValues.NAME_FIELD)
                )
                .verify();
    }

    @ParameterizedTest
    @NullAndEmptySource
    @ValueSource(strings = {"   ", "\t", "\n"})
    @DisplayName("Debe fallar cuando lastName está en blanco o es nulo")
    void verifyUserData_shouldFailWhenLastNameIsBlankOrNull(String lastName) {
        // Given
        User user = buildValidUser().toBuilder().lastName(lastName).build();

        // When & Then
        StepVerifier.create(UserUtils.verifyUserData(user))
                .expectErrorMatches(error ->
                        error instanceof BusinessLogicException &&
                                BusinessLogicConstants.ErrorMessage.REQUIRED_FIELDS_CODE.equals(((BusinessLogicException) error).getCode()) &&
                                error.getMessage().contains(BusinessLogicConstants.DefaultValues.LAST_NAME_FIELD)
                )
                .verify();
    }

    @ParameterizedTest
    @NullAndEmptySource
    @ValueSource(strings = {"   ", "\t", "\n"})
    @DisplayName("Debe fallar cuando email está en blanco o es nulo")
    void verifyUserData_shouldFailWhenEmailIsBlankOrNull(String email) {
        // Given
        User user = buildValidUser().toBuilder().email(email).build();

        // When & Then
        StepVerifier.create(UserUtils.verifyUserData(user))
                .expectErrorMatches(error ->
                        error instanceof BusinessLogicException &&
                                BusinessLogicConstants.ErrorMessage.REQUIRED_FIELDS_CODE.equals(((BusinessLogicException) error).getCode()) &&
                                error.getMessage().contains(BusinessLogicConstants.DefaultValues.EMAIL_FIELD)
                )
                .verify();
    }

    @Test
    @DisplayName("Debe fallar cuando baseSalary es nulo")
    void verifyUserData_shouldFailWhenBaseSalaryIsNull() {
        // Given
        User user = buildValidUser().toBuilder().baseSalary(null).build();

        // When & Then
        StepVerifier.create(UserUtils.verifyUserData(user))
                .expectErrorMatches(error ->
                        error instanceof BusinessLogicException &&
                                BusinessLogicConstants.ErrorMessage.REQUIRED_FIELDS_CODE.equals(((BusinessLogicException) error).getCode()) &&
                                error.getMessage().contains(BusinessLogicConstants.DefaultValues.SALARY_FIELD)
                )
                .verify();
    }

    // ===============================
    // TESTS PARA SALARIO EN RANGO
    // ===============================

    static Stream<Arguments> validSalaryValues() {
        return Stream.of(
                Arguments.of(BigDecimal.ZERO, "salario mínimo"),
                Arguments.of(BusinessLogicConstants.DefaultValues.MAX_SALARY, "salario máximo"),
                Arguments.of(BigDecimal.valueOf(1000000), "salario intermedio"),
                Arguments.of(BigDecimal.valueOf(0.01), "salario mínimo positivo"),
                Arguments.of(BusinessLogicConstants.DefaultValues.MAX_SALARY.subtract(BigDecimal.ONE), "justo por debajo del máximo")
        );
    }

    @ParameterizedTest
    @MethodSource("validSalaryValues")
    @DisplayName("Debe pasar cuando el salario está en el rango permitido")
    void verifyUserData_shouldPassWhenSalaryInValidRange(BigDecimal salary, String description) {
        // Given
        User user = buildValidUser().toBuilder().baseSalary(salary).build();

        // When & Then
        StepVerifier.create(UserUtils.verifyUserData(user))
                .expectNext(user)
                .verifyComplete();
    }

    static Stream<Arguments> invalidSalaryValues() {
        return Stream.of(
                Arguments.of(BigDecimal.valueOf(-1), "salario negativo"),
                Arguments.of(BusinessLogicConstants.DefaultValues.MAX_SALARY.add(BigDecimal.ONE), "salario por encima del máximo"),
                Arguments.of(BigDecimal.valueOf(-1000000), "salario muy negativo")
        );
    }

    @ParameterizedTest
    @MethodSource("invalidSalaryValues")
    @DisplayName("Debe fallar cuando el salario está fuera del rango permitido")
    void verifyUserData_shouldFailWhenSalaryOutOfRange(BigDecimal salary, String description) {
        // Given
        User user = buildValidUser().toBuilder().baseSalary(salary).build();

        // When & Then
        StepVerifier.create(UserUtils.verifyUserData(user))
                .expectErrorMatches(error ->
                        error instanceof BusinessLogicException &&
                                BusinessLogicConstants.ErrorMessage.SALARY_UNBOUND_CODE.equals(((BusinessLogicException) error).getCode())
                )
                .verify();
    }

    // ===============================
    // TESTS PARA VALIDACIÓN DE EMAIL
    // ===============================

    static Stream<Arguments> invalidEmailFormats() {
        return Stream.of(
                Arguments.of("invalid-email", "email sin @"),
                Arguments.of("@domain.com", "email que inicia con @"),
                Arguments.of("user@", "email que termina con @"),
                Arguments.of("user@domain", "email sin TLD"),
                Arguments.of("user name@domain.com", "email con espacios"),
                Arguments.of("user@@domain.com", "email con doble @"),
                Arguments.of("user@.com", "email con dominio que inicia con punto"),
                Arguments.of("user@domain..com", "email con doble punto en dominio"),
                Arguments.of("user@domain-.com", "email con guión al final del dominio")
        );
    }

    @ParameterizedTest
    @MethodSource("invalidEmailFormats")
    @DisplayName("Debe fallar cuando el formato del email es inválido")
    void verifyUserData_shouldFailWhenEmailFormatIsInvalid(String email, String description) {
        // Given
        User user = buildValidUser().toBuilder().email(email).build();

        // When & Then
        StepVerifier.create(UserUtils.verifyUserData(user))
                .expectErrorMatches(error ->
                        error instanceof BusinessLogicException &&
                                BusinessLogicConstants.ErrorMessage.EMAIL_FORMAT_CODE.equals(((BusinessLogicException) error).getCode())
                )
                .verify();
    }

    static Stream<Arguments> validEmailFormats() {
        return Stream.of(
                Arguments.of("user@domain.com", "email básico válido"),
                Arguments.of("user.name@domain.com", "email con punto en usuario"),
                Arguments.of("user+tag@domain.com", "email con plus"),
                Arguments.of("user123@domain123.com", "email con números"),
                Arguments.of("user@sub.domain.com", "email con subdominio"),
                Arguments.of("a@b.co", "email mínimo válido"),
                Arguments.of("test.email+tag@example-domain.co.uk", "email complejo válido")
        );
    }

    @ParameterizedTest
    @MethodSource("validEmailFormats")
    @DisplayName("Debe pasar cuando el formato del email es válido")
    void verifyUserData_shouldPassWhenEmailFormatIsValid(String email, String description) {
        // Given
        User user = buildValidUser().toBuilder().email(email).build();

        // When & Then
        StepVerifier.create(UserUtils.verifyUserData(user))
                .expectNext(user)
                .verifyComplete();
    }

    // ===============================
    // TESTS DE LONGITUD EN LÍMITES
    // ===============================

    @Test
    @DisplayName("Debe pasar cuando los campos están exactamente en el límite máximo")
    void verifyUserData_shouldPassWhenFieldsAtMaxLength() {
        // Given
        String maxLengthName = "a".repeat(BusinessLogicConstants.DefaultValues.MAX_LENGTH_NAME);
        String maxLengthLastName = "b".repeat(BusinessLogicConstants.DefaultValues.MAX_LENGTH_LAST_NAME);
        String maxLengthEmail = "c".repeat(BusinessLogicConstants.DefaultValues.MAX_LENGTH_EMAIL - "@test.com".length()) + "@test.com";
        String maxLengthPhone = "1".repeat(BusinessLogicConstants.DefaultValues.MAX_LENGTH_PHONE);
        String maxLengthAddress = "d".repeat(BusinessLogicConstants.DefaultValues.MAX_LENGTH_ADDRESS);

        User user = User.builder()
                .firstName(maxLengthName)
                .lastName(maxLengthLastName)
                .email(maxLengthEmail)
                .phoneNumber(maxLengthPhone)
                .address(maxLengthAddress)
                .baseSalary(BigDecimal.valueOf(1000000))
                .build();

        // When & Then
        StepVerifier.create(UserUtils.verifyUserData(user))
                .expectNext(user)
                .verifyComplete();
    }

    static Stream<Arguments> outOfBoundsFields() {
        return Stream.of(
                Arguments.of("firstName", "a".repeat(51), BusinessLogicConstants.DefaultValues.NAME_FIELD),
                Arguments.of("lastName", "b".repeat(51), BusinessLogicConstants.DefaultValues.LAST_NAME_FIELD),
                Arguments.of("email", "c".repeat(101) + "@test.com", BusinessLogicConstants.DefaultValues.EMAIL_FIELD),
                Arguments.of("phoneNumber", "1".repeat(21), BusinessLogicConstants.DefaultValues.PHONE_FIELD),
                Arguments.of("address", "d".repeat(256), BusinessLogicConstants.DefaultValues.ADDRESS_FIELD)
        );
    }

    @ParameterizedTest
    @MethodSource("outOfBoundsFields")
    @DisplayName("Debe fallar cuando un campo excede la longitud máxima")
    void verifyUserData_shouldFailWhenFieldExceedsMaxLength(String field, String value, String fieldName) {
        // Given
        User.UserBuilder builder = buildValidUser().toBuilder();
        switch (field) {
            case "firstName" -> builder.firstName(value);
            case "lastName" -> builder.lastName(value);
            case "email" -> builder.email(value);
            case "phoneNumber" -> builder.phoneNumber(value);
            case "address" -> builder.address(value);
        }
        User user = builder.build();

        // When & Then
        StepVerifier.create(UserUtils.verifyUserData(user))
                .expectErrorMatches(error ->
                        error instanceof BusinessLogicException &&
                                BusinessLogicConstants.ErrorMessage.SIZE_OUT_OF_BOUNDS_CODE.equals(((BusinessLogicException) error).getCode()) &&
                                error.getMessage().contains(fieldName)
                )
                .verify();
    }

    // ===============================
    // TESTS DE CASOS EXTREMOS
    // ===============================

    @Test
    @DisplayName("Debe manejar usuario con todos los campos opcionales nulos")
    void verifyUserData_shouldHandleUserWithAllOptionalFieldsNull() {
        // Given
        User userMinimalData = User.builder()
                .firstName("Ana")
                .lastName("García")
                .email("ana.garcia@test.com")
                .baseSalary(BigDecimal.valueOf(1500000))
                .birthdayDate(null)
                .address(null)
                .phoneNumber(null)
                .build();

        // When & Then
        StepVerifier.create(UserUtils.verifyUserData(userMinimalData))
                .expectNext(userMinimalData)
                .verifyComplete();
    }

    @Test
    @DisplayName("Debe validar correctamente usuario con caracteres especiales válidos")
    void verifyUserData_shouldHandleSpecialCharacters() {
        // Given
        User user = User.builder()
                .firstName("José María")
                .lastName("Rodríguez-López")
                .email("jose.maria@domain-test.com")
                .phoneNumber("(+57) 300-123-4567")
                .address("Carrera 7 #32-16, Apto. 501")
                .baseSalary(BigDecimal.valueOf(2750000))
                .birthdayDate(LocalDate.of(1985, 12, 25))
                .build();

        // When & Then
        StepVerifier.create(UserUtils.verifyUserData(user))
                .expectNext(user)
                .verifyComplete();
    }

    // ===============================
    // TEST ADICIONAL PARA CUBRIR MÁS CASOS
    // ===============================

    @Test
    @DisplayName("Debe fallar en el primer campo inválido en la cadena de validaciones")
    void verifyUserData_shouldFailOnFirstInvalidFieldInChain() {
        // Given
        User user = buildValidUser().toBuilder()
                .firstName("")
                .email("invalid")
                .baseSalary(BigDecimal.valueOf(-1))
                .build();

        // When & Then
        StepVerifier.create(UserUtils.verifyUserData(user))
                .expectErrorMatches(error ->
                        error instanceof BusinessLogicException &&
                                BusinessLogicConstants.ErrorMessage.REQUIRED_FIELDS_CODE.equals(((BusinessLogicException) error).getCode()) &&
                                error.getMessage().contains(BusinessLogicConstants.DefaultValues.NAME_FIELD)
                )
                .verify();
    }
}