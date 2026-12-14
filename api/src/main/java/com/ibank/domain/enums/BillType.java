package com.ibank.domain.enums;

public enum BillType {

    ELECTRIC("Electricity"),
    WATER("Water"),
    INTERNET("Internet"),
    GAS("Gas"),
    TV("Cable TV");

    private final String label;

    BillType(String label) {
        this.label = label;
    }

    public String getLabel() {
        return label;
    }
}
