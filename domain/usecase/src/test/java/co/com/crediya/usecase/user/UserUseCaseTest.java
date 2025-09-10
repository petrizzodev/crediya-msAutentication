package co.com.crediya.usecase.user;

import co.com.crediya.model.constants.BusinessLogicConstants;
import co.com.crediya.model.exceptions.BusinessLogicException;
import co.com.crediya.model.logs.gateways.LoggerPort;
import co.com.crediya.model.transaction.gateways.TransactionalPort;
import co.com.crediya.model.user.User;
import co.com.crediya.model.user.gateways.UserGateway;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.junit.jupiter.MockitoExtension;
import reactor.core.publisher.Mono;
import reactor.test.StepVerifier;

import java.math.BigDecimal;
import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
@DisplayName("UserUseCase Tests")
class UserUseCaseTest {

    @Mock
    private UserGateway userGateway;

    @Mock
    private LoggerPort logger;

    @Mock
    private TransactionalPort transactionalPort;

    private UserUseCase userUseCase;

    @BeforeEach
    void setUp() {
        // Setup para que transactionalPort retorne el mismo Mono que recibe
        when(transactionalPort.transactional(Mockito.<Mono<User>>any()))
                .thenAnswer(invocation -> invocation.getArgument(0));

        userUseCase = new UserUseCase(userGateway, logger, transactionalPort);
    }

    private User buildValidUser() {
        return User.builder()
                .firstName("Juan")
                .lastName("Pérez")
                .birthdayDate(LocalDate.of(1990, 5, 15))
                .address("Carrera 7 # 32-16")
                .phoneNumber("3001234567")
                .email("juan.perez@email.com")
                .baseSalary(BigDecimal.valueOf(2500000))
                .build();
    }

    private User buildUserWithWhitespace() {
        return User.builder()
                .firstName("  María  ")
                .lastName("  González  ")
                .address("  Calle 123  ")
                .phoneNumber("  300123456  ")
                .email("  maria@test.com  ")
                .baseSalary(BigDecimal.valueOf(1500000.555))
                .build();
    }

    @Test
    @DisplayName("Debe guardar usuario exitosamente cuando los datos son válidos")
    void saveUser_shouldSaveSuccessfully_whenValidUser() {
        // Given
        User validUser = buildValidUser();
        User savedUser = validUser.toBuilder().build();

        when(userGateway.exists(any(User.class))).thenReturn(Mono.just(false));
        when(userGateway.save(any(User.class))).thenReturn(Mono.just(savedUser));

        // When & Then
        StepVerifier.create(userUseCase.saveUser(validUser))
                .expectNext(savedUser)
                .verifyComplete();

        // Verify interactions
        verify(userGateway).exists(any(User.class));
        verify(userGateway).save(any(User.class));
        verify(transactionalPort).transactional(any(Mono.class));
        verify(logger).info(contains(BusinessLogicConstants.LogMessages.START_SAVING_USER_PROCESS), eq(validUser.getEmail()));
        verify(logger).info(eq(BusinessLogicConstants.LogMessages.SAVED_USER));
    }

    @Test
    @DisplayName("Debe fallar cuando el usuario es nulo")
    void saveUser_shouldFail_whenUserIsNull() {
        // When & Then
        StepVerifier.create(userUseCase.saveUser(null))
                .expectError(BusinessLogicException.class)
                .verify();

        // Verify no interactions with gateway
        verifyNoInteractions(userGateway);
        verify(logger).info(contains(BusinessLogicConstants.LogMessages.START_SAVING_USER_PROCESS), eq("null"));
        verify(logger).error(contains(BusinessLogicConstants.ErrorMessage.ERROR_SAVING_USER), eq("null"), any(BusinessLogicException.class));
    }

    @Test
    @DisplayName("Debe fallar cuando el email ya existe")
    void saveUser_shouldFail_whenEmailAlreadyExists() {
        // Given
        User user = buildValidUser();

        when(userGateway.exists(any(User.class))).thenReturn(Mono.just(true));

        // When & Then
        StepVerifier.create(userUseCase.saveUser(user))
                .expectErrorMatches(error ->
                        error instanceof BusinessLogicException &&
                                ((BusinessLogicException) error).getCode().equals(BusinessLogicConstants.ErrorMessage.EMAIL_TAKEN_CODE)
                )
                .verify();

        // Verify interactions
        verify(userGateway).exists(any(User.class));
        verify(userGateway, never()).save(any(User.class));
        verify(logger).error(contains(BusinessLogicConstants.ErrorMessage.ERROR_SAVING_USER), eq(user.getEmail()), any(BusinessLogicException.class));
    }

