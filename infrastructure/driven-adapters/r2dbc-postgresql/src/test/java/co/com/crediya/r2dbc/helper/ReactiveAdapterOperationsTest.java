package co.com.crediya.r2dbc.helper;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.reactivecommons.utils.ObjectMapper;
import org.springframework.data.domain.Example;
import org.springframework.data.repository.query.ReactiveQueryByExampleExecutor;
import org.springframework.data.repository.reactive.ReactiveCrudRepository;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;
import reactor.test.StepVerifier;

import java.util.function.Function;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ReactiveAdapterOperationsTest {

    // Test entities
    static class TestEntity {
        private String id;
        private String name;

        public TestEntity() {}

        public TestEntity(String id, String name) {
            this.id = id;
            this.name = name;
        }

        public String getId() { return id; }
        public void setId(String id) { this.id = id; }
        public String getName() { return name; }
        public void setName(String name) { this.name = name; }

        @Override
        public boolean equals(Object obj) {
            if (this == obj) return true;
            if (!(obj instanceof TestEntity)) return false;
            TestEntity that = (TestEntity) obj;
            return java.util.Objects.equals(id, that.id) &&
                    java.util.Objects.equals(name, that.name);
        }

        @Override
        public int hashCode() {
            return java.util.Objects.hash(id, name);
        }
    }

    static class TestData {
        private String id;
        private String name;

        public TestData() {}

        public TestData(String id, String name) {
            this.id = id;
            this.name = name;
        }

        public String getId() { return id; }
        public void setId(String id) { this.id = id; }
        public String getName() { return name; }
        public void setName(String name) { this.name = name; }

        @Override
        public boolean equals(Object obj) {
            if (this == obj) return true;
            if (!(obj instanceof TestData)) return false;
            TestData that = (TestData) obj;
            return java.util.Objects.equals(id, that.id) &&
                    java.util.Objects.equals(name, that.name);
        }

        @Override
        public int hashCode() {
            return java.util.Objects.hash(id, name);
        }
    }

    interface TestRepository extends
            ReactiveCrudRepository<TestData, String>,
            ReactiveQueryByExampleExecutor<TestData> {
    }

    // Concrete implementation for testing
    static class TestReactiveAdapter extends ReactiveAdapterOperations<TestEntity, TestData, String, TestRepository> {
        public TestReactiveAdapter(TestRepository repository, ObjectMapper mapper) {
            super(repository, mapper, data -> new TestEntity(data.getId(), data.getName()));
        }
    }

    @Mock
    private TestRepository repository;

    @Mock
    private ObjectMapper mapper;

    private TestReactiveAdapter adapter;
    private TestEntity testEntity;
    private TestData testData;

    @BeforeEach
    void setUp() {
        adapter = new TestReactiveAdapter(repository, mapper);

        testEntity = new TestEntity("1", "Test Entity");
        testData = new TestData("1", "Test Data");
    }

    @Test
    void shouldSaveEntitySuccessfully() {
        // Given
        when(mapper.map(testEntity, TestData.class)).thenReturn(testData);
        when(repository.save(testData)).thenReturn(Mono.just(testData));

        // When
        Mono<TestEntity> result = adapter.save(testEntity);

        // Then
        StepVerifier.create(result)
                .expectNext(testEntity)
                .verifyComplete();

        verify(mapper).map(testEntity, TestData.class);
        verify(repository).save(testData);
    }

    @Test
    void shouldHandleNullEntityInSave() {
        // Given
        TestEntity nullEntity = null;

        // When & Then
        StepVerifier.create(adapter.save(nullEntity))
                .expectError(NullPointerException.class)
                .verify();
    }

    @Test
    void shouldSaveMultipleEntitiesSuccessfully() {
        // Given
        TestEntity entity2 = new TestEntity("2", "Test Entity 2");
        TestData data2 = new TestData("2", "Test Data 2");

        Flux<TestEntity> entities = Flux.just(testEntity, entity2);

        when(mapper.map(testEntity, TestData.class)).thenReturn(testData);
        when(mapper.map(entity2, TestData.class)).thenReturn(data2);
        when(repository.saveAll(any(Flux.class))).thenReturn(Flux.just(testData, data2));

        // When
        Flux<TestEntity> result = adapter.saveAllEntities(entities);

        // Then
        StepVerifier.create(result)
                .expectNext(testEntity)
                .expectNext(entity2)
                .verifyComplete();

        verify(repository).saveAll(any(Flux.class));
    }

    @Test
    void shouldFindByIdSuccessfully() {
        // Given
        String id = "1";
        when(repository.findById(id)).thenReturn(Mono.just(testData));

        // When
        Mono<TestEntity> result = adapter.findById(id);

        // Then
        StepVerifier.create(result)
                .expectNext(testEntity)
                .verifyComplete();

        verify(repository).findById(id);
    }

    @Test
    void shouldReturnEmptyWhenFindByIdNotFound() {
        // Given
        String id = "nonexistent";
        when(repository.findById(id)).thenReturn(Mono.empty());

        // When
        Mono<TestEntity> result = adapter.findById(id);

        // Then
        StepVerifier.create(result)
                .expectComplete()
                .verify();

        verify(repository).findById(id);
    }

    @Test
    void shouldFindByExampleSuccessfully() {
        // Given
        when(mapper.map(testEntity, TestData.class)).thenReturn(testData);
        when(repository.findAll(any(Example.class))).thenReturn(Flux.just(testData));

        // When
        Flux<TestEntity> result = adapter.findByExample(testEntity);

        // Then
        StepVerifier.create(result)
                .expectNext(testEntity)
                .verifyComplete();

        verify(mapper).map(testEntity, TestData.class);
        verify(repository).findAll(any(Example.class));
    }

    @Test
    void shouldFindAllSuccessfully() {
        // Given
        TestEntity entity2 = new TestEntity("2", "Test Entity 2");
        TestData data2 = new TestData("2", "Test Data 2");

        when(repository.findAll()).thenReturn(Flux.just(testData, data2));

        // When
        Flux<TestEntity> result = adapter.findAll();

        // Then
        StepVerifier.create(result)
                .expectNext(testEntity)
                .expectNext(entity2)
                .verifyComplete();

        verify(repository).findAll();
    }

    @Test
    void shouldHandleErrorInSave() {
        // Given
        RuntimeException exception = new RuntimeException("Save error");
        when(mapper.map(testEntity, TestData.class)).thenReturn(testData);
        when(repository.save(testData)).thenReturn(Mono.error(exception));

        // When
        Mono<TestEntity> result = adapter.save(testEntity);

        // Then
        StepVerifier.create(result)
                .expectErrorMatches(throwable -> throwable instanceof RuntimeException &&
                        throwable.getMessage().equals("Save error"))
                .verify();

        verify(mapper).map(testEntity, TestData.class);
        verify(repository).save(testData);
    }

    @Test
    void shouldHandleErrorInFindById() {
        // Given
        RuntimeException exception = new RuntimeException("Find error");
        String id = "1";
        when(repository.findById(id)).thenReturn(Mono.error(exception));

        // When
        Mono<TestEntity> result = adapter.findById(id);

        // Then
        StepVerifier.create(result)
                .expectErrorMatches(throwable -> throwable instanceof RuntimeException &&
                        throwable.getMessage().equals("Find error"))
                .verify();

        verify(repository).findById(id);
    }

    @Test
    void shouldHandleErrorInFindByExample() {
        // Given
        RuntimeException exception = new RuntimeException("Find by example error");
        when(mapper.map(testEntity, TestData.class)).thenReturn(testData);
        when(repository.findAll(any(Example.class))).thenReturn(Flux.error(exception));

        // When
        Flux<TestEntity> result = adapter.findByExample(testEntity);

        // Then
        StepVerifier.create(result)
                .expectErrorMatches(throwable -> throwable instanceof RuntimeException &&
                        throwable.getMessage().equals("Find by example error"))
                .verify();

        verify(mapper).map(testEntity, TestData.class);
        verify(repository).findAll(any(Example.class));
    }

    @Test
    void shouldHandleErrorInFindAll() {
        // Given
        RuntimeException exception = new RuntimeException("Find all error");
        when(repository.findAll()).thenReturn(Flux.error(exception));

        // When
        Flux<TestEntity> result = adapter.findAll();

        // Then
        StepVerifier.create(result)
                .expectErrorMatches(throwable -> throwable instanceof RuntimeException &&
                        throwable.getMessage().equals("Find all error"))
                .verify();

        verify(repository).findAll();
    }

    @Test
    void shouldHandleMappingErrorInSave() {
        // Given
        RuntimeException mappingException = new RuntimeException("Mapping error");
        when(mapper.map(testEntity, TestData.class)).thenThrow(mappingException);

        // When
        Mono<TestEntity> result = adapter.save(testEntity);

        // Then
        StepVerifier.create(result)
                .expectErrorMatches(throwable -> throwable instanceof RuntimeException &&
                        throwable.getMessage().equals("Mapping error"))
                .verify();

        verify(mapper).map(testEntity, TestData.class);
        verify(repository, never()).save(any());
    }

    @Test
    void shouldReturnNullForNullData() {
        // Given
        TestData nullData = null;

        // When - using reflection to access protected method
        TestEntity result = adapter.toEntity(nullData);

        // Then
        assert result == null;
    }

    @Test
    void shouldHandleEmptyFluxInSaveAll() {
        // Given
        Flux<TestEntity> emptyFlux = Flux.empty();
        when(repository.saveAll(any(Flux.class))).thenReturn(Flux.empty());

        // When
        Flux<TestEntity> result = adapter.saveAllEntities(emptyFlux);

        // Then
        StepVerifier.create(result)
                .expectComplete()
                .verify();

        verify(repository).saveAll(any(Flux.class));
    }

    @Test
    void shouldHandleEmptyFluxInFindByExample() {
        // Given
        when(mapper.map(testEntity, TestData.class)).thenReturn(testData);
        when(repository.findAll(any(Example.class))).thenReturn(Flux.empty());

        // When
        Flux<TestEntity> result = adapter.findByExample(testEntity);

        // Then
        StepVerifier.create(result)
                .expectComplete()
                .verify();

        verify(mapper).map(testEntity, TestData.class);
        verify(repository).findAll(any(Example.class));
    }

    @Test
    void shouldHandleEmptyFluxInFindAll() {
        // Given
        when(repository.findAll()).thenReturn(Flux.empty());

        // When
        Flux<TestEntity> result = adapter.findAll();

        // Then
        StepVerifier.create(result)
                .expectComplete()
                .verify();

        verify(repository).findAll();
    }
}