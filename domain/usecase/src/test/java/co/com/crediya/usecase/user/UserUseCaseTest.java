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
import java.math.RoundingMode;

import org.mockito.Mock;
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
        when(transactionalPort.transactional(any(Mono.class)))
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
                .expectErrorMatches(error ->
                        error instanceof BusinessLogicException &&
                                BusinessLogicConstants.ErrorMessage.USER_NULL_CODE.equals(((BusinessLogicException) error).getCode())
                )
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
                                BusinessLogicConstants.ErrorMessage.EMAIL_TAKEN_CODE.equals(((BusinessLogicException) error).getCode())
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
                .baseSalary(BigDecimal.valueOf(1500000.56).setScale(2, RoundingMode.HALF_UP))
                .build();

        when(userGateway.exists(any(User.class))).thenReturn(Mono.just(false));
        when(userGateway.save(any(User.class))).thenReturn(Mono.just(expectedUser));

        // When & Then
        StepVerifier.create(userUseCase.saveUser(userWithWhitespace))
                .expectNext(expectedUser)
                .verifyComplete();

        // Verify trimmed user was used
        ArgumentCaptor<User> captor = ArgumentCaptor.forClass(User.class);
        verify(userGateway).save(captor.capture());
        User captured = captor.getValue();
        assertEquals("María", captured.getFirstName());
        assertEquals(BigDecimal.valueOf(1500000.56).setScale(2, RoundingMode.HALF_UP), captured.getBaseSalary());
    }

    @Test
    @DisplayName("Debe fallar cuando el formato del email es inválido")
    void saveUser_shouldFail_whenEmailFormatInvalid() {
        // Given
        User user = buildValidUser().toBuilder().email("invalid-email").build();

        // When & Then
        StepVerifier.create(userUseCase.saveUser(user))
                .expectErrorMatches(error ->
                        error instanceof BusinessLogicException &&
                                BusinessLogicConstants.ErrorMessage.EMAIL_FORMAT_CODE.equals(((BusinessLogicException) error).getCode())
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
                                BusinessLogicConstants.ErrorMessage.SALARY_UNBOUND_CODE.equals(((BusinessLogicException) error).getCode())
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
                                BusinessLogicConstants.ErrorMessage.SALARY_UNBOUND_CODE.equals(((BusinessLogicException) error).getCode())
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
                                BusinessLogicConstants.ErrorMessage.SIZE_OUT_OF_BOUNDS_CODE.equals(((BusinessLogicException) error).getCode())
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
                                BusinessLogicConstants.ErrorMessage.SIZE_OUT_OF_BOUNDS_CODE.equals(((BusinessLogicException) error).getCode())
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
                .expectErrorMatches(error ->
                        error instanceof RuntimeException &&
                                error.getMessage().equals("Database connection error")
                )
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
                .expectErrorMatches(error ->
                        error instanceof RuntimeException &&
                                error.getMessage().equals("Error saving to database")
                )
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

    // ===============================
    // TESTS ADICIONALES PARA CUBRIR MÁS CASOS
    // ===============================

    @Test
    @DisplayName("Debe loggear error correctamente cuando falla validación")
    void saveUser_shouldLogError_whenValidationFails() {
        // Given
        User user = buildValidUser().toBuilder().email("invalid").build();

        // When & Then
        StepVerifier.create(userUseCase.saveUser(user))
                .expectErrorMatches(error ->
                        error instanceof BusinessLogicException &&
                                BusinessLogicConstants.ErrorMessage.EMAIL_FORMAT_CODE.equals(((BusinessLogicException) error).getCode())
                )
                .verify();

        verify(logger).info(contains(BusinessLogicConstants.LogMessages.START_SAVING_USER_PROCESS), eq(user.getEmail()));
        verify(logger).error(contains(BusinessLogicConstants.ErrorMessage.ERROR_SAVING_USER), eq(user.getEmail()), any(BusinessLogicException.class));
        verifyNoInteractions(userGateway);
    }

    @Test
    @DisplayName("Debe no llamar a save si checkEmail falla")
    void saveUser_shouldNotCallSave_ifCheckEmailFails() {
        // Given
        User user = buildValidUser();
        when(userGateway.exists(any(User.class))).thenReturn(Mono.just(true));

        // When & Then
        StepVerifier.create(userUseCase.saveUser(user))
                .expectErrorMatches(error ->
                        error instanceof BusinessLogicException &&
                                BusinessLogicConstants.ErrorMessage.EMAIL_TAKEN_CODE.equals(((BusinessLogicException) error).getCode())
                )
                .verify();

        verify(userGateway).exists(any(User.class));
        verify(userGateway, never()).save(any(User.class));
    }

    @Test
    @DisplayName("Debe manejar usuario con email null en logging")
    void saveUser_shouldHandleNullEmailInLogging() {
        // Given
        User user = buildValidUser().toBuilder().email(null).build();

        // When & Then
        StepVerifier.create(userUseCase.saveUser(user))
                .expectErrorMatches(error ->
                        error instanceof BusinessLogicException &&
                                BusinessLogicConstants.ErrorMessage.REQUIRED_FIELDS_CODE.equals(((BusinessLogicException) error).getCode())
                )
                .verify();

        verify(logger).info(contains(BusinessLogicConstants.LogMessages.START_SAVING_USER_PROCESS), eq("null"));
        verify(logger).error(contains(BusinessLogicConstants.ErrorMessage.ERROR_SAVING_USER), eq("null"), any(BusinessLogicException.class));
    }

    @Test
    @DisplayName("Debe verificar que saveUserTransaction se ejecute en transacción")
    void saveUser_shouldExecuteSaveUserTransactionInTransaction() {
        // Given
        User user = buildValidUser();
        when(userGateway.exists(any(User.class))).thenReturn(Mono.just(false));
        when(userGateway.save(any(User.class))).thenReturn(Mono.just(user));

        // When & Then
        StepVerifier.create(userUseCase.saveUser(user))
                .expectNext(user)
                .verifyComplete();

        verify(transactionalPort).transactional(any(Mono.class));
        verify(userGateway).save(any(User.class));
    }
}