    @Test
    @DisplayName("Debe trimear espacios en blanco correctamente")
    void saveUser_shouldTrimWhitespace_whenUserHasWhitespace() {
        // Given
        User userWithWhitespace = buildUserWithWhitespace();
        User expectedUser = User.builder()
                .firstName("María")
                .lastName("González")
                .address("Calle 123")
                .phoneNumber("300123456")
                .email("maria@test.com")
                .baseSalary(BigDecimal.valueOf(1500000.56).setScale(2, java.math.RoundingMode.HALF_UP))
                .build();

        when(userGateway.exists(any(User.class))).thenReturn(Mono.just(false));
        when(userGateway.save(any(User.class))).thenReturn(Mono.just(expectedUser));

        // When & Then
        StepVerifier.create(userUseCase.saveUser(userWithWhitespace))
                .expectNext(expectedUser)
                .verifyComplete();

        // Verify que se llama save con el usuario trimmed
        ArgumentCaptor<User> userCaptor = ArgumentCaptor.forClass(User.class);
        verify(userGateway).save(userCaptor.capture());

        User capturedUser = userCaptor.getValue();
        assertEquals("María", capturedUser.getFirstName());
        assertEquals("González", capturedUser.getLastName());
        assertEquals("maria@test.com", capturedUser.getEmail());
        assertEquals(BigDecimal.valueOf(1500000.56).setScale(2, java.math.RoundingMode.HALF_UP), capturedUser.getBaseSalary());
    }

    @Test
    @DisplayName("Debe fallar cuando el nombre está en blanco")
    void saveUser_shouldFail_whenFirstNameIsBlank() {
        // Given
        User user = buildValidUser().toBuilder().firstName("   ").build();

        // When & Then
        StepVerifier.create(userUseCase.saveUser(user))
                .expectErrorMatches(error ->
                        error instanceof BusinessLogicException &&
                                ((BusinessLogicException) error).getCode().equals(BusinessLogicConstants.ErrorMessage.REQUIRED_FIELDS_CODE)
                )
                .verify();

        verify(userGateway, never()).save(any(User.class));
    }

    @Test
    @DisplayName("Debe fallar cuando el apellido está en blanco")
    void saveUser_shouldFail_whenLastNameIsBlank() {
        // Given
        User user = buildValidUser().toBuilder().lastName("").build();

        // When & Then
        StepVerifier.create(userUseCase.saveUser(user))
                .expectErrorMatches(error ->
                        error instanceof BusinessLogicException &&
                                ((BusinessLogicException) error).getCode().equals(BusinessLogicConstants.ErrorMessage.REQUIRED_FIELDS_CODE)
                )
                .verify();
    }

    @Test
    @DisplayName("Debe fallar cuando el email está en blanco")
    void saveUser_shouldFail_whenEmailIsBlank() {
        // Given
        User user = buildValidUser().toBuilder().email("   ").build();

        // When & Then
        StepVerifier.create(userUseCase.saveUser(user))
                .expectErrorMatches(error ->
                        error instanceof BusinessLogicException &&
                                ((BusinessLogicException) error).getCode().equals(BusinessLogicConstants.ErrorMessage.REQUIRED_FIELDS_CODE)
                )
                .verify();
    }

    @Test
    @DisplayName("Debe fallar cuando el salario es nulo")
    void saveUser_shouldFail_whenBaseSalaryIsNull() {
        // Given
        User user = buildValidUser().toBuilder().baseSalary(null).build();

        // When & Then
        StepVerifier.create(userUseCase.saveUser(user))
                .expectErrorMatches(error ->
                        error instanceof BusinessLogicException &&
                                ((BusinessLogicException) error).getCode().equals(BusinessLogicConstants.ErrorMessage.REQUIRED_FIELDS_CODE)
                )
                .verify();
    }

    @Test
    @DisplayName("Debe fallar cuando el formato del email es inválido")
    void saveUser_shouldFail_whenEmailFormatIsInvalid() {
        // Given
        User user = buildValidUser().toBuilder().email("email-invalido").build();

        // When & Then
        StepVerifier.create(userUseCase.saveUser(user))
                .expectErrorMatches(error ->
                        error instanceof BusinessLogicException &&
                                ((BusinessLogicException) error).getCode().equals(BusinessLogicConstants.ErrorMessage.EMAIL_FORMAT_CODE)
                )
                .verify();
    }

    @Test
    @DisplayName("Debe fallar cuando el salario está fuera del rango permitido - muy bajo")
    void saveUser_shouldFail_whenSalaryTooLow() {
        // Given
        User user = buildValidUser().toBuilder().baseSalary(BigDecimal.valueOf(-100)).build();

        // When & Then
        StepVerifier.create(userUseCase.saveUser(user))
                .expectErrorMatches(error ->
                        error instanceof BusinessLogicException &&
                                ((BusinessLogicException) error).getCode().equals(BusinessLogicConstants.ErrorMessage.SALARY_UNBOUND_CODE)
                )
                .verify();
    }

