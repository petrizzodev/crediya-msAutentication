package co.com.crediya.usecase.user;

import co.com.crediya.model.constants.BusinessLogicConstants;
import co.com.crediya.model.exceptions.BusinessLogicException;
import co.com.crediya.model.logs.gateways.LoggerPort;
import co.com.crediya.model.transaction.gateways.TransactionalPort;
import co.com.crediya.model.user.User;
import co.com.crediya.model.user.gateways.UserGateway;
import co.com.crediya.usecase.user.utils.UserUtils;
import lombok.RequiredArgsConstructor;
import reactor.core.publisher.Mono;

@RequiredArgsConstructor
public class UserUseCase {

    private final UserGateway userGateway;
    private final LoggerPort logger;
    private final TransactionalPort transactionalPort;

    public Mono<User> saveUser(User user) {
        return Mono.justOrEmpty(user)
                .switchIfEmpty(Mono.defer(() -> Mono.error(BusinessLogicException.userNull())))
                .flatMap(UserUtils::trim)
                .flatMap(UserUtils::verifyUserData)
                .flatMap(this::saveUserTransaction)
                .doFirst(() -> logger.info(
                        BusinessLogicConstants.LogMessages.START_SAVING_USER_PROCESS +
                                " for email: {}", user != null ? user.getEmail() : "null"))
                .doOnError(ex -> logger.error(
                        BusinessLogicConstants.ErrorMessage.ERROR_SAVING_USER +
                                " for email: {}", (user != null ? user.getEmail() : "null"), ex))
                .doOnSuccess(savedUser -> logger.info(
                        BusinessLogicConstants.LogMessages.SAVED_USER))
                .as(transactionalPort::transactional);
    }

    private Mono<User> saveUserTransaction(User user) {
        return checkEmail(user)
                .then(Mono.defer(() -> userGateway.save(user))); // ✅ se difiere la ejecución del save
    }

    private Mono<Void> checkEmail(User user) {
        return userGateway.exists(User.builder().email(user.getEmail()).build())
                .filter(exists -> !exists)
                .switchIfEmpty(Mono.defer(() -> Mono.error(BusinessLogicException.emailTaken())))
                .then();
    }

}
