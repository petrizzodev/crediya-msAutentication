package co.com.crediya.r2dbc;

import co.com.crediya.model.user.User;
import co.com.crediya.r2dbc.entity.UserEntity;
import co.com.crediya.r2dbc.mapper.PersistenceUserMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.Example;
import reactor.core.publisher.Mono;
import reactor.test.StepVerifier;

import java.math.BigDecimal;
import java.time.LocalDate;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class UserEntityRepositoryAdapterTest {

    @Mock
    private UserEntityRepository userRepository;

    @Mock
    private PersistenceUserMapper userMapper;

    @InjectMocks
    private UserEntityRepositoryAdapter userEntityRepositoryAdapter;

    private User testUser;
    private UserEntity testUserEntity;

    @BeforeEach
    void setUp() {
        testUser = User.builder()
                .firstName("John")
                .lastName("Doe")
                .email("john.doe@example.com")
                .baseSalary(new BigDecimal("50000"))
                .phoneNumber("1234567890")
                .address("123 Main St")
                .birthdayDate(LocalDate.of(1990, 1, 1))
                .build();

        testUserEntity = UserEntity.builder()
                .userId(1)
                .firstName("John")
                .lastName("Doe")
                .email("john.doe@example.com")
                .baseSalary(new BigDecimal("50000"))
                .phoneNumber("1234567890")
                .address("123 Main St")
                .birthdayDate(LocalDate.of(1990, 1, 1))
                .build();
    }

    @Test
    void shouldSaveUserSuccessfully() {
        // Given
        when(userMapper.toEntity(testUser)).thenReturn(testUserEntity);
        when(userRepository.save(testUserEntity)).thenReturn(Mono.just(testUserEntity));
        when(userMapper.toDomain(testUserEntity)).thenReturn(testUser);

        // When
        Mono<User> result = userEntityRepositoryAdapter.save(testUser);

        // Then
        StepVerifier.create(result)
                .expectNext(testUser)
                .verifyComplete();

        verify(userMapper).toEntity(testUser);
        verify(userRepository).save(testUserEntity);
        verify(userMapper).toDomain(testUserEntity);
    }

    @Test
    void shouldHandleErrorWhenSaving() {
        // Given
        RuntimeException exception = new RuntimeException("Database error");
        when(userMapper.toEntity(testUser)).thenReturn(testUserEntity);
        when(userRepository.save(testUserEntity)).thenReturn(Mono.error(exception));

        // When
        Mono<User> result = userEntityRepositoryAdapter.save(testUser);

        // Then
        StepVerifier.create(result)
                .expectErrorMatches(throwable -> throwable instanceof RuntimeException &&
                        throwable.getMessage().equals("Database error"))
                .verify();

        verify(userMapper).toEntity(testUser);
        verify(userRepository).save(testUserEntity);
        verify(userMapper, never()).toDomain(any());
    }

    @Test
    void shouldReturnTrueWhenUserExists() {
        // Given
        when(userMapper.toEntity(testUser)).thenReturn(testUserEntity);
        when(userRepository.exists(any(Example.class))).thenReturn(Mono.just(true));

        // When
        Mono<Boolean> result = userEntityRepositoryAdapter.exists(testUser);

        // Then
        StepVerifier.create(result)
                .expectNext(true)
                .verifyComplete();

        verify(userMapper).toEntity(testUser);
        verify(userRepository).exists(any(Example.class));
    }

    @Test
    void shouldReturnFalseWhenUserDoesNotExist() {
        // Given
        when(userMapper.toEntity(testUser)).thenReturn(testUserEntity);
        when(userRepository.exists(any(Example.class))).thenReturn(Mono.just(false));

        // When
        Mono<Boolean> result = userEntityRepositoryAdapter.exists(testUser);

        // Then
        StepVerifier.create(result)
                .expectNext(false)
                .verifyComplete();

        verify(userMapper).toEntity(testUser);
        verify(userRepository).exists(any(Example.class));
    }

    @Test
    void shouldHandleErrorWhenCheckingExistence() {
        // Given
        RuntimeException exception = new RuntimeException("Database connection error");
        when(userMapper.toEntity(testUser)).thenReturn(testUserEntity);
        when(userRepository.exists(any(Example.class))).thenReturn(Mono.error(exception));

        // When
        Mono<Boolean> result = userEntityRepositoryAdapter.exists(testUser);

        // Then
        StepVerifier.create(result)
                .expectErrorMatches(throwable -> throwable instanceof RuntimeException &&
                        throwable.getMessage().equals("Database connection error"))
                .verify();

        verify(userMapper).toEntity(testUser);
        verify(userRepository).exists(any(Example.class));
    }

    @Test
    void shouldHandleNullUser() {
        // Given
        User nullUser = null;

        // When & Then
        StepVerifier.create(userEntityRepositoryAdapter.save(nullUser))
                .expectError(NullPointerException.class)
                .verify();
    }

    @Test
    void shouldCreateExampleCorrectly() {
        // Given
        when(userMapper.toEntity(testUser)).thenReturn(testUserEntity);
        when(userRepository.exists(any(Example.class))).thenReturn(Mono.just(true));

        // When
        Mono<Boolean> result = userEntityRepositoryAdapter.exists(testUser);

        // Then
        StepVerifier.create(result)
                .expectNext(true)
                .verifyComplete();

        verify(userRepository).exists(argThat(example -> {
            UserEntity entity = ((Example<UserEntity>) example).getProbe();
            return entity.equals(testUserEntity);
        }));
    }

    @Test
    void shouldSaveUserWithNullFields() {
        // Given
        User userWithNulls = User.builder()
                .firstName("Jane")
                .lastName(null)
                .email("jane@example.com")
                .baseSalary(null)
                .phoneNumber(null)
                .address(null)
                .birthdayDate(null)
                .build();

        UserEntity entityWithNulls = UserEntity.builder()
                .firstName("Jane")
                .lastName(null)
                .email("jane@example.com")
                .baseSalary(null)
                .phoneNumber(null)
                .address(null)
                .birthdayDate(null)
                .build();

        when(userMapper.toEntity(userWithNulls)).thenReturn(entityWithNulls);
        when(userRepository.save(entityWithNulls)).thenReturn(Mono.just(entityWithNulls));
        when(userMapper.toDomain(entityWithNulls)).thenReturn(userWithNulls);

        // When
        Mono<User> result = userEntityRepositoryAdapter.save(userWithNulls);

        // Then
        StepVerifier.create(result)
                .expectNext(userWithNulls)
                .verifyComplete();

        verify(userMapper).toEntity(userWithNulls);
        verify(userRepository).save(entityWithNulls);
        verify(userMapper).toDomain(entityWithNulls);
    }

    @Test
    void shouldHandleMapperException() {
        // Given
        RuntimeException mapperException = new RuntimeException("Mapping error");
        when(userMapper.toEntity(testUser)).thenThrow(mapperException);

        // When & Then
        StepVerifier.create(userEntityRepositoryAdapter.save(testUser))
                .expectErrorMatches(throwable -> throwable instanceof RuntimeException &&
                        throwable.getMessage().equals("Mapping error"))
                .verify();

        verify(userMapper).toEntity(testUser);
        verify(userRepository, never()).save(any());
    }

    @Test
    void shouldHandleDomainMappingException() {
        // Given
        RuntimeException mappingException = new RuntimeException("Domain mapping error");
        when(userMapper.toEntity(testUser)).thenReturn(testUserEntity);
        when(userRepository.save(testUserEntity)).thenReturn(Mono.just(testUserEntity));
        when(userMapper.toDomain(testUserEntity)).thenThrow(mappingException);

        // When & Then
        StepVerifier.create(userEntityRepositoryAdapter.save(testUser))
                .expectErrorMatches(throwable -> throwable instanceof RuntimeException &&
                        throwable.getMessage().equals("Domain mapping error"))
                .verify();

        verify(userMapper).toEntity(testUser);
        verify(userRepository).save(testUserEntity);
        verify(userMapper).toDomain(testUserEntity);
    }
}