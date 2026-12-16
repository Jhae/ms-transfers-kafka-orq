package org.arones.infrastructure.adapter.mapper;

import java.time.OffsetDateTime;

import org.arones.domain.model.ComissionDom;
import org.arones.domain.model.TransferDom;
import org.arones.domain.model.enums.CurrencyDomEnum;
import org.arones.domain.model.enums.TransfTypeDomEnum;
import org.arones.domain.model.enums.TransferStatusEnumDom;
import org.arones.transfers.events.Currency;
import org.arones.transfers.events.Status;
import org.arones.transfers.events.TransferEvent;
import org.arones.transfers.events.TransferEventCommission;
import org.arones.transfers.events.Type;
import org.mapstruct.Mapper;
import org.mapstruct.MappingConstants;

@Mapper(componentModel = MappingConstants.ComponentModel.JAKARTA)
public interface TransferEventMapper {

    TransferEvent fromDomainToEvent(TransferDom transferDom);

    TransferEvent fromDomainToEvent(TransferDom transferDom, TransferStatusEnumDom status);

    default Status convertStatus(TransferStatusEnumDom status) {
        return status == null ? null : Status.valueOf(status.name());
    }
    default Currency convertCurrency(CurrencyDomEnum currency) {
        return currency == null ? null : Currency.valueOf(currency.name());
    }
    default Type convertType(TransfTypeDomEnum type) {
        return type == null ? null : Type.valueOf(type.toString());
    }
    default String convertCreatedAt(OffsetDateTime createdAt) {
        return createdAt == null ? null : createdAt.toString();
    }
    TransferEventCommission commission(ComissionDom comissionDom);

    TransferDom fromEventToDomain(TransferEvent transferEvent);

    default TransferStatusEnumDom convertStatus(Status status) {
        return status == null ? null : TransferStatusEnumDom.valueOf(status.name());
    }
    default CurrencyDomEnum convertCurrency(Currency currency) {
        return currency == null ? null : CurrencyDomEnum.valueOf(currency.name());
    }
    default TransfTypeDomEnum convertType(Type type) {
        return type == null ? null : TransfTypeDomEnum.valueOf(type.name());
    }
    default OffsetDateTime convertCreatedAt(String createdAt) {
        return createdAt == null ? null : OffsetDateTime.parse(createdAt);
    }
    ComissionDom commission(TransferEventCommission transferEventCommission);

}
