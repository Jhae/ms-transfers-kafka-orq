package org.arones.application;

import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import lombok.extern.slf4j.Slf4j;
import org.arones.application.port.out.SagaKafkaCmdPort;
import org.arones.domain.model.TransferDom;

@ApplicationScoped
@Slf4j
public class RegisterTransferUseCase {
    private final SagaKafkaCmdPort sagaKafkaCmdPort;

    @Inject
    public RegisterTransferUseCase(SagaKafkaCmdPort sagaKafkaCmdPort) {
        this.sagaKafkaCmdPort = sagaKafkaCmdPort;
    }

    public void registerTransfer(TransferDom transferDom) {
        log.info("caso uso Validar Saldos de cuentas - transferDom: {} ", transferDom);
        sagaKafkaCmdPort.sendValidateBalancesCmd(transferDom);
        log.info("fin svc - transferDom: {}", transferDom);
    }

    public  void handleRegisteredTransfer(TransferDom transferDom) {
        log.info("inicio hanlde de registered-transfer-event - transferDom: {}", transferDom);
        switch (transferDom.status()) {
            case COMPLETED -> log.info("Tranferencia completadaaa:{}", transferDom);
            case FAILED -> {
                sagaKafkaCmdPort.sendValidateBalancesRollBackCmd(transferDom);
                sagaKafkaCmdPort.sendAddComssionsRollBackCmd(transferDom);
            }
            default -> log.info("nada default");
        }
    }
}
