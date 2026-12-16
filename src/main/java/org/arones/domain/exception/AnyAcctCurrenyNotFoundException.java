package org.arones.domain.exception;

public class AnyAcctCurrenyNotFoundException extends RuntimeException {

    public AnyAcctCurrenyNotFoundException(String message) {
        super(message);
    }

    public AnyAcctCurrenyNotFoundException(String message, Throwable cause) {
        super(message, cause);
    }
}
