package org.arones.application.port.out;

import org.arones.domain.model.TransferDom;

public interface SagaKafkaCmdPort {
    void sendAddComssionsCmd(TransferDom transferDom);
    void sendAddComssionsRollBackCmd(TransferDom transferDom);
    void sendValidateBalancesCmd(TransferDom transferDom);
    void sendValidateBalancesRollBackCmd(TransferDom transferDom);
    void sendRegisterTransferCmd(TransferDom transferDom);
    void sendRegisterTransferRollbackCmd(TransferDom transferDom);
}
