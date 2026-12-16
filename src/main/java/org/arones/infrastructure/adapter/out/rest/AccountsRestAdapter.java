package org.arones.infrastructure.adapter.out.rest;

import java.util.Optional;

import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.arones.application.port.out.AccountsPort;
import org.arones.contract.msaccounts.api.AccountsApi;
import org.arones.contract.msaccounts.model.AccountOwnerRsDto;
import org.arones.contract.msaccounts.model.AnyAccountResponseDto;
import org.arones.domain.model.enums.CurrencyDomEnum;
import org.eclipse.microprofile.rest.client.inject.RestClient;

@ApplicationScoped
@Slf4j
public class AccountsRestAdapter implements AccountsPort {

    private final AccountsApi accountsApi;
    @Inject
    public AccountsRestAdapter(@RestClient AccountsApi accountsApi) {
        this.accountsApi = accountsApi;
    }

    @Override
    public Optional<String> getAccOwnerFullName(String account) {
        log.info("inicia llamada a Api Accounts para obtener nombre " +
                "de propietario de cuenta: {}", account);

        final AccountOwnerRsDto accountOwnerResult = accountsApi.getAccountOwner(account);
        log.debug("respuesta de llamda: {}", accountOwnerResult);

        return Optional.ofNullable(accountOwnerResult)
                .map(AccountOwnerRsDto::getFullName)
                .filter(StringUtils::isNotBlank)
                .map(ownerFullName -> {
                    log.info("nombre del dueno de la cuenta: {}", ownerFullName);
                    return ownerFullName;
                });
    }

    @Override
    public Optional<CurrencyDomEnum> getAnyAccountCurrency(String account) {
        log.info("inicia llamada de api Account para traer Moneda de una cta: {}", account);

        final AnyAccountResponseDto anyAccountRsDto = accountsApi.getAnyAccount(account);
        log.debug("respuesta de llamada - anyAccountRsDto : {}", anyAccountRsDto);

        return Optional.ofNullable(anyAccountRsDto)
                .map(rs -> {
                    final AnyAccountResponseDto.CurrencyEnum currency = rs.getCurrency();
                    log.info("resultado llamada - currency: {}", currency.toString());
                    return  currency.toString();
                }).map(CurrencyDomEnum::valueOf);
    }
}
