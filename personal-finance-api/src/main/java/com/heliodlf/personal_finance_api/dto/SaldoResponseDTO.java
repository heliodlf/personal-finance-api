package com.heliodlf.personal_finance_api.dto;

import java.math.BigDecimal;

public class SaldoResponseDTO {

    private BigDecimal saldo;

    public SaldoResponseDTO(BigDecimal saldo) {
        this.saldo = saldo;
    }

    public BigDecimal getSaldo() {
        return saldo;
    }
}