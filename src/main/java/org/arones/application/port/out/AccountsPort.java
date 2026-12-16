package org.arones.application.port.out;
import java.util.Optional;

import org.arones.domain.model.enums.CurrencyDomEnum;


public interface AccountsPort {

    Optional<String> getAccOwnerFullName(String account);
    Optional<CurrencyDomEnum> getAnyAccountCurrency(String account);

}
