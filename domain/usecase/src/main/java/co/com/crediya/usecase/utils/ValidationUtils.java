package co.com.crediya.usecase.utils;

import reactor.core.publisher.Mono;
import java.util.function.Supplier;

public class ValidationUtils {
    private ValidationUtils() {}

    public static Mono<Void> validateCondition(boolean condition, Supplier<? extends Throwable> exceptionSupplier) {
        return
                Mono.defer(() ->
                        condition ?
                                Mono.empty() :
                                Mono.error(exceptionSupplier.get())
                );
    }
}
