package co.com.crediya.api;

import co.com.crediya.api.constants.ApiConstants;
import co.com.crediya.api.dto.ErrorDTO;
import co.com.crediya.api.dto.UserRequestDTO;
import co.com.crediya.api.dto.UserResponseDTO;
import co.com.crediya.api.exception.handler.GlobalExceptionHandler;
import co.com.crediya.api.mapper.UserMapper;
import co.com.crediya.model.constants.BusinessLogicConstants;
import co.com.crediya.model.exceptions.BusinessLogicException;
import co.com.crediya.model.logs.gateways.LoggerPort;
import co.com.crediya.model.user.User;
import co.com.crediya.usecase.user.UserUseCase;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.reactive.WebFluxTest;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.MediaType;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.context.ContextConfiguration;
import org.springframework.test.web.reactive.server.WebTestClient;
import reactor.core.publisher.Mono;

import java.math.BigDecimal;
import java.time.LocalDate;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.doNothing;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

@WebFluxTest
@ExtendWith(MockitoExtension.class)
@ContextConfiguration(classes = {
        RouterRest.class,
        Handler.class,
        GlobalExceptionHandler.class,
        RouterRestTest.TestConfig.class
})
class RouterRestTest {

    @Configuration
    static class TestConfig {
        @Bean
        public UserUseCase userUseCase() {
            return mock(UserUseCase.class);
        }

        @Bean
        public UserMapper userMapper() {
            return mock(UserMapper.class);
        }

        @Bean
        public LoggerPort loggerPort() {
            return mock(LoggerPort.class);
        }
    }

    @Autowired
    private WebTestClient webTestClient;

    @Autowired
    private UserUseCase userUseCase;

    @Autowired
    private UserMapper userMapper;

    @Autowired
    private LoggerPort logger;

    private UserRequestDTO requestDto;
    private UserResponseDTO responseDto;
    private User domainUser;
    private User savedUser;

    @BeforeEach
    void setUp() {
        // Setup test data
        requestDto = UserRequestDTO.builder()
                .firstName("John")
                .lastName("Doe")
                .email("john.doe@example.com")
                .baseSalary(new BigDecimal("5000000"))
                .phoneNumber("3001234567")
                .address("Main St 123")
                .birthdayDate(LocalDate.of(1990, 1, 15))
                .build();

        domainUser = User.builder()
                .firstName(requestDto.getFirstName())
                .lastName(requestDto.getLastName())
                .email(requestDto.getEmail())
                .baseSalary(requestDto.getBaseSalary())
                .phoneNumber(requestDto.getPhoneNumber())
                .address(requestDto.getAddress())
                .birthdayDate(requestDto.getBirthdayDate())
                .build();

        savedUser = User.builder()
                .firstName("John")
                .lastName("Doe")
                .email("john.doe@example.com")
                .baseSalary(new BigDecimal("5000000"))
                .phoneNumber("3001234567")
                .address("Main St 123")
                .birthdayDate(LocalDate.of(1990, 1, 15))
                .build();

        responseDto = UserResponseDTO.builder()
                .userId(123)
                .firstName("John")
                .lastName("Doe")
                .email("john.doe@example.com")
                .baseSalary(new BigDecimal("5000000"))
                .phoneNumber("3001234567")
                .address("Main St 123")
                .birthdayDate(LocalDate.of(1990, 1, 15))
                .build();

        when(userMapper.toDomain(any(UserRequestDTO.class))).thenReturn(domainUser);
        doNothing().when(logger).error(any(String.class), any(String.class), any(Throwable.class));
    }

    @Test
    @WithMockUser(roles = "USER")
    void saveUser_shouldReturnCreated_whenValidRequest() {
        // Arrange
        when(userUseCase.saveUser(any(User.class))).thenReturn(Mono.just(savedUser));
        when(userMapper.toResponseDto(any(User.class))).thenReturn(responseDto);

        // Act & Assert
        webTestClient.post()
                .uri(ApiConstants.ApiPaths.USERS_PATH)
                .contentType(MediaType.APPLICATION_JSON)
                .bodyValue(requestDto)
                .exchange()
                .expectStatus().isCreated()
                .expectHeader().contentType(MediaType.APPLICATION_JSON)
                .expectBody(UserResponseDTO.class)
                .value(response -> {
                    assertThat(response.getUserId()).isEqualTo(123);
                    assertThat(response.getEmail()).isEqualTo("john.doe@example.com");
                    assertThat(response.getFirstName()).isEqualTo("John");
                    assertThat(response.getLastName()).isEqualTo("Doe");
                });
    }

