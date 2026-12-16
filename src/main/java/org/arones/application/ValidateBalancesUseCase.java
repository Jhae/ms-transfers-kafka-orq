package org.arones.application;

import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import lombok.extern.slf4j.Slf4j;
import org.arones.application.port.out.SagaKafkaCmdPort;
import org.arones.domain.model.TransferDom;


@ApplicationScoped
@Slf4j
public class ValidateBalancesUseCase {

    private final SagaKafkaCmdPort sagaKafkaCmdPort;

    @Inject
    public ValidateBalancesUseCase(SagaKafkaCmdPort sagaKafkaCmdPort) {
        this.sagaKafkaCmdPort = sagaKafkaCmdPort;
    }

    public void validateBalance(TransferDom transferDom) {
        log.info("caso uso Validar Saldos de cuentas - transferDom: {} ", transferDom);
        sagaKafkaCmdPort.sendValidateBalancesCmd(transferDom);
        log.info("fin svc - transferDom: {}", transferDom);
    }

    public void handleValidatedBalance(TransferDom transferDom) {
        log.info("inicio handle de validated-balance-event - transferDom: {}", transferDom);
        switch (transferDom.status()) {
            case PROCESSING -> sagaKafkaCmdPort.sendRegisterTransferCmd(transferDom);
            case FAILED -> sagaKafkaCmdPort.sendAddComssionsRollBackCmd(transferDom);
            default -> log.info("nada default");
        }
    }
}