    @Test
    @DisplayName("Debe fallar cuando el salario está fuera del rango permitido - muy alto")
    void saveUser_shouldFail_whenSalaryTooHigh() {
        // Given
        User user = buildValidUser().toBuilder().baseSalary(BigDecimal.valueOf(20000000)).build();

        // When & Then
        StepVerifier.create(userUseCase.saveUser(user))
                .expectErrorMatches(error ->
                        error instanceof BusinessLogicException &&
                                ((BusinessLogicException) error).getCode().equals(BusinessLogicConstants.ErrorMessage.SALARY_UNBOUND_CODE)
                )
                .verify();
    }

    @Test
    @DisplayName("Debe fallar cuando el nombre excede la longitud máxima")
    void saveUser_shouldFail_whenFirstNameTooLong() {
        // Given
        String longName = "a".repeat(51); // Más de 50 caracteres
        User user = buildValidUser().toBuilder().firstName(longName).build();

        // When & Then
        StepVerifier.create(userUseCase.saveUser(user))
                .expectErrorMatches(error ->
                        error instanceof BusinessLogicException &&
                                ((BusinessLogicException) error).getCode().equals(BusinessLogicConstants.ErrorMessage.SIZE_OUT_OF_BOUNDS_CODE)
                )
                .verify();
    }

    @Test
    @DisplayName("Debe fallar cuando el apellido excede la longitud máxima")
    void saveUser_shouldFail_whenLastNameTooLong() {
        // Given
        String longLastName = "b".repeat(51); // Más de 50 caracteres
        User user = buildValidUser().toBuilder().lastName(longLastName).build();

        // When & Then
        StepVerifier.create(userUseCase.saveUser(user))
                .expectErrorMatches(error ->
                        error instanceof BusinessLogicException &&
                                ((BusinessLogicException) error).getCode().equals(BusinessLogicConstants.ErrorMessage.SIZE_OUT_OF_BOUNDS_CODE)
                )
                .verify();
    }

    @Test
    @DisplayName("Debe guardar exitosamente cuando los campos opcionales son nulos")
    void saveUser_shouldSaveSuccessfully_whenOptionalFieldsAreNull() {
        // Given
        User user = User.builder()
                .firstName("Ana")
                .lastName("López")
                .birthdayDate(null)
                .address(null)
                .phoneNumber(null)
                .email("ana.lopez@test.com")
                .baseSalary(BigDecimal.valueOf(3000000))
                .build();

        when(userGateway.exists(any(User.class))).thenReturn(Mono.just(false));
        when(userGateway.save(any(User.class))).thenReturn(Mono.just(user));

        // When & Then
        StepVerifier.create(userUseCase.saveUser(user))
                .expectNext(user)
                .verifyComplete();

        verify(userGateway).save(any(User.class));
    }

    @Test
    @DisplayName("Debe manejar excepción durante la verificación de email existente")
    void saveUser_shouldHandleException_whenCheckingExistingEmailFails() {
        // Given
        User user = buildValidUser();
        RuntimeException databaseError = new RuntimeException("Database connection error");

        when(userGateway.exists(any(User.class))).thenReturn(Mono.error(databaseError));

        // When & Then
        StepVerifier.create(userUseCase.saveUser(user))
                .expectError(RuntimeException.class)
                .verify();

        verify(userGateway, never()).save(any(User.class));
        verify(logger).error(contains(BusinessLogicConstants.ErrorMessage.ERROR_SAVING_USER), eq(user.getEmail()), any(RuntimeException.class));
    }

    @Test
    @DisplayName("Debe manejar excepción durante el guardado")
    void saveUser_shouldHandleException_whenSavingUserFails() {
        // Given
        User user = buildValidUser();
        RuntimeException saveError = new RuntimeException("Error saving to database");

        when(userGateway.exists(any(User.class))).thenReturn(Mono.just(false));
        when(userGateway.save(any(User.class))).thenReturn(Mono.error(saveError));

        // When & Then
        StepVerifier.create(userUseCase.saveUser(user))
                .expectError(RuntimeException.class)
                .verify();

        verify(userGateway).exists(any(User.class));
        verify(userGateway).save(any(User.class));
        verify(logger).error(contains(BusinessLogicConstants.ErrorMessage.ERROR_SAVING_USER), eq(user.getEmail()), any(RuntimeException.class));
    }

    @Test
    @DisplayName("Debe validar que el puerto transaccional sea utilizado")
    void saveUser_shouldUseTransactionalPort() {
        // Given
        User user = buildValidUser();

        when(userGateway.exists(any(User.class))).thenReturn(Mono.just(false));
        when(userGateway.save(any(User.class))).thenReturn(Mono.just(user));

        // When
        StepVerifier.create(userUseCase.saveUser(user))
                .expectNext(user)
                .verifyComplete();

        // Then
        verify(transactionalPort).transactional(any(Mono.class));
    }
}