    @Test
    @WithMockUser(roles = "USER")
    void saveUser_shouldReturnConflict_whenEmailTaken() {
        // Arrange
        when(userUseCase.saveUser(any(User.class))).thenReturn(Mono.error(BusinessLogicException.emailTaken()));

        // Act & Assert
        webTestClient.post()
                .uri(ApiConstants.ApiPaths.USERS_PATH)
                .contentType(MediaType.APPLICATION_JSON)
                .bodyValue(requestDto)
                .exchange()
                .expectStatus().isEqualTo(409)
                .expectHeader().contentType(MediaType.APPLICATION_JSON)
                .expectBody(ErrorDTO.class)
                .value(error -> {
                    assertThat(error.getCode()).isEqualTo(BusinessLogicConstants.ErrorMessage.EMAIL_TAKEN_CODE);
                    assertThat(error.getMessage()).isEqualTo(BusinessLogicConstants.ErrorMessage.EMAIL_TAKEN);
                    assertThat(error.getPath()).isEqualTo(ApiConstants.ApiPaths.USERS_PATH);
                    assertThat(error.getTimestamp()).isNotNull();
                });
    }

    @Test
    @WithMockUser(roles = "USER")
    void saveUser_shouldReturnBadRequest_whenFieldBlank() {
        // Arrange
        UserRequestDTO invalidRequest = UserRequestDTO.builder()
                .firstName("") // Blank field triggers validation
                .lastName("Doe")
                .email("john.doe@example.com")
                .baseSalary(new BigDecimal("5000000"))
                .phoneNumber("3001234567")
                .address("Main St 123")
                .birthdayDate(LocalDate.of(1990, 1, 15))
                .build();

        // Act & Assert
        webTestClient.post()
                .uri(ApiConstants.ApiPaths.USERS_PATH)
                .contentType(MediaType.APPLICATION_JSON)
                .bodyValue(invalidRequest)
                .exchange()
                .expectStatus().isBadRequest()
                .expectHeader().contentType(MediaType.APPLICATION_JSON)
                .expectBody(ErrorDTO.class)
                .value(error -> {
                    assertThat(error.getCode()).isEqualTo(BusinessLogicConstants.ErrorMessage.FAIL_READ_REQUEST_CODE);
                    assertThat(error.getMessage()).isEqualTo(BusinessLogicConstants.ErrorMessage.FAIL_READ_REQUEST);
                    assertThat(error.getPath()).isEqualTo(ApiConstants.ApiPaths.USERS_PATH);
                    assertThat(error.getTimestamp()).isNotNull();
                });
    }

    @Test
    @WithMockUser(roles = "USER")
    void saveUser_shouldReturnBadRequest_whenSalaryUnbound() {
        // Arrange
        UserRequestDTO invalidRequest = UserRequestDTO.builder()
                .firstName("John")
                .lastName("Doe")
                .email("john.doe@example.com")
                .baseSalary(new BigDecimal("20000000")) // Exceeds max
                .phoneNumber("3001234567")
                .address("Main St 123")
                .birthdayDate(LocalDate.of(1990, 1, 15))
                .build();

        User invalidDomainUser = User.builder()
                .firstName("John")
                .lastName("Doe")
                .email("john.doe@example.com")
                .baseSalary(new BigDecimal("20000000"))
                .phoneNumber("3001234567")
                .address("Main St 123")
                .birthdayDate(LocalDate.of(1990, 1, 15))
                .build();

        when(userMapper.toDomain(any(UserRequestDTO.class))).thenReturn(invalidDomainUser);
        when(userUseCase.saveUser(any(User.class))).thenReturn(Mono.error(BusinessLogicException.salaryUnbound()));

        // Act & Assert
        webTestClient.post()
                .uri(ApiConstants.ApiPaths.USERS_PATH)
                .contentType(MediaType.APPLICATION_JSON)
                .bodyValue(invalidRequest)
                .exchange()
                .expectStatus().isBadRequest()
                .expectHeader().contentType(MediaType.APPLICATION_JSON)
                .expectBody(ErrorDTO.class)
                .value(error -> {
                    assertThat(error.getCode()).isEqualTo(BusinessLogicConstants.ErrorMessage.SALARY_UNBOUND_CODE);
                    assertThat(error.getMessage()).isEqualTo(BusinessLogicConstants.ErrorMessage.SALARY_UNBOUND);
                    assertThat(error.getPath()).isEqualTo(ApiConstants.ApiPaths.USERS_PATH);
                    assertThat(error.getTimestamp()).isNotNull();
                });
    }

