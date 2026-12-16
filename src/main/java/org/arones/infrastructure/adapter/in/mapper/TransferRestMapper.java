package org.arones.infrastructure.adapter.in.mapper;

import java.math.BigDecimal;
import java.text.DecimalFormat;
import java.text.DecimalFormatSymbols;
import java.text.ParseException;
import java.time.OffsetDateTime;
import java.util.UUID;

import org.arones.contract.mstransferskafkaorq.model.TransferTrxRequestDto;
import org.arones.contract.mstransferskafkaorq.model.TransfersTrxResponseDto;
import org.arones.domain.model.TransferDom;
import org.arones.domain.model.enums.CurrencyDomEnum;
import org.arones.domain.model.enums.TransfTypeDomEnum;
import org.arones.domain.model.enums.TransferStatusEnumDom;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingConstants;

@Mapper(componentModel = MappingConstants.ComponentModel.JAKARTA)
public interface TransferRestMapper {

    //    @Mapping(target = "amount", source = "amount", qualifiedByName = "")
    @Mapping(target = "trx",              source = "trx")
    @Mapping(target = "status",          source = "status")
    @Mapping(target = "cliId",           source = "cliId")
    @Mapping(target = "cliFullName",     source = "cliFullName")

    @Mapping(target = "createdAt",       source = "createdAt")
    TransferDom toDomain(TransferTrxRequestDto request,
                         UUID trx,
                         TransferStatusEnumDom status,
                         String cliId,
                         String cliFullName,
                         OffsetDateTime createdAt);

    default BigDecimal amountConverter( String amount) throws ParseException {
        final DecimalFormatSymbols symbols = new DecimalFormatSymbols();
        symbols.setDecimalSeparator('.');
        final DecimalFormat format = new DecimalFormat("###0.00", symbols);
        format.setParseBigDecimal(true);

        return (BigDecimal) format.parse(amount);
    }

    default CurrencyDomEnum currencyConverter(
            TransfersTrxResponseDto.RequestedCurrencyEnum requestedCurrency
    ) {
        return requestedCurrency == null ? null
                : CurrencyDomEnum.valueOf(requestedCurrency.value());
    }

    default TransfTypeDomEnum typeConverter(TransferTrxRequestDto.TypeEnum type) {
        return type == null ? null : TransfTypeDomEnum.valueOf(type.value());
    }

    TransfersTrxResponseDto toResponseDto(TransferDom transferResultDom);
}
