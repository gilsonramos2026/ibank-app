package com.ibank.domain.enums;

/** Origem do dinheiro depositado (simulada: nao ha integracao com meios de pagamento reais). */
public enum DepositMethod {
    CARD("Debit card"),
    BANK_TRANSFER("Bank transfer"),
    CASH_AT_ATM("Cash at ATM");

    private final String label;

    DepositMethod(String label) {
        this.label = label;
    }

    public String label() {
        return label;
    }
}