    @Test
    @WithMockUser(roles = "USER")
    void saveUser_shouldReturnBadRequest_whenInvalidJson() {
        // Arrange
        String invalidJson = "{ \"firstName\": \"John\", \"lastName\": \"Doe\", \"email\": \"john.doe@example.com\", \"baseSalary\": \"invalid\" }";

        // Act & Assert
        webTestClient.post()
                .uri(ApiConstants.ApiPaths.USERS_PATH)
                .contentType(MediaType.APPLICATION_JSON)
                .bodyValue(invalidJson)
                .exchange()
                .expectStatus().isBadRequest()
                .expectHeader().contentType(MediaType.APPLICATION_JSON)
                .expectBody(ErrorDTO.class)
                .value(error -> {
                    assertThat(error.getCode()).isEqualTo(BusinessLogicConstants.ErrorMessage.FAIL_READ_REQUEST_CODE);
                    assertThat(error.getMessage()).isEqualTo(BusinessLogicConstants.ErrorMessage.FAIL_READ_REQUEST);
                    assertThat(error.getPath()).isEqualTo(ApiConstants.ApiPaths.USERS_PATH);
                    assertThat(error.getTimestamp()).isNotNull();
                });
    }

    @Test
    @WithMockUser(roles = "USER")
    void saveUser_shouldReturnInternalServerError_whenUnexpectedException() {
        // Arrange
        when(userUseCase.saveUser(any(User.class))).thenReturn(Mono.error(new RuntimeException("Unexpected error")));

        // Act & Assert
        webTestClient.post()
                .uri(ApiConstants.ApiPaths.USERS_PATH)
                .contentType(MediaType.APPLICATION_JSON)
                .bodyValue(requestDto)
                .exchange()
                .expectStatus().is5xxServerError()
                .expectHeader().contentType(MediaType.APPLICATION_JSON)
                .expectBody(ErrorDTO.class)
                .value(error -> {
                    assertThat(error.getCode()).isEqualTo(BusinessLogicConstants.ErrorMessage.UNKNOWN_CODE);
                    assertThat(error.getMessage()).isEqualTo(BusinessLogicConstants.ErrorMessage.UNKNOWN_ERROR);
                    assertThat(error.getPath()).isEqualTo(ApiConstants.ApiPaths.USERS_PATH);
                    assertThat(error.getTimestamp()).isNotNull();
                });
    }

    @Test
    @WithMockUser(roles = "USER")
    void saveUser_shouldReturnBadRequest_whenEmailFormatInvalid() {
        // Arrange
        UserRequestDTO invalidRequest = UserRequestDTO.builder()
                .firstName("John")
                .lastName("Doe")
                .email("invalid-email") // Invalid email format
                .baseSalary(new BigDecimal("5000000"))
                .phoneNumber("3001234567")
                .address("Main St 123")
                .birthdayDate(LocalDate.of(1990, 1, 15))
                .build();

        User invalidDomainUser = User.builder()
                .firstName("John")
                .lastName("Doe")
                .email("invalid-email")
                .baseSalary(new BigDecimal("5000000"))
                .phoneNumber("3001234567")
                .address("Main St 123")
                .birthdayDate(LocalDate.of(1990, 1, 15))
                .build();

        when(userMapper.toDomain(any(UserRequestDTO.class))).thenReturn(invalidDomainUser);
        when(userUseCase.saveUser(any(User.class))).thenReturn(Mono.error(BusinessLogicException.emailFormat()));

        // Act & Assert
        webTestClient.post()
                .uri(ApiConstants.ApiPaths.USERS_PATH)
                .contentType(MediaType.APPLICATION_JSON)
                .bodyValue(invalidRequest)
                .exchange()
                .expectStatus().isBadRequest()
                .expectHeader().contentType(MediaType.APPLICATION_JSON)
                .expectBody(ErrorDTO.class)
                .value(error -> {
                    assertThat(error.getCode()).isEqualTo(BusinessLogicConstants.ErrorMessage.EMAIL_FORMAT_CODE);
                    assertThat(error.getMessage()).isEqualTo(BusinessLogicConstants.ErrorMessage.EMAIL_FORMAT);
                    assertThat(error.getPath()).isEqualTo(ApiConstants.ApiPaths.USERS_PATH);
                    assertThat(error.getTimestamp()).isNotNull();
                });
    }
}