package org.arones.infrastructure.adapter.in.rest;

import java.time.OffsetDateTime;
import java.time.ZoneOffset;
import java.util.UUID;

import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import lombok.extern.slf4j.Slf4j;
import org.arones.application.AddComissionsUseCase;
import org.arones.contract.mstransferskafkaorq.model.TransferTrxRequestDto;
import org.arones.contract.mstransferskafkaorq.model.TransfersTrxResponseDto;
import org.arones.contract.mstransferskafkaorq.resources.TransfersTrxResource;
import org.arones.domain.model.TransferDom;
import org.arones.domain.model.enums.TransferStatusEnumDom;
import org.arones.infrastructure.adapter.in.mapper.TransferRestMapper;
import org.eclipse.microprofile.jwt.JsonWebToken;
import org.jboss.resteasy.reactive.RestResponse;

@ApplicationScoped
@Slf4j
public class TransfersTrxResourceAdapter implements TransfersTrxResource {

    private final JsonWebToken jsonWebToken;
    private final TransferRestMapper transferRestMapper;
    private final AddComissionsUseCase transfersTrxService;

    @Inject
    public TransfersTrxResourceAdapter(
            JsonWebToken jsonWebToken,
            TransferRestMapper transferRestMapper,
            AddComissionsUseCase transfersTrxService
    ) {
        this.jsonWebToken = jsonWebToken;
        this.transferRestMapper = transferRestMapper;
        this.transfersTrxService = transfersTrxService;
    }

    @Override
    public RestResponse<TransfersTrxResponseDto> transfer(TransferTrxRequestDto requestDto) {

        log.info("Inicia POST para realizar transferencia: {}", requestDto);

        final String cliId = jsonWebToken.getClaim("clientId").toString();
        log.info("ID de cliente: {}", cliId);

        final String clientName = jsonWebToken.getClaim("name").toString();
        log.info("nombre de cliente: {}", clientName);

        final TransferDom transferDom = transferRestMapper.toDomain(requestDto,
                UUID.randomUUID(), TransferStatusEnumDom.PROCESSING,
                cliId, clientName, OffsetDateTime.now(ZoneOffset.UTC));
        log.debug("se obtiene objeto de dominio tranferencia: {}", transferDom);

        final TransferDom transferDomResult = transfersTrxService.addComissions(transferDom);
        final TransfersTrxResponseDto responseBody =
                transferRestMapper.toResponseDto(transferDomResult);
        return RestResponse.ok(responseBody);
    }
}
