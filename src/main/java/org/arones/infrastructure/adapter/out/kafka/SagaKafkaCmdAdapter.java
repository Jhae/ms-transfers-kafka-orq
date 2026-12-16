package org.arones.infrastructure.adapter.out.kafka;

import io.smallrye.reactive.messaging.kafka.api.OutgoingKafkaRecordMetadata;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import lombok.extern.slf4j.Slf4j;
import org.arones.application.port.out.SagaKafkaCmdPort;
import org.arones.domain.model.TransferDom;
import org.arones.domain.model.enums.TransferStatusEnumDom;
import org.arones.infrastructure.adapter.mapper.TransferEventMapper;
import org.arones.transfers.events.TransferEvent;
import org.eclipse.microprofile.reactive.messaging.Channel;
import org.eclipse.microprofile.reactive.messaging.Emitter;
import org.eclipse.microprofile.reactive.messaging.Message;

@ApplicationScoped
@Slf4j
public class SagaKafkaCmdAdapter implements SagaKafkaCmdPort {

    private final TransferEventMapper transferEventMapper;
    private final Emitter<TransferEvent> addCommissionsCmdEmitter;
    private final Emitter<TransferEvent> validateBalanceCmdEmitter;
    private final Emitter<TransferEvent> registerTransferCmdEmitter;

    @Inject
    public SagaKafkaCmdAdapter(
           TransferEventMapper transferEventMapper,
            @Channel("add-commissions-cmd-out")
           Emitter<TransferEvent> addCommissionsCmdEmitter,
            @Channel("validate-balance-cmd-out")
            Emitter<TransferEvent> validateBalanceCmdEmitter,
            @Channel("register-transfer-cmd-out")
            Emitter<TransferEvent> registerTransferCmdEmitter
    ) {
        this.addCommissionsCmdEmitter = addCommissionsCmdEmitter;
        this.transferEventMapper = transferEventMapper;
        this.validateBalanceCmdEmitter = validateBalanceCmdEmitter;
        this.registerTransferCmdEmitter = registerTransferCmdEmitter;
    }


    @Override
    public void sendAddComssionsCmd(TransferDom transferDom) {
        log.info("Se inicia metodo de envio de CMD add-comissions-cmd");
        final TransferEvent addComissionsCmd =
                transferEventMapper.fromDomainToEvent(transferDom);
        log.debug("Se envia el CMD - addComissionsCmd: {}", addComissionsCmd);
        final OutgoingKafkaRecordMetadata<String> key =
                OutgoingKafkaRecordMetadata.<String>builder()
                .withKey(transferDom.trx().toString())
                .build();
        addCommissionsCmdEmitter.send(Message.of(addComissionsCmd).addMetadata(key));
        log.info("fin envio de CMD add-comissions-cmd");
    }

    @Override
    public void sendAddComssionsRollBackCmd(TransferDom transferDom) {
        log.info("Se inicia metodo de envio de CMD Rollback add-comissions-cmd");
        final TransferDom failedTransferDom = transferDom.toBuilder()
                .status(TransferStatusEnumDom.FAILED)
                .build();
        sendAddComssionsCmd(failedTransferDom);
    }

    @Override
    public void sendValidateBalancesCmd(TransferDom transferDom) {
        log.info("Se inicia metodo de envio de CMD validate-balance-cmd-out");
        final TransferEvent validateBalanceCmd =
                transferEventMapper.fromDomainToEvent(transferDom);
        log.debug("Se envia el CMD - validateBalanceCmd: {}", validateBalanceCmd);
        final OutgoingKafkaRecordMetadata<String> key =
                OutgoingKafkaRecordMetadata.<String>builder()
                        .withKey(transferDom.trx().toString())
                        .build();
        validateBalanceCmdEmitter.send(Message.of(validateBalanceCmd).addMetadata(key));
        log.info("fin envio de CMD validate-balance-cmd-out");
    }

    @Override
    public void sendValidateBalancesRollBackCmd(TransferDom transferDom) {
        log.info("Se inicia metodo de envio de CMD Rollbakc validate-balance-cmd-out");
        final TransferDom failedTransferDom = transferDom.toBuilder()
                .status(TransferStatusEnumDom.FAILED)
                .build();
        sendValidateBalancesCmd(failedTransferDom);
    }

    @Override
    public void sendRegisterTransferCmd(TransferDom transferDom) {
        log.info("Se inicia metodo de envio de CMD register-transfer-cmd-out");
        final TransferEvent registerTransferCmd =
                transferEventMapper.fromDomainToEvent(transferDom);
        log.debug("Se envia el CMD - registerTransferCmd: {}", registerTransferCmd);
        final OutgoingKafkaRecordMetadata<String> key =
                OutgoingKafkaRecordMetadata.<String>builder()
                        .withKey(transferDom.trx().toString())
                        .build();
        registerTransferCmdEmitter.send(Message.of(registerTransferCmd).addMetadata(key));
        log.info("fin envio de CMD register-transfer-cmd-out");
    }

    @Override
    public void sendRegisterTransferRollbackCmd(TransferDom transferDom) {
        log.info("Se inicia metodo de envio de CMD RollBacj register-transfer-cmd-out");
        final TransferDom failedTransferDom = transferDom.toBuilder()
                .status(TransferStatusEnumDom.FAILED)
                .build();
        sendRegisterTransferCmd(failedTransferDom);
    }
}
