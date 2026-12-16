package org.arones.infrastructure.adapter.in.kafka;

import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import lombok.extern.slf4j.Slf4j;
import org.arones.application.AddComissionsUseCase;
import org.arones.application.RegisterTransferUseCase;
import org.arones.application.ValidateBalancesUseCase;
import org.arones.domain.model.TransferDom;
import org.arones.infrastructure.adapter.mapper.TransferEventMapper;
import org.arones.transfers.events.TransferEvent;
import org.eclipse.microprofile.reactive.messaging.Incoming;

@ApplicationScoped
@Slf4j
public class KafkaAddedComissionsEventAdapter {
    private final TransferEventMapper transferEventMapper;
    private final AddComissionsUseCase addComissionsUseCase;
    private final ValidateBalancesUseCase validateBalancesUseCase;
    private final RegisterTransferUseCase registerTransferUseCase;

    @Inject
    public KafkaAddedComissionsEventAdapter(
            TransferEventMapper transferEventMapper,
            AddComissionsUseCase addComissionsUseCase,
            ValidateBalancesUseCase validateBalancesUseCase,
            RegisterTransferUseCase registerTransferUseCase
    ) {
        this.transferEventMapper = transferEventMapper;
        this.addComissionsUseCase = addComissionsUseCase;
        this.validateBalancesUseCase = validateBalancesUseCase;
        this.registerTransferUseCase = registerTransferUseCase;
    }

    @Incoming("added-commissions-event-in")
    public void handleAddedComissionsEvent(TransferEvent transferEvent) {
        log.info("inicio consumo added-comissions-event - transferEvent: {}", transferEvent);

        final TransferDom transferDom = transferEventMapper.fromEventToDomain(transferEvent);
        addComissionsUseCase.handleAddedComissions(transferDom);
    }

    @Incoming("validated-balance-event-in")
    public void handleValidatedEvent(TransferEvent transferEvent) {
        log.info("inicio consumo validated-balance-event - transferEvent: {}", transferEvent);

        final TransferDom transferDom = transferEventMapper.fromEventToDomain(transferEvent);
        validateBalancesUseCase.handleValidatedBalance(transferDom);
    }

    @Incoming("registered-transfer-event-in")
    public void handleRegisteredTransferEvent(TransferEvent transferEvent) {
        log.info("inicio consumo registered-transfer-event - transferEvent: {}", transferEvent);

        final TransferDom transferDom = transferEventMapper.fromEventToDomain(transferEvent);
        registerTransferUseCase.handleRegisteredTransfer(transferDom);
    }
}
