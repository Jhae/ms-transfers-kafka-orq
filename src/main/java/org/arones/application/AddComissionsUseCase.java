package org.arones.application;

import java.util.concurrent.CompletableFuture;

import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import lombok.extern.slf4j.Slf4j;
import org.arones.application.port.out.AccountsPort;
import org.arones.application.port.out.SagaKafkaCmdPort;
import org.arones.domain.exception.AnyAcctCurrenyNotFoundException;
import org.arones.domain.exception.OwnerNameNotFoundException;
import org.arones.domain.model.TransferDom;
import org.arones.domain.model.enums.CurrencyDomEnum;
import org.eclipse.microprofile.context.ManagedExecutor;


@ApplicationScoped
@Slf4j
public class AddComissionsUseCase {

    private final AccountsPort accountsPort;
    private final SagaKafkaCmdPort sagaKafkaCmdPort;
    private final ManagedExecutor managedExecutor;

    @Inject
    public AddComissionsUseCase(AccountsPort accountsPort,
                                SagaKafkaCmdPort sagaKafkaCmdPort,
                                ManagedExecutor managedExecutor
    ) {
        this.accountsPort = accountsPort;
        this.sagaKafkaCmdPort = sagaKafkaCmdPort;
        this.managedExecutor = managedExecutor;
    }

    public TransferDom addComissions(TransferDom transferDom) {
        log.info("Inicia app/svc para inciar tranferencia - transferDom: {}", transferDom);

        final CompletableFuture<String> destinyAccOwnerFullNameFuture =
                CompletableFuture.supplyAsync(() -> {
                    return accountsPort.getAccOwnerFullName(transferDom.destinyAccount())
                            .orElseThrow(() -> new OwnerNameNotFoundException(
                                    "No se encontro nombre del destinadtario - destinyAccount: %s"
                                    .formatted(transferDom.destinyAccount()))
                            );
        }, managedExecutor);
        final CompletableFuture<CurrencyDomEnum> originAccCurrencyFuture =
                CompletableFuture.supplyAsync(() -> {
                    return accountsPort.getAnyAccountCurrency(transferDom.originAccNumber())
                            .orElseThrow(() -> new AnyAcctCurrenyNotFoundException(
                                    "No se encontro moneda de cuenta origen - originAccNumber: %s"
                                    .formatted(transferDom.originAccNumber()))
                            );
                }, managedExecutor);
        final CompletableFuture<CurrencyDomEnum> destinyAccCurrencyFuture =
                CompletableFuture.supplyAsync(() -> {
                    return accountsPort.getAnyAccountCurrency(transferDom.destinyAccount())
                            .orElseThrow(() -> new AnyAcctCurrenyNotFoundException(
                                    "No se encontro moneda de cuenta origen - destinyAccount: %s"
                                    .formatted(transferDom.destinyAccount()))
                            );
                }, managedExecutor);

        CompletableFuture.allOf(
                destinyAccOwnerFullNameFuture, originAccCurrencyFuture, destinyAccCurrencyFuture)
            .join();

        final String destinyAccOwnerFullName = destinyAccOwnerFullNameFuture.join();
        final CurrencyDomEnum originAccCurrency = originAccCurrencyFuture.join();
        final CurrencyDomEnum destinyAccCurrency = destinyAccCurrencyFuture.join();

        final TransferDom reloadedTransferDom = transferDom.toBuilder()
                .destinyFullName(destinyAccOwnerFullName)
                .originAccCurrency(originAccCurrency)
                .destinyAccCurrency(destinyAccCurrency)
                .build();

        sagaKafkaCmdPort.sendAddComssionsCmd(reloadedTransferDom);

        log.info("fin svc - reloadedTransferDom: {}", reloadedTransferDom);

        return reloadedTransferDom;
    }

    public void handleAddedComissions(TransferDom transferDom) {
        log.info("inicio hanlde de added-comissions-event - transferDom: {}", transferDom);
        switch (transferDom.status()) {
            case PROCESSING -> sagaKafkaCmdPort.sendValidateBalancesCmd(transferDom);
            case FAILED -> log.info("rollBack de added-comissions-event ORQ........");
            default -> log.info("nada default");
        };
    }
}
