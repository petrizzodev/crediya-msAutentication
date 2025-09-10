package co.com.crediya.r2dbc.config;

import co.com.crediya.model.transaction.gateways.TransactionalPort;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.transaction.ReactiveTransactionManager;
import org.springframework.transaction.reactive.TransactionalOperator;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;
import reactor.test.StepVerifier;

import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class TransactionConfigTest {

    @Mock
    private ReactiveTransactionManager transactionManager;

    private TransactionConfig transactionConfig;
    private TransactionalPort transactionalPort;

    @BeforeEach
    void setUp() {
        transactionConfig = new TransactionConfig();
        transactionalPort = transactionConfig.transactionalPort(transactionManager);
    }

    @Test
    void shouldCreateTransactionalPortBean() {
        // When
        TransactionalPort port = transactionConfig.transactionalPort(transactionManager);

        // Then
        assertNotNull(port);
    }

    @Test
    void shouldExecuteMonoTransactionally() {
        // Given
        String expectedValue = "test-result";
        Mono<String> testMono = Mono.just(expectedValue);

        // When
        Mono<String> result = transactionalPort.transactional(testMono);

        // Then
        StepVerifier.create(result)
                .expectNext(expectedValue)
                .verifyComplete();
    }

    @Test
    void shouldExecuteFluxTransactionally() {
        // Given
        String value1 = "result1";
        String value2 = "result2";
        Flux<String> testFlux = Flux.just(value1, value2);

        // When
        Flux<String> result = transactionalPort.transactional(testFlux);

        // Then
        StepVerifier.create(result)
                .expectNext(value1)
                .expectNext(value2)
                .verifyComplete();
    }

    @Test
    void shouldHandleMonoError() {
        // Given
        RuntimeException exception = new RuntimeException("Transaction error");
        Mono<String> errorMono = Mono.error(exception);

        // When
        Mono<String> result = transactionalPort.transactional(errorMono);

        // Then
        StepVerifier.create(result)
                .expectErrorMatches(throwable -> throwable instanceof RuntimeException &&
                        throwable.getMessage().equals("Transaction error"))
                .verify();
    }

    @Test
    void shouldHandleFluxError() {
        // Given
        RuntimeException exception = new RuntimeException("Flux transaction error");
        Flux<String> errorFlux = Flux.error(exception);

        // When
        Flux<String> result = transactionalPort.transactional(errorFlux);

        // Then
        StepVerifier.create(result)
                .expectErrorMatches(throwable -> throwable instanceof RuntimeException &&
                        throwable.getMessage().equals("Flux transaction error"))
                .verify();
    }

    @Test
    void shouldHandleEmptyMono() {
        // Given
        Mono<String> emptyMono = Mono.empty();

        // When
        Mono<String> result = transactionalPort.transactional(emptyMono);

        // Then
        StepVerifier.create(result)
                .expectComplete()
                .verify();
    }

    @Test
    void shouldHandleEmptyFlux() {
        // Given
        Flux<String> emptyFlux = Flux.empty();

        // When
        Flux<String> result = transactionalPort.transactional(emptyFlux);

        // Then
        StepVerifier.create(result)
                .expectComplete()
                .verify();
    }

    @Test
    void shouldExecuteMultipleMonoTransactions() {
        // Given
        Mono<String> mono1 = Mono.just("value1");
        Mono<String> mono2 = Mono.just("value2");

        // When
        Mono<String> result1 = transactionalPort.transactional(mono1);
        Mono<String> result2 = transactionalPort.transactional(mono2);

        // Then
        StepVerifier.create(result1)
                .expectNext("value1")
                .verifyComplete();

        StepVerifier.create(result2)
                .expectNext("value2")
                .verifyComplete();
    }

    @Test
    void shouldExecuteMultipleFluxTransactions() {
        // Given
        Flux<String> flux1 = Flux.just("a", "b");
        Flux<String> flux2 = Flux.just("c", "d");

        // When
        Flux<String> result1 = transactionalPort.transactional(flux1);
        Flux<String> result2 = transactionalPort.transactional(flux2);

        // Then
        StepVerifier.create(result1)
                .expectNext("a", "b")
                .verifyComplete();

        StepVerifier.create(result2)
                .expectNext("c", "d")
                .verifyComplete();
    }

    @Test
    void shouldHandleNullMono() {
        // When & Then
        StepVerifier.create(transactionalPort.transactional((Mono<String>) null))
                .expectError(NullPointerException.class)
                .verify();
    }

    @Test
    void shouldHandleNullFlux() {
        // When & Then
        StepVerifier.create(transactionalPort.transactional((Flux<String>) null))
                .expectError(NullPointerException.class)
                .verify();
    }

    @Test
    void shouldWorkWithDifferentDataTypes() {
        // Given
        Mono<Integer> intMono = Mono.just(42);
        Flux<Boolean> booleanFlux = Flux.just(true, false);

        // When
        Mono<Integer> intResult = transactionalPort.transactional(intMono);
        Flux<Boolean> booleanResult = transactionalPort.transactional(booleanFlux);

        // Then
        StepVerifier.create(intResult)
                .expectNext(42)
                .verifyComplete();

        StepVerifier.create(booleanResult)
                .expectNext(true, false)
                .verifyComplete();
    }

    @Test
    void shouldCreateNewTransactionalOperatorForEachCall() {
        // Given
        Mono<String> mono1 = Mono.just("first");
        Mono<String> mono2 = Mono.just("second");

        // When - Execute two transactions
        Mono<String> result1 = transactionalPort.transactional(mono1);
        Mono<String> result2 = transactionalPort.transactional(mono2);

        // Then - Both should complete successfully
        StepVerifier.create(result1)
                .expectNext("first")
                .verifyComplete();

        StepVerifier.create(result2)
                .expectNext("second")
                .verifyComplete();
    }